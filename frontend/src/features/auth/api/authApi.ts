import { apiClient } from "@/lib/api-client";
import type { LoginCredentialsRequest, LoginCredentialsResponse } from "../types";

export const authApi = {
    login: async(credentials: LoginCredentialsRequest): Promise<LoginCredentialsResponse> => {
        const response = await apiClient.post<LoginCredentialsResponse>('/v1/auth/login', credentials);
        return response.data;
    },

    logout: async(): Promise<void> => {
        return await apiClient.post('/v1/auth/logout');
    },

    refresh: async(): Promise<LoginCredentialsResponse> => {
        const response = await apiClient.post<LoginCredentialsResponse>('/v1/auth/refresh');
        return response.data;
    }
}