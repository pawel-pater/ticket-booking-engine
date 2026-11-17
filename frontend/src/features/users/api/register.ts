import { apiClient } from "@/lib/api-client";
import type { UserRegisterRequest } from "../types";

export const register = (payload: UserRegisterRequest) => {
    return apiClient.post("users/register", payload);
}