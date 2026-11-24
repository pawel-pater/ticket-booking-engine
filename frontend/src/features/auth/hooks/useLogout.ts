import { notificationService } from "@/lib/notificationService";
import { getApiErrorMessage } from "@/lib/api-error";
import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { authApi } from "../api/authApi";
import { useAuthStore } from "../store/useAuthStore";

export const useLogout = () => {
    const navigate = useNavigate();
    const [isLoading, setIsLoading] = useState(false);
    const [apiError, setApiError] = useState<string | null>(null);
    const clearStore = useAuthStore((state) => state.logout);


    const mutate = async() => {
        try {
            setIsLoading(true);
            setApiError(null);

            await authApi.logout();
            clearStore();

            notificationService.success("Logout successful", "You have successfully logged out.");

            navigate("/");
        } catch (error: unknown) {
            const errorTitle = "Logout Failed";
            const errorMessage = getApiErrorMessage(error, {
                fallback: "An error occurred while logging out.",
            });
            setApiError(errorMessage);
            notificationService.error(errorTitle, errorMessage);
        }
        finally {
            setIsLoading(false);
        }
    }


    return { logout: mutate, isLoading, apiError };
}