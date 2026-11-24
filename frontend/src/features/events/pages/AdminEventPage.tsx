import { ChevronLeft, ChevronRight, Plus, RefreshCw, ShieldCheck } from "lucide-react";
import { useEffect, useState } from "react";

import { EmptyStateCard } from "@/components/common/EmptyStateCard";
import { ErrorStateCard } from "@/components/common/ErrorStateCard";
import { Button } from "@/components/ui/button";
import { PageHeader } from "@/components/ui/page-header";
import { useDebouncedValue } from "@/lib/useDebounce";
import {
    Select,
    SelectContent,
    SelectItem,
    SelectTrigger,
    SelectValue,
} from "@/components/ui/select";
import { CreateEventDialog } from "../components/CreateEventDialog";
import { EventsGridSkeleton } from "../components/EventGridSkeletonProps";
import { EventsAdminTable } from "../components/EventsAdminTable";
import { useEvents } from "../hooks/useEvents";
import type { EventStatus } from "../types";

export function AdminEventsPage() {
    const {
        fetchEvents,
        events,
        setEvents,
        isLoading,
        apiError,
        page,
        setPage,
        take,
        setTake,
        totalPages,
        setStatus,
    } = useEvents(10, 0);
    const [isCreateDialogOpen, setIsCreateDialogOpen] = useState(false);
    const [search, setSearch] = useState("");
    const debouncedSearch = useDebouncedValue(search, 400);
    const [statusFilter, setStatusFilter] = useState<EventStatus | "ALL">("ALL");
    const [sortBy, setSortBy] = useState<string>();
    const [direction, setDirection] = useState<"ASC" | "DESC">("DESC");

    useEffect(() => {
        setPage(0);
        fetchEvents({
            page: 0,
            search: debouncedSearch.trim() || undefined,
            status: statusFilter === "ALL" ? undefined : statusFilter,
            sortBy,
            direction,
        });
    }, [debouncedSearch, statusFilter, sortBy, direction, fetchEvents, setPage]);

    const handleStatusUpdated = (eventId: string, nextStatus: EventStatus) => {
        setEvents((prev) =>
            prev.map((item) => (item.id === eventId ? { ...item, status: nextStatus } : item)),
        );
    };

    const handlePageChange = (nextPage: number) => {
        if (nextPage < 0 || nextPage >= totalPages || isLoading) return;
        setPage(nextPage);
        fetchEvents({ page: nextPage });
    };

    const handlePageSizeChange = (nextTake: number) => {
        setTake(nextTake);
        setPage(0);
        fetchEvents({ page: 0, take: nextTake });
    };

    const handleStatusFilterChange = (nextStatus: EventStatus | "ALL") => {
        setStatus(nextStatus === "ALL" ? undefined : nextStatus);
        setStatusFilter(nextStatus);
    };

    const handleClearFilters = () => {
        setSearch("");
        setStatusFilter("ALL");
        setStatus(undefined);
        setSortBy(undefined);
        setDirection("DESC");
        setPage(0);
        fetchEvents({
            page: 0,
            take,
            search: undefined,
            status: undefined,
            sortBy: undefined,
            direction: "DESC",
        });
    };

    const handleSort = (nextSortBy: string) => {
        if (sortBy === nextSortBy) {
            setDirection((current) => current === "ASC" ? "DESC" : "ASC");
        } else {
            setSortBy(nextSortBy);
            setDirection("ASC");
        }
    };

    return (
        <div className="mx-auto max-w-7xl space-y-6 px-4 py-6 sm:px-6 sm:py-8">
            <PageHeader
                eyebrow="Administration"
                title="Manage events"
                description="Review events and update their publication status."
                icon={<ShieldCheck className="size-6" />}
                className="mb-8 flex-col items-stretch gap-5 sm:flex-row sm:items-center"
                actions={
                    <div className="flex flex-col gap-2 sm:flex-row">
                        <Button
                            type="button"
                            onClick={() => setIsCreateDialogOpen(true)}
                            className="w-full sm:w-auto"
                        >
                            <Plus />
                            Add event
                        </Button>
                        <Button
                            type="button"
                            variant="outline"
                            onClick={() => fetchEvents()}
                            disabled={isLoading}
                            className="w-full sm:w-auto"
                        >
                            <RefreshCw className={isLoading ? "animate-spin" : undefined} />
                            Refresh
                        </Button>
                    </div>
                }
            />

            {isLoading && events.length === 0 && <EventsGridSkeleton count={5} />}

            {apiError && events.length > 0 && (
                <div
                    role="alert"
                    className="flex flex-col gap-3 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-800 sm:flex-row sm:items-center sm:justify-between"
                >
                    <span>{apiError}</span>
                    <Button
                        type="button"
                        variant="outline"
                        size="sm"
                        onClick={() => fetchEvents()}
                        disabled={isLoading}
                        className="border-red-200 bg-white text-red-800 hover:bg-red-100"
                    >
                        Try again
                    </Button>
                </div>
            )}

            {!isLoading && apiError && events.length === 0 && (
                <ErrorStateCard
                    title="Could not load events"
                    message={apiError}
                    onRetry={() => fetchEvents()}
                />
            )}

            <section
                aria-label="Events list"
                aria-busy={isLoading}
                className="overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm"
            >
                    <EventsAdminTable
                        events={events}
                        onStatusUpdated={handleStatusUpdated}
                        onEventUpdated={() => fetchEvents({ page })}
                        search={search}
                        onSearchChange={setSearch}
                        statusFilter={statusFilter}
                        onStatusFilterChange={handleStatusFilterChange}
                        sortBy={sortBy}
                        direction={direction}
                        onSort={handleSort}
                    />

                    {isLoading && events.length === 0 && <EventsGridSkeleton count={5} />}

                    {!isLoading && !apiError && events.length === 0 && (
                        <div className="border-t border-slate-200">
                            <EmptyStateCard
                                title={search.trim() || statusFilter !== "ALL" ? "No matching events" : "No events to manage"}
                                description={
                                    search.trim() || statusFilter !== "ALL"
                                        ? "Try changing or clearing the active filters."
                                        : "There are currently no events in the system."
                                }
                                action={
                                    search.trim() || statusFilter !== "ALL" ? (
                                        <Button type="button" variant="outline" onClick={handleClearFilters}>
                                            Clear filters
                                        </Button>
                                    ) : (
                                        <Button type="button" onClick={() => setIsCreateDialogOpen(true)}>
                                            <Plus />
                                            Add your first event
                                        </Button>
                                    )
                                }
                            />
                        </div>
                    )}

                    {events.length > 0 && (
                    <div className="flex flex-col gap-3 border-t border-slate-200 px-4 py-3 sm:flex-row sm:items-center sm:justify-between">
                        <div className="flex items-center gap-2">
                            <span className="text-sm text-slate-500">Rows per page</span>
                            <Select
                                value={String(take)}
                                onValueChange={(value) => handlePageSizeChange(Number(value))}
                                disabled={isLoading}
                            >
                                <SelectTrigger className="h-8 w-[88px]">
                                    <SelectValue />
                                </SelectTrigger>
                                <SelectContent>
                                    {[5, 10, 20, 50].map((pageSize) => (
                                        <SelectItem key={pageSize} value={String(pageSize)}>
                                            {pageSize}
                                        </SelectItem>
                                    ))}
                                </SelectContent>
                            </Select>
                        </div>
                        {totalPages > 1 ? (
                            <>
                                <p className="text-sm text-slate-500">
                                    Page{" "}
                                    <span className="font-medium text-slate-700">{page + 1}</span>{" "}
                                    of{" "}
                                    <span className="font-medium text-slate-700">{totalPages}</span>
                                </p>
                                <div className="flex gap-2">
                                    <Button
                                        type="button"
                                        variant="outline"
                                        size="sm"
                                        onClick={() => handlePageChange(page - 1)}
                                        disabled={page === 0 || isLoading}
                                    >
                                        <ChevronLeft />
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
                                        <ChevronRight />
                                    </Button>
                                </div>
                            </>
                        ) : (
                            <p className="text-sm text-slate-500">
                                Page <span className="font-medium text-slate-700">1</span> of{" "}
                                <span className="font-medium text-slate-700">1</span>
                            </p>
                        )}
                    </div>
                    )}
            </section>

            <CreateEventDialog
                open={isCreateDialogOpen}
                onOpenChange={setIsCreateDialogOpen}
                onCreated={() => fetchEvents({ page: 0 })}
            />
        </div>
    );
}
