import {
    CircleCheckIcon,
    InfoIcon,
    Loader2Icon,
    OctagonXIcon,
    TriangleAlertIcon,
} from "lucide-react";
import { useTheme } from "next-themes";
import { Toaster as Sonner, type ToasterProps } from "sonner";

const Toaster = ({ ...props }: ToasterProps) => {
    const { theme = "system" } = useTheme();

    return (
        <Sonner
            theme={theme as ToasterProps["theme"]}
            className="toaster group"
            icons={{
                success: <CircleCheckIcon className="size-4" />,
                info: <InfoIcon className="size-4" />,
                warning: <TriangleAlertIcon className="size-4" />,
                error: <OctagonXIcon className="size-4" />,
                loading: <Loader2Icon className="size-4 animate-spin" />,
            }}
            style={
                {
                    "--normal-bg": "white",
                    "--normal-text": "var(--slate-900)",
                    "--normal-border": "var(--slate-200)",
                    "--border-radius": "16px",
                } as React.CSSProperties
            }
            toastOptions={{
                classNames: {
                    toast: "cn-toast shadow-xl !border-slate-200 font-medium !rounded-2xl",

                    error: "!bg-red-100 !border-red-300 !text-red-900",
                    success: "!bg-emerald-100 !border-emerald-300 !text-emerald-900",
                    warning: "!bg-amber-100 !border-amber-300 !text-amber-900",
                    info: "!bg-blue-100 !border-blue-300 !text-blue-900",

                    description: "!text-slate-600 font-normal",
                },
            }}
            {...props}
        />
    );
};

export { Toaster };
