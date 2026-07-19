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
 * Decodifica el payload del access token en el cliente (criterio del profesor: no hay
 * endpoint /me; el cliente conoce su propio id a partir del token y pide /patients/{id}
 * o /medics/{id}).
 */
export function decodeTokenClaims(token: string | null | undefined): TokenClaims | null {
  if (!token) {
    return null;
  }

  const [payload] = token.split(".");
  if (!payload) {
    return null;
  }

  try {
    const decoded = base64UrlDecode(payload);
    const fields = decoded.split("|");
    if (fields.length < 4) {
      return null;
    }

    const [email, resourceId, roles, expiresAt] = fields;
    return {
      email,
      resourceId,
      roles: roles ? roles.split(",") : [],
      expiresAt: Number.parseInt(expiresAt, 10) || 0,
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
