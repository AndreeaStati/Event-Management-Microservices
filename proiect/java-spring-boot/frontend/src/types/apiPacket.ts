export type ApiLink = { rel: string; href: string };

export type ApiPacket = {
  name: string;
  location: string;
  description: string;
  seats: number;
  packet_id: number;
  owner_id: number;
  links?: ApiLink[];
};
