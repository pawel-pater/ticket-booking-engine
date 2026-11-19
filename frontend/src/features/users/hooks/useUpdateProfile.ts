import { useAuthStore } from "@/features/auth/store/useAuthStore";
import { notificationService } from "@/lib/notificationService";
import axios from "axios";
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
            let errorMessage = "An unexpected error occurred. Please try again later.";
            if (axios.isAxiosError(error)) {

                switch (error.response?.status) {
                    case 400:
                        errorMessage = "Invalid input. Please check your data.";
                        break;
                    case 404:
                        errorMessage = "User not found";
                        break;
                    case 409:
                        errorMessage = "Email is already taken. Please use a different email.";
                        break;
                    default:
                        errorMessage = error.response?.data?.message || "An error occurred while updating the profile.";
                }
            }

            setApiError(errorMessage);
            notificationService.error("Profile Update Failed", errorMessage);
            return false;
        } finally {
            setIsLoading(false);
        }
    }

    return { updateProfile, isLoading, apiError };
}