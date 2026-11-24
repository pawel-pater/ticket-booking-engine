import * as z from "zod";

export const eventUpdateSchema = z.object({
    name: z
        .string()
        .trim()
        .min(1, { message: "Event name is required" })
        .max(255, { message: "Event name must contain no more than 255 characters" }),
    location: z.string().trim().min(1, { message: "Event location is required" }).max(255, { message: "Event location must contain no more than 255 characters" }),
    description: z
        .string()
        .trim()
        .min(1, { message: "Description is required" })
        .max(2000, { message: "Description must contain no more than 2000 characters" }),
    eventDate: z
        .string()
        .min(1, { message: "Event date is required" })
        .refine((value) => {
            const date = new Date(value);
            return !Number.isNaN(date.getTime()) && date.getTime() > Date.now();
        }, { message: "Event date must be in the future" }),
});

export type EventUpdateFormValues = z.infer<typeof eventUpdateSchema>;
