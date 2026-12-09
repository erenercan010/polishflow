package com.polishflow.controller;

import com.polishflow.dto.CatalogItemResponse;
import com.polishflow.dto.PageResponse;
import com.polishflow.dto.TopicResponse;
import com.polishflow.entity.CefrLevel;
import com.polishflow.entity.ItemType;
import com.polishflow.service.CatalogService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * The shared catalog is the same for everyone, so these endpoints do not need
 * the user's id. They still require a login (see SecurityConfig).
 */
@RestController
@RequestMapping("/api/catalog")
@Tag(name = "Catalog")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    /** Example: GET /api/catalog?level=A1&topic=SHOPPING&type=WORD&search=chleb&page=0&size=20 */
    @GetMapping
    public PageResponse<CatalogItemResponse> search(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) CefrLevel level,
            @RequestParam(required = false) String topic,
            @RequestParam(required = false) ItemType type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return catalogService.search(search, level, topic, type, page, size);
    }

    @GetMapping("/topics")
    public List<TopicResponse> topics() {
        return catalogService.listTopics();
    }
}
