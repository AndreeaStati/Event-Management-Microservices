import { apiPost } from "../types/apiClient";

export type LoginResponse = {
  token: string;
  message: string;
  success: boolean;
};

export function loginRequest(email: string, password: string) {
  return apiPost<LoginResponse>("/api/auth/login", { email, password });
}
