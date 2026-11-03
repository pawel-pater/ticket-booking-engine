package com.portfolio.ticketing.core.common.dto;

public record GlobalPageRequest<T>(
        T filter,
        int page,
        int take
) {

    public GlobalPageRequest {
        if (page < 0) {
            page = 0;
        }

        if (take <= 0) {
            take = 10;
        }

        if (take > 100) {
            take = 100;
        }
    }

    public GlobalPageRequest(T filter) {
        this(filter, 0, 10);
    }

    public int getOffset() {
        return page * take;
    }
}