import { render, screen, waitFor } from "@testing-library/react";
import { beforeEach, describe, expect, it, vi } from "vitest";

import { MedicDetailPage } from "@/src/features/medics/medic-detail-page";
import { MedicsPage } from "@/src/features/medics/medics-page";
import { ApiError } from "@/src/lib/api/http";

const mocks = vi.hoisted(() => ({
  getCurrentPatient: vi.fn(),
  getMedic: vi.fn(),
  listAppointments: vi.fn(),
  listExams: vi.fn(),
  listMedics: vi.fn(),
  listPrescriptions: vi.fn(),
  translate: (key: string) => key,
  currentUser: {
    id: "user-id",
    role: "PATIENT",
    firstName: "Patient",
    lastName: "Test",
    email: "patient@example.com",
    links: { self: "/api/me", resource: "/api/patients/patient-id" },
  },
}));

vi.mock("next/navigation", () => ({
  usePathname: () => "/medics",
  useRouter: () => ({ push: vi.fn() }),
  useSearchParams: () => new URLSearchParams("view=ALL"),
}));

vi.mock("@/src/components/auth/session-context", () => ({
  useCurrentUser: () => mocks.currentUser,
}));

vi.mock("@/src/components/i18n/i18n-provider", () => ({
  useI18n: () => ({ locale: "es", t: mocks.translate }),
}));

vi.mock("@/src/lib/api/resources", () => ({
  getCurrentPatient: mocks.getCurrentPatient,
}));

vi.mock("@/src/lib/api/medics", () => ({
  listMedics: mocks.listMedics,
}));

vi.mock("@/src/lib/api/appointments", () => ({
  listAppointments: mocks.listAppointments,
}));

vi.mock("@/src/lib/api/exams", () => ({
  listExams: mocks.listExams,
}));

vi.mock("@/src/lib/api/prescriptions", () => ({
  getMedic: mocks.getMedic,
  listPrescriptions: mocks.listPrescriptions,
}));

const medic = {
  id: "medic-id",
  firstName: "Ada",
  lastName: "Lovelace",
  email: "ada@example.com",
  mobile: "123",
  licenseNumber: "MN-42",
  specialty: "Cardiology",
  name: "Office",
  address: "Main 1",
  city: "Buenos Aires",
  postalCode: "1000",
  country: "Argentina",
  appointmentDurationMinutes: 30,
  appointmentPrice: "100",
  acceptedCoverageNames: ["OSDE", "Swiss Medical"],
  links: {
    self: "/api/medics/medic-id",
    appointments: "/api/appointments?medicId=medic-id",
    exams: "/api/exams?medicId=medic-id",
  },
};

const emptyPage = {
  items: [],
  totalCount: 0,
  page: 1,
  pageSize: 5,
  totalPages: 0,
  hasPrevious: false,
  hasNext: false,
};

beforeEach(() => {
  [
    mocks.getCurrentPatient,
    mocks.getMedic,
    mocks.listAppointments,
    mocks.listExams,
    mocks.listMedics,
    mocks.listPrescriptions,
  ].forEach((mock) => mock.mockReset());
  mocks.currentUser.role = "PATIENT";
  mocks.currentUser.links.resource = "/api/patients/patient-id";
  mocks.getCurrentPatient.mockResolvedValue({ id: "patient-id" });
  mocks.getMedic.mockResolvedValue(medic);
  mocks.listAppointments.mockResolvedValue(emptyPage);
  mocks.listExams.mockResolvedValue(emptyPage);
  mocks.listMedics.mockResolvedValue({ ...emptyPage, items: [medic], totalCount: 1, pageSize: 10, totalPages: 1 });
  mocks.listPrescriptions.mockResolvedValue(emptyPage);
});

describe("doctor list to detail flow", () => {
  it("links with the doctor resource UUID and loads the patient-scoped detail", async () => {
    mocks.listAppointments.mockResolvedValueOnce({
      ...emptyPage,
      items: [{ id: "appointment-id", appointmentAt: "2026-12-01T10:00:00", status: "SCHEDULED" }],
      totalCount: 1,
      totalPages: 1,
    });

    const list = render(<MedicsPage />);

    const detailLink = await screen.findByRole("link", { name: "medicsPage.viewDetails" });
    expect(screen.getByText("medicsPage.resultSingular")).toBeInTheDocument();
    expect(detailLink).toHaveAttribute("href", "/medics/detail?id=medic-id");

    list.unmount();
    render(<MedicDetailPage medicId="medic-id" />);

    expect(await screen.findByText("Ada Lovelace")).toBeInTheDocument();
    expect(screen.getByText("medicDetail.officeName")).toBeInTheDocument();
    expect(screen.getByText("Office")).toBeInTheDocument();
    expect(screen.getByText("OSDE, Swiss Medical")).toBeInTheDocument();
    expect(screen.getByText(/ARS/)).toBeInTheDocument();
    expect(screen.getByText("medicDetail.emptyExamsForPatient")).toBeInTheDocument();
    expect(screen.getByText("appointmentStatus.scheduled")).toBeInTheDocument();
    await waitFor(() => {
      expect(mocks.getMedic).toHaveBeenCalledWith("medic-id");
      expect(mocks.listAppointments).toHaveBeenCalledWith({
        medicId: "medic-id",
        patientId: "patient-id",
        status: "SCHEDULED",
        page: 1,
        pageSize: 5,
      }, medic.links.appointments);
    });
  });

  it.each([null, "", "   ", medic.firstName])("hides an empty or default office name (%j)", async (name) => {
    mocks.getMedic.mockResolvedValueOnce({ ...medic, name });

    render(<MedicDetailPage medicId="medic-id" />);

    expect(await screen.findByText("Main 1")).toBeInTheDocument();
    expect(screen.queryByText("medicDetail.officeName")).not.toBeInTheDocument();
  });

  it("keeps the doctor visible when a related collection fails", async () => {
    mocks.listExams.mockRejectedValueOnce(new ApiError("failed", 500, null));

    render(<MedicDetailPage medicId="medic-id" />);

    expect(await screen.findByText("Ada Lovelace")).toBeInTheDocument();
    expect(await screen.findByText("medicDetail.examsUnavailable")).toBeInTheDocument();
    expect(screen.getByText("medicDetail.emptyPrescriptions")).toBeInTheDocument();
  });

  it("allows a doctor to open their own detail without patient-scoping the collections", async () => {
    mocks.currentUser.role = "MEDIC";
    mocks.currentUser.links.resource = "/api/medics/medic-id";

    render(<MedicDetailPage medicId="medic-id" />);

    expect(await screen.findByText("Ada Lovelace")).toBeInTheDocument();
    expect(mocks.getCurrentPatient).not.toHaveBeenCalled();
    expect(mocks.listExams).toHaveBeenCalledWith(
      { medicId: "medic-id", patientId: undefined, page: 1, pageSize: 5 },
      medic.links.exams,
    );
    expect(screen.queryByRole("link", { name: "medicDetail.newAppointment" })).not.toBeInTheDocument();
    expect(screen.getByText("medicDetail.emptyExams")).toBeInTheDocument();
  });

  it.each([
    [401, "medicDetail.unauthorized"],
    [403, "medicDetail.forbidden"],
    [404, "medicDetail.notFound"],
  ])("shows the specific message for an API %i", async (status, message) => {
    mocks.getMedic.mockRejectedValueOnce(new ApiError("failed", status, null));

    render(<MedicDetailPage medicId="medic-id" />);

    expect(await screen.findByText(message)).toBeInTheDocument();
  });
});
