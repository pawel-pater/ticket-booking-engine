export interface PageResponse<T> {
    totalElements: number;
    totalPages: number;
    currentPage: number;
    content: T[];
}