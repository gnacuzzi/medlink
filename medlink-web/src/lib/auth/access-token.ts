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

const REFRESH_TOKEN_STORAGE_KEY = "medlink.refreshToken";

let inMemoryRefreshToken: string | null = null;

export function getRefreshToken(): string | null {
  if (inMemoryRefreshToken) {
    return inMemoryRefreshToken;
  }

  if (!canUseBrowserStorage()) {
    return null;
  }

  inMemoryRefreshToken = window.localStorage.getItem(REFRESH_TOKEN_STORAGE_KEY);
  return inMemoryRefreshToken;
}

export function setRefreshToken(refreshToken: string): void {
  inMemoryRefreshToken = refreshToken;

  if (!canUseBrowserStorage()) {
    return;
  }

  window.localStorage.setItem(REFRESH_TOKEN_STORAGE_KEY, refreshToken);
}

export function clearRefreshToken(): void {
  inMemoryRefreshToken = null;

  if (!canUseBrowserStorage()) {
    return;
  }

  window.localStorage.removeItem(REFRESH_TOKEN_STORAGE_KEY);
}

export function saveSessionTokens(accessToken: string, refreshToken?: string): void {
  setAccessToken(accessToken);
  if (refreshToken) {
    setRefreshToken(refreshToken);
  } else {
    clearRefreshToken();
  }
}
