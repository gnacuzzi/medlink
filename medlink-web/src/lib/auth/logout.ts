import { clearAccessToken, clearRefreshToken } from "@/src/lib/auth/access-token";

// Con la API stateless (JWT + refresh) el logout es puramente client-side:
// se descartan los tokens. Ya no existe la sesión del MVC legacy.
export function logout(): void {
  clearAccessToken();
  clearRefreshToken();
}
