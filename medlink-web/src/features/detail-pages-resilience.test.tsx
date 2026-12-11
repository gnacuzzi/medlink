import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";

import { AppointmentDetailPage } from "@/src/features/appointments/appointment-detail-page";
import { ExamDetailPage } from "@/src/features/exams/exam-detail-page";
import { PrescriptionDetailPage } from "@/src/features/prescriptions/prescription-detail-page";
import { PrescriptionRequestDetailPage } from "@/src/features/prescription-requests/prescription-request-detail-page";

const mocks = vi.hoisted(() => ({
  fetchBlobFromFile: vi.fn(),
  getAppointment: vi.fn(),
  getRelatedAppointment: vi.fn(),
  getExam: vi.fn(),
  getMedic: vi.fn(),
  getPatient: vi.fn(),
  getPrescription: vi.fn(),
  getPrescriptionRequest: vi.fn(),
  listExams: vi.fn(),
  listExamFiles: vi.fn(),
  listPrescriptions: vi.fn(),
  listPrescriptionFiles: vi.fn(),
  translate: (key: string) => key,
}));

vi.mock("next/navigation", () => ({
  useRouter: () => ({ push: vi.fn(), refresh: vi.fn() }),
  useSearchParams: () => new URLSearchParams(),
}));

vi.mock("@/src/components/auth/session-context", () => ({
  useCurrentUser: () => ({ id: "user-id", role: "PATIENT", links: { resource: "/api/patients/patient-id" } }),
}));

vi.mock("@/src/components/i18n/i18n-provider", () => ({
  useI18n: () => ({ locale: "es", t: mocks.translate }),
}));

vi.mock("@/src/lib/api/appointments", () => ({
  cancelAppointment: vi.fn(),
  getAppointment: mocks.getAppointment,
}));

vi.mock("@/src/lib/api/exams", () => ({
  getExam: mocks.getExam,
  listExamFiles: mocks.listExamFiles,
  listExams: mocks.listExams,
}));

vi.mock("@/src/lib/api/prescriptions", () => ({
  fetchBlobFromFile: mocks.fetchBlobFromFile,
  getAppointment: mocks.getRelatedAppointment,
  getMedic: mocks.getMedic,
  getPatient: mocks.getPatient,
  getPrescription: mocks.getPrescription,
  listPrescriptionFiles: mocks.listPrescriptionFiles,
  listPrescriptions: mocks.listPrescriptions,
  uploadPrescriptionFile: vi.fn(),
}));

vi.mock("@/src/lib/api/prescription-requests", () => ({
  getPrescriptionRequest: mocks.getPrescriptionRequest,
  updatePrescriptionRequest: vi.fn(),
}));

const medic = {
  id: "medic-id",
  firstName: "Ada",
  lastName: "Lovelace",
  email: "ada@example.com",
  mobile: "123",
  specialty: "Cardiology",
  links: { self: "/api/medics/medic-id" },
};

const patient = {
  id: "patient-id",
  firstName: "Pat",
  lastName: "Ient",
  email: "patient@example.com",
  mobile: "456",
  coverageName: "Coverage",
  links: { self: "/api/patients/patient-id" },
};

const appointment = {
  id: "appointment-id",
  appointmentAt: "2026-10-20T10:00:00",
  reason: "Annual checkup",
  durationMinutes: 30,
  status: "SCHEDULED",
  createdAt: "2026-10-01T10:00:00",
  updatedAt: "2026-10-01T10:00:00",
  medicId: medic.id,
  medicName: "Ada Lovelace",
  patientId: patient.id,
  patientName: "Pat Ient",
  links: { self: "/api/appointments/appointment-id", medic: medic.links.self, patient: patient.links.self },
};

const exam = {
  id: "exam-id",
  appointmentId: appointment.id,
  patientId: patient.id,
  medicId: medic.id,
  description: "Complete blood count",
  type: "Blood test",
  resultResponse: null,
  status: "PENDING_PATIENT",
  createdAt: "2026-10-01T10:00:00",
  updatedAt: "2026-10-01T10:00:00",
  links: {
    self: "/api/exams/exam-id",
    appointment: appointment.links.self,
    patient: patient.links.self,
    medic: medic.links.self,
    orderFiles: "/api/files?examId=exam-id&role=ORDER",
    resultFiles: "/api/files?examId=exam-id&role=RESULT",
  },
};

const prescription = {
  id: "prescription-id",
  appointmentId: appointment.id,
  patientId: patient.id,
  medicId: medic.id,
  frequency: "Once daily",
  description: "Medication plan",
  bought: false,
  createdAt: "2026-10-01T10:00:00",
  updatedAt: "2026-10-01T10:00:00",
  links: {
    self: "/api/prescriptions/prescription-id",
    appointment: appointment.links.self,
    patient: patient.links.self,
    medic: medic.links.self,
    files: "/api/files?prescriptionId=prescription-id",
  },
};

