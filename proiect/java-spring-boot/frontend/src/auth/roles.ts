export const Role = {
  ADMIN: "ADMIN",
  OWNER_EVENT: "OWNER_EVENT",
  CLIENT: "CLIENT",
} as const;

export type Role = (typeof Role)[keyof typeof Role];
