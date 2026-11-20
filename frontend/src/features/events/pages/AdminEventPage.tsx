import { ShieldCheck } from "lucide-react";
import { useEffect } from "react";

import { EmptyStateCard } from "@/components/common/EmptyStateCard";
import { ErrorStateCard } from "@/components/common/ErrorStateCard";
import { PageHeader } from "@/components/ui/page-header";
import { EventsGridSkeleton } from "../components/EventGridSkeletonProps";
import { EventsAdminTable } from "../components/EventsAdminTable";
import { useEvents } from "../hooks/useEvents";
import type { EventStatus } from "../types";

export function AdminEventsPage() {
    const { fetchEvents, events, setEvents, isLoading, apiError } = useEvents(10, 0);

    useEffect(() => {
        fetchEvents();
    }, [fetchEvents]);

    const handleStatusUpdated = (eventId: string, nextStatus: EventStatus) => {
        setEvents((prev) =>
            prev.map((item) => (item.id === eventId ? { ...item, status: nextStatus } : item)),
        );
    };

    return (
        <div className="max-w-6xl mx-auto px-4 py-8 space-y-6">
            <PageHeader
                eyebrow="Administration"
                title="Manage Events"
                description="Review events and update their publication status."
                icon={<ShieldCheck className="size-6" />}
            />

            {isLoading && events.length === 0 && <EventsGridSkeleton count={5} />}

            {!isLoading && apiError && events.length === 0 && (
                <ErrorStateCard
                    title="Could not load events"
                    message={apiError}
                    onRetry={() => fetchEvents()}
                />
            )}

            {!isLoading && !apiError && events.length === 0 && (
                <EmptyStateCard
                    title="No events to manage"
                    description="There are currently no events in the system."
                />
            )}

            {events.length > 0 && (
                <EventsAdminTable events={events} onStatusUpdated={handleStatusUpdated} />
            )}
        </div>
    );
}
