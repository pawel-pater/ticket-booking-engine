import { useAuthStore } from "@/features/auth/store/useAuthStore";
import { notificationService } from "@/lib/notificationService";
import { getApiErrorMessage } from "@/lib/api-error";
import { useState } from "react";
import { usersApi } from "../api/usersApi";
import type { UserUpdateProfileRequest } from "../types";

export const useUpdateProfile = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [apiError, setApiError] = useState<string | null>(null);

    const updateProfile = async(data: UserUpdateProfileRequest, userId: string): Promise<boolean> => {
        try {
            setIsLoading(true);
            setApiError(null);

            await usersApi.updateProfile(data, userId);

            notificationService.success(
                "Profile Updated", 
                "Profile has been successfully updated."
            );

            if (userId === useAuthStore.getState().user?.id) {
                const updatedUser = await usersApi.getMe();
                useAuthStore.getState().setUser(updatedUser);
            }

            return true;
        } catch (error: unknown) {
            const errorMessage = getApiErrorMessage(error, {
                fallback: "An error occurred while updating the profile.",
                statusMessages: {
                    400: "Invalid input. Please check your data.",
                    404: "User not found.",
                    409: "Email is already taken. Please use a different email.",
                },
            });

            setApiError(errorMessage);
            notificationService.error("Profile Update Failed", errorMessage);
            return false;
        } finally {
            setIsLoading(false);
        }
    }

    return { updateProfile, isLoading, apiError };
}