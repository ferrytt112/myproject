package com.recommend.shop.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class Serializer {

    private final ObjectMapper objectMapper;

    public Map<String, Object> toMap(Object value) {
        if (value == null) {
            return null;
        }
        return objectMapper.convertValue(value, new TypeReference<>() {
        });
    }

    public List<Map<String, Object>> toList(List<?> values) {
        if (values == null) {
            return Collections.emptyList();
        }
        return values.stream().map(this::toMap).collect(Collectors.toList());
    }
}
