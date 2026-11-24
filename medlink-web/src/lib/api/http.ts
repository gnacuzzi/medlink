import { apiBaseUrl } from "@/src/config/env";
import {
  clearRefreshToken,
  getAccessToken,
  getRefreshToken,
  setAccessToken,
  setRefreshToken,
} from "@/src/lib/auth/access-token";

type HttpMethod = "GET" | "POST" | "PATCH" | "PUT" | "DELETE";

export class ApiError extends Error {
  readonly status: number;
  readonly payload: unknown;

  constructor(message: string, status: number, payload: unknown) {
    super(message);
    this.name = "ApiError";
    this.status = status;
    this.payload = payload;
  }
}

export type ApiRequestInit = Omit<RequestInit, "body" | "method"> & {
  method?: HttpMethod;
  body?: BodyInit | null;
  bodyJson?: unknown;
  auth?: boolean;
  token?: string | null;
};

export type ApiResponse<T> = {
  data: T;
  headers: Headers;
  status: number;
};

export function buildApiUrl(path: string): string {
  const normalizedPath = path.startsWith("/") ? path : `/${path}`;
  return `${apiBaseUrl}${normalizedPath}`;
}

async function parseResponseBody(response: Response): Promise<unknown> {
  if (response.status === 204) {
    return null;
  }

  const contentType = response.headers.get("content-type") ?? "";

  if (contentType.includes("application/json") || contentType.includes("+json")) {
    return response.json();
  }

  return response.text();
}

// Media types versionados del dominio: el cliente pide la versión v1 de cada
// representación vía Accept (negociación de contenido, sin /v1/ en la URL).
const VND_BY_SEGMENT: Record<string, string> = {
  patients: "application/vnd.medlink.patient.v1+json",
  medics: "application/vnd.medlink.medic.v1+json",
  appointments: "application/vnd.medlink.appointment.v1+json",
  exams: "application/vnd.medlink.exam.v1+json",
  prescriptions: "application/vnd.medlink.prescription.v1+json",
  "prescription-requests": "application/vnd.medlink.prescription-request.v1+json",
  schedules: "application/vnd.medlink.schedule.v1+json",
  files: "application/vnd.medlink.file.v1+json",
};

function acceptFor(path: string): string {
  const segment = path.replace(/^\//, "").split(/[/?]/)[0];
  const vnd = VND_BY_SEGMENT[segment];
  return vnd ? `${vnd}, application/json;q=0.9` : "application/json";
}

export async function apiFetch<T>(
  path: string,
  init: ApiRequestInit = {},
): Promise<T> {
  const response = await apiFetchResponse<T>(path, init);
  return response.data;
}

// Renovación con refresh token: ante un 401 con access token vencido se pide un nuevo par
// a POST /token {refreshToken} una sola vez y se reintenta el request original.
let refreshPromise: Promise<string | null> | null = null;

async function refreshAccessToken(): Promise<string | null> {
  const refreshToken = getRefreshToken();
  if (!refreshToken) {
    return null;
  }

  if (!refreshPromise) {
    refreshPromise = (async () => {
      try {
        const response = await fetch(buildApiUrl("/token"), {
          method: "POST",
          headers: { "Content-Type": "application/json", Accept: "application/json" },
          body: JSON.stringify({ refreshToken }),
        });

        if (!response.ok) {
          clearRefreshToken();
          return null;
        }

        const payload = (await response.json()) as { accessToken?: string; refreshToken?: string };
        if (!payload.accessToken) {
          return null;
        }

        setAccessToken(payload.accessToken);
        if (payload.refreshToken) {
          setRefreshToken(payload.refreshToken);
        }
        return payload.accessToken;
      } catch {
        return null;
      } finally {
        refreshPromise = null;
      }
    })();
  }

  return refreshPromise;
}

export async function apiFetchResponse<T>(
  path: string,
  init: ApiRequestInit = {},
): Promise<ApiResponse<T>> {
  const {
    auth = true,
    body,
    bodyJson,
    headers,
    method = "GET",
    token,
    ...rest
  } = init;

  async function doFetch(accessToken: string | null) {
    const requestHeaders = new Headers(headers);
    requestHeaders.set("Accept", acceptFor(path));

    if (bodyJson !== undefined && !requestHeaders.has("Content-Type")) {
      requestHeaders.set("Content-Type", "application/json");
    }

    if (accessToken) {
      requestHeaders.set("Authorization", `Bearer ${accessToken}`);
    }

    return fetch(buildApiUrl(path), {
      ...rest,
      method,
      headers: requestHeaders,
      body: bodyJson !== undefined ? JSON.stringify(bodyJson) : body,
    });
  }

  const accessToken = token ?? (auth ? getAccessToken() : null);
  let response = await doFetch(accessToken);

  // Access token vencido: renovar una vez con el refresh token y reintentar.
  if (response.status === 401 && auth && !token && path !== "/token") {
    const renewed = await refreshAccessToken();
    if (renewed) {
      response = await doFetch(renewed);
    }
  }

  const payload = await parseResponseBody(response);

  if (!response.ok) {
    throw new ApiError(
      `API request failed with status ${response.status}`,
      response.status,
      payload,
    );
  }

  return {
    data: payload as T,
    headers: response.headers,
    status: response.status,
  };
}

export async function apiFetchBlob(
  path: string,
  init: ApiRequestInit = {},
): Promise<ApiResponse<Blob>> {
  const {
    auth = true,
    body,
    bodyJson,
    headers,
    method = "GET",
    token,
    ...rest
  } = init;

  const requestHeaders = new Headers(headers);

  const accessToken = token ?? (auth ? getAccessToken() : null);
  if (accessToken) {
    requestHeaders.set("Authorization", `Bearer ${accessToken}`);
  }

  if (bodyJson !== undefined && !requestHeaders.has("Content-Type")) {
    requestHeaders.set("Content-Type", "application/json");
  }

  const response = await fetch(buildApiUrl(path), {
    ...rest,
    method,
    headers: requestHeaders,
    body: bodyJson !== undefined ? JSON.stringify(bodyJson) : body,
  });

  if (!response.ok) {
    const payload = await parseResponseBody(response);
    throw new ApiError(
      `API request failed with status ${response.status}`,
      response.status,
      payload,
    );
  }

  return {
    data: await response.blob(),
    headers: response.headers,
    status: response.status,
  };
}
