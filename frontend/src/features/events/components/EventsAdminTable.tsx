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
import { ArrowDown, ArrowUp, ArrowUpDown, Loader2, LockKeyhole, Pencil, Search, X } from "lucide-react";
import { useState } from "react";
import { Input } from "@/components/ui/input";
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
    search: string;
    onSearchChange: (search: string) => void;
    statusFilter: EventStatusType | "ALL";
    onStatusFilterChange: (status: EventStatusType | "ALL") => void;
    sortBy?: string;
    direction?: "ASC" | "DESC";
    onSort: (sortBy: string) => void;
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

export function EventsAdminTable({
    events,
    onStatusUpdated,
    onEventUpdated,
    search,
    onSearchChange,
    statusFilter,
    onStatusFilterChange,
    sortBy,
    direction,
    onSort,
}: EventsAdminTableProps) {
    const [editingEvent, setEditingEvent] = useState<EventResponse | null>(null);
    const [isUpdateDialogOpen, setIsUpdateDialogOpen] = useState(false);
    const { updateStatus, updatingId } = useUpdateEventStatus();

    const handleStatusChange = async (event: EventResponse, nextStatus: EventStatusType) => {
        if (nextStatus === event.status) return;
        const isSuccess = await updateStatus(event.id, nextStatus);
        if (isSuccess) onStatusUpdated(event.id, nextStatus);
    };

    const sortIcon = (column: string) => {
        if (sortBy !== column) return <ArrowUpDown className="h-3.5 w-3.5" />;
        return direction === "ASC"
            ? <ArrowUp className="h-3.5 w-3.5" />
            : <ArrowDown className="h-3.5 w-3.5" />;
    };

    return (
        <div className="space-y-3">
            <div className="flex flex-col gap-3 border-b border-slate-200 px-4 py-3 sm:flex-row sm:items-end">
                <div className="flex-1 space-y-1.5">
                    <label htmlFor="admin-event-search" className="text-xs font-medium text-slate-600">
                        Search events
                    </label>
                    <div className="relative">
                        <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
                        <Input
                            id="admin-event-search"
                            value={search}
                            onChange={(event) => onSearchChange(event.target.value)}
                            placeholder="Name, description or location..."
                            className="pl-9 pr-9"
                        />
                        {search && (
                            <button
                                type="button"
                                onClick={() => onSearchChange("")}
                                aria-label="Clear event search"
                                className="absolute right-2 top-1/2 flex size-7 -translate-y-1/2 items-center justify-center rounded-md text-slate-400 hover:bg-slate-100 hover:text-slate-700"
                            >
                                <X className="h-4 w-4" />
                            </button>
                        )}
                    </div>
                </div>
                <div className="w-full space-y-1.5 sm:w-[200px]">
                    <label className="text-xs font-medium text-slate-600">Status</label>
                    <Select
                        value={statusFilter}
                        onValueChange={(value) =>
                            onStatusFilterChange(value === "ALL" ? "ALL" : value as EventStatusType)
                        }
                    >
                        <SelectTrigger>
                            <SelectValue />
                        </SelectTrigger>
                        <SelectContent>
                            <SelectItem value="ALL">All statuses</SelectItem>
                            {ALL_STATUSES.map((status) => (
                                <SelectItem key={status} value={status}>
                                    {EventStatusBadges[status].label}
                                </SelectItem>
                            ))}
                        </SelectContent>
                    </Select>
                </div>
            </div>
            <div className="overflow-x-auto">
                <Table>
                    <TableHeader className="bg-slate-50/80">
                        <TableRow>
                            <TableHead className="h-12 px-4">
                                <button
                                    type="button"
                                    onClick={() => onSort("name")}
                                    className="flex items-center gap-1.5 text-xs uppercase tracking-wide text-slate-500 hover:text-slate-800"
                                >
                                    Event {sortIcon("name")}
                                </button>
                            </TableHead>
                            <TableHead className="h-12">
                                <button
                                    type="button"
                                    onClick={() => onSort("eventDate")}
                                    className="flex items-center gap-1.5 text-xs uppercase tracking-wide text-slate-500 hover:text-slate-800"
                                >
                                    Date {sortIcon("eventDate")}
                                </button>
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
                            const isDraft = event.status === EventStatus.DRAFT;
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
                                        <div className="flex flex-col items-start gap-1">
                                            <Button
                                                type="button"
                                                variant={isDraft ? "outline" : "ghost"}
                                                size="sm"
                                                aria-label={`Edit ${event.name}`}
                                                title={
                                                    isDraft
                                                        ? "Edit draft event"
                                                        : "Only events with status Draft can be modified"
                                                }
                                                disabled={!isDraft}
                                                className={
                                                    isDraft
                                                        ? "h-9 border-slate-300 bg-white px-3 text-slate-700 shadow-sm hover:border-slate-400 hover:bg-slate-50"
                                                        : "h-9 cursor-not-allowed gap-2 px-2 text-slate-400 opacity-100"
                                                }
                                                onClick={() => {
                                                    setEditingEvent(event);
                                                    setIsUpdateDialogOpen(true);
                                                }}
                                            >
                                                {isDraft ? <Pencil className="h-4 w-4" /> : <LockKeyhole className="h-4 w-4" />}
                                                {isDraft ? "Edit" : (
                                                    <span className="rounded-full bg-slate-100 px-2 py-0.5 text-[11px] font-medium text-slate-500">
                                                        Draft only
                                                    </span>
                                                )}
                                            </Button>
                                        </div>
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
