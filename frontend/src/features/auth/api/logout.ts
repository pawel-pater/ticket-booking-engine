import { apiClient } from "@/lib/api-client";

export const logout = async(): Promise<void> => {
    return await apiClient.post('/auth/logout');
}