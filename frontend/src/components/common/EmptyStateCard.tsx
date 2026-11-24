import { Card, CardContent } from "@/components/ui/card";
import { CalendarX2 } from "lucide-react";
import type { ReactNode } from "react";

interface EmptyStateCardProps {
    title: string;
    description?: string;
    icon?: ReactNode;
    action?: ReactNode;
}

export function EmptyStateCard({
    title,
    description,
    icon = <CalendarX2 className="h-5 w-5" />,
    action,
}: EmptyStateCardProps) {
    return (
        <Card className="border-dashed border-slate-300 bg-slate-50/40 shadow-none">
            <CardContent className="flex flex-col items-center justify-center py-14 px-6 text-center">
                <div className="mb-3 flex h-11 w-11 items-center justify-center rounded-full bg-slate-100 text-slate-500">
                    {icon}
                </div>

                <h3 className="text-base font-semibold text-slate-900">{title}</h3>
                {description && (
                    <p className="mt-1 max-w-md text-sm text-slate-500">{description}</p>
                )}

                {action && <div className="mt-5">{action}</div>}
            </CardContent>
        </Card>
    );
}
