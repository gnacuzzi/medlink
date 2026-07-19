import { apiBaseUrl } from "@/src/config/env";
import { getAccessToken } from "@/src/lib/auth/access-token";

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

export async function apiFetch<T>(
  path: string,
  init: ApiRequestInit = {},
): Promise<T> {
  const response = await apiFetchResponse<T>(path, init);
  return response.data;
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

  const requestHeaders = new Headers(headers);
  requestHeaders.set("Accept", "application/json");

  if (bodyJson !== undefined) {
    requestHeaders.set("Content-Type", "application/json");
  }

  const accessToken = token ?? (auth ? getAccessToken() : null);
  if (accessToken) {
    requestHeaders.set("Authorization", `Bearer ${accessToken}`);
  }

  const response = await fetch(buildApiUrl(path), {
    ...rest,
    method,
    headers: requestHeaders,
    body: bodyJson !== undefined ? JSON.stringify(bodyJson) : body,
  });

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

  if (bodyJson !== undefined) {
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
