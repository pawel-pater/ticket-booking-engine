import type { User } from "@/common";
import { apiClient } from "@/lib/api-client";
import type { UserChangePasswordRequest, UserRegisterRequest, UserUpdateProfileRequest } from "../types";

export const usersApi = {
    changePassword: async (data: UserChangePasswordRequest): Promise<void> => {
        await apiClient.put('/v1/users/password', data);
    },
    getMe: async (): Promise<User> => {
        const response = await apiClient.get<User>('/v1/users/me');
        return response.data;
    },
    register: async (payload: UserRegisterRequest): Promise<void> => {
        await apiClient.post("/v1/users/register", payload);
    }, 
    updateProfile: async(data: UserUpdateProfileRequest, userId: string): Promise<void> => {
        await apiClient.patch<User>(`/v1/users/${userId}`, data);
    }
}