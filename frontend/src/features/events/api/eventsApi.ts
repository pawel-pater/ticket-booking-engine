import type { PageResponse } from "@/common";
import { apiClient } from "@/lib/api-client";
import type { EventCreateRequest, EventFilterRequest, EventResponse, EventUpdateStatusRequest } from "../types";

export const eventsApi = {
    createEvent: async(eventCreateRequest: EventCreateRequest): Promise<string> => {
        const response = await apiClient.post<string>('/events', eventCreateRequest);
        return response.data;
    },

    updateEventStatus: async(eventId: string, payload: EventUpdateStatusRequest): Promise<void> => {
        await apiClient.patch(`/events/${eventId}/status`, payload);
    },

    getOne: async (eventId: string): Promise<EventResponse> => {
        const response = await apiClient.get<EventResponse>(`/events/${eventId}`);
        return response.data;
    },
    
    getMany: async (queryParams: EventFilterRequest): Promise<PageResponse<EventResponse>> => {
        const response = await apiClient.get<PageResponse<EventResponse>>('/events', { params: queryParams });
        return response.data;
    }
}