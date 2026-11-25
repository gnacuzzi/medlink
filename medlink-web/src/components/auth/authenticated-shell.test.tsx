import { act, cleanup, render, screen } from "@testing-library/react";
import { afterEach, expect, it, vi } from "vitest";

import { AuthenticatedShell } from "@/src/components/auth/authenticated-shell";
import { apiFetch } from "@/src/lib/api/http";
import { setAccessToken, setRefreshToken } from "@/src/lib/auth/access-token";
import { logout } from "@/src/lib/auth/logout";

const { router } = vi.hoisted(() => ({ router: { replace: vi.fn() } }));

vi.mock("next/navigation", () => ({
  usePathname: () => "/dashboard",
  useRouter: () => router,
}));
vi.mock("next/image", () => ({ default: () => null }));
vi.mock("@/src/components/i18n/i18n-provider", () => {
  const t = (key: string) => key;
  return { useI18n: () => ({ t }) };
});
vi.mock("@/src/lib/api/auth", () => ({
  getCurrentUser: async () => ({
    id: "patient-id",
    role: "PATIENT",
    firstName: "Ada",
    lastName: "Lovelace",
    links: { resource: "/api/patients/patient-id" },
  }),
}));

afterEach(() => {
  cleanup();
  vi.unstubAllGlobals();
  logout();
  router.replace.mockClear();
});

it("vuelve al login si el servidor rechaza la renovación desde una pantalla protegida", async () => {
  setAccessToken("token-vencido");
  setRefreshToken("refresh-rechazado");
  vi.stubGlobal("fetch", vi.fn().mockImplementation(async () => new Response(null, { status: 401 })));
  render(<AuthenticatedShell>Contenido protegido</AuthenticatedShell>);
  await screen.findByText("Contenido protegido");

  await act(async () => {
    await expect(apiFetch("/exams/123")).rejects.toMatchObject({ status: 401 });
  });

  expect(router.replace).toHaveBeenCalledWith("/login");
  expect(screen.queryByText("Contenido protegido")).not.toBeInTheDocument();
});
