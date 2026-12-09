package com.polishflow.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.polishflow.ai.AiExplanationContent;
import com.polishflow.ai.ExplanationGenerator;
import com.polishflow.dto.AiExplanationResponse;
import com.polishflow.entity.AiExplanation;
import com.polishflow.entity.CatalogItem;
import com.polishflow.entity.User;
import com.polishflow.exception.AiDisabledException;
import com.polishflow.exception.AiLimitReachedException;
import com.polishflow.exception.ResourceNotFoundException;
import com.polishflow.repository.AiExplanationRepository;
import com.polishflow.repository.CatalogItemRepository;
import com.polishflow.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiExplanationServiceTest {

    /** 2026-12-09 10:00 in Warsaw; the day started at 2026-12-08T23:00Z. */
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-09T09:00:00Z"), ZoneId.of("Europe/Warsaw"));
    private static final Instant START_OF_DAY = Instant.parse("2026-12-08T23:00:00Z");
    private static final AiExplanationContent CONTENT = new AiExplanationContent("Eril bir isimdir.",
            List.of(new AiExplanationContent.Example("Kupuję chleb.", "Ekmek alıyorum.")), "Ekmek = chleb");

    @Mock
    private ExplanationGenerator generator;
    @Mock
    private AiExplanationRepository explanationRepository;
    @Mock
    private CatalogItemRepository catalogItemRepository;
    @Mock
    private UserRepository userRepository;

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();
    private final CatalogItem bread = new CatalogItem("a1-shopping-chleb");
    private AiExplanationService service;

    @BeforeEach
    void setUp() {
        service = new AiExplanationService(generator, explanationRepository, catalogItemRepository, userRepository,
                objectMapper, CLOCK, 2);
    }

    @Test
    void withoutAKeyNothingIsLookedUpOrGenerated() {
        when(generator.isEnabled()).thenReturn(false);

        assertThatThrownBy(() -> service.explain(7L, 1L)).isInstanceOf(AiDisabledException.class);
        verifyNoInteractions(catalogItemRepository, explanationRepository);
        assertThat(service.status().enabled()).isFalse();
    }

    @Test
    void anUnknownItemIs404() {
        when(generator.isEnabled()).thenReturn(true);
        when(catalogItemRepository.findWithLesson(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.explain(7L, 1L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void aStoredExplanationIsReusedWithoutCallingTheModelOrCountingTowardsTheLimit() throws Exception {
        when(generator.isEnabled()).thenReturn(true);
        when(catalogItemRepository.findWithLesson(1L)).thenReturn(Optional.of(bread));
        when(explanationRepository.findByCatalogItemId(1L)).thenReturn(Optional.of(
                new AiExplanation(bread, objectMapper.writeValueAsString(CONTENT), "claude-opus-5-5", null)));

        AiExplanationResponse response = service.explain(7L, 1L);

        assertThat(response.grammarNote()).isEqualTo("Eril bir isimdir.");
        assertThat(response.model()).isEqualTo("claude-opus-5-5");
        verify(generator, never()).generate(any());
        verify(explanationRepository, never()).countByRequestedByIdAndCreatedAtGreaterThanEqual(any(), any());
    }

    @Test
    void theDailyLimitStopsNewGenerations() {
        when(generator.isEnabled()).thenReturn(true);
        when(catalogItemRepository.findWithLesson(1L)).thenReturn(Optional.of(bread));
        when(explanationRepository.findByCatalogItemId(1L)).thenReturn(Optional.empty());
        when(explanationRepository.countByRequestedByIdAndCreatedAtGreaterThanEqual(7L, START_OF_DAY)).thenReturn(2L);

        assertThatThrownBy(() -> service.explain(7L, 1L)).isInstanceOf(AiLimitReachedException.class);
        verify(generator, never()).generate(any());
    }

    @Test
    void aNewExplanationIsGeneratedAndStoredForEveryone() throws Exception {
        User eren = new User("eren", "eren@example.com", "hash");
        when(generator.isEnabled()).thenReturn(true);
        when(generator.model()).thenReturn("claude-opus-5-5");
        when(generator.generate(bread)).thenReturn(CONTENT);
        when(catalogItemRepository.findWithLesson(1L)).thenReturn(Optional.of(bread));
        when(explanationRepository.findByCatalogItemId(1L)).thenReturn(Optional.empty());
        when(explanationRepository.countByRequestedByIdAndCreatedAtGreaterThanEqual(7L, START_OF_DAY)).thenReturn(1L);
        when(userRepository.getReferenceById(7L)).thenReturn(eren);
        when(explanationRepository.save(any())).thenAnswer(call -> call.getArgument(0));

        AiExplanationResponse response = service.explain(7L, 1L);

        ArgumentCaptor<AiExplanation> saved = ArgumentCaptor.forClass(AiExplanation.class);
        verify(explanationRepository).save(saved.capture());
        assertThat(objectMapper.readValue(saved.getValue().getContent(), AiExplanationContent.class)).isEqualTo(CONTENT);
        assertThat(response.examples()).hasSize(1);
    }

    @Test
    void whenTwoRequestsRaceTheStoredOneIsReturned() throws Exception {
        AiExplanation theirs = new AiExplanation(bread, objectMapper.writeValueAsString(CONTENT), "claude-opus-5-5", null);
        when(generator.isEnabled()).thenReturn(true);
        when(generator.model()).thenReturn("claude-opus-5-5");
        when(generator.generate(bread)).thenReturn(CONTENT);
        when(catalogItemRepository.findWithLesson(1L)).thenReturn(Optional.of(bread));
        when(explanationRepository.findByCatalogItemId(1L)).thenReturn(Optional.empty(), Optional.of(theirs));
        when(explanationRepository.save(any())).thenThrow(new DataIntegrityViolationException("duplicate"));

        assertThat(service.explain(7L, 1L).memoryTip()).isEqualTo("Ekmek = chleb");
    }
}
