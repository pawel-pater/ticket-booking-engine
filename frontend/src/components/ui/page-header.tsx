import type { ReactNode } from "react";
import { cn } from "cn";

interface PageHeaderProps {
    title: string;
    description: string;
    eyebrow?: string;
    icon?: ReactNode;
    actions?: ReactNode;
    className?: string;
}

export function PageHeader({
    title,
    description,
    eyebrow,
    icon,
    actions,
    className,
}: PageHeaderProps) {
    return (
        <header
            className={cn(
                "mb-8 flex items-center justify-between gap-6 rounded-2xl border border-border bg-card px-5 py-5 shadow-sm sm:px-6",
                className,
            )}
        >
            <div className="flex min-w-0 items-center gap-4">
                {icon && (
                    <div className="flex size-12 shrink-0 items-center justify-center rounded-xl bg-primary text-accent ring-1 ring-primary/20">
                        {icon}
                    </div>
                )}

                <div className="min-w-0">
                    {eyebrow && (
                        <p className="mb-1 text-xs font-semibold uppercase tracking-[0.16em] text-primary">
                            {eyebrow}
                        </p>
                    )}
                    <h1 className="text-2xl font-bold tracking-tight text-card-foreground sm:text-3xl">
                        {title}
                    </h1>
                    <p className="mt-1 max-w-2xl text-sm text-muted-foreground sm:text-base">
                        {description}
                    </p>
                </div>
            </div>

            {actions && <div className="shrink-0">{actions}</div>}
        </header>
    );
}
