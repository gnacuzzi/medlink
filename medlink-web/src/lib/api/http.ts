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
  bodyJson?: unknown;
  auth?: boolean;
  token?: string | null;
};

function buildApiUrl(path: string): string {
  const normalizedPath = path.startsWith("/") ? path : `/${path}`;
  return `${apiBaseUrl}${normalizedPath}`;
}

async function parseResponseBody(response: Response): Promise<unknown> {
  if (response.status === 204) {
    return null;
  }

  const contentType = response.headers.get("content-type") ?? "";

  if (contentType.includes("application/json")) {
    return response.json();
  }

  return response.text();
}

export async function apiFetch<T>(
  path: string,
  init: ApiRequestInit = {},
): Promise<T> {
  const {
    auth = true,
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
    body: bodyJson !== undefined ? JSON.stringify(bodyJson) : undefined,
  });

  const payload = await parseResponseBody(response);

  if (!response.ok) {
    throw new ApiError(
      `API request failed with status ${response.status}`,
      response.status,
      payload,
    );
  }

  return payload as T;
}
