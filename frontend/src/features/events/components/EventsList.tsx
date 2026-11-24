import { EmptyStateCard } from "@/components/common/EmptyStateCard";
import { ErrorStateCard } from "@/components/common/ErrorStateCard";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { PageHeader } from "@/components/ui/page-header";
import { useDebouncedValue } from "@/lib/useDebounce";
import { Calendar, ChevronLeft, ChevronRight, RotateCcw, Search } from "lucide-react";
import { useEffect, useRef } from "react";
import { useEvents } from "../hooks/useEvents";
import { EventStatus } from "../types";
import { EventCard } from "./EventCard";
import { EventsGridSkeleton } from "./EventGridSkeletonProps";

export function EventsList() {
    const {
        fetchEvents,
        events,
        isLoading,
        apiError,
        page,
        setPage,
        totalPages,
        search,
        setSearch,
        dateFrom,
        setdateFrom,
        dateTo,
        setdateTo,
    } = useEvents(6, 0, EventStatus.PUBLISHED);

    const debouncedSearch = useDebouncedValue(search, 400);
    const fetchEventsRef = useRef(fetchEvents);

    useEffect(() => {
        fetchEventsRef.current = fetchEvents;
    }, [fetchEvents]);

    useEffect(() => {
        setPage(0);
        fetchEventsRef.current({
            page: 0,
            search: debouncedSearch.trim() || undefined,
            dateFrom: dateFrom || undefined,
            dateTo: dateTo || undefined,
            status: EventStatus.PUBLISHED,
        });
    }, [debouncedSearch, dateFrom, dateTo, setPage]);

    const hasActiveFilters = Boolean(search.trim() || dateFrom || dateTo);

    const handleApplyFilters = () => {
        setPage(0);
        fetchEvents({
            page: 0,
            search: search.trim() || undefined,
            dateFrom: dateFrom || undefined,
            dateTo: dateTo || undefined,
            status: EventStatus.PUBLISHED,
        });
    };

    const handleClearFilters = () => {
        setSearch("");
        setdateFrom("");
        setdateTo("");
        setPage(0);
        fetchEvents({
            page: 0,
            search: undefined,
            dateFrom: undefined,
            dateTo: undefined,
            status: EventStatus.PUBLISHED,
        });
    };

    const handlePageChange = (nextPage: number) => {
        if (nextPage < 0 || nextPage >= totalPages || isLoading) return;
        setPage(nextPage);
        fetchEvents({ page: nextPage });
    };

    const renderFiltersBar = () => (
        <div className="rounded-xl border border-slate-200 bg-white p-4 shadow-sm">
            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4 items-end">
                <div className="space-y-1.5">
                    <Label htmlFor="event-search" className="text-xs font-medium text-slate-600">
                        Search
                    </Label>
                    <div className="relative">
                        <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
                        <Input
                            id="event-search"
                            type="text"
                            value={search}
                            onChange={(e) => setSearch(e.target.value)}
                            onKeyDown={(e) => {
                                if (e.key === "Enter") {
                                    e.preventDefault();
                                    handleApplyFilters();
                                }
                            }}
                            placeholder="Search by event name..."
                            className="pl-9"
                        />
                    </div>
                </div>

                <div className="space-y-1.5">
                    <Label
                        htmlFor="event-start-date"
                        className="text-xs font-medium text-slate-600"
                    >
                        From date
                    </Label>
                    <Input
                        id="event-start-date"
                        type="date"
                        value={dateFrom}
                        onChange={(e) => setdateFrom(e.target.value)}
                    />
                </div>

                <div className="space-y-1.5">
                    <Label htmlFor="event-end-date" className="text-xs font-medium text-slate-600">
                        To date
                    </Label>
                    <Input
                        id="event-end-date"
                        type="date"
                        value={dateTo}
                        onChange={(e) => setdateTo(e.target.value)}
                    />
                </div>

                <div className="flex items-center gap-2">
                    <Button
                        type="button"
                        onClick={handleApplyFilters}
                        disabled={isLoading}
                        className="flex-1"
                    >
                        Filter
                    </Button>

                    {hasActiveFilters && (
                        <Button
                            type="button"
                            variant="outline"
                            onClick={handleClearFilters}
                            disabled={isLoading}
                            title="Clear filters"
                        >
                            <RotateCcw className="h-4 w-4" />
                        </Button>
                    )}
                </div>
            </div>
        </div>
    );

    const renderPagination = () => {
        if (totalPages <= 1) return null;

        return (
            <div className="flex items-center justify-between pt-2">
                <span className="text-sm text-slate-500">
                    Page {page + 1} of {totalPages}
                </span>

                <div className="flex items-center gap-2">
                    <Button
                        type="button"
                        variant="outline"
                        size="sm"
                        onClick={() => handlePageChange(page - 1)}
                        disabled={page === 0 || isLoading}
                    >
                        <ChevronLeft className="h-4 w-4 mr-1" />
                        Previous
                    </Button>
                    <Button
                        type="button"
                        variant="outline"
                        size="sm"
                        onClick={() => handlePageChange(page + 1)}
                        disabled={page + 1 >= totalPages || isLoading}
                    >
                        Next
                        <ChevronRight className="h-4 w-4 ml-1" />
                    </Button>
                </div>
            </div>
        );
    };

    const renderContent = () => {
        if (isLoading && events.length === 0) {
            return <EventsGridSkeleton count={6} />;
        }

        if (apiError && events.length === 0) {
            return (
                <ErrorStateCard
                    title="Could not load events"
                    message={apiError}
                    onRetry={() => fetchEvents()}
                />
            );
        }

        if (events.length === 0) {
            return (
                <EmptyStateCard
                    title="No events found"
                    description="There are no events matching your current filters."
                    action={
                        hasActiveFilters ? (
                            <Button
                                type="button"
                                variant="outline"
                                size="sm"
                                onClick={handleClearFilters}
                            >
                                Reset filters
                            </Button>
                        ) : undefined
                    }
                />
            );
        }

        return (
            <div className="space-y-6">
                {apiError && (
                    <div className="rounded-lg border border-red-200 bg-red-50 p-3 text-sm text-red-600">
                        {apiError}
                    </div>
                )}

                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                    {events.map((event) => (
                        <EventCard key={event.id} event={event} />
                    ))}
                </div>

                {renderPagination()}
            </div>
        );
    };

    return (
        <div className="space-y-6">
            <PageHeader
                eyebrow="Events"
                title="Upcoming Events"
                description="Browse available events and check their current status."
                icon={<Calendar className="size-6" />}
            />

            {renderFiltersBar()}
            {renderContent()}
        </div>
    );
}
