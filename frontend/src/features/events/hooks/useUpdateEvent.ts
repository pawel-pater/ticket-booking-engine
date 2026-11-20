import { getApiErrorMessage } from "@/lib/api-error";
import { notificationService } from "@/lib/notificationService";
import { useCallback, useState } from "react";
import { eventsApi } from "../api/eventsApi";
import type { EventUpdateRequest } from "../types";

export function useUpdateEvent() {
    const [isLoading, setIsLoading] = useState(false);
    const [apiError, setApiError] = useState<string | null>(null);
    const clearError = useCallback(() => setApiError(null), []);

    const updateEvent = async (eventId: string, request: EventUpdateRequest): Promise<boolean> => {
        try {
            setIsLoading(true);
            setApiError(null);
            await eventsApi.updateEvent(eventId, request);
            notificationService.success("Event updated", "The event changes were saved.");
            return true;
        } catch (error: unknown) {
            const message = getApiErrorMessage(error, {
                fallback: "Could not update the event. Please try again.",
            });
            setApiError(message);
            notificationService.error("Event update failed", message);
            return false;
        } finally {
            setIsLoading(false);
        }
    };

    return {
        updateEvent,
        isLoading,
        apiError,
        clearError,
    };
}
