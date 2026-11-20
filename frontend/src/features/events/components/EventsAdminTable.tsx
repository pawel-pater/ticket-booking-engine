import { Button } from "@/components/ui/button";
import {
    Table,
    TableBody,
    TableCell,
    TableHead,
    TableHeader,
    TableRow,
} from "@/components/ui/table";
import { Badge } from "@/components/ui/badge";
import {
    Select,
    SelectContent,
    SelectItem,
    SelectTrigger,
    SelectValue,
} from "@/components/ui/select";
import { Loader2, Pencil } from "lucide-react";
import { useState } from "react";
import { useUpdateEventStatus } from "../hooks/useUpdateEventStatus";
import {
    EventStatus,
    EventStatusBadges,
    getEventStatusBadge,
    type EventResponse,
    type EventStatus as EventStatusType,
} from "../types";
import { UpdateEventDialog } from "./UpdateEventDialog";

interface EventsAdminTableProps {
    events: EventResponse[];
    onStatusUpdated: (eventId: string, nextStatus: EventStatusType) => void;
    onEventUpdated: () => void;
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

export function EventsAdminTable({ events, onStatusUpdated, onEventUpdated }: EventsAdminTableProps) {
    const [editingEvent, setEditingEvent] = useState<EventResponse | null>(null);
    const [isUpdateDialogOpen, setIsUpdateDialogOpen] = useState(false);
    const { updateStatus, updatingId } = useUpdateEventStatus();

    const handleStatusChange = async (event: EventResponse, nextStatus: EventStatusType) => {
        if (nextStatus === event.status) return;
        const isSuccess = await updateStatus(event.id, nextStatus);
        if (isSuccess) onStatusUpdated(event.id, nextStatus);
    };

    return (
        <div className="space-y-3">
            <div className="overflow-x-auto">
                <Table>
                    <TableHeader className="bg-slate-50/80">
                        <TableRow>
                            <TableHead className="h-12 px-4 text-xs uppercase tracking-wide text-slate-500">
                                Event
                            </TableHead>
                            <TableHead className="h-12 text-xs uppercase tracking-wide text-slate-500">
                                Date
                            </TableHead>
                            <TableHead className="h-12 text-xs uppercase tracking-wide text-slate-500">
                                Status
                            </TableHead>
                            <TableHead className="h-12 w-[180px] text-xs uppercase tracking-wide text-slate-500">
                                Change status
                            </TableHead>
                            <TableHead className="h-12 w-[120px] text-xs uppercase tracking-wide text-slate-500">
                                Actions
                            </TableHead>
                        </TableRow>
                    </TableHeader>
                    <TableBody>
                        {events.map((event) => {
                            const badge = getEventStatusBadge(event.status);
                            return (
                                <TableRow key={event.id} className="group">
                                    <TableCell className="max-w-[360px] whitespace-normal px-4 py-4">
                                        <span className="break-words font-medium text-slate-900">
                                        {event.name}
                                        </span>
                                    </TableCell>
                                    <TableCell className="whitespace-nowrap py-4 text-slate-600">
                                        {formatDate(event.eventDate)}
                                    </TableCell>
                                    <TableCell className="py-4">
                                        <Badge variant="outline" className={badge.color}>
                                            {badge.label}
                                        </Badge>
                                    </TableCell>
                                    <TableCell className="py-4">
                                        <div className="flex items-center gap-2">
                                            <Select
                                                value={event.status}
                                                disabled={updatingId !== null}
                                                onValueChange={(value) =>
                                                    handleStatusChange(event, value as EventStatusType)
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
                                            {updatingId === event.id && (
                                                <Loader2 className="h-4 w-4 animate-spin text-slate-500" />
                                            )}
                                        </div>
                                    </TableCell>
                                    <TableCell className="py-4">
                                        <Button
                                            type="button"
                                            variant="outline"
                                            size="sm"
                                            onClick={() => {
                                                setEditingEvent(event);
                                                setIsUpdateDialogOpen(true);
                                            }}
                                        >
                                            <Pencil />
                                            Edit
                                        </Button>
                                    </TableCell>
                                </TableRow>
                            );
                        })}
                    </TableBody>
                </Table>
            </div>

            <UpdateEventDialog
                event={editingEvent}
                open={isUpdateDialogOpen}
                onOpenChange={setIsUpdateDialogOpen}
                onUpdated={(_eventId, _request) => onEventUpdated()}
            />
        </div>
    );
}
