import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";

import { ApiError, apiFetch, apiFetchBlob } from "@/src/lib/api/http";
import { listAppointments } from "@/src/lib/api/appointments";
import { login } from "@/src/lib/api/auth";
import { getCurrentMedic, updateCurrentMedic, type UpdateMedicPayload } from "@/src/lib/api/resources";
import { clearAccessToken, clearRefreshToken, getAccessToken, getRefreshToken, setAccessToken, setRefreshToken } from "@/src/lib/auth/access-token";
import { logout, onLogout } from "@/src/lib/auth/logout";

function jsonResponse(status: number, body: unknown, contentType = "application/json") {
  return new Response(JSON.stringify(body), {
    status,
    headers: { "Content-Type": contentType },
  });
}

function tokenResponse(accessToken: string, refreshToken?: string) {
  const headers = new Headers({
    "Content-Type": "application/json",
    "X-Access-Token": accessToken,
  });
  if (refreshToken) {
    headers.set("X-Refresh-Token", refreshToken);
  }
  return new Response(JSON.stringify({ tokenType: "Bearer", expiresIn: 900 }), { headers });
}

const fetchMock = vi.fn();

it("envía el ETag de la versión que se editó y propaga el conflicto", async () => {
  const href = "/api/medics/profile";
  fetchMock.mockResolvedValueOnce(new Response(JSON.stringify({ id: "profile" }), {
    headers: { "Content-Type": "application/json", ETag: '"opened-version"' },
  }));
  fetchMock.mockResolvedValueOnce(jsonResponse(412, { detail: "The resource changed." }));
  const profile = await getCurrentMedic(href);

  await expect(updateCurrentMedic(href, { specialty: "Cardiología" } as UpdateMedicPayload, profile.etag))
    .rejects.toMatchObject({ status: 412 });

  const [, init] = fetchMock.mock.calls[1];
  expect(new Headers(init.headers).get("If-Match")).toBe('"opened-version"');
  expect(fetchMock).toHaveBeenCalledTimes(2);
});

beforeEach(() => {
  vi.stubGlobal("fetch", fetchMock);
  fetchMock.mockReset();
  clearAccessToken();
  clearRefreshToken();
});

afterEach(() => {
  vi.unstubAllGlobals();
});

