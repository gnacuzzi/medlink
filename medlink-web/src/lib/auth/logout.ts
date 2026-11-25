import { clearAccessToken, clearRefreshToken } from "@/src/lib/auth/access-token";

const listeners = new Set<() => void>();

export function onLogout(listener: () => void): () => void {
  listeners.add(listener);
  return () => {
    listeners.delete(listener);
  };
}

// Con la API stateless (JWT + refresh) el logout es puramente client-side:
// se descartan los tokens. Ya no existe la sesión del MVC legacy.
export function logout(): void {
  clearAccessToken();
  clearRefreshToken();
  listeners.forEach((listener) => listener());
}
