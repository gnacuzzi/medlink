import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";

import { MedicsPage } from "@/src/features/medics/medics-page";
import type { PaginatedCollection } from "@/src/lib/api/medics";
import type { MedicSummary } from "@/src/types/medic";

const mocks = vi.hoisted(() => ({
  searchParams: new URLSearchParams(),
  push: vi.fn(),
  listMedics: vi.fn(),
  getCurrentPatient: vi.fn(),
  currentUser: {
    id: "user-id",
    role: "PATIENT" as "PATIENT" | "MEDIC",
    links: { resource: "/api/patients/patient-id" },
  },
}));

vi.mock("next/navigation", () => ({
  usePathname: () => "/medics",
  useRouter: () => ({ push: mocks.push }),
  useSearchParams: () => mocks.searchParams,
}));
vi.mock("next/link", () => ({
  default: ({ children, href }: { children: React.ReactNode; href: string }) => <a href={href}>{children}</a>,
}));
vi.mock("@/src/components/i18n/i18n-provider", () => {
  const t = (key: string, params?: Record<string, string | number>) =>
    params ? `${key} ${JSON.stringify(params)}` : key;
  return { useI18n: () => ({ t, locale: "es" }) };
});
vi.mock("@/src/components/auth/session-context", () => ({
  useCurrentUser: () => mocks.currentUser,
}));
vi.mock("@/src/lib/api/medics", () => ({
  listMedics: mocks.listMedics,
}));
vi.mock("@/src/lib/api/resources", () => ({
  getCurrentPatient: mocks.getCurrentPatient,
}));

const medic = {
  id: "medic-id",
  firstName: "Gregory",
  lastName: "House",
  specialty: "Diagnóstico",
  licenseNumber: "MN-1",
  city: "CABA",
  name: "Consultorio",
} as MedicSummary;

function collection(items: MedicSummary[], overrides: Partial<PaginatedCollection<MedicSummary>> = {}) {
  return {
    items,
    totalCount: items.length,
    page: 1,
    pageSize: 10,
    totalPages: items.length === 0 ? 0 : 1,
    hasPrevious: false,
    hasNext: false,
    ...overrides,
  };
}

function lastPushedUrl() {
  const lastCall = mocks.push.mock.calls.at(-1);
  if (!lastCall) {
    throw new Error("router.push was not called");
  }
  return new URL(lastCall[0], "http://localhost");
}

beforeEach(() => {
  mocks.searchParams = new URLSearchParams();
  mocks.currentUser.role = "PATIENT";
  mocks.push.mockReset();
  mocks.listMedics.mockReset();
  mocks.getCurrentPatient.mockReset();
  mocks.getCurrentPatient.mockResolvedValue({ id: "patient-id" });
});

