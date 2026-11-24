import type { PageRequest } from '@/common';
import type { EventStatus } from '../eventStatus';

export interface EventFilterRequest extends PageRequest {
    search?: string;
    status?: EventStatus;
    dateFrom?: string;
    dateTo?: string;
}