describe("apiFetchBlob", () => {
  const path = "/files/123/content?download=true";

  it("descarga el archivo tras renovar la sesión", async () => {
    setAccessToken("token-vencido");
    setRefreshToken("refresh-valido");

    const file = new Uint8Array([0, 128, 255]);
    fetchMock
      .mockResolvedValueOnce(jsonResponse(401, {}))
      .mockResolvedValueOnce(tokenResponse("token-nuevo", "refresh-nuevo"))
      .mockResolvedValueOnce(new Response(file, {
        headers: { "Content-Disposition": 'attachment; filename="receta.pdf"' },
      }));

    const result = await apiFetchBlob(path);

    expect(result.status).toBe(200);
    expect(result.headers.get("Content-Disposition")).toBe('attachment; filename="receta.pdf"');
    expect(new Uint8Array(await result.data.arrayBuffer())).toEqual(file);
    expect(fetchMock).toHaveBeenCalledTimes(3);
    const [refreshUrl, refreshInit] = fetchMock.mock.calls[1];
    expect(String(refreshUrl)).toMatch(/\/tokens$/);
    expect(new Headers(refreshInit.headers).get("Content-Type"))
      .toBe("application/vnd.medlink.refresh-token-request.v1+json");
    expect(JSON.parse(refreshInit.body)).toEqual({ refreshToken: "refresh-valido" });
    const [retryUrl, retryInit] = fetchMock.mock.calls[2];
    expect(retryUrl).toBe(fetchMock.mock.calls[0][0]);
    expect(new Headers(retryInit.headers).get("Authorization")).toBe("Bearer token-nuevo");
  });

  it("propaga el 403 de la descarga sin renovar", async () => {
    setAccessToken("token-valido");
    setRefreshToken("refresh-valido");
    fetchMock.mockResolvedValueOnce(jsonResponse(403, { detail: "Sin permiso" }));

    await expect(apiFetchBlob(path)).rejects.toMatchObject({
      status: 403,
      payload: { detail: "Sin permiso" },
    });
    expect(fetchMock).toHaveBeenCalledTimes(1);
  });

  it("propaga el 401 original si falla la renovación", async () => {
    setAccessToken("token-vencido");
    setRefreshToken("refresh-vencido");
    fetchMock
      .mockResolvedValueOnce(jsonResponse(401, { detail: "Token de acceso vencido" }))
      .mockResolvedValueOnce(jsonResponse(401, { detail: "Refresh token vencido" }));

    const listener = vi.fn();
    const unsubscribe = onLogout(listener);
    try {
      await expect(apiFetchBlob(path)).rejects.toMatchObject({
        status: 401,
        payload: { detail: "Token de acceso vencido" },
      });
      expect(fetchMock).toHaveBeenCalledTimes(2);
      expect(getAccessToken()).toBeNull();
      expect(getRefreshToken()).toBeNull();
      expect(listener).toHaveBeenCalledTimes(1);
    } finally {
      unsubscribe();
    }
  });

  it("propaga el error si la descarga reintentada sigue devolviendo 401", async () => {
    setAccessToken("token-vencido");
    setRefreshToken("refresh-valido");
    fetchMock
      .mockResolvedValueOnce(jsonResponse(401, {}))
      .mockResolvedValueOnce(tokenResponse("token-nuevo"))
      .mockResolvedValueOnce(jsonResponse(401, { detail: "Token rechazado" }));

    await expect(apiFetchBlob(path)).rejects.toMatchObject({
      status: 401,
      payload: { detail: "Token rechazado" },
    });
    expect(fetchMock).toHaveBeenCalledTimes(3);
  });
});

