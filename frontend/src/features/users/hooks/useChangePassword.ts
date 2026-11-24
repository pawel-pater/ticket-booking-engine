import { notificationService } from "@/lib/notificationService";
import { getApiErrorMessage } from "@/lib/api-error";
import { useState } from "react";
import { usersApi } from "../api/usersApi";
import type { UserChangePasswordForm } from "../types";

export const useChangePassword = () => {
    const [apiError, setApiError] = useState<string | null>(null);
    const [isLoading, setIsLoading] = useState(false);

    const changePassword = async (data: UserChangePasswordForm): Promise<boolean> => {
        const { confirmNewPassword, ...passwordData } = data;
        
        try {
            setIsLoading(true);
            setApiError(null);

            await usersApi.changePassword(passwordData);

            notificationService.success(
                "Password Changed", 
                "Your password has been successfully changed."
            );
            
            return true;
        } catch (error: unknown) {
            const errorMessage = getApiErrorMessage(error, {
                fallback: "An error occurred while changing the password.",
                statusMessages: {
                    400: "Invalid request. Please check your input.",
                    401: "Unauthorized. Please log in again.",
                    404: "User not found.",
                    409: "Current password is incorrect.",
                },
                networkMessage: "Network error. Please check your connection and try again.",
            });

            notificationService.error("Password Change Failed", errorMessage);
            setApiError(errorMessage);
            return false;
        } finally {
            setIsLoading(false);
        }
    };
    
    return { changePassword, isLoading, apiError };
};