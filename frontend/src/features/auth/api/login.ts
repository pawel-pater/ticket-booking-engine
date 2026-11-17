import { apiClient } from "@/lib/api-client";
import type { LoginCredentialsRequest, LoginCredentialsResponse } from "../types";

export const loginUser = async(credentials: LoginCredentialsRequest): Promise<LoginCredentialsResponse> => {
    const response = await apiClient.post<LoginCredentialsResponse>('/auth/login', credentials);
    return response.data;
}