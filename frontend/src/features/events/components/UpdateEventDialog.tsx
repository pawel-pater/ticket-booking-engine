import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { zodResolver } from "@hookform/resolvers/zod";
import { AlertCircle, Loader2, Pencil } from "lucide-react";
import { useEffect, useRef } from "react";
import { useForm } from "react-hook-form";
import { useUpdateEvent } from "../hooks/useUpdateEvent";
import {
    eventUpdateSchema,
    type EventResponse,
    type EventUpdateFormValues,
    type EventUpdateRequest,
} from "../types";

interface UpdateEventDialogProps {
    event: EventResponse | null;
    open: boolean;
    onOpenChange: (open: boolean) => void;
    onUpdated: (eventId: string, request: EventUpdateRequest) => void;
}

function toDateTimeLocal(dateInput: Date | string): string {
    const date = dateInput instanceof Date ? dateInput : new Date(dateInput);
    if (Number.isNaN(date.getTime())) return "";
    const offset = date.getTimezoneOffset() * 60_000;
    return new Date(date.getTime() - offset).toISOString().slice(0, 16);
}

export function UpdateEventDialog({
    event,
    open,
    onOpenChange,
    onUpdated,
}: UpdateEventDialogProps) {
    const dialogRef = useRef<HTMLDialogElement>(null);
    const { updateEvent, isLoading, apiError, clearError } = useUpdateEvent();
    const {
        register,
        handleSubmit,
        reset,
        formState: { errors },
    } = useForm<EventUpdateFormValues>({
        resolver: zodResolver(eventUpdateSchema),
        defaultValues: {
            name: "",
            description: "",
            eventDate: "",
            location: "",
        },
    });

    useEffect(() => {
        const dialog = dialogRef.current;
        if (!dialog) return;

        if (open && event) {
            clearError();
            reset({
                name: event.name,
                location: event.location,
                description: event.description,
                eventDate: toDateTimeLocal(event.eventDate),
            });
            if (!dialog.open) dialog.showModal();
        } else if (dialog.open) {
            dialog.close();
        }
    }, [open, event, reset, clearError]);

    const closeDialog = () => {
        if (isLoading) return;
        clearError();
        onOpenChange(false);
    };

    const submitEvent = async (values: EventUpdateFormValues) => {
        if (!event) return;
        clearError();

        const request: EventUpdateRequest = {
            name: values.name,
            description: values.description,
            location: values.location,
            eventDate: new Date(values.eventDate),
            version: event.version,
        };

        const isUpdated = await updateEvent(event.id, request);
        if (isUpdated) {
            onUpdated(event.id, request);
            onOpenChange(false);
        }
    };

    if (!event) return null;

    return (
        <dialog
            ref={dialogRef}
            onCancel={(dialogEvent) => {
                dialogEvent.preventDefault();
                closeDialog();
            }}
            className="m-auto w-[calc(100%-2rem)] max-w-lg rounded-2xl border border-slate-200 bg-white p-0 text-slate-900 shadow-2xl backdrop:bg-slate-950/40"
        >
            <form method="dialog" onSubmit={handleSubmit(submitEvent)} noValidate>
                <div className="border-b border-slate-100 px-6 py-5">
                    <div className="flex items-center gap-3">
                        <div className="flex size-9 items-center justify-center rounded-lg bg-slate-100 text-slate-600">
                            <Pencil className="size-4" />
                        </div>
                        <h2 className="text-lg font-semibold">Update event</h2>
                    </div>
                </div>

                <div className="space-y-4 px-6 py-5">
                    {apiError && (
                        <div
                            role="alert"
                            className="flex items-start gap-3 rounded-lg border border-destructive/30 bg-destructive/10 px-3 py-3"
                        >
                            <AlertCircle className="mt-0.5 size-4 shrink-0 text-destructive" />
                            <div className="space-y-0.5">
                                <p className="text-sm font-semibold text-destructive">
                                    Event could not be updated
                                </p>
                                <p className="text-sm text-destructive/90">{apiError}</p>
                            </div>
                        </div>
                    )}

                    <div className="space-y-1.5">
                        <Label htmlFor="update-event-name">Event name</Label>
                        <Input
                            id="update-event-name"
                            aria-invalid={Boolean(errors.name)}
                            {...register("name")}
                        />
                        {errors.name && (
                            <p className="text-sm font-medium text-destructive">
                                {errors.name.message}
                            </p>
                        )}
                    </div>

                    <div className="space-y-1.5">
                        <Label htmlFor="update-event-location">Event location</Label>
                        <Input
                            id="update-event-location"
                            aria-invalid={Boolean(errors.location)}
                            {...register("location")}
                        />
                        {errors.location && (
                            <p className="text-sm font-medium text-destructive">
                                {errors.location.message}
                            </p>
                        )}
                    </div>

                    <div className="space-y-1.5">
                        <Label htmlFor="update-event-description">Description</Label>
                        <textarea
                            id="update-event-description"
                            rows={4}
                            aria-invalid={Boolean(errors.description)}
                            className="w-full resize-y rounded-lg border border-input bg-transparent px-3 py-2 text-sm outline-none focus:border-ring focus:ring-3 focus:ring-ring/50 aria-invalid:border-destructive"
                            {...register("description")}
                        />
                        {errors.description && (
                            <p className="text-sm font-medium text-destructive">
                                {errors.description.message}
                            </p>
                        )}
                    </div>

                    <div className="space-y-1.5">
                        <Label htmlFor="update-event-date">Date and time</Label>
                        <Input
                            id="update-event-date"
                            type="datetime-local"
                            aria-invalid={Boolean(errors.eventDate)}
                            {...register("eventDate")}
                        />
                        {errors.eventDate && (
                            <p className="text-sm font-medium text-destructive">
                                {errors.eventDate.message}
                            </p>
                        )}
                    </div>
                </div>

                <div className="flex justify-end gap-2 border-t border-slate-100 bg-slate-50 px-6 py-4">
                    <Button
                        type="button"
                        variant="outline"
                        onClick={closeDialog}
                        disabled={isLoading}
                    >
                        Cancel
                    </Button>
                    <Button type="submit" disabled={isLoading}>
                        {isLoading && <Loader2 className="animate-spin" />}
                        {isLoading ? "Saving..." : "Save changes"}
                    </Button>
                </div>
            </form>
        </dialog>
    );
}
