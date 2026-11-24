import { describe, expect, it } from "vitest";

import { decodeTokenClaims, roleFromClaims } from "@/src/lib/auth/token-claims";

function makeJwt(payload: Record<string, unknown>): string {
  const encode = (value: unknown) =>
    btoa(JSON.stringify(value)).replace(/\+/g, "-").replace(/\//g, "_").replace(/=+$/, "");
  return `${encode({ alg: "HS256", typ: "JWT" })}.${encode(payload)}.firma`;
}

describe("decodeTokenClaims", () => {
  it("decodifica los claims de un JWT válido", () => {
    const token = makeJwt({
      sub: "medico@gmail.com",
      resourceId: "a54c33ae-5d08-49fe-8daa-f1fbf8a31905",
      roles: "ROLE_MEDIC",
      use: "access",
      exp: 1784459585,
    });

    const claims = decodeTokenClaims(token);

    expect(claims).not.toBeNull();
    expect(claims?.email).toBe("medico@gmail.com");
    expect(claims?.resourceId).toBe("a54c33ae-5d08-49fe-8daa-f1fbf8a31905");
    expect(claims?.roles).toEqual(["ROLE_MEDIC"]);
    expect(claims?.expiresAt).toBe(1784459585);
  });

  it("devuelve null para tokens vacíos o malformados", () => {
    expect(decodeTokenClaims(null)).toBeNull();
    expect(decodeTokenClaims("")).toBeNull();
    expect(decodeTokenClaims("no-es-un-jwt")).toBeNull();
    expect(decodeTokenClaims("a.b")).toBeNull();
    expect(decodeTokenClaims("###.###.###")).toBeNull();
  });

  it("devuelve null si faltan claims obligatorios", () => {
    expect(decodeTokenClaims(makeJwt({ sub: "x@y.com" }))).toBeNull();
    expect(decodeTokenClaims(makeJwt({ resourceId: "abc" }))).toBeNull();
  });
});

describe("roleFromClaims", () => {
  const base = { email: "x@y.com", resourceId: "id", expiresAt: 0 };

  it("detecta MEDIC y PATIENT", () => {
    expect(roleFromClaims({ ...base, roles: ["ROLE_MEDIC"] })).toBe("MEDIC");
    expect(roleFromClaims({ ...base, roles: ["ROLE_PATIENT"] })).toBe("PATIENT");
  });

  it("devuelve null sin rol conocido", () => {
    expect(roleFromClaims({ ...base, roles: [] })).toBeNull();
    expect(roleFromClaims({ ...base, roles: ["ROLE_ADMIN"] })).toBeNull();
  });
});
