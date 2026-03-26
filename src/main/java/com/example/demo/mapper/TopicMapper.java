package com.example.demo.mapper;

import org.springframework.stereotype.Component;

import com.example.demo.dto.TopicRequestDTO;
import com.example.demo.entity.Topic;

@Component
public class TopicMapper {

    public Topic toEntity(TopicRequestDTO dto) {
        Topic t = new Topic();
        t.setTitle(dto.getTitle());
        t.setKeywords(dto.getKeywords());
        return t;
    }
}
