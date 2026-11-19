import { apiClient } from "@/lib/api-client";
import type { LoginCredentialsRequest, LoginCredentialsResponse } from "../types";

export const authApi = {
    login: async(credentials: LoginCredentialsRequest): Promise<LoginCredentialsResponse> => {
        const response = await apiClient.post<LoginCredentialsResponse>('/auth/login', credentials);
        return response.data;
    },

    logout: async(): Promise<void> => {
        return await apiClient.post('/auth/logout');
    },

    refresh: async(): Promise<LoginCredentialsResponse> => {
        const response = await apiClient.post<LoginCredentialsResponse>('/auth/refresh');
        return response.data;
    }
}