const request = {
  id: "request-id",
  oldPrescriptionId: prescription.id,
  newPrescriptionId: null,
  medicId: medic.id,
  patientId: patient.id,
  patientReason: "I need a renewal",
  doctorNotes: null,
  status: "PENDING",
  createdAt: "2026-10-01T10:00:00",
  updatedAt: "2026-10-01T10:00:00",
  links: {
    self: "/api/prescription-requests/request-id",
    oldPrescription: prescription.links.self,
    patient: patient.links.self,
    medic: medic.links.self,
  },
};

const emptyPage = { items: [], totalCount: 0, page: 1, pageSize: 5, totalPages: 0, hasPrevious: false, hasNext: false };

beforeEach(() => {
  Object.values(mocks).forEach((mock) => {
    if (vi.isMockFunction(mock)) mock.mockReset();
  });
  mocks.getAppointment.mockResolvedValue(appointment);
  mocks.getRelatedAppointment.mockResolvedValue(appointment);
  mocks.getExam.mockResolvedValue(exam);
  mocks.getMedic.mockResolvedValue(medic);
  mocks.getPatient.mockResolvedValue(patient);
  mocks.getPrescription.mockResolvedValue(prescription);
  mocks.getPrescriptionRequest.mockResolvedValue(request);
  mocks.listExams.mockResolvedValue(emptyPage);
  mocks.listExamFiles.mockResolvedValue([]);
  mocks.listPrescriptions.mockResolvedValue(emptyPage);
  mocks.listPrescriptionFiles.mockResolvedValue([]);
});

afterEach(() => {
  vi.restoreAllMocks();
  vi.unstubAllGlobals();
});

describe("detail pages", () => {
  it("keeps the appointment visible when a related collection fails", async () => {
    mocks.listExams.mockRejectedValueOnce(new Error("exams unavailable"));

    render(<AppointmentDetailPage appointmentId={appointment.id} />);

    expect(await screen.findByText(appointment.reason)).toBeInTheDocument();
    expect(screen.getByText("appointmentDetail.relatedUnavailable")).toBeInTheDocument();
  });

  it("keeps the exam visible when related files fail", async () => {
    mocks.listExamFiles.mockRejectedValue(new Error("files unavailable"));

    render(<ExamDetailPage examId={exam.id} />);

    expect(await screen.findByText(exam.type)).toBeInTheDocument();
    expect(screen.getByText("examDetail.relatedUnavailable")).toBeInTheDocument();
    expect(screen.getByText("appointmentStatus.scheduled")).toBeInTheDocument();
  });

  it("keeps the prescription visible when related files fail", async () => {
    mocks.listPrescriptionFiles.mockRejectedValueOnce(new Error("files unavailable"));

    render(<PrescriptionDetailPage prescriptionId={prescription.id} />);

    expect(await screen.findAllByText(prescription.description)).not.toHaveLength(0);
    expect(await screen.findByText("prescriptionDetail.relatedUnavailable")).toBeInTheDocument();
    expect(screen.getByText("appointmentStatus.scheduled")).toBeInTheDocument();
  });

  it("keeps the request visible when its original prescription fails", async () => {
    mocks.getPrescription.mockRejectedValueOnce(new Error("prescription unavailable"));

    render(<PrescriptionRequestDetailPage requestId={request.id} />);

    expect(await screen.findByText(request.patientReason)).toBeInTheDocument();
    expect(await screen.findByText("prescriptionRequestDetail.relatedUnavailable")).toBeInTheDocument();
  });
});

it.each([
  {
    screen: <PrescriptionDetailPage prescriptionId={prescription.id} />,
    label: "prescriptionDetail.downloadFile",
  },
  {
    screen: <PrescriptionRequestDetailPage requestId={request.id} />,
    label: "prescriptionRequestDetail.download",
  },
])("keeps one download for rapid repeated clicks on $label", async ({ screen: page, label }) => {
  const file = {
    id: "file-id",
    filename: "receta.pdf",
    contentType: "application/pdf",
    sizeBytes: 40,
    links: { content: "/api/files/file-id/content" },
  };
  mocks.listPrescriptionFiles.mockResolvedValue([file]);
  mocks.fetchBlobFromFile.mockResolvedValue({ blob: new Blob(), headers: new Headers() });
  vi.stubGlobal("URL", class extends URL {
    static createObjectURL = () => "blob:prescription";
    static revokeObjectURL = () => {};
  });
  const clock = vi.spyOn(performance, "now").mockReturnValue(0);
  const startDownload = vi.spyOn(HTMLAnchorElement.prototype, "click").mockImplementation(() => {});

  render(page);

  const button = await screen.findByRole("button", { name: label });
  fireEvent.click(button, { detail: 1 });
  await waitFor(() => expect(button).toBeEnabled());
  fireEvent.click(button, { detail: 2 });
  fireEvent.click(button, { detail: 1 });

  expect(mocks.fetchBlobFromFile).toHaveBeenCalledExactlyOnceWith(file.links.content);
  expect(startDownload).toHaveBeenCalledTimes(1);

  clock.mockReturnValue(700);
  fireEvent.click(button, { detail: 1 });
  await waitFor(() => expect(startDownload).toHaveBeenCalledTimes(2));
});
