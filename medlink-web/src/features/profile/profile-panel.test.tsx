import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";

import { I18nProvider } from "@/src/components/i18n/i18n-provider";
import { ProfilePanel } from "@/src/features/profile/profile-panel";

const mocks = vi.hoisted(() => ({
  getCurrentMedic: vi.fn(),
  updateCurrentMedic: vi.fn(),
  currentUser: {
    id: "user-id",
    role: "MEDIC",
    firstName: "Ada",
    lastName: "Lovelace",
    email: "ada@example.com",
    links: { self: "/api/me", resource: "/api/medics/medic-id" },
  },
}));

vi.mock("@/src/components/auth/session-context", () => ({
  useCurrentUser: () => mocks.currentUser,
}));

vi.mock("@/src/lib/api/resources", async (importOriginal) => {
  const original = await importOriginal<typeof import("@/src/lib/api/resources")>();
  return {
    ...original,
    getCurrentMedic: mocks.getCurrentMedic,
    updateCurrentMedic: mocks.updateCurrentMedic,
  };
});

const medic = {
  id: "medic-id",
  etag: '"profile-version"',
  firstName: "Ada",
  lastName: "Lovelace",
  email: "ada@example.com",
  mobile: "123456789",
  specialty: "Cardiología",
  licenseNumber: "MN-42",
  name: "Consultorio Ada",
  address: "Av. Siempre Viva 123",
  city: "Buenos Aires",
  postalCode: "1000",
  country: "Argentina",
  appointmentDurationMinutes: 45,
  appointmentPrice: null,
  links: { self: "/api/medics/medic-id" },
};

beforeEach(() => {
  mocks.getCurrentMedic.mockReset();
  mocks.updateCurrentMedic.mockReset();
  mocks.getCurrentMedic.mockResolvedValue(medic);
  mocks.updateCurrentMedic.mockImplementation(async (_href, payload) => ({ ...medic, ...payload }));
  Object.defineProperty(window.navigator, "language", { configurable: true, value: "es-AR" });
  Object.defineProperty(window.navigator, "languages", { configurable: true, value: ["es-AR"] });
});

describe("ProfilePanel appointment duration", () => {
  it("conserva la duración actual y permite reemplazarla por una recomendada", async () => {
    render(<I18nProvider><ProfilePanel /></I18nProvider>);

    const durationInput = await screen.findByRole("spinbutton", { name: "Duración de turno" });
    expect(durationInput).toHaveValue(45);
    expect(screen.getByRole("button", { name: "45 min" })).toHaveAttribute("aria-pressed", "true");

    await userEvent.click(screen.getByRole("button", { name: "1 h" }));
    await userEvent.click(screen.getByRole("button", { name: "Guardar cambios" }));

    await waitFor(() => {
      expect(mocks.updateCurrentMedic).toHaveBeenCalledWith(
        "/api/medics/medic-id",
        expect.objectContaining({ appointmentDurationMinutes: 60 }),
        medic.etag,
      );
    });
  });
});

describe("ProfilePanel consultation details", () => {
  it("edita el importe y permite quitar todas las obras sociales", async () => {
    mocks.getCurrentMedic.mockResolvedValue({ ...medic, appointmentPrice: 1234.50, acceptedCoverageNames: ["OSDE"] });
    render(<I18nProvider><ProfilePanel /></I18nProvider>);

    const price = await screen.findByRole("textbox", { name: /Precio de consulta en ARS/ });
    const coverages = screen.getByRole("textbox", { name: /Obras sociales aceptadas/ });
    expect(price).toHaveValue("1234.5");
    expect(coverages).toHaveValue("OSDE");

    await userEvent.clear(price);
    await userEvent.type(price, "18000,25");
    await userEvent.clear(coverages);
    await userEvent.click(screen.getByRole("button", { name: "Guardar cambios" }));

    expect(await screen.findByText("Perfil actualizado correctamente.")).toBeInTheDocument();
    expect(price).toHaveValue("18000.25");
    expect(coverages).toHaveValue("");
    expect(mocks.updateCurrentMedic).toHaveBeenCalledWith(
      "/api/medics/medic-id",
      expect.objectContaining({ appointmentPrice: 18000.25, acceptedCoverageNames: [] }),
      medic.etag,
    );
  });
});
