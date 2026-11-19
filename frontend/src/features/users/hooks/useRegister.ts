import { notificationService } from "@/lib/notificationService";
import axios from "axios";
import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { usersApi } from "../api/usersApi";
import type { UserRegisterForm } from "../types";

export const useRegister = () => {
    const [apiError, setApiError] = useState<string | null>(null);
    const [isLoading, setIsLoading] = useState(false);
    const navigate = useNavigate();

    const mutate = async (formValues: UserRegisterForm) => {
        try {
            setIsLoading(true);
            setApiError(null);
            
            const { passwordConfirmation, ...payload } = formValues;

            await usersApi.register(payload);

            notificationService.success(
                "Account created successfully!", 
                "You can now sign in to your account."
            );

            navigate("/login");
        } catch (error: unknown) {
            let errorTitle = "Registration Failed";
            let errorMessage = "An unexpected error occurred. Please try again later.";

            if (axios.isAxiosError(error)) {
                if (error.response?.status === 400) {
                    errorMessage = "Invalid input. Please check your data.";
                } else if (error.response?.status === 409) {
                    errorMessage = "Email is already taken. Please use a different email.";
                } else {
                    errorMessage = error.response?.data?.message || "An error occurred during registration.";
                }
            }
        
            setApiError(errorMessage);
            notificationService.error(errorTitle, errorMessage);
        } finally {
            setIsLoading(false);
        }
    }


    return {apiError, isLoading, mutate};
}