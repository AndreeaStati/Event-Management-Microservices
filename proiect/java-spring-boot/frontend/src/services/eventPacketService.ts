import { apiGet } from "../types/apiClient";
import type { ApiResult, PagedLike } from "./hateoas";
import { extractContentArray } from "./hateoas";
import type { ApiEventPacket } from "../types/apiEventPacket";

export async function fetchEventPacketsForPacket(packetId: number): Promise<ApiEventPacket[]> {
  const res = await apiGet<ApiResult<PagedLike<ApiEventPacket> | null>>(
    `/api/event-manager/event-packets/${packetId}/events`
  );
  return extractContentArray<ApiEventPacket>(res);
}

