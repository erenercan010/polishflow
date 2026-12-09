package com.polishflow.content;

import com.polishflow.entity.CatalogItem;
import com.polishflow.entity.Lesson;
import com.polishflow.entity.Topic;
import com.polishflow.repository.CatalogItemRepository;
import com.polishflow.repository.LessonRepository;
import com.polishflow.repository.TopicRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Copies the content files into the database.
 * <p>
 * Every topic, lesson and item has a stable "code". If a row with that code
 * exists it is updated, otherwise it is created. So this can run on every
 * start: the first run fills an empty database, later runs only apply what
 * changed in the files (a fixed typo, a new lesson).
 * <p>
 * Nothing is ever deleted here, because users' progress points at the items.
 */
@Service
public class ContentImporter {

    private static final Logger log = LoggerFactory.getLogger(ContentImporter.class);

    private final ContentLoader contentLoader;
    private final TopicRepository topicRepository;
    private final LessonRepository lessonRepository;
    private final CatalogItemRepository catalogItemRepository;

    public ContentImporter(ContentLoader contentLoader, TopicRepository topicRepository,
                           LessonRepository lessonRepository, CatalogItemRepository catalogItemRepository) {
        this.contentLoader = contentLoader;
        this.topicRepository = topicRepository;
        this.lessonRepository = lessonRepository;
        this.catalogItemRepository = catalogItemRepository;
    }

    // One transaction: if anything fails, the database keeps its previous content.
    @Transactional
    public void importContent() {
        CatalogContent content = contentLoader.load();

        List<String> errors = ContentValidator.validate(content);
        if (!errors.isEmpty()) {
            throw new IllegalStateException(ContentValidator.describe(errors));
        }

        Map<String, Topic> topics = byCode(topicRepository.findAll(), Topic::getCode);
        for (TopicContent source : content.topics()) {
            Topic topic = topics.computeIfAbsent(source.code(), Topic::new);
            topic.setNameTr(source.nameTr());
            topic.setNameEn(source.nameEn());
            topic.setSortOrder(source.sortOrder());
            topicRepository.save(topic);
        }

        Map<String, Lesson> lessons = byCode(lessonRepository.findAll(), Lesson::getCode);
        Map<String, CatalogItem> items = byCode(catalogItemRepository.findAll(), CatalogItem::getCode);
        int itemCount = 0;

        for (LessonContent source : content.lessons()) {
            Lesson lesson = lessons.computeIfAbsent(source.code(), Lesson::new);
            lesson.setCefrLevel(source.level());
            lesson.setSequenceNumber(source.sequence());
            lesson.setTopic(topics.get(source.topic()));
            lesson.setTitleTr(source.title());
            lessonRepository.save(lesson);

            int position = 1;
            for (ItemContent itemSource : source.items()) {
                CatalogItem item = items.computeIfAbsent(itemSource.code(), CatalogItem::new);
                item.setLesson(lesson);
                item.setPosition(position++);
                item.setItemType(itemSource.type());
                item.setPolishText(itemSource.polish());
                item.setTurkishTranslation(itemSource.turkish());
                item.setEnglishTranslation(itemSource.english());
                item.setPartOfSpeech(itemSource.partOfSpeech());
                item.setExampleSentence(itemSource.example());
                item.setExampleTranslation(itemSource.exampleTranslation());
                item.setPronunciation(itemSource.pronunciation());
                item.setUsageNote(itemSource.usageNote());
                item.setGrammaticalGender(itemSource.gender());
                item.setPluralForm(itemSource.plural());
                item.setVerbAspect(itemSource.aspect());
                item.setAspectPair(itemSource.aspectPair());
                item.setVerbConjugation(itemSource.conjugation());
                catalogItemRepository.save(item);
                itemCount++;
            }
        }

        log.info("Content imported: {} topics, {} lessons, {} items",
                content.topics().size(), content.lessons().size(), itemCount);
    }

    private static <T> Map<String, T> byCode(List<T> rows, Function<T, String> code) {
        return rows.stream().collect(Collectors.toMap(code, Function.identity()));
    }
}
