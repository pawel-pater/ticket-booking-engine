package com.portfolio.ticketing.core.common.dto;


public record GlobalPageRequest<T>(
        T filter,
        int page,
        int take,
        String sortBy,
        SortDirection sortDirection
) {

    public enum SortDirection {
        ASC,
        DESC
    }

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

        if (sortDirection == null) {
            sortDirection = SortDirection.DESC;
        }
    }

    public GlobalPageRequest(T filter, int page, int take) {
        this(filter, page, take, null, SortDirection.DESC);
    }

    public GlobalPageRequest(T filter) {
        this(filter, 0, 10, null, SortDirection.DESC);
    }

    public int getOffset() {
        return page * take;
    }
}