import { getApiErrorMessage } from "@/lib/api-error";
import { notificationService } from "@/lib/notificationService";
import axios from "axios";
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
                fallback: "An unexpected error prevented the event from being updated. Please try again.",
                networkMessage: "Could not reach the server. Check your connection and try again.",
                statusMessages: {
                    400: "The event details are invalid. Review the form and try again.",
                    401: "Your session has expired. Log in again before updating the event.",
                    403: "You do not have permission to modify this event.",
                    404: "This event was not found. Refresh the event list and try again.",
                    409: "This event has changed since it was opened. Refresh the list and try again.",
                    422: "Only draft events can be modified. Refresh the event status and try again.",
                },
            });
            setApiError(message);

            const status = axios.isAxiosError(error) ? error.response?.status : undefined;
            const notificationTitles: Record<number, string> = {
                403: "Event update not allowed",
                404: "Event not found",
                409: "Event changed",
                422: "Event cannot be edited",
            };

            notificationService.error(
                (status && notificationTitles[status]) || "Event update failed",
                message,
            );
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
