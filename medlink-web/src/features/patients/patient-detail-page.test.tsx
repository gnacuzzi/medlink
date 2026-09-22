import { render, screen } from "@testing-library/react";
import { beforeEach, describe, expect, it, vi } from "vitest";

import { PatientDetailPage } from "@/src/features/patients/patient-detail-page";

const mocks = vi.hoisted(() => ({
  getPatient: vi.fn(),
  listAppointments: vi.fn(),
  listExams: vi.fn(),
  listPrescriptions: vi.fn(),
}));

vi.mock("@/src/components/auth/session-context", () => ({
  useCurrentUser: () => ({
    id: "medic-user-id",
    role: "MEDIC",
    links: { self: "/api/me", resource: "/api/medics/medic-id" },
  }),
}));

vi.mock("@/src/components/i18n/i18n-provider", () => ({
  useI18n: () => ({ locale: "es", t: (key: string) => key }),
}));

vi.mock("@/src/lib/api/appointments", () => ({ listAppointments: mocks.listAppointments }));
vi.mock("@/src/lib/api/exams", () => ({ listExams: mocks.listExams }));
vi.mock("@/src/lib/api/prescriptions", () => ({
  getPatient: mocks.getPatient,
  listPrescriptions: mocks.listPrescriptions,
}));

const coveragePayload = '<img src=x onerror="window.__xss=1">';
const planPayload = "<script>window.__xss=2</script>";
const examPayload = '<svg onload="window.__xss=3"></svg>';
const prescriptionPayload = '<a href="javascript:window.__xss=4">open</a>';
const reasonPayload = '<iframe srcdoc="<script>window.__xss=5</script>"></iframe>';

const page = <T,>(items: T[]) => ({
  items,
  totalCount: items.length,
  page: 1,
  pageSize: 5,
  totalPages: items.length ? 1 : 0,
  hasPrevious: false,
  hasNext: false,
});

beforeEach(() => {
  vi.clearAllMocks();
  mocks.getPatient.mockResolvedValue({
    id: "patient-id",
    firstName: "Pat",
    lastName: "Test",
    email: "patient@example.com",
    mobile: "123",
    idNumber: "12345678",
    dateOfBirth: "1990-01-01",
    age: 36,
    coverageName: coveragePayload,
    coveragePlan: planPayload,
    affiliateNumber: "affiliate",
    links: { self: "/api/patients/patient-id" },
  });
  mocks.listExams.mockResolvedValue(page([{
    id: "exam-id",
    description: examPayload,
    type: "LAB",
    links: { self: "/api/exams/exam-id" },
  }]));
  mocks.listPrescriptions.mockResolvedValue(page([{
    id: "prescription-id",
    description: prescriptionPayload,
    frequency: "Daily",
    links: { self: "/api/prescriptions/prescription-id" },
  }]));
  mocks.listAppointments.mockResolvedValue(page([{
    id: "appointment-id",
    appointmentAt: "2026-09-23T10:00:00",
    reason: reasonPayload,
    status: "SCHEDULED",
    links: { self: "/api/appointments/appointment-id" },
  }]));
});

describe("PatientDetailPage stored XSS protection", () => {
  it("renders user-controlled fields as inert text instead of HTML elements", async () => {
    const { container } = render(<PatientDetailPage patientId="patient-id" />);

    expect(await screen.findByText(coveragePayload)).toBeInTheDocument();
    expect(screen.getByText(planPayload)).toBeInTheDocument();
    expect(screen.getByText(examPayload)).toBeInTheDocument();
    expect(screen.getByText(prescriptionPayload)).toBeInTheDocument();
    expect(screen.getByText(reasonPayload)).toBeInTheDocument();
    expect(container.querySelector("script")).toBeNull();
    expect(container.querySelector("img")).toBeNull();
    expect(container.querySelector("svg")).toBeNull();
    expect(container.querySelector("iframe")).toBeNull();
    expect(container.querySelector('a[href^="javascript:"]')).toBeNull();
  });
});
