import axios from "axios";

type StatusMessages = Record<number, string>;

interface ApiErrorOptions {
    fallback: string;
    statusMessages?: StatusMessages;
    networkMessage?: string;
}

export function getApiErrorMessage(error: unknown, options: ApiErrorOptions): string {
    if (!axios.isAxiosError(error)) {
        return options.fallback;
    }

    if (!error.response) {
        return options.networkMessage ?? "Network error. Please check your connection.";
    }

    const statusMessage = options.statusMessages?.[error.response.status];
    if (statusMessage) {
        return statusMessage;
    }

    const responseMessage = error.response.data?.message;
    return typeof responseMessage === "string" && responseMessage.length > 0
        ? responseMessage
        : options.fallback;
}
