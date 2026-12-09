package com.polishflow.service;

import com.polishflow.dto.CatalogItemResponse;
import com.polishflow.dto.PageResponse;
import com.polishflow.entity.CatalogItem;
import com.polishflow.entity.CefrLevel;
import com.polishflow.entity.GrammaticalGender;
import com.polishflow.entity.ItemType;
import com.polishflow.entity.Lesson;
import com.polishflow.entity.PartOfSpeech;
import com.polishflow.entity.Topic;
import com.polishflow.repository.CatalogItemRepository;
import com.polishflow.repository.TopicRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CatalogServiceTest {

    @Mock
    private CatalogItemRepository catalogItemRepository;

    @Mock
    private TopicRepository topicRepository;

    @InjectMocks
    private CatalogService catalogService;

    @Test
    void searchPassesFiltersAndTakesLevelAndTopicFromTheLesson() {
        when(catalogItemRepository.search(eq(CefrLevel.A1), eq(ItemType.WORD), eq("SHOPPING"), eq("%chleb%"), any()))
                .thenAnswer(call -> new PageImpl<>(List.of(bread()), call.getArgument(4), 1));

        PageResponse<CatalogItemResponse> page =
                catalogService.search(" Chleb ", CefrLevel.A1, " SHOPPING ", ItemType.WORD, 0, 20);

        assertThat(page.totalElements()).isEqualTo(1);
        CatalogItemResponse item = page.content().getFirst();
        assertThat(item.polishText()).isEqualTo("chleb");
        assertThat(item.cefrLevel()).isEqualTo(CefrLevel.A1);
        assertThat(item.topicCode()).isEqualTo("SHOPPING");
        assertThat(item.topicName()).isEqualTo("Alışveriş");
        assertThat(item.lessonTitle()).isEqualTo("Markette alışveriş");
        assertThat(item.grammaticalGender()).isEqualTo(GrammaticalGender.MASCULINE_INANIMATE);
        assertThat(item.pluralForm()).isEqualTo("chleby");
        assertThat(item.verbConjugation()).isNull();
    }

    @Test
    void searchKeepsPagingNumbersInASaneRange() {
        when(catalogItemRepository.search(isNull(), isNull(), isNull(), eq("%"), any()))
                .thenAnswer(call -> new PageImpl<>(List.of(), call.getArgument(4), 0));

        catalogService.search(null, null, "  ", null, -3, 5000);

        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(catalogItemRepository).search(isNull(), isNull(), isNull(), eq("%"), pageable.capture());
        assertThat(pageable.getValue().getPageNumber()).isZero();
        assertThat(pageable.getValue().getPageSize()).isEqualTo(CatalogService.MAX_PAGE_SIZE);
    }

    @Test
    void listTopicsReturnsThemInTheirSortOrder() {
        when(topicRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of(shopping()));

        assertThat(catalogService.listTopics())
                .singleElement()
                .satisfies(topic -> {
                    assertThat(topic.code()).isEqualTo("SHOPPING");
                    assertThat(topic.nameTr()).isEqualTo("Alışveriş");
                });
    }

    private static Topic shopping() {
        Topic topic = new Topic("SHOPPING");
        topic.setNameTr("Alışveriş");
        topic.setNameEn("Shopping");
        return topic;
    }

    private static CatalogItem bread() {
        Lesson lesson = new Lesson("a1-02-shopping");
        lesson.setCefrLevel(CefrLevel.A1);
        lesson.setSequenceNumber(2);
        lesson.setTopic(shopping());
        lesson.setTitleTr("Markette alışveriş");

        CatalogItem item = new CatalogItem("a1-chleb");
        item.setLesson(lesson);
        item.setItemType(ItemType.WORD);
        item.setPartOfSpeech(PartOfSpeech.NOUN);
        item.setPolishText("chleb");
        item.setTurkishTranslation("ekmek");
        item.setGrammaticalGender(GrammaticalGender.MASCULINE_INANIMATE);
        item.setPluralForm("chleby");
        return item;
    }
}
