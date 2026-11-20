import {
    Select,
    SelectContent,
    SelectItem,
    SelectTrigger,
    SelectValue,
} from "@/components/ui/select";
import {
    Table,
    TableBody,
    TableCell,
    TableHead,
    TableHeader,
    TableRow,
} from "@/components/ui/table";
import { Loader2, X } from "lucide-react";
import { useUpdateEventStatus } from "../hooks/useUpdateEventStatus";
import { EventStatus, EventStatusBadges, getEventStatusBadge, type EventResponse } from "../types";

interface EventsAdminTableProps {
    events: EventResponse[];
    onStatusUpdated: (eventId: string, nextStatus: EventStatus) => void;
}

const ALL_STATUSES = Object.values(EventStatus);

function formatDate(dateInput: Date | string): string {
    const parsed = dateInput instanceof Date ? dateInput : new Date(dateInput);
    if (Number.isNaN(parsed.getTime())) return "-";
    return new Intl.DateTimeFormat("pl-PL", {
        dateStyle: "medium",
        timeStyle: "short",
    }).format(parsed);
}

export function EventsAdminTable({ events, onStatusUpdated }: EventsAdminTableProps) {
    const { updateStatus, updatingId, errorMessage, clearError } = useUpdateEventStatus();

    const handleStatusChange = async (event: EventResponse, nextValue: string) => {
        const nextStatus = nextValue as EventStatus;
        if (nextStatus === event.status) return;

        const isSuccess = await updateStatus(event.id, nextStatus);
        if (isSuccess) {
            onStatusUpdated(event.id, nextStatus);
        }
    };

    return (
        <div className="space-y-3">
            {errorMessage && (
                <div className="flex items-center justify-between rounded-lg border border-red-200 bg-red-50 px-4 py-2.5 text-sm text-red-700">
                    <span>{errorMessage}</span>
                    <button
                        type="button"
                        onClick={clearError}
                        className="ml-4 text-red-500 hover:text-red-700"
                        aria-label="Dismiss error"
                    >
                        <X className="h-4 w-4" />
                    </button>
                </div>
            )}

            <div className="rounded-xl border border-slate-200 bg-white shadow-sm overflow-x-auto">
                <Table>
                    <TableHeader>
                        <TableRow>
                            <TableHead>Event</TableHead>
                            <TableHead>Date</TableHead>
                            <TableHead>Current status</TableHead>
                            <TableHead className="w-[210px]">Change status</TableHead>
                        </TableRow>
                    </TableHeader>
                    <TableBody>
                        {events.map((event) => {
                            const isRowUpdating = updatingId === event.id;
                            const badge = getEventStatusBadge(event.status);

                            return (
                                <TableRow key={event.id}>
                                    <TableCell className="font-medium text-slate-900">
                                        {event.name}
                                    </TableCell>
                                    <TableCell className="text-slate-600 whitespace-nowrap">
                                        {formatDate(event.eventDate)}
                                    </TableCell>
                                    <TableCell>
                                        <span className={`text-sm font-medium ${badge.color}`}>
                                            {badge.label}
                                        </span>
                                    </TableCell>
                                    <TableCell>
                                        <div className="flex items-center gap-2">
                                            <Select
                                                value={event.status}
                                                disabled={isRowUpdating || updatingId !== null}
                                                onValueChange={(value) =>
                                                    handleStatusChange(event, value as EventStatus)
                                                }
                                            >
                                                <SelectTrigger className="h-8 w-[160px]">
                                                    <SelectValue />
                                                </SelectTrigger>
                                                <SelectContent>
                                                    {ALL_STATUSES.map((status) => (
                                                        <SelectItem key={status} value={status}>
                                                            {EventStatusBadges[status].label}
                                                        </SelectItem>
                                                    ))}
                                                </SelectContent>
                                            </Select>

                                            {isRowUpdating && (
                                                <Loader2 className="h-4 w-4 animate-spin text-slate-500" />
                                            )}
                                        </div>
                                    </TableCell>
                                </TableRow>
                            );
                        })}
                    </TableBody>
                </Table>
            </div>
        </div>
    );
}
