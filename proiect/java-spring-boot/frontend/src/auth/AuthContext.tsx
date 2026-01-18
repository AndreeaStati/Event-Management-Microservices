import React, {
  createContext,
  useContext,
  useEffect,
  useMemo,
  useState,
} from "react";
import { Role } from "./roles";
import { apiPost } from "../types/apiClient";

export type User = {
  id: number;
  email: string;
  role: Role;
};

type AuthState = {
  user: User | null;
  login: (
    email: string,
    password: string,
  ) => Promise<{ ok: boolean; message?: string; role?: Role }>;
  logout: () => void;
};

const AuthContext = createContext<AuthState | undefined>(undefined);

type LoginHttpResponse = {
  token: string;
  message: string;
  success: boolean;
};

function parseJwt(token: string): any {
  const payload = token.split(".")[1];
  const json = atob(payload.replace(/-/g, "+").replace(/_/g, "/"));
  return JSON.parse(json);
}

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<User | null>(null);

  // Rehydrate user din token la refresh
  useEffect(() => {
    const token = localStorage.getItem("token");
    if (!token) return;

    try {
      const claims = parseJwt(token);
      const expMs = Number(claims.exp) * 1000;
      if (Date.now() > expMs) {
        localStorage.removeItem("token");
        return;
      }

      setUser({
        id: Number(claims.sub),
        email: String(claims.email),
        role: claims.role as Role,
      });
    } catch {
      localStorage.removeItem("token");
    }
  }, []);

  const login: AuthState["login"] = async (email, password) => {
    try {
      const res = await apiPost<LoginHttpResponse>("/api/auth/login", {
        email,
        password,
      });

      if (!res.success || !res.token) {
        return { ok: false, message: res.message || "Login failed" };
      }

      localStorage.setItem("token", res.token);

      const claims = parseJwt(res.token);
      setUser({
        id: Number(claims.sub),
        email: String(claims.email),
        role: claims.role as Role,
      });

      return { ok: true, role: claims.role as Role };
    } catch (e: any) {
      return { ok: false, message: e?.message ?? "Login failed" };
    }
  };

  const logout = () => {
    localStorage.removeItem("token");
    setUser(null);
  };

  const value = useMemo(() => ({ user, login, logout }), [user]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth must be used inside AuthProvider");
  return ctx;
}
