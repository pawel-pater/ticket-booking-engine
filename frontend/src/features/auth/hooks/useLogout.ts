import { notificationService } from "@/lib/notificationService";
import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { logout } from "../api/logout";
import { useAuthStore } from "../store/useAuthStore";

export const useLogout = () => {
    const navigate = useNavigate();
    const [isLoading, setIsLoading] = useState(false);
    const [apiError, setApiError] = useState<string | null>(null);
    const clearStore = useAuthStore((state) => state.logout);


    const mutate = async() => {
        try {
            console.log("Logging out...");
            setIsLoading(true);
            setApiError(null);

            await logout();
            clearStore();

            notificationService.success("Logout successful", "You have successfully logged out.");

            navigate("/");
        } catch (error: unknown) {
            let errorTitle = "Logout Failed";
            let errorMessage = "An unexpected error occurred. Please try again later.";

            notificationService.error(errorTitle, errorMessage);
        }
        finally {
            setIsLoading(false);
        }
    }


    return { logout: mutate, isLoading, apiError };
}