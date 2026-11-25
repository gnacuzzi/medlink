import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";

import { I18nProvider } from "@/src/components/i18n/i18n-provider";
import { CreateExamPage } from "@/src/features/exams/create-exam-page";
import { CreatePrescriptionPage } from "@/src/features/prescriptions/create-prescription-page";

const mocks = vi.hoisted(() => ({
  currentUser: { role: "MEDIC", links: { resource: "/api/medics/medic-id" } },
  params: new URLSearchParams(),
  router: { push: vi.fn() },
  getAppointment: vi.fn(),
  getCurrentMedic: vi.fn(),
  listMedicPatients: vi.fn(),
  createExam: vi.fn(),
  createPrescription: vi.fn(),
}));

vi.mock("next/navigation", () => ({
  useRouter: () => mocks.router,
  useSearchParams: () => mocks.params,
}));
vi.mock("@/src/components/auth/session-context", () => ({ useCurrentUser: () => mocks.currentUser }));
vi.mock("@/src/lib/api/resources", () => ({ getCurrentMedic: mocks.getCurrentMedic }));
vi.mock("@/src/lib/api/exams", () => ({ createExam: mocks.createExam }));
vi.mock("@/src/lib/api/prescriptions", () => ({
  getAppointment: mocks.getAppointment,
  getCurrentMedic: mocks.getCurrentMedic,
  listMedicPatients: mocks.listMedicPatients,
  createPrescription: mocks.createPrescription,
  uploadPrescriptionFile: vi.fn(),
}));

beforeEach(() => {
  vi.resetAllMocks();
  Object.defineProperty(window.navigator, "language", { configurable: true, value: "es-AR" });
  Object.defineProperty(window.navigator, "languages", { configurable: true, value: ["es-AR"] });
  mocks.params.set("appointmentId", "appointment-id");
  mocks.getCurrentMedic.mockResolvedValue({ id: "medic-id" });
  mocks.getAppointment.mockResolvedValue({
    id: "appointment-id",
    patientName: "Ada Lovelace",
    reason: "Control",
    appointmentAt: "2026-11-26T10:00:00",
    links: {
      self: "/api/appointments/appointment-id",
      patient: "/api/patients/patient-id",
    },
  });
});

describe("altas asociadas a un turno", () => {
  it.each([
    { name: "estudio", Page: CreateExamPage, create: mocks.createExam, route: "exams",
      fields: { "Tipo de estudio": "LAB", "Indicación clínica": "Hemograma" } },
    { name: "receta", Page: CreatePrescriptionPage, create: mocks.createPrescription, route: "prescriptions",
      fields: { "Frecuencia": "Una vez al día", "Descripción": "Paracetamol" } },
  ])("crea $name dejando que el servidor determine el paciente", async ({ name, Page, create, route, fields }) => {
    create.mockResolvedValue({ id: "created-id" });
    render(<I18nProvider><Page /></I18nProvider>);
    expect(await screen.findByText("Ada Lovelace")).toBeInTheDocument();
    for (const [label, value] of Object.entries(fields)) {
      await userEvent.type(screen.getByLabelText(label), value);
    }

    await userEvent.click(screen.getByRole("button", { name: `Crear ${name}` }));

    const payload = JSON.parse(JSON.stringify(create.mock.calls[0][0]));
    expect(payload.appointmentId).toBe("appointment-id");
    expect(payload).not.toHaveProperty("patientId");
    expect(mocks.router.push).toHaveBeenCalledWith(`/${route}/detail?id=created-id&created=1`);
  });
});
