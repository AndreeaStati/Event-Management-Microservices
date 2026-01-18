import { apiGet, apiPost, apiPut, apiDelete } from "../types/apiClient";
import type { ApiResult, PagedLike } from "./hateoas";
import { extractContentArray } from "./hateoas";
import type { ApiEvent } from "../types/apiEvent";

type HateoasEntity<T> = T & { links?: any[] }; 

function unwrapEntity<T>(res: ApiResult<any>): T {
  if (!res?.data) throw new Error(res?.message ?? "No data");
  return res.data as T;
}

export async function fetchEvents(): Promise<ApiEvent[]> {
  const res = await apiGet<ApiResult<PagedLike<ApiEvent> | null>>(
    "/api/event-manager/events"
  );
  return extractContentArray<ApiEvent>(res);
}

export async function fetchEventById(id: number): Promise<ApiEvent | null> {
  const res = await apiGet<ApiResult<ApiEvent | null>>(
    `/api/event-manager/events/${id}`
  );
  return res.data ?? null;
}

export async function createEvent(payload: {
  name: string;
  location: string;
  seats: number;
  description: string;
}): Promise<ApiEvent> {
  const res = await apiPost<ApiResult<HateoasEntity<ApiEvent>>>(
    "/api/event-manager/events",
    payload
  );
  return unwrapEntity<ApiEvent>(res);
}

export async function updateEvent(
  id: number,
  payload: Partial<ApiEvent>
): Promise<ApiEvent> {
  const res = await apiPut<ApiResult<HateoasEntity<ApiEvent>>>(
    `/api/event-manager/events/${id}`,
    payload
  );
  return unwrapEntity<ApiEvent>(res);
}

export async function deleteEvent(id: number): Promise<void> {
  await apiDelete<ApiResult<any>>(`/api/event-manager/events/${id}`);
}
