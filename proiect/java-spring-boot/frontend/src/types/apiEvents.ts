export type ApiLink = { rel: string; href: string };

export type ApiEvent = {
  name: string;
  location: string;
  description: string;
  seats: number;
  event_id: number;
  owner_id: number;
  links?: ApiLink[];
};
