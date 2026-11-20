import axios from "axios";
import { useCallback, useState } from "react";
import { eventsApi } from "../api/eventsApi";
import type { EventFilterRequest, EventResponse, EventStatus } from "../types";

export function useEvents(initialTake = 10, initialPage = 0) {
    const [apiError, setApiError] = useState<string | null>(null);
    const [isLoading, setIsLoading] = useState(false);

    const [events, setEvents] = useState<EventResponse[]>([]);
    const [search, setSearch] = useState("");
    const [startDate, setStartDate] = useState("");
    const [endDate, setEndDate] = useState("");
    const [take, setTake] = useState(initialTake);
    const [page, setPage] = useState(initialPage);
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

            const nextSearch =
                overrides && "search" in overrides
                    ? overrides.search
                    : search.trim() || undefined;
            const nextStartDate =
                overrides && "startDate" in overrides
                    ? overrides.startDate
                    : startDate || undefined;
            const nextEndDate =
                overrides && "endDate" in overrides
                    ? overrides.endDate
                    : endDate || undefined;

            try {
                setIsLoading(true);
                setApiError(null);

                const queryParams: EventFilterRequest = {
                    page: nextPage,
                    take: nextTake,
                    ...(nextSearch ? { search: nextSearch } : {}),
                    ...(nextStartDate ? { startDate: nextStartDate } : {}),
                    ...(nextEndDate ? { endDate: nextEndDate } : {}),
                };

                const response = await eventsApi.getMany(queryParams);
                setEvents(response.content);
                setTotalPages(response.totalPages);
                return true;
            } catch (error: unknown) {
                if (axios.isAxiosError(error)) {
                    if (error.response) {
                        switch (error.response.status) {
                            case 400:
                                setApiError("Invalid filter or pagination parameters.");
                                break;
                            case 401:
                                setApiError("Unauthorized. Please log in again.");
                                break;
                            default:
                                setApiError(
                                    error.response.data?.message ||
                                        "Failed to load events."
                                );
                        }
                    } else {
                        setApiError("Network error. Please check your connection.");
                    }
                } else {
                    setApiError("An unexpected error occurred while loading events.");
                }
                return false;
            } finally {
                setIsLoading(false);
            }
        },
        [page, take, search, startDate, endDate]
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
        startDate,
        setStartDate,
        endDate,
        setEndDate,
        updateEventStatusLocally,
        setEvents,
        totalPages,
    };
}