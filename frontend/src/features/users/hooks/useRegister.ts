import { notificationService } from "@/lib/notificationService";
import { getApiErrorMessage } from "@/lib/api-error";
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
            const errorTitle = "Registration Failed";
            const errorMessage = getApiErrorMessage(error, {
                fallback: "An error occurred during registration.",
                statusMessages: {
                    400: "Invalid input. Please check your data.",
                    409: "Email is already taken. Please use a different email.",
                },
            });
        
            setApiError(errorMessage);
            notificationService.error(errorTitle, errorMessage);
        } finally {
            setIsLoading(false);
        }
    }


    return {apiError, isLoading, mutate};
}