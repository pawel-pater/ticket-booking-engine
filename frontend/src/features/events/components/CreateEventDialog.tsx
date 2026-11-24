import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { zodResolver } from "@hookform/resolvers/zod";
import { Loader2 } from "lucide-react";
import { useEffect, useRef } from "react";
import { useForm } from "react-hook-form";
import { useCreateEvent } from "../hooks/useCreateEvent";
import { eventCreateSchema, type EventCreateFormValues } from "../types";

interface CreateEventDialogProps {
    open: boolean;
    onOpenChange: (open: boolean) => void;
    onCreated: () => void;
}

export function CreateEventDialog({ open, onOpenChange, onCreated }: CreateEventDialogProps) {
    const dialogRef = useRef<HTMLDialogElement>(null);
    const { createEvent, isLoading, apiError, clearError } = useCreateEvent();
    const {
        register,
        handleSubmit,
        reset,
        formState: { errors },
    } = useForm<EventCreateFormValues>({
        resolver: zodResolver(eventCreateSchema),
        defaultValues: {
            name: "",
            location: "",
            description: "",
            eventDate: "",
            totalSeatsCount: 0,
        },
    });

    useEffect(() => {
        const dialog = dialogRef.current;
        if (!dialog) return;

        if (open && !dialog.open) dialog.showModal();
        if (!open && dialog.open) dialog.close();
    }, [open]);

    const closeDialog = () => {
        if (isLoading) return;
        clearError();
        reset();
        onOpenChange(false);
    };

    const submitEvent = async (values: EventCreateFormValues) => {
        clearError();
        const isCreated = await createEvent({
            name: values.name,
            description: values.description,
            location: values.location,
            eventDate: new Date(values.eventDate),
            totalSeatsCount: values.totalSeatsCount,
        });

        if (isCreated) {
            onCreated();
            reset();
            onOpenChange(false);
        }
    };

    return (
        <dialog
            ref={dialogRef}
            onCancel={(event) => {
                event.preventDefault();
                closeDialog();
            }}
            className="m-auto w-[calc(100%-2rem)] max-w-lg rounded-2xl border border-slate-200 bg-white p-0 text-slate-900 shadow-2xl backdrop:bg-slate-950/40"
        >
            <form method="dialog" onSubmit={handleSubmit(submitEvent)} noValidate>
                <div className="border-b border-slate-100 px-6 py-5">
                    <h2 className="text-lg font-semibold">Add event</h2>
                    <p className="mt-1 text-sm text-slate-500">
                        Create a draft event. You can publish it from the table.
                    </p>
                </div>

                <div className="space-y-4 px-6 py-5">
                    {apiError && (
                        <p
                            role="alert"
                            className="rounded-lg border border-destructive/30 bg-destructive/10 px-3 py-2 text-sm text-destructive"
                        >
                            {apiError}
                        </p>
                    )}

                    <div className="space-y-1.5">
                        <Label htmlFor="event-name">Event name</Label>
                        <Input
                            id="event-name"
                            placeholder="Concert, conference..."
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
                        <Label htmlFor="event-location">Event location</Label>
                        <Input
                            id="event-location"
                            placeholder="New York, London..."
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
                        <Label htmlFor="event-description">Description</Label>
                        <textarea
                            id="event-description"
                            rows={4}
                            aria-invalid={Boolean(errors.description)}
                            placeholder="Describe the event..."
                            className="w-full resize-y rounded-lg border border-input bg-transparent px-3 py-2 text-sm outline-none focus:border-ring focus:ring-3 focus:ring-ring/50 aria-invalid:border-destructive"
                            {...register("description")}
                        />
                        {errors.description && (
                            <p className="text-sm font-medium text-destructive">
                                {errors.description.message}
                            </p>
                        )}
                    </div>

                    <div className="grid gap-4 sm:grid-cols-2">
                        <div className="space-y-1.5">
                            <Label htmlFor="event-date">Date and time</Label>
                            <Input
                                id="event-date"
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

                        <div className="space-y-1.5">
                            <Label htmlFor="event-seats">Total seats</Label>
                            <Input
                                id="event-seats"
                                type="number"
                                min={1}
                                max={100000}
                                aria-invalid={Boolean(errors.totalSeatsCount)}
                                {...register("totalSeatsCount", { valueAsNumber: true })}
                            />
                            {errors.totalSeatsCount && (
                                <p className="text-sm font-medium text-destructive">
                                    {errors.totalSeatsCount.message}
                                </p>
                            )}
                        </div>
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
                        {isLoading ? "Creating..." : "Create event"}
                    </Button>
                </div>
            </form>
        </dialog>
    );
}
