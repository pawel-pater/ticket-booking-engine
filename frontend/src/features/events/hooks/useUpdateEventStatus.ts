import axios from "axios";
import { useState } from "react";
import { eventsApi } from "../api/eventsApi";
import type { EventStatus } from "../types";

export function useUpdateEventStatus() {
    const [updatingId, setUpdatingId] = useState<string | null>(null);
    const [errorMessage, setErrorMessage] = useState<string | null>(null);

    const updateStatus = async (eventId: string, nextStatus: EventStatus) => {
        try {
            setUpdatingId(eventId);
            setErrorMessage(null);

            await eventsApi.updateEventStatus(eventId, { status: nextStatus });
            return true;
        } catch (error: unknown) {
            let message = "Failed to update event status.";

            if (axios.isAxiosError(error)) {
                if (error.response?.status === 403) {
                    message = "You do not have permission to change event status.";
                } else if (error.response?.status === 400) {
                    message = error.response.data?.message || "Invalid status transition.";
                } else if (error.response?.status === 401) {
                    message = "Session expired. Please log in again.";
                } else if (error.response?.data?.message) {
                    message = error.response.data.message;
                } else if (!error.response) {
                    message = "Network error. Please check your connection.";
                }
            }

            setErrorMessage(message);
            return false;
        } finally {
            setUpdatingId(null);
        }
    };

    return { updateStatus, updatingId, errorMessage, clearError: () => setErrorMessage(null) };
}