import { useCallback, useState } from "react";
import { getApiErrorMessage } from "@/lib/api-error";
import { notificationService } from "@/lib/notificationService";
import { eventsApi } from "../api/eventsApi";
import type { EventStatus } from "../types";

export function useUpdateEventStatus() {
    const [updatingId, setUpdatingId] = useState<string | null>(null);
    const [errorMessage, setErrorMessage] = useState<string | null>(null);
    const clearError = useCallback(() => setErrorMessage(null), []);

    const updateStatus = async (eventId: string, nextStatus: EventStatus) => {
        try {
            setUpdatingId(eventId);
            setErrorMessage(null);

            await eventsApi.updateEventStatus(eventId, { status: nextStatus });
            notificationService.success(
                "Event status updated",
                `The event status changed to ${nextStatus.toLowerCase()}.`,
            );
            return true;
        } catch (error: unknown) {
            const message = getApiErrorMessage(error, {
                fallback: "Failed to update event status.",
                statusMessages: {
                    400: "Invalid status transition.",
                    401: "Session expired. Please log in again.",
                    403: "You do not have permission to change event status.",
                },
            });
            setErrorMessage(message);
            notificationService.error("Event status update failed", message);
            return false;
        } finally {
            setUpdatingId(null);
        }
    };

    return { updateStatus, updatingId, errorMessage, clearError };
}