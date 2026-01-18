function getToken() {
  return localStorage.getItem("token");
}

export async function apiRequest<T>(
  url: string,
  init: RequestInit = {}
): Promise<T> {
  const headers = new Headers(init.headers);

  if (init.body) headers.set("Content-Type", "application/json");

  const token = getToken();
  const isAuthLogin = url.startsWith("/api/auth/login");

  if (token && !isAuthLogin) {
    headers.set("Authorization", `Bearer ${token}`);
  }
  
  const res = await fetch(url, { ...init, headers });

  if (!res.ok) {
    const text = await res.text().catch(() => "");
    throw new Error(`HTTP ${res.status} ${res.statusText} ${text}`);
  }

  if (res.status === 204) return undefined as T;

  return (await res.json()) as T;
}

export const apiGet = <T,>(url: string) =>
  apiRequest<T>(url, { method: "GET" });

export const apiPost = <T,>(url: string, body: any) =>
  apiRequest<T>(url, { method: "POST", body: JSON.stringify(body) });

export const apiPut = <T,>(url: string, body: any) =>
  apiRequest<T>(url, { method: "PUT", body: JSON.stringify(body) });

export const apiDelete = <T,>(url: string) =>
  apiRequest<T>(url, { method: "DELETE" });
