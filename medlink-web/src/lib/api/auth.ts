import { apiFetch } from "@/src/lib/api/http";
import type { CurrentUser, TokenResponse } from "@/src/types/auth";

export interface LoginPayload {
  email: string;
  password: string;
}

export function login(payload: LoginPayload): Promise<TokenResponse> {
  return apiFetch<TokenResponse>("/token", {
    method: "POST",
    auth: false,
    bodyJson: payload,
  });
}

export function getCurrentUser(token?: string | null): Promise<CurrentUser> {
  return apiFetch<CurrentUser>("/me", {
    method: "GET",
    auth: true,
    token,
  });
}
