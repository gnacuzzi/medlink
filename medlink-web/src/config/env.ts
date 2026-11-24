const DEFAULT_API_BASE_URL = "/api";
const DEFAULT_LEGACY_APP_URL = "http://localhost:8080";

function normalizeUrl(url: string): string {
  return url.endsWith("/") ? url.slice(0, -1) : url;
}

export const apiBaseUrl = normalizeUrl(
  process.env.NEXT_PUBLIC_API_BASE_URL ?? DEFAULT_API_BASE_URL,
);

export const legacyAppBaseUrl = normalizeUrl(
  process.env.NEXT_PUBLIC_LEGACY_APP_URL ?? DEFAULT_LEGACY_APP_URL,
);