describe("MedicsPage", () => {
  it("pide la página, el tamaño y la especialidad que trae la URL", async () => {
    mocks.searchParams = new URLSearchParams("view=ALL&specialty=Cardio&page=3&pageSize=20");
    mocks.listMedics.mockResolvedValue(collection([medic], { page: 3, totalCount: 41, totalPages: 3, hasPrevious: true }));

    render(<MedicsPage />);

    expect(await screen.findByText("Gregory House")).toBeInTheDocument();
    expect(mocks.listMedics).toHaveBeenCalledWith({ patientId: undefined, specialty: "Cardio", page: 3, pageSize: 20 });
    expect(screen.getByLabelText("common.itemsPerPage")).toHaveValue("20");
    expect(screen.getByText('medicsPage.pageIndicator {"page":3,"total":3}')).toBeInTheDocument();
  });

  it("limita la vista de mis médicos al paciente en sesión", async () => {
    mocks.listMedics.mockResolvedValue(collection([medic]));

    render(<MedicsPage />);

    expect(await screen.findByText("Gregory House")).toBeInTheDocument();
    expect(mocks.listMedics).toHaveBeenCalledWith(expect.objectContaining({ patientId: "patient-id", page: 1, pageSize: 10 }));
    expect(screen.getByText("medicsPage.resultSingular")).toBeInTheDocument();
  });

  it("avanza de página conservando los filtros de la URL", async () => {
    mocks.searchParams = new URLSearchParams("view=ALL&specialty=Cardio");
    mocks.listMedics.mockResolvedValue(collection([medic], { totalCount: 25, totalPages: 3, hasNext: true }));

    render(<MedicsPage />);
    await userEvent.click(await screen.findByRole("button", { name: "medicsPage.next" }));

    const pushedUrl = lastPushedUrl();
    expect(pushedUrl.pathname).toBe("/medics");
    expect(pushedUrl.searchParams.get("page")).toBe("2");
    expect(pushedUrl.searchParams.get("specialty")).toBe("Cardio");
    expect(pushedUrl.searchParams.get("view")).toBe("ALL");
    expect(screen.getByRole("button", { name: "medicsPage.previous" })).toBeDisabled();
  });

  it("vuelve a la primera página al cambiar el tamaño o la especialidad", async () => {
    mocks.searchParams = new URLSearchParams("view=ALL&page=2");
    mocks.listMedics.mockResolvedValue(collection([medic], { page: 2, totalCount: 25, totalPages: 3, hasPrevious: true, hasNext: true }));

    render(<MedicsPage />);
    await userEvent.selectOptions(await screen.findByLabelText("common.itemsPerPage"), "50");

    expect(lastPushedUrl().searchParams.get("pageSize")).toBe("50");
    expect(lastPushedUrl().searchParams.has("page")).toBe(false);

    await userEvent.type(screen.getByPlaceholderText("medicsPage.specialtyPlaceholder"), "  Pediatría ");
    await userEvent.click(screen.getByRole("button", { name: "medicsPage.search" }));

    expect(lastPushedUrl().searchParams.get("specialty")).toBe("Pediatría");
    expect(lastPushedUrl().searchParams.has("page")).toBe(false);
  });

  it("muestra un estado de carga hasta recibir el listado", async () => {
    mocks.listMedics.mockReturnValue(new Promise(() => {}));

    render(<MedicsPage />);

    expect(await screen.findByText("medicsPage.loading")).toBeInTheDocument();
  });

  it("muestra un vacío propio de los filtros y permite limpiarlos", async () => {
    mocks.searchParams = new URLSearchParams("view=ALL&specialty=Inexistente");
    mocks.listMedics.mockResolvedValue(collection([]));

    render(<MedicsPage />);

    expect(await screen.findByText("medicsPage.emptyFilteredTitle")).toBeInTheDocument();
    await userEvent.click(screen.getByRole("button", { name: "medicsPage.emptyAction" }));

    expect(lastPushedUrl().searchParams.has("specialty")).toBe(false);
  });

  it("invita a ver todos los médicos cuando el paciente todavía no tiene propios", async () => {
    mocks.listMedics.mockResolvedValue(collection([]));

    render(<MedicsPage />);

    expect(await screen.findByText("medicsPage.emptyMineTitle")).toBeInTheDocument();
    await userEvent.click(screen.getByRole("button", { name: "medicsPage.showAllAction" }));

    expect(lastPushedUrl().searchParams.get("view")).toBe("ALL");
  });

  it("muestra un error si no puede cargar el listado", async () => {
    mocks.listMedics.mockRejectedValue(new Error("network"));

    render(<MedicsPage />);

    expect(await screen.findByText("medicsPage.unavailable")).toBeInTheDocument();
    expect(screen.getByText("medicsPage.unavailableDescription")).toBeInTheDocument();
  });

  it("no lista médicos a otro médico", async () => {
    mocks.currentUser.role = "MEDIC";

    render(<MedicsPage />);

    expect(await screen.findByText("medicsPage.forbidden")).toBeInTheDocument();
    expect(mocks.listMedics).not.toHaveBeenCalled();
  });
});
