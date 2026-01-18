import { apiGet, apiPost, apiPut, apiDelete } from "../types/apiClient";

export type ApiUser = {
  id: number;
  email: string;
  role: "ADMIN" | "OWNER_EVENT" | "CLIENT";
};

export type CreateUserPayload = {
  email: string;
  password: string;
  role: ApiUser["role"];
};

export type UpdateUserPayload = Partial<CreateUserPayload>;

export async function fetchUsers(): Promise<ApiUser[]> {
  return apiGet<ApiUser[]>("/idm/api/users");
}

export async function createUser(payload: CreateUserPayload): Promise<ApiUser> {
  return apiPost<ApiUser>("/idm/api/users", payload);
}

export async function updateUser(id: number, payload: UpdateUserPayload): Promise<ApiUser> {
  return apiPut<ApiUser>(`/idm/api/users/${id}`, payload);
}

export async function deleteUser(id: number): Promise<void> {
  await apiDelete<void>(`/idm/api/users/${id}`);
}
