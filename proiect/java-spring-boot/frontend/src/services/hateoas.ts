export type ApiResult<T> = {
  message: string;
  data: T | null;
};

export type PagedLike<T> = {
  content: T[];
  links?: any;
};

export function extractContentArray<T>(apiResult: ApiResult<PagedLike<T> | null>): T[] {
  return apiResult?.data?.content ?? [];
}
