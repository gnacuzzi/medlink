import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";

import { I18nProvider } from "@/src/components/i18n/i18n-provider";
import { PatientsPage } from "@/src/features/patients/patients-page";

const mocks = vi.hoisted(() => ({
  searchParams: new URLSearchParams(),
  push: vi.fn(),
  getCurrentMedic: vi.fn(),
  apiFetchResponse: vi.fn(),
  currentUser: { id: "user-id", role: "MEDIC", links: { resource: "/api/medics/medic-id" } },
}));

vi.mock("next/navigation", () => ({
  usePathname: () => "/patients",
  useRouter: () => ({ push: mocks.push }),
  useSearchParams: () => mocks.searchParams,
}));

vi.mock("@/src/components/auth/session-context", () => ({
  useCurrentUser: () => mocks.currentUser,
}));

vi.mock("@/src/lib/api/resources", () => ({
  getCurrentMedic: mocks.getCurrentMedic,
}));

vi.mock("@/src/lib/api/http", () => ({
  apiFetchResponse: mocks.apiFetchResponse,
}));

const patient = {
  id: "patient-id",
  firstName: "Ana",
  lastName: "Pérez",
  links: { self: "/api/patients/patient-id" },
};

function respondWith(items: unknown[]) {
  mocks.apiFetchResponse.mockResolvedValue({
    data: items,
    headers: new Headers({ "X-Total-Count": String(items.length) }),
  });
}

function lastPushedUrl() {
  const lastCall = mocks.push.mock.calls.at(-1);
  if (!lastCall) {
    throw new Error("router.push was not called");
  }
  return new URL(lastCall[0], "http://localhost");
}

function renderPage() {
  return render(<I18nProvider><PatientsPage /></I18nProvider>);
}

beforeEach(() => {
  mocks.searchParams = new URLSearchParams();
  mocks.push.mockReset();
  mocks.getCurrentMedic.mockReset();
  mocks.apiFetchResponse.mockReset();
  mocks.getCurrentMedic.mockResolvedValue({ id: "medic-id" });
  Object.defineProperty(window.navigator, "language", { configurable: true, value: "es-AR" });
  Object.defineProperty(window.navigator, "languages", { configurable: true, value: ["es-AR"] });
});

describe("PatientsPage filters", () => {
  it("envía los filtros de la URL al listado de pacientes", async () => {
    mocks.searchParams = new URLSearchParams("view=ALL&name=ana&idNumber=301&affiliateNumber=AF1&coverageName=OSDE");
    respondWith([patient]);

    renderPage();

    expect(await screen.findByText("Ana Pérez")).toBeInTheDocument();
    const requestedUrl = new URL(mocks.apiFetchResponse.mock.calls[0][0], "http://localhost");
    expect(requestedUrl.pathname).toBe("/patients");
    expect(requestedUrl.searchParams.get("medicId")).toBeNull();
    expect(requestedUrl.searchParams.get("name")).toBe("ana");
    expect(requestedUrl.searchParams.get("idNumber")).toBe("301");
    expect(requestedUrl.searchParams.get("affiliateNumber")).toBe("AF1");
    expect(requestedUrl.searchParams.get("coverageName")).toBe("OSDE");
  });

  it("aplica los filtros en la vista de mis pacientes", async () => {
    mocks.searchParams = new URLSearchParams("name=ana");
    respondWith([patient]);

    renderPage();

    expect(await screen.findByText("Ana Pérez")).toBeInTheDocument();
    const requestedUrl = new URL(mocks.apiFetchResponse.mock.calls[0][0], "http://localhost");
    expect(requestedUrl.searchParams.get("medicId")).toBe("medic-id");
    expect(requestedUrl.searchParams.get("name")).toBe("ana");
  });

  it("lleva los filtros escritos a la URL y vuelve a la primera página", async () => {
    mocks.searchParams = new URLSearchParams("page=3");
    respondWith([patient]);

    renderPage();

    await userEvent.click(await screen.findByRole("button", { name: "Filtros" }));
    await userEvent.type(screen.getByLabelText("Nombre"), " ana ");
    await userEvent.type(screen.getByLabelText("Obra social"), "OSDE");
    await userEvent.click(screen.getByRole("button", { name: "Buscar" }));

    const pushedUrl = lastPushedUrl();
    expect(pushedUrl.pathname).toBe("/patients");
    expect(pushedUrl.searchParams.get("name")).toBe("ana");
    expect(pushedUrl.searchParams.get("coverageName")).toBe("OSDE");
    expect(pushedUrl.searchParams.has("idNumber")).toBe(false);
    expect(pushedUrl.searchParams.has("page")).toBe(false);
  });

  it("muestra un estado vacío propio cuando los filtros no encuentran pacientes", async () => {
    mocks.searchParams = new URLSearchParams("name=nadie");
    respondWith([]);

    renderPage();

    expect(await screen.findByText("No encontramos pacientes con esos filtros")).toBeInTheDocument();
    await userEvent.click(screen.getByRole("button", { name: "Limpiar filtros" }));

    const pushedUrl = lastPushedUrl();
    expect(pushedUrl.searchParams.has("name")).toBe(false);
  });

  it("oculta los filtros por defecto y los muestra al tocar el botón", async () => {
    respondWith([patient]);

    renderPage();

    const toggle = await screen.findByRole("button", { name: "Filtros" });
    expect(toggle).toHaveAttribute("aria-expanded", "false");
    expect(screen.queryByLabelText("Nombre")).not.toBeInTheDocument();

    await userEvent.click(toggle);

    expect(screen.getByLabelText("Nombre")).toBeInTheDocument();
    expect(screen.getByRole("button", { name: "Ocultar filtros" })).toHaveAttribute("aria-expanded", "true");

    await userEvent.click(screen.getByRole("button", { name: "Ocultar filtros" }));

    expect(screen.queryByLabelText("Nombre")).not.toBeInTheDocument();
  });

  it("abre los filtros cuando la URL ya trae filtros aplicados", async () => {
    mocks.searchParams = new URLSearchParams("name=ana&coverageName=OSDE");
    respondWith([patient]);

    renderPage();

    expect(await screen.findByLabelText("Nombre")).toHaveValue("ana");

    await userEvent.click(screen.getByRole("button", { name: "Ocultar filtros" }));

    expect(screen.getByRole("button", { name: "Filtros (2)" })).toBeInTheDocument();
  });
});
