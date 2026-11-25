import { ApiError, apiFetch } from "@/src/lib/api/http";
import { getAccessToken } from "@/src/lib/auth/access-token";
import { logout } from "@/src/lib/auth/logout";
import { decodeTokenClaims, roleFromClaims } from "@/src/lib/auth/token-claims";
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

export function requestPasswordReset(email: string): Promise<null> {
  return apiFetch<null>("/users", {
    method: "PATCH",
    auth: false,
    headers: {
      "Content-Type": "application/vnd.medlink.password-reset-request.v1+json",
    },
    bodyJson: { email },
  });
}

export function confirmPasswordReset(
  token: string,
  password: string,
  repeatPassword: string,
): Promise<TokenResponse | null> {
  return apiFetch<TokenResponse | null>("/users", {
    method: "PATCH",
    auth: false,
    headers: {
      "Content-Type": "application/vnd.medlink.password-reset-confirmation.v1+json",
    },
    bodyJson: { token, password, repeatPassword },
  });
}

type ResourceProfile = {
  id: string;
  firstName?: string;
  lastName?: string;
  email?: string;
  links?: { self: string };
};

/**
 * No hay endpoint /me (criterio del profesor): el id y el rol salen del token en el
 * cliente, y el perfil se pide al recurso canónico /patients/{id} o /medics/{id}.
 */
export async function getCurrentUser(token?: string | null): Promise<CurrentUser> {
  const accessToken = token ?? getAccessToken();
  const claims = decodeTokenClaims(accessToken);
  const role = claims ? roleFromClaims(claims) : null;

  if (!claims || !role) {
    if (accessToken && token == null) {
      logout();
    }
    throw new ApiError("Invalid access token", 401, null);
  }

  const resourcePath = role === "MEDIC" ? `/medics/${claims.resourceId}` : `/patients/${claims.resourceId}`;
  // Sin token explícito: si el access token venció, apiFetch renueva con el refresh token.
  const profile = await apiFetch<ResourceProfile>(resourcePath, {
    method: "GET",
    auth: true,
  });

  return {
    id: claims.resourceId,
    role,
    firstName: profile.firstName ?? "",
    lastName: profile.lastName ?? "",
    email: profile.email ?? claims.email,
    links: {
      self: profile.links?.self ?? resourcePath,
      resource: profile.links?.self ?? resourcePath,
    },
  };
}
