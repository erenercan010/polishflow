package com.polishflow.repository;

import com.polishflow.entity.TtsAudio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

public interface TtsAudioRepository extends JpaRepository<TtsAudio, Long> {

    Optional<TtsAudio> findByCacheKey(String cacheKey);

    long countByRequestedByIdAndCreatedAtGreaterThanEqual(Long userId, Instant since);
}
