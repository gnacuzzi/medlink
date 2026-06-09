const ACCESS_TOKEN_STORAGE_KEY = "medlink.accessToken";

let inMemoryAccessToken: string | null = null;

function canUseBrowserStorage(): boolean {
  return typeof window !== "undefined" && typeof window.localStorage !== "undefined";
}

export function getAccessToken(): string | null {
  if (inMemoryAccessToken) {
    return inMemoryAccessToken;
  }

  if (!canUseBrowserStorage()) {
    return null;
  }

  inMemoryAccessToken = window.localStorage.getItem(ACCESS_TOKEN_STORAGE_KEY);
  return inMemoryAccessToken;
}

export function setAccessToken(accessToken: string): void {
  inMemoryAccessToken = accessToken;

  if (!canUseBrowserStorage()) {
    return;
  }

  window.localStorage.setItem(ACCESS_TOKEN_STORAGE_KEY, accessToken);
}

export function clearAccessToken(): void {
  inMemoryAccessToken = null;

  if (!canUseBrowserStorage()) {
    return;
  }

  window.localStorage.removeItem(ACCESS_TOKEN_STORAGE_KEY);
}
