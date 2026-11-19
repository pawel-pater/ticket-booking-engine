import { notificationService } from "@/lib/notificationService";
import axios from "axios";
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
            let errorMessage = "An unexpected error occurred. Please try again later.";
            if (axios.isAxiosError(error)) {
                if (error.response) {
                    switch (error.response.status) {
                        case 400:
                            errorMessage = "Invalid request. Please check your input.";
                            break;
                        case 401:
                            errorMessage = "Unauthorized. Please log in again.";
                            break;
                        case 404:
                            errorMessage = "User not found.";
                            break;
                        case 409:
                            errorMessage = "Current password is incorrect.";
                            break;
                        default:
                            errorMessage = error.response.data?.message || "An error occurred while changing the password.";
                    }
                } else {
                    errorMessage = "Network error. Please check your connection and try again.";
                }
            } else {
                errorMessage = "An unexpected error occurred. Please try again later.";
            }

            notificationService.error("Password Change Failed", apiError || errorMessage);
            setApiError(errorMessage);
            return false;
        } finally {
            setIsLoading(false);
        }
    };
    
    return { changePassword, isLoading, apiError };
};