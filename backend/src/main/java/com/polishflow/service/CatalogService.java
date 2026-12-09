package com.polishflow.service;

import com.polishflow.dto.CatalogItemResponse;
import com.polishflow.dto.PageResponse;
import com.polishflow.dto.TopicResponse;
import com.polishflow.entity.CatalogItem;
import com.polishflow.entity.CefrLevel;
import com.polishflow.entity.ItemType;
import com.polishflow.repository.CatalogItemRepository;
import com.polishflow.repository.TopicRepository;
import com.polishflow.util.LikePatterns;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Read-only access to the shared catalog. Users browse it; they never change it. */
@Service
public class CatalogService {

    static final int MAX_PAGE_SIZE = 100;

    private final CatalogItemRepository catalogItemRepository;
    private final TopicRepository topicRepository;

    public CatalogService(CatalogItemRepository catalogItemRepository, TopicRepository topicRepository) {
        this.catalogItemRepository = catalogItemRepository;
        this.topicRepository = topicRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<CatalogItemResponse> search(String search, CefrLevel level, String topicCode,
                                                    ItemType type, int page, int size) {
        // Never trust paging numbers from the client: keep them in a sane range.
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, MAX_PAGE_SIZE));
        String topic = (topicCode == null || topicCode.isBlank()) ? null : topicCode.trim();

        Page<CatalogItem> result = catalogItemRepository.search(
                level, type, topic, LikePatterns.contains(search), pageable);
        return PageResponse.from(result, CatalogItemResponse::from);
    }

    @Transactional(readOnly = true)
    public List<TopicResponse> listTopics() {
        return topicRepository.findAllByOrderBySortOrderAsc().stream().map(TopicResponse::from).toList();
    }
}
