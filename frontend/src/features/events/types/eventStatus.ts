export const EventStatus = {
    DRAFT: 'DRAFT',
    PUBLISHED: 'PUBLISHED',
    CANCELLED: 'CANCELLED',
    COMPLETED: 'COMPLETED',
} as const;

export type EventStatus = typeof EventStatus[keyof typeof EventStatus];

export const EventStatusBadges = {
    [EventStatus.DRAFT]: {
        color: 'text-gray-500',
        label: 'Draft',
    },
    [EventStatus.PUBLISHED]: {
        color: 'text-green-500',
        label: 'Published',
    },
    [EventStatus.CANCELLED]: {
        color: 'text-red-500',
        label: 'Cancelled',
    },
    [EventStatus.COMPLETED]: {
        color: 'text-gray-500',
        label: 'Completed',
    }
} as const;

export function getEventStatusBadge(status: EventStatus | unknown)  {
    if (!Object.values(EventStatus).includes(status as EventStatus)) {
        return {
            color: 'text-gray-500',
            label: 'Unknown',
        };
    }
    return EventStatusBadges[status as EventStatus];
}

