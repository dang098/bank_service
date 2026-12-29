export interface ApiResponse<T> {
  code: number;
  message?: string;
  result?: T;
}
export interface PageResponse<T> {
  currentPage: number;
  pageSize: number;
  totalPage: number;
  totalElement: number;
  data: T[];
}
