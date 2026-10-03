import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";

import { ApiError, apiFetch } from "@/src/lib/api/http";
import { clearAccessToken, clearRefreshToken, getAccessToken, setAccessToken, setRefreshToken } from "@/src/lib/auth/access-token";

function jsonResponse(status: number, body: unknown, contentType = "application/json") {
  return new Response(JSON.stringify(body), {
    status,
    headers: { "Content-Type": contentType },
  });
}

const fetchMock = vi.fn();

beforeEach(() => {
  vi.stubGlobal("fetch", fetchMock);
  fetchMock.mockReset();
  clearAccessToken();
  clearRefreshToken();
});

afterEach(() => {
  vi.unstubAllGlobals();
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
      .mockResolvedValueOnce(jsonResponse(200, { accessToken: "token-nuevo", refreshToken: "refresh-nuevo" }))
      .mockResolvedValueOnce(jsonResponse(200, { id: "ok" }));

    const result = await apiFetch<{ id: string }>("/exams/123");

    expect(result.id).toBe("ok");
    expect(fetchMock).toHaveBeenCalledTimes(3);
    const [refreshUrl, refreshInit] = fetchMock.mock.calls[1];
    expect(String(refreshUrl)).toContain("/token");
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
});
