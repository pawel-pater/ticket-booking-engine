import type { PageResponse } from "@/common";
import { apiClient } from "@/lib/api-client";
import type { EventCreateRequest, EventFilterRequest, EventResponse, EventUpdateRequest, EventUpdateStatusRequest } from "../types";

export const eventsApi = {
    createEvent: async(eventCreateRequest: EventCreateRequest): Promise<string> => {
        const response = await apiClient.post<string>('/v1/events', eventCreateRequest);
        return response.data;
    },

    updateEventStatus: async(eventId: string, payload: EventUpdateStatusRequest): Promise<void> => {
        await apiClient.put(`/v1/events/${eventId}/status`, payload);
    },

    updateEvent: async(eventId: string, payload: EventUpdateRequest): Promise<void> => {
        await apiClient.put(`/v1/events/${eventId}`, payload);
    },

    getOne: async (eventId: string): Promise<EventResponse> => {
        const response = await apiClient.get<EventResponse>(`/v1/events/${eventId}`);
        return response.data;
    },
    
    getMany: async (queryParams: EventFilterRequest): Promise<PageResponse<EventResponse>> => {
        const response = await apiClient.get<PageResponse<EventResponse>>('/v1/events', { params: queryParams });
        return response.data;
    }
}