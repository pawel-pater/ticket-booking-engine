import type { EventStatus } from "../eventStatus";

export interface EventResponse {
    id: string;
    name: string;
    description: string;
    status: EventStatus;
    eventDate: Date;
    totalSeatsCount: number;
    createdAt: Date;
    updatedAt: Date;
    location: string;
    version: number;
}