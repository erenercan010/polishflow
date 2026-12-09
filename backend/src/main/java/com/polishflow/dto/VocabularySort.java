package com.polishflow.dto;

import org.springframework.data.domain.Sort;

/**
 * The sort orders a client may ask for. Offering a fixed list (instead of
 * accepting any column name) means a request can never sort by a field we did
 * not intend to expose.
 */
public enum VocabularySort {
    NEWEST(Sort.by(Sort.Order.desc("createdAt"))),
    OLDEST(Sort.by(Sort.Order.asc("createdAt"))),
    WORD_ASC(Sort.by(Sort.Order.asc("polishWord").ignoreCase())),
    WORD_DESC(Sort.by(Sort.Order.desc("polishWord").ignoreCase()));

    private final Sort sort;

    VocabularySort(Sort sort) {
        this.sort = sort;
    }

    public Sort toSort() {
        return sort;
    }
}
