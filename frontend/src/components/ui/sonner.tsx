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
                    "--normal-bg": "hsl(var(--card))",
                    "--normal-text": "hsl(var(--card-foreground))",
                    "--normal-border": "hsl(var(--border))",
                    "--border-radius": "16px",
                } as React.CSSProperties
            }
            toastOptions={{
                classNames: {
                    toast: "cn-toast shadow-xl !border-border font-medium !rounded-2xl",

                    error: "!bg-destructive/10 !border-destructive/30 !text-destructive",
                    success: "!bg-success/10 !border-success/30 !text-success",
                    warning: "!bg-warning/20 !border-warning/40 !text-warning-foreground",
                    info: "!bg-info/10 !border-info/30 !text-info",

                    description: "!text-muted-foreground font-normal",
                },
            }}
            {...props}
        />
    );
};

export { Toaster };
