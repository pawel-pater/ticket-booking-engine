import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Calendar, MapPin } from "lucide-react";
import { type EventResponse } from "../types";

interface EventCardProps {
    event: EventResponse;
}

function formatEventDate(dateInput: Date | string): string {
    const parsedDate = dateInput instanceof Date ? dateInput : new Date(dateInput);
    if (Number.isNaN(parsedDate.getTime())) {
        return "";
    }
    return new Intl.DateTimeFormat("pl-PL", {
        dateStyle: "medium",
        timeStyle: "short",
    }).format(parsedDate);
}

export function EventCard({ event }: EventCardProps) {
    const formattedDate = formatEventDate(event.eventDate);
    const location = event.location || "Location not specified";

    return (
        <Card className="flex h-full min-w-0 flex-col justify-between border-slate-200 shadow-sm transition-shadow hover:shadow-md">
            <CardHeader className="min-w-0 space-y-3">
                <div className="flex flex-wrap items-center justify-end gap-2">
                    {formattedDate && (
                        <span className="inline-flex min-w-0 items-center gap-1.5 text-xs text-slate-500">
                            <Calendar className="h-3.5 w-3.5" />
                            <span className="break-words">{formattedDate}</span>
                        </span>
                    )}
                </div>

                <CardTitle className="break-words text-lg font-semibold leading-tight text-slate-900">
                    {event.name}
                </CardTitle>

                <div className="flex min-w-0 items-start gap-1.5 text-sm text-slate-500">
                    <MapPin className="h-4 w-4 shrink-0 text-slate-400" />
                    <span className="break-words">{location}</span>
                </div>
            </CardHeader>

            <CardContent className="min-w-0">
                <p className="line-clamp-4 break-words whitespace-pre-line text-sm leading-relaxed text-slate-600">
                    {event.description}
                </p>
            </CardContent>
        </Card>
    );
}
