import { getMe } from "@/features/users/api/getMe";
import axios from "axios";
import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { loginUser } from "../api/login";
import { useAuthStore } from "../store/useAuthStore";
import type { LoginCredentialsRequest } from "../types";

export const useLogin = () => {
    const navigate = useNavigate();
    const setToken = useAuthStore((state) => state.setToken);
    const setUser = useAuthStore((state) => state.setUser);

    const [isLoading, setIsLoading] = useState(false);
    const [apiError, setApiError] = useState<string | null>(null);


    const mutate = async(credentials: LoginCredentialsRequest) => {
        try {
            setIsLoading(true);
            setApiError(null);
            
            const response = await loginUser(credentials);
            setToken(response.accessToken);

            const user = await getMe();
            setUser(user);
            
            navigate("/");
        } catch (error: unknown) {
            if (axios.isAxiosError(error)) {
                if (error.response?.status === 401) {
                    setApiError("Invalid email or password");
                } else {
                    setApiError(error.response?.data?.message || "Error logging in");
                }
            } else {
              setApiError("An unexpected error occurred");
            }
        } finally {
            setIsLoading(false);
        }
    };

    return { login: mutate, isLoading, apiError };
}