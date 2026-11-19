import type { User } from "@/common";
import { apiClient } from "@/lib/api-client";
import type { UserChangePasswordRequest, UserRegisterRequest, UserUpdateProfileRequest } from "../types";

export const usersApi = {
    changePassword: async (data: UserChangePasswordRequest): Promise<void> => {
        await apiClient.put('/users/password', data);
    },
    getMe: async (): Promise<User> => {
        const response = await apiClient.get<User>('/users/me');
        return response.data;
    },
    register: async (payload: UserRegisterRequest): Promise<void> => {
        await apiClient.post("users/register", payload);
    }, 
    updateProfile: async(data: UserUpdateProfileRequest, userId: string): Promise<void> => {
        await apiClient.patch<User>(`/users/${userId}`, data);
    }
}