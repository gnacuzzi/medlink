import { act, cleanup, render, screen } from "@testing-library/react";
import { afterEach, describe, expect, it, vi } from "vitest";

import { AuthenticatedShell } from "@/src/components/auth/authenticated-shell";
import { apiFetch } from "@/src/lib/api/http";
import { setAccessToken, setRefreshToken } from "@/src/lib/auth/access-token";
import { logout } from "@/src/lib/auth/logout";

const mocks = vi.hoisted(() => ({
  router: { replace: vi.fn() },
  getCurrentUser: vi.fn(),
}));

vi.mock("next/navigation", () => ({
  usePathname: () => "/dashboard",
  useRouter: () => mocks.router,
}));
vi.mock("next/image", () => ({ default: () => null }));
vi.mock("@/src/components/i18n/i18n-provider", () => {
  const t = (key: string) => key;
  return { useI18n: () => ({ t }) };
});
vi.mock("@/src/lib/api/auth", () => ({
  getCurrentUser: mocks.getCurrentUser,
}));

function userWithRole(role: "MEDIC" | "PATIENT") {
  return {
    id: `${role.toLowerCase()}-id`,
    role,
    firstName: "Ada",
    lastName: "Lovelace",
    email: "ada@example.com",
    links: { resource: `/api/${role === "MEDIC" ? "medics" : "patients"}/resource-id` },
  };
}

function navigationLinks() {
  return screen.getAllByRole("link").map((link) => link.textContent);
}

afterEach(() => {
  cleanup();
  vi.unstubAllGlobals();
  logout();
  mocks.router.replace.mockClear();
  mocks.getCurrentUser.mockReset();
});

it("vuelve al login si el servidor rechaza la renovación desde una pantalla protegida", async () => {
  mocks.getCurrentUser.mockResolvedValue(userWithRole("PATIENT"));
  setAccessToken("token-vencido");
  setRefreshToken("refresh-rechazado");
  vi.stubGlobal("fetch", vi.fn().mockImplementation(async () => new Response(null, { status: 401 })));
  render(<AuthenticatedShell>Contenido protegido</AuthenticatedShell>);
  await screen.findByText("Contenido protegido");

  await act(async () => {
    await expect(apiFetch("/exams/123")).rejects.toMatchObject({ status: 401 });
  });

  expect(mocks.router.replace).toHaveBeenCalledWith("/login");
  expect(screen.queryByText("Contenido protegido")).not.toBeInTheDocument();
});

describe("rutas protegidas", () => {
  it("redirige al login sin mostrar la pantalla cuando no hay sesión", async () => {
    render(<AuthenticatedShell>Contenido protegido</AuthenticatedShell>);

    await act(async () => {});

    expect(mocks.router.replace).toHaveBeenCalledWith("/login");
    expect(screen.queryByText("Contenido protegido")).not.toBeInTheDocument();
  });

  it("muestra un estado de carga mientras reconstruye la sesión", async () => {
    setAccessToken("token");
    mocks.getCurrentUser.mockReturnValue(new Promise(() => {}));

    render(<AuthenticatedShell>Contenido protegido</AuthenticatedShell>);

    expect(screen.getByText("shell.rebuildingSession")).toBeInTheDocument();
    expect(screen.queryByText("Contenido protegido")).not.toBeInTheDocument();
  });

  it("muestra un error global y permite volver al login si no puede leer la sesión", async () => {
    setAccessToken("token");
    mocks.getCurrentUser.mockRejectedValue(new Error("network"));

    render(<AuthenticatedShell>Contenido protegido</AuthenticatedShell>);

    expect(await screen.findByText("shell.sessionUnavailable")).toBeInTheDocument();
    expect(screen.queryByText("Contenido protegido")).not.toBeInTheDocument();

    await act(async () => {
      screen.getByRole("button", { name: "common.backToLogin" }).click();
    });

    expect(mocks.router.replace).toHaveBeenCalledWith("/login");
  });

  it("ofrece al médico pacientes y horarios, pero no el buscador de médicos", async () => {
    setAccessToken("token");
    mocks.getCurrentUser.mockResolvedValue(userWithRole("MEDIC"));

    render(<AuthenticatedShell>Contenido protegido</AuthenticatedShell>);

    expect(await screen.findByText("Contenido protegido")).toBeInTheDocument();
    expect(navigationLinks()).toEqual(expect.arrayContaining(["common.patients", "common.schedules"]));
    expect(navigationLinks()).not.toContain("common.medics");
  });

  it("ofrece al paciente el buscador de médicos, pero no pacientes ni horarios", async () => {
    setAccessToken("token");
    mocks.getCurrentUser.mockResolvedValue(userWithRole("PATIENT"));

    render(<AuthenticatedShell>Contenido protegido</AuthenticatedShell>);

    expect(await screen.findByText("Contenido protegido")).toBeInTheDocument();
    expect(navigationLinks()).toContain("common.medics");
    expect(navigationLinks()).not.toContain("common.patients");
    expect(navigationLinks()).not.toContain("common.schedules");
  });
});
