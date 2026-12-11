import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";

import { I18nProvider } from "@/src/components/i18n/i18n-provider";
import { ProfilePanel } from "@/src/features/profile/profile-panel";

const mocks = vi.hoisted(() => ({
  getCurrentMedic: vi.fn(),
  getCurrentPatient: vi.fn(),
  updateCurrentMedic: vi.fn(),
  updateCurrentPatient: vi.fn(),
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
    getCurrentPatient: mocks.getCurrentPatient,
    updateCurrentMedic: mocks.updateCurrentMedic,
    updateCurrentPatient: mocks.updateCurrentPatient,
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
  mocks.currentUser.role = "MEDIC";
  mocks.currentUser.links.resource = "/api/medics/medic-id";
  mocks.getCurrentMedic.mockReset();
  mocks.getCurrentPatient.mockReset();
  mocks.updateCurrentMedic.mockReset();
  mocks.updateCurrentPatient.mockReset();
  mocks.getCurrentMedic.mockResolvedValue(medic);
  mocks.updateCurrentMedic.mockImplementation(async (_href, payload) => ({ ...medic, ...payload }));
  Object.defineProperty(window.navigator, "language", { configurable: true, value: "es-AR" });
  Object.defineProperty(window.navigator, "languages", { configurable: true, value: ["es-AR"] });
});

it("only submits changes to the patient profile and allows retry after an error", async () => {
  const patient = {
    id: "patient-id", firstName: "Rosa", lastName: "Paz", email: "rosa@example.com", mobile: "123456789",
    idNumber: "12345678", dateOfBirth: "1990-01-01", age: 36,
    coverageName: "OSDE", coveragePlan: "210", affiliateNumber: "1234", etag: '"patient-version"',
    links: { self: "/api/patients/patient-id" },
  };
  mocks.currentUser.role = "PATIENT";
  mocks.currentUser.links.resource = patient.links.self;
  mocks.getCurrentPatient.mockResolvedValue(patient);
  mocks.updateCurrentPatient.mockRejectedValueOnce(new Error("save failed"))
    .mockResolvedValueOnce({ ...patient, firstName: "Rosalía" });
  const user = userEvent.setup();
  render(<I18nProvider><ProfilePanel /></I18nProvider>);

  const save = await screen.findByRole<HTMLButtonElement>("button", { name: "Guardar cambios" });
  const firstName = screen.getByRole("textbox", { name: "Nombre" });
  expect(save).toBeDisabled();
  fireEvent.submit(save.form!);
  expect(mocks.updateCurrentPatient).not.toHaveBeenCalled();

  await user.type(firstName, "lía");
  expect(save).toBeEnabled();
  await user.click(save);
  await waitFor(() => expect(save).toBeEnabled());
  expect(firstName).toHaveValue("Rosalía");
  await user.click(save);

  expect(await screen.findByText("Perfil actualizado correctamente.")).toBeInTheDocument();
  expect(save).toBeDisabled();
  expect(mocks.updateCurrentPatient).toHaveBeenCalledTimes(2);
  expect(mocks.updateCurrentPatient).toHaveBeenLastCalledWith(
    patient.links.self, expect.objectContaining({ firstName: "Rosalía" }), patient.etag,
  );
});

describe("ProfilePanel appointment duration", () => {
  it("conserva la duración actual y permite reemplazarla por una recomendada", async () => {
    render(<I18nProvider><ProfilePanel /></I18nProvider>);

    const durationInput = await screen.findByRole("spinbutton", { name: "Duración de turno" });
    const save = screen.getByRole("button", { name: "Guardar cambios" });
    expect(durationInput).toHaveValue(45);
    expect(screen.getByRole("button", { name: "45 min" })).toHaveAttribute("aria-pressed", "true");
    expect(save).toBeDisabled();

    await userEvent.click(screen.getByRole("button", { name: "1 h" }));
    expect(save).toBeEnabled();
    await userEvent.click(screen.getByRole("button", { name: "45 min" }));
    expect(save).toBeDisabled();
    await userEvent.click(screen.getByRole("button", { name: "1 h" }));
    await userEvent.click(save);

    await waitFor(() => {
      expect(mocks.updateCurrentMedic).toHaveBeenCalledWith(
        "/api/medics/medic-id",
        expect.objectContaining({ appointmentDurationMinutes: 60 }),
        medic.etag,
      );
    });
    expect(save).toBeDisabled();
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

    const save = screen.getByRole("button", { name: "Guardar cambios" });
    expect(save).toBeDisabled();
    await userEvent.clear(coverages);
    expect(save).toBeEnabled();
    await userEvent.clear(price);
    await userEvent.type(price, "18000,25");
    await userEvent.click(save);

    expect(await screen.findByText("Perfil actualizado correctamente.")).toBeInTheDocument();
    expect(price).toHaveValue("18000.25");
    expect(coverages).toHaveValue("");
    expect(save).toBeDisabled();
    expect(mocks.updateCurrentMedic).toHaveBeenCalledWith(
      "/api/medics/medic-id",
      expect.objectContaining({ appointmentPrice: 18000.25, acceptedCoverageNames: [] }),
      medic.etag,
    );
  });
});
