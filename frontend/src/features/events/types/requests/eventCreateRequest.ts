export interface EventCreateRequest {
    name: string;
    location: string;
    description: string;
    eventDate: Date;
    totalSeatsCount: number;
}