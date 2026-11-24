import { getApiErrorMessage } from "@/lib/api-error";
import { useCallback, useState } from "react";
import { eventsApi } from "../api/eventsApi";
import type { EventFilterRequest, EventResponse, EventStatus } from "../types";

export function useEvents(initialTake = 10, initialPage = 0, initialStatus?: EventStatus) {
    const [apiError, setApiError] = useState<string | null>(null);
    const [isLoading, setIsLoading] = useState(false);

    const [events, setEvents] = useState<EventResponse[]>([]);
    const [search, setSearch] = useState("");
    const [dateFrom, setdateFrom] = useState("");
    const [dateTo, setdateTo] = useState("");
    const [take, setTake] = useState(initialTake);
    const [page, setPage] = useState(initialPage);
    const [status, setStatus] = useState<EventStatus | undefined>(initialStatus);
    const [totalPages, setTotalPages] = useState(0);

    const updateEventStatusLocally = useCallback(
    (eventId: string, nextStatus: EventStatus) => {
        setEvents((prev) =>
            prev.map((event) =>
                event.id === eventId ? { ...event, status: nextStatus } : event
            )
        );
    },
    []
);

    const fetchEvents = useCallback(
        async (overrides?: Partial<EventFilterRequest>) => {
            const nextPage = overrides?.page ?? page;
            const nextTake = overrides?.take ?? take;

            const nextSearch: string | undefined =
                overrides && "search" in overrides
                    ? overrides.search
                    : search.trim() || undefined;
            const nextdateFrom: string | undefined =
                overrides && "dateFrom" in overrides
                    ? overrides.dateFrom
                    : dateFrom || undefined;
            const nextdateTo: string | undefined =
                overrides && "dateTo" in overrides
                    ? overrides.dateTo
                    : dateTo || undefined;
            const nextStatus: EventStatus | undefined =
                overrides && "status" in overrides ? overrides.status : status;
            const nextSortBy: string | undefined =
                overrides && "sortBy" in overrides ? overrides.sortBy : undefined;
            const nextDirection: "ASC" | "DESC" | undefined =
                overrides && "direction" in overrides ? overrides.direction : undefined;

            try {
                setIsLoading(true);
                setApiError(null);
                setPage(nextPage);
                setTake(nextTake);

                const queryParams: EventFilterRequest = {
                    page: nextPage,
                    take: nextTake,
                    ...(nextSearch ? { search: nextSearch } : {}),
                    ...(nextdateFrom ? { dateFrom: nextdateFrom } : {}),
                    ...(nextdateTo ? { dateTo: nextdateTo } : {}),
                    ...(nextStatus ? { status: nextStatus } : {}),
                    ...(nextSortBy ? { sortBy: nextSortBy } : {}),
                    ...(nextDirection ? { direction: nextDirection } : {}),
                };

                const response = await eventsApi.getMany(queryParams);
                setEvents(response.content);
                setTotalPages(response.totalPages);
                return true;
            } catch (error: unknown) {
                setApiError(
                    getApiErrorMessage(error, {
                        fallback: "Failed to load events.",
                        statusMessages: {
                            400: "Invalid filter or pagination parameters.",
                            401: "Unauthorized. Please log in again.",
                        },
                        networkMessage: "Network error. Please check your connection.",
                    })
                );
                return false;
            } finally {
                setIsLoading(false);
            }
        },
        [page, take, search, dateFrom, dateTo, status]
    );

    return {
        fetchEvents,
        events,
        isLoading,
        apiError,
        take,
        setTake,
        page,
        setPage,
        search,
        setSearch,
        dateFrom,
        setdateFrom,
        dateTo,
        setdateTo,
        updateEventStatusLocally,
        setEvents,
        totalPages,
        status,
        setStatus,
    };
}