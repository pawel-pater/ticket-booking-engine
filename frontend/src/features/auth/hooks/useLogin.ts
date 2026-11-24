import { usersApi } from "@/features/users/api/usersApi";
import { notificationService } from "@/lib/notificationService";
import { useState } from "react";
import { getApiErrorMessage } from "@/lib/api-error";
import { useNavigate } from "react-router-dom";
import { authApi } from "../api/authApi";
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
            
            const response = await authApi.login(credentials);
            setToken(response.accessToken);

            const user = await usersApi.getMe();
            setUser(user);
            

            notificationService.success("Login successful", "You have successfully logged in.");

            navigate("/");
        } catch (error: unknown) {
            const errorTitle = "Login Failed";
            const errorMessage = getApiErrorMessage(error, {
                fallback: "An error occurred while logging in.",
                statusMessages: { 401: "Invalid email or password." },
            });
        
            setApiError(errorMessage);
            notificationService.error(errorTitle, errorMessage);
        } finally {
            setIsLoading(false);
        }
    };

    return { login: mutate, isLoading, apiError };
}