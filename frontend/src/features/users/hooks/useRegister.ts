import axios from "axios";
import { useState } from "react";
import { register } from "../api/register";
import type { UserRegisterForm } from "../types";

export const useRegister = () => {
    const [apiError, setApiError] = useState<string | null>(null);
    const [isLoading, setIsLoading] = useState(false);

    const mutate = async (formValues: UserRegisterForm) => {
        try {
            setIsLoading(true);
            setApiError(null);
            
            const { passwordConfirmation, ...payload } = formValues;

            const response = await register(payload);
            return response.data;
        } catch (error: any) {
            if (axios.isAxiosError(error)) {
                setApiError(error.response?.data?.message || "An error occurred during registration.");
            }
        } finally {
            setIsLoading(false);
        }
    }


    return {apiError, isLoading, mutate};
}