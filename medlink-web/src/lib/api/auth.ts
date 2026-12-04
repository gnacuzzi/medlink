import { ACCESS_TOKEN_HEADER, ApiError, apiFetch, apiFetchResponse, REFRESH_TOKEN_HEADER, TOKEN_COLLECTION_PATH } from "@/src/lib/api/http";
import { getAccessToken, saveSessionTokens } from "@/src/lib/auth/access-token";
import { logout } from "@/src/lib/auth/logout";
import { decodeTokenClaims, roleFromClaims } from "@/src/lib/auth/token-claims";
import type { CurrentUser, TokenResponse } from "@/src/types/auth";

export interface LoginPayload {
  email: string;
  password: string;
}

type TokenMetadata = Pick<TokenResponse, "tokenType" | "expiresIn">;

function sessionFromHeaders(headers: Headers, metadata: TokenMetadata): TokenResponse {
  const accessToken = headers.get(ACCESS_TOKEN_HEADER);
  if (!accessToken) {
    throw new ApiError("The token response is missing the access token", 502, null);
  }
  return { ...metadata, accessToken, refreshToken: headers.get(REFRESH_TOKEN_HEADER) ?? undefined };
}

export async function login(payload: LoginPayload): Promise<TokenResponse> {
  const credentials = new TextEncoder().encode(`${payload.email}:${payload.password}`);
  const basic = btoa(Array.from(credentials, (byte) => String.fromCharCode(byte)).join(""));
  const response = await apiFetchResponse<TokenMetadata>(TOKEN_COLLECTION_PATH, {
    method: "POST",
    auth: false,
    // Keep the 401 in the form instead of prompting for browser-managed HTTP authentication.
    credentials: "omit",
    headers: { Authorization: `Basic ${basic}`, "Content-Type": "application/json" },
  });
  return sessionFromHeaders(response.headers, response.data);
}

export async function loginAfterRegistration(credentials: LoginPayload): Promise<boolean> {
  try {
    const session = await login(credentials);
    saveSessionTokens(session.accessToken, session.refreshToken);
    return true;
  } catch {
    return false;
  }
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

export async function confirmPasswordReset(
  token: string,
  password: string,
  repeatPassword: string,
): Promise<TokenResponse | null> {
  const response = await apiFetchResponse<TokenMetadata | null>("/users", {
    method: "PATCH",
    auth: false,
    headers: {
      "Content-Type": "application/vnd.medlink.password-reset-confirmation.v1+json",
    },
    bodyJson: { token, password, repeatPassword },
  });
  return response.data === null ? null : sessionFromHeaders(response.headers, response.data);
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
