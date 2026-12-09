package com.polishflow.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.polishflow.ai.AiExplanationContent;
import com.polishflow.ai.ExplanationGenerator;
import com.polishflow.dto.AiExplanationResponse;
import com.polishflow.dto.AiStatusResponse;
import com.polishflow.entity.AiExplanation;
import com.polishflow.entity.CatalogItem;
import com.polishflow.exception.AiDisabledException;
import com.polishflow.exception.AiLimitReachedException;
import com.polishflow.exception.ResourceNotFoundException;
import com.polishflow.repository.AiExplanationRepository;
import com.polishflow.repository.CatalogItemRepository;
import com.polishflow.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

/**
 * Optional AI explanations for catalog items.
 *
 * <p>Each item is explained once and stored, because the catalog is shared:
 * later requests are free and instant. Only new generations count towards a
 * user's daily limit, which caps what one account can cost.
 *
 * <p>Deliberately not {@code @Transactional}: the call to the AI service can
 * take seconds, and no database transaction should stay open meanwhile.
 */
@Service
public class AiExplanationService {

    private final ExplanationGenerator generator;
    private final AiExplanationRepository explanationRepository;
    private final CatalogItemRepository catalogItemRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;
    private final Clock clock;
    private final int dailyLimit;

    public AiExplanationService(ExplanationGenerator generator, AiExplanationRepository explanationRepository,
                                CatalogItemRepository catalogItemRepository, UserRepository userRepository,
                                ObjectMapper objectMapper, Clock clock,
                                @Value("${app.ai.daily-limit}") int dailyLimit) {
        this.generator = generator;
        this.explanationRepository = explanationRepository;
        this.catalogItemRepository = catalogItemRepository;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
        this.clock = clock;
        this.dailyLimit = dailyLimit;
    }

    public AiStatusResponse status() {
        return new AiStatusResponse(generator.isEnabled(), dailyLimit);
    }

    public AiExplanationResponse explain(Long userId, Long catalogItemId) {
        if (!generator.isEnabled()) {
            throw new AiDisabledException();
        }
        CatalogItem item = catalogItemRepository.findWithLesson(catalogItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Catalog item not found"));

        Optional<AiExplanation> stored = explanationRepository.findByCatalogItemId(catalogItemId);
        if (stored.isPresent()) {
            return toResponse(stored.get());
        }

        Instant startOfToday = LocalDate.now(clock).atStartOfDay(clock.getZone()).toInstant();
        if (explanationRepository.countByRequestedByIdAndCreatedAtGreaterThanEqual(userId, startOfToday) >= dailyLimit) {
            throw new AiLimitReachedException(dailyLimit);
        }

        AiExplanationContent content = generator.generate(item);
        try {
            AiExplanation saved = explanationRepository.save(new AiExplanation(item, write(content),
                    generator.model(), userRepository.getReferenceById(userId)));
            return toResponse(saved);
        } catch (DataIntegrityViolationException e) {
            // Someone else explained the same item at the same moment; theirs is just as good.
            return explanationRepository.findByCatalogItemId(catalogItemId).map(this::toResponse).orElseThrow(() -> e);
        }
    }

    private AiExplanationResponse toResponse(AiExplanation explanation) {
        try {
            AiExplanationContent content = objectMapper.readValue(explanation.getContent(), AiExplanationContent.class);
            return AiExplanationResponse.of(content, explanation.getModel(), explanation.getCreatedAt());
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Stored AI explanation " + explanation.getId() + " is not valid JSON", e);
        }
    }

    private String write(AiExplanationContent content) {
        try {
            return objectMapper.writeValueAsString(content);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialize AI explanation", e);
        }
    }
}
