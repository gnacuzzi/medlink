import { legacyAppBaseUrl } from "@/src/config/env";
import { clearAccessToken, clearRefreshToken } from "@/src/lib/auth/access-token";

function notifyLegacyLogout(): void {
  if (typeof window === "undefined") {
    return;
  }

  try {
    if (typeof navigator !== "undefined" && "sendBeacon" in navigator) {
      navigator.sendBeacon(`${legacyAppBaseUrl}/logout`, new Blob([], { type: "application/x-www-form-urlencoded" }));
      return;
    }
  } catch {
    // Fall through to fetch/form fallback.
  }

  try {
    void fetch(`${legacyAppBaseUrl}/logout`, {
      method: "POST",
      mode: "no-cors",
      credentials: "include",
    });
    return;
  } catch {
    // Fall through to form fallback.
  }

  if (typeof document === "undefined") {
    return;
  }

  const form = document.createElement("form");
  form.method = "POST";
  form.action = `${legacyAppBaseUrl}/logout`;
  form.style.display = "none";
  document.body.appendChild(form);
  form.submit();
  window.setTimeout(() => form.remove(), 0);
}

export function logout(): void {
  clearAccessToken();
  clearRefreshToken();
  notifyLegacyLogout();
}
