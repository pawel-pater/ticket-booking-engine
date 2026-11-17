import type { User } from "@/common";
import { apiClient } from "@/lib/api-client";

export const getMe = async (): Promise<User> => {
    const response = await apiClient.get<User>('/users/me');
    return response.data;
}