describe("apiFetch", () => {
  it("manda el Accept versionado según el recurso", async () => {
    fetchMock.mockResolvedValueOnce(jsonResponse(200, []));

    await apiFetch("/exams", { auth: false });

    const [, init] = fetchMock.mock.calls[0];
    expect(new Headers(init.headers).get("Accept")).toBe(
      "application/vnd.medlink.exam.v1+json, application/json;q=0.9",
    );
  });

  it("conserva un Content-Type vendor específico al enviar JSON", async () => {
    fetchMock.mockResolvedValueOnce(new Response(null, { status: 204 }));

    await apiFetch("/users", {
      method: "PATCH",
      auth: false,
      headers: { "Content-Type": "application/vnd.medlink.password-reset-request.v1+json" },
      bodyJson: { email: "patient@example.com" },
    });

    const [, init] = fetchMock.mock.calls[0];
    expect(new Headers(init.headers).get("Content-Type")).toBe(
      "application/vnd.medlink.password-reset-request.v1+json",
    );
  });

  it("parsea bodies application/problem+json y expone el payload en ApiError", async () => {
    fetchMock.mockResolvedValueOnce(
      jsonResponse(422, { detail: "Validation failed.", errors: [] }, "application/problem+json"),
    );

    await expect(apiFetch("/exams", { auth: false })).rejects.toMatchObject({
      status: 422,
      payload: { detail: "Validation failed." },
    });
  });

  it("ante un 401 renueva con el refresh token y reintenta el request", async () => {
    setAccessToken("token-vencido");
    setRefreshToken("refresh-valido");

    fetchMock
      .mockResolvedValueOnce(jsonResponse(401, {}))
      .mockResolvedValueOnce(tokenResponse("token-nuevo", "refresh-nuevo"))
      .mockResolvedValueOnce(jsonResponse(200, { id: "ok" }));

    const result = await apiFetch<{ id: string }>("/exams/123");

    expect(result.id).toBe("ok");
    expect(fetchMock).toHaveBeenCalledTimes(3);
    const [refreshUrl, refreshInit] = fetchMock.mock.calls[1];
    expect(String(refreshUrl)).toMatch(/\/tokens$/);
    expect(JSON.parse(refreshInit.body)).toEqual({ refreshToken: "refresh-valido" });
    const [, retryInit] = fetchMock.mock.calls[2];
    expect(new Headers(retryInit.headers).get("Authorization")).toBe("Bearer token-nuevo");
    expect(getAccessToken()).toBe("token-nuevo");
  });

  it("si el refresh falla propaga el 401 original", async () => {
    setAccessToken("token-vencido");
    setRefreshToken("refresh-vencido");

    fetchMock
      .mockResolvedValueOnce(jsonResponse(401, {}))
      .mockResolvedValueOnce(jsonResponse(401, {}));

    await expect(apiFetch("/exams/123")).rejects.toBeInstanceOf(ApiError);
    expect(fetchMock).toHaveBeenCalledTimes(2);
  });

  it.each(["network", "server"] as const)("mantiene la sesión si el refresh falla temporalmente por %s", async (failure) => {
    setAccessToken("token-vencido");
    setRefreshToken("refresh-valido");
    fetchMock.mockResolvedValueOnce(jsonResponse(401, {}));
    if (failure === "network") {
      fetchMock.mockRejectedValueOnce(new TypeError("Network unavailable"));
    } else {
      fetchMock.mockResolvedValueOnce(jsonResponse(503, {}));
    }

    await expect(apiFetch("/exams/123")).rejects.toMatchObject({ status: 401 });

    expect(getAccessToken()).toBe("token-vencido");
    expect(getRefreshToken()).toBe("refresh-valido");
  });

  it("ignora una renovación que termina después de cerrar la sesión", async () => {
    setAccessToken("token-vencido");
    setRefreshToken("refresh-valido");
    fetchMock.mockResolvedValueOnce(jsonResponse(401, {})).mockImplementationOnce(async () => {
      logout();
      return tokenResponse("token-nuevo", "refresh-nuevo");
    });

    await expect(apiFetch("/exams/123")).rejects.toMatchObject({ status: 401 });

    expect(getAccessToken()).toBeNull();
    expect(getRefreshToken()).toBeNull();
    expect(fetchMock).toHaveBeenCalledTimes(2);
  });
});

it("inicia sesión con Basic y lee el par de tokens de los headers", async () => {
  fetchMock.mockResolvedValueOnce(tokenResponse("access", "refresh"));

  const session = await login({ email: "patient@example.com", password: "clave:señal" });

  expect(session).toEqual({ accessToken: "access", refreshToken: "refresh", tokenType: "Bearer", expiresIn: 900 });
  const [url, init] = fetchMock.mock.calls[0];
  const authorization = new Headers(init.headers).get("Authorization");
  const credentials = Uint8Array.from(atob(authorization!.slice(6)), (char) => char.charCodeAt(0));
  expect(String(url)).toMatch(/\/tokens$/);
  expect(init.credentials).toBe("omit");
  expect(init.body).toBeUndefined();
  expect(new TextDecoder().decode(credentials)).toBe("patient@example.com:clave:señal");
});

it("sigue la URL del enlace de una colección y agrega los filtros de la pantalla", async () => {
  fetchMock.mockResolvedValueOnce(jsonResponse(200, []));

  await listAppointments({ page: 2, status: "SCHEDULED" },
    "https://example.test/paw2025b-09/api/appointments?medicId=medic-id&from=2026-11-01");

  const [href] = fetchMock.mock.calls[0];
  const url = new URL(href, "https://example.test");
  expect(url.pathname).toBe("/api/appointments");
  expect(Object.fromEntries(url.searchParams)).toEqual({
    medicId: "medic-id", from: "2026-11-01", status: "SCHEDULED", page: "2", pageSize: "10",
  });
});
