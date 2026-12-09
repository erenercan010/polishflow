package com.polishflow.dto;

import com.polishflow.entity.Topic;

public record TopicResponse(String code, String nameTr, String nameEn) {

    public static TopicResponse from(Topic topic) {
        return new TopicResponse(topic.getCode(), topic.getNameTr(), topic.getNameEn());
    }
}
