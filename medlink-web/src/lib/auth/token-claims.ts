export interface TokenClaims {
  email: string;
  resourceId: string;
  roles: string[];
  expiresAt: number;
}

function base64UrlDecode(value: string): string {
  const normalized = value.replace(/-/g, "+").replace(/_/g, "/");
  const padded = normalized + "=".repeat((4 - (normalized.length % 4)) % 4);
  return atob(padded);
}

/**
 * Decodifica los claims del access token JWT en el cliente (criterio del profesor: no hay
 * endpoint /me; el cliente conoce su propio id a partir del token y pide /patients/{id}
 * o /medics/{id}).
 */
export function decodeTokenClaims(token: string | null | undefined): TokenClaims | null {
  if (!token) {
    return null;
  }

  const segments = token.split(".");
  if (segments.length !== 3) {
    return null;
  }

  try {
    const payload = JSON.parse(base64UrlDecode(segments[1])) as {
      sub?: string;
      resourceId?: string;
      roles?: string;
      exp?: number;
    };

    if (!payload.sub || !payload.resourceId) {
      return null;
    }

    return {
      email: payload.sub,
      resourceId: payload.resourceId,
      roles: payload.roles ? payload.roles.split(",") : [],
      expiresAt: payload.exp ?? 0,
    };
  } catch {
    return null;
  }
}

export function roleFromClaims(claims: TokenClaims): "PATIENT" | "MEDIC" | null {
  if (claims.roles.some((role) => role.toUpperCase().includes("MEDIC"))) {
    return "MEDIC";
  }
  if (claims.roles.some((role) => role.toUpperCase().includes("PATIENT"))) {
    return "PATIENT";
  }
  return null;
}
