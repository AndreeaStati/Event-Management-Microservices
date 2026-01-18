import { apiGet, apiPost, apiPut, apiDelete } from "../types/apiClient";
import type { ApiResult, PagedLike } from "./hateoas";
import { extractContentArray } from "./hateoas";
import type { ApiPacket } from "../types/apiPacket";

type HateoasEntity<T> = T & { links?: any[] };

function unwrapEntity<T>(res: ApiResult<any>): T {
  if (!res?.data) throw new Error(res?.message ?? "No data");
  return res.data as T;
}

export async function fetchPackets(): Promise<ApiPacket[]> {
  const res = await apiGet<ApiResult<PagedLike<ApiPacket> | null>>(
    "/api/event-manager/packets"
  );
  return extractContentArray<ApiPacket>(res);
}

export async function fetchPacketById(id: number): Promise<ApiPacket | null> {
  const res = await apiGet<ApiResult<ApiPacket | null>>(
    `/api/event-manager/packets/${id}`
  );
  return res.data ?? null;
}

export async function createPacket(payload: {
  name: string;
  location: string;
  seats: number;
  description: string;
}): Promise<ApiPacket> {
  const res = await apiPost<ApiResult<HateoasEntity<ApiPacket>>>(
    "/api/event-manager/packets",
    payload
  );
  return unwrapEntity<ApiPacket>(res);
}

export async function updatePacket(
  id: number,
  payload: Partial<ApiPacket>
): Promise<ApiPacket> {
  const res = await apiPut<ApiResult<HateoasEntity<ApiPacket>>>(
    `/api/event-manager/packets/${id}`,
    payload
  );
  return unwrapEntity<ApiPacket>(res);
}

export async function deletePacket(id: number): Promise<void> {
  await apiDelete<ApiResult<any>>(`/api/event-manager/packets/${id}`);
}
