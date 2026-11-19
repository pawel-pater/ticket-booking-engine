import { Badge } from "@/components/ui/badge";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Calendar, MapPin } from "lucide-react";
import { getEventStatusBadge, type EventResponse } from "../types";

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
    const statusBadge = getEventStatusBadge(event.status);
    const formattedDate = formatEventDate(event.eventDate);
    const location = event.location || "Location not specified";

    return (
        <Card className="flex flex-col justify-between border-slate-200 shadow-sm hover:shadow-md transition-shadow">
            <CardHeader className="space-y-3">
                <div className="flex items-center justify-between gap-2">
                    <Badge variant="outline" className={statusBadge.color}>
                        {statusBadge.label}
                    </Badge>
                    {formattedDate && (
                        <span className="inline-flex items-center gap-1.5 text-xs text-slate-500">
                            <Calendar className="h-3.5 w-3.5" />
                            {formattedDate}
                        </span>
                    )}
                </div>

                <CardTitle className="text-lg font-semibold text-slate-900">{event.name}</CardTitle>

                <div className="flex items-center gap-1.5 text-sm text-slate-500">
                    <MapPin className="h-4 w-4 shrink-0 text-slate-400" />
                    <span className="truncate">{location}</span>
                </div>
            </CardHeader>

            <CardContent>
                <p className="text-sm text-slate-600 line-clamp-3">{event.description}</p>
            </CardContent>
        </Card>
    );
}
