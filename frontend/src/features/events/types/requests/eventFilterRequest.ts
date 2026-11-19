import type { PageRequest } from '@/common';
import type { EventStatus } from '../eventStatus';

export interface EventFilterRequest extends PageRequest {
    name?: string;
    status?: EventStatus;
    startDate?: Date;
    endDate?: Date;
}