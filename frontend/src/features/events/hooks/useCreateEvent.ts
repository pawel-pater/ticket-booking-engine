import { getApiErrorMessage } from "@/lib/api-error";
import { notificationService } from "@/lib/notificationService";
import { useState } from "react";
import { eventsApi } from "../api/eventsApi";
import type { EventCreateRequest } from "../types";

export function useCreateEvent() {
    const [isLoading, setIsLoading] = useState(false);
    const [apiError, setApiError] = useState<string | null>(null);

    const createEvent = async (request: EventCreateRequest): Promise<boolean> => {
        try {
            setIsLoading(true);
            setApiError(null);
            await eventsApi.createEvent(request);
            notificationService.success("Event created", "The event was created as a draft.");
            return true;
        } catch (error: unknown) {
            const message = getApiErrorMessage(error, {
                fallback: "Could not create the event. Please try again.",
            });
            setApiError(message);
            notificationService.error("Event creation failed", message);
            return false;
        } finally {
            setIsLoading(false);
        }
    };

    return {
        createEvent,
        isLoading,
        apiError,
        clearError: () => setApiError(null),
    };
}
