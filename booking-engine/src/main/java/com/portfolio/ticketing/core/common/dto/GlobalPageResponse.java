package com.portfolio.ticketing.core.common.dto;

import java.util.List;
import java.util.function.Function;

public record GlobalPageResponse<T>(List<T> content, long totalElements, int totalPages, int currentPage) {
    public <R> GlobalPageResponse<R> map(Function<T, R> mapper) {
        List<R> mappedContent = content.stream()
                .map(mapper)
                .toList();
        return new GlobalPageResponse<>(mappedContent, totalElements, totalPages, currentPage);
    }
}

