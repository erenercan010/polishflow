package com.polishflow.content;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Reads the learning content from JSON files in src/main/resources/content.
 * It only reads and parses; it knows nothing about the database.
 * <p>
 * To add a lesson, add a file under content/lessons. No Java code changes.
 */
@Component
public class ContentLoader {

    private static final String TOPICS_FILE = "classpath:content/topics.json";
    private static final String LESSON_FILES = "classpath*:content/lessons/**/*.json";

    // A plain ObjectMapper rejects unknown fields, so a typo such as
    // "turkihs" in a content file fails loudly instead of being ignored.
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();

    public CatalogContent load() {
        try {
            List<TopicContent> topics = read(resolver.getResource(TOPICS_FILE), new TypeReference<>() {
            });

            List<LessonContent> lessons = new ArrayList<>();
            for (Resource file : resolver.getResources(LESSON_FILES)) {
                lessons.add(read(file, new TypeReference<>() {
                }));
            }
            lessons.sort(Comparator.comparing(LessonContent::level).thenComparingInt(LessonContent::sequence));

            return new CatalogContent(topics, lessons);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read the content files", e);
        }
    }

    private <T> T read(Resource file, TypeReference<T> type) throws IOException {
        try (InputStream in = file.getInputStream()) {
            return objectMapper.readValue(in, type);
        } catch (IOException e) {
            throw new IOException("Invalid content file " + file.getFilename() + ": " + e.getMessage(), e);
        }
    }
}
