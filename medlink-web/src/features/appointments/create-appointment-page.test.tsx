import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { expect, it, vi } from "vitest";

import { CreateAppointmentPage } from "@/src/features/appointments/create-appointment-page";

const fixtures = vi.hoisted(() => ({
  patient: { id: "patient-id", firstName: "Ana", lastName: "Pérez" },
  user: { role: "PATIENT", links: { resource: "/api/patients/patient-id" } },
  summary: {
    id: "medic-id",
    firstName: "Ada",
    lastName: "Lovelace",
    specialty: "Cardiología",
    licenseNumber: "MP12345",
    appointmentPrice: 18500.50,
    city: "Buenos Aires",
    country: "Argentina",
    links: { self: "/api/medics/medic-id" },
  },
  translate: (key: string) => key,
}));

vi.mock("next/navigation", () => ({
  useRouter: () => ({ push: vi.fn() }),
  usePathname: () => "/appointments/create/",
  useSearchParams: () => new URLSearchParams(),
}));
vi.mock("@/src/components/auth/session-context", () => ({ useCurrentUser: () => fixtures.user }));
vi.mock("@/src/components/i18n/i18n-provider", () => ({
  useI18n: () => ({ locale: "es", t: fixtures.translate }),
}));
vi.mock("@/src/lib/api/resources", () => ({ getCurrentPatient: async () => fixtures.patient }));
vi.mock("@/src/lib/api/appointments", () => ({
  getMedic: async (href: string) => {
    if (href !== fixtures.summary.links.self) throw new Error("Unknown medic");
    return { ...fixtures.summary, acceptedCoverageNames: ["OSDE"] };
  },
  listAppointmentAvailability: async () => [],
}));
vi.mock("@/src/lib/api/medics", () => ({
  listMedics: async () => ({
    items: [fixtures.summary], totalCount: 1, page: 1, pageSize: 10, totalPages: 1,
    hasPrevious: false, hasNext: false,
  }),
}));
vi.mock("@/src/lib/api/schedules", () => ({ listSchedules: async () => [] }));

it("muestra el precio y las coberturas del médico seleccionado antes de reservar", async () => {
  render(<CreateAppointmentPage />);

  await userEvent.click(await screen.findByRole("button", { name: "appointmentForm.select" }));

  expect(await screen.findByText("OSDE")).toBeInTheDocument();
  expect(screen.getByText(/ARS.*18\.500,50/)).toBeInTheDocument();
  expect(screen.getByText("appointmentForm.summaryTitle")).toBeInTheDocument();
});
