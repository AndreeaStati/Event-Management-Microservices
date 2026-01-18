export type ApiLink = { rel: string; href: string };

export type ApiEventPacket = {
  packet_id: number;
  event_id: number;
  links?: ApiLink[];
};