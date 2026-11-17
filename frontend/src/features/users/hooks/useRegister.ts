import axios from "axios";
import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { register } from "../api/register";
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

            await register(payload);
            navigate("/login");
        } catch (error: any) {
            if (axios.isAxiosError(error)) {
                if (error.response?.status === 400) {
                    setApiError("Invalid input. Please check your data.");
                } else if (error.response?.status === 409) {
                    setApiError("Email already is taken. Please use a different email.");
                } else {
                    setApiError(error.response?.data?.message || "An error occurred during registration.");
                }
            }
        } finally {
            setIsLoading(false);
        }
    }


    return {apiError, isLoading, mutate};
}