import { usersApi } from "@/features/users/api/usersApi";
import { notificationService } from "@/lib/notificationService";
import axios from "axios";
import { useState } from "react";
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
            let errorTitle = "Login Failed";
            let errorMessage = "An unexpected error occurred. Please try again later.";
                
                
            if (axios.isAxiosError(error)) {
                if (error.response?.status === 401) {
                    errorMessage = "Invalid email or password.";
                } else {
                    errorMessage = error.response?.data?.message || "An error occurred while logging in.";
                }
            }
        
            setApiError(errorMessage);
            notificationService.error(errorTitle, errorMessage);
        } finally {
            setIsLoading(false);
        }
    };

    return { login: mutate, isLoading, apiError };
}