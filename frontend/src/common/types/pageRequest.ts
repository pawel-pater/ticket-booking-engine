export interface PageRequest {
    page: number;
    take: number;
    sortBy?: string;
    direction?: "ASC" | "DESC";
}