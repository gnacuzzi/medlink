import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";

import { ExamCommentPage } from "@/src/features/exams/exam-comment-page";
import { ExamDetailPage } from "@/src/features/exams/exam-detail-page";
import { CreateExamPage } from "@/src/features/exams/create-exam-page";
import { UploadExamResultsPage } from "@/src/features/exams/upload-exam-results-page";
import { ApiError } from "@/src/lib/api/http";

const mocks = vi.hoisted(() => ({
  push: vi.fn(),
  searchParams: new URLSearchParams(),
  currentUser: {
    id: "user-id",
    role: "MEDIC" as "MEDIC" | "PATIENT",
    links: { resource: "/api/medics/medic-id" },
  },
  getCurrentMedic: vi.fn(),
  listMedicPatients: vi.fn(),
  getAppointment: vi.fn(),
  uploadPrescriptionFile: vi.fn(),
  getPatient: vi.fn(),
  getMedic: vi.fn(),
  fetchBlobFromFile: vi.fn(),
  createExam: vi.fn(),
  getExam: vi.fn(),
  listExamFiles: vi.fn(),
  updateExam: vi.fn(),
}));

vi.mock("next/navigation", () => ({
  useRouter: () => ({ push: mocks.push }),
  useSearchParams: () => mocks.searchParams,
}));
vi.mock("next/link", () => ({
  default: ({ children, href }: { children: React.ReactNode; href: string }) => <a href={href}>{children}</a>,
}));
vi.mock("@/src/components/i18n/i18n-provider", () => {
  const t = (key: string) => key;
  return { useI18n: () => ({ t, locale: "es" }) };
});
vi.mock("@/src/components/auth/session-context", () => ({
  useCurrentUser: () => mocks.currentUser,
}));
vi.mock("@/src/lib/api/resources", () => ({
  getCurrentMedic: mocks.getCurrentMedic,
}));
vi.mock("@/src/lib/api/prescriptions", () => ({
  getAppointment: mocks.getAppointment,
  listMedicPatients: mocks.listMedicPatients,
  uploadPrescriptionFile: mocks.uploadPrescriptionFile,
  getPatient: mocks.getPatient,
  getMedic: mocks.getMedic,
  fetchBlobFromFile: mocks.fetchBlobFromFile,
}));
vi.mock("@/src/lib/api/exams", () => ({
  createExam: mocks.createExam,
  getExam: mocks.getExam,
  listExamFiles: mocks.listExamFiles,
  updateExam: mocks.updateExam,
}));

const exam = {
  id: "exam-id",
  type: "Hemograma",
  etag: '"exam-v1"',
  links: {
    self: "/api/exams/exam-id",
    patient: "/api/patients/patient-id",
    medic: "/api/medics/medic-id",
  },
};

function fileOfSize(name: string, size: number) {
  return new File([new Uint8Array(size)], name, { type: "application/pdf" });
}

function fileInput(container: HTMLElement, name: string) {
  const input = container.querySelector<HTMLInputElement>(`input[name="${name}"]`);
  if (!input) {
    throw new Error(`Missing file input ${name}`);
  }
  return input;
}

beforeEach(() => {
  vi.clearAllMocks();
  Element.prototype.scrollIntoView = vi.fn();
  mocks.searchParams = new URLSearchParams();
  mocks.currentUser.role = "MEDIC";
  mocks.getCurrentMedic.mockResolvedValue({ id: "medic-id" });
  mocks.listMedicPatients.mockResolvedValue([{ id: "patient-id", firstName: "Ana", lastName: "Pérez" }]);
  mocks.uploadPrescriptionFile.mockImplementation(async (file: File) => ({ id: `stored-${file.name}` }));
  mocks.getExam.mockResolvedValue(exam);
  mocks.listExamFiles.mockResolvedValue([]);
  mocks.getPatient.mockResolvedValue({ firstName: "Ana", lastName: "Pérez" });
  mocks.getMedic.mockResolvedValue({ firstName: "Gregory", lastName: "House" });
});

afterEach(() => {
  vi.restoreAllMocks();
  vi.unstubAllGlobals();
});

describe("alta de estudio", () => {
  it("marca los campos obligatorios sin crear el estudio", async () => {
    const { container } = render(<CreateExamPage />);

    await userEvent.click(await screen.findByRole("button", { name: "examForm.submit" }));

    expect(screen.getAllByText("validation.required")).toHaveLength(3);
    expect(container.querySelector('[name="patientId"]')).toHaveFocus();
    expect(mocks.createExam).not.toHaveBeenCalled();
    expect(mocks.push).not.toHaveBeenCalled();
  });

  it("sube las órdenes, crea el estudio y abre su detalle", async () => {
    mocks.searchParams = new URLSearchParams("patientId=patient-id");
    mocks.createExam.mockResolvedValue({ id: "exam-id" });
    const { container } = render(<CreateExamPage />);

    expect(await screen.findByLabelText("examForm.patient")).toHaveValue("patient-id");
    await userEvent.type(screen.getByLabelText("examForm.type"), "  Hemograma ");
    await userEvent.type(screen.getByLabelText("examForm.description"), "En ayunas");
    await userEvent.upload(fileInput(container, "orderFiles"), [fileOfSize("orden.pdf", 10)]);
    expect(screen.getByText("orden.pdf")).toBeInTheDocument();
    await userEvent.click(screen.getByRole("button", { name: "examForm.submit" }));

    expect(mocks.createExam).toHaveBeenCalledWith({
      appointmentId: undefined,
      description: "En ayunas",
      medicId: "medic-id",
      patientId: "patient-id",
      type: "Hemograma",
      orderFileIds: ["stored-orden.pdf"],
    });
    expect(mocks.push).toHaveBeenCalledWith("/exams/detail?id=exam-id&created=1");
  });

  it("rechaza archivos de más de 5 MB antes de subirlos", async () => {
    mocks.searchParams = new URLSearchParams("patientId=patient-id");
    const { container } = render(<CreateExamPage />);

    await userEvent.type(await screen.findByLabelText("examForm.type"), "Hemograma");
    await userEvent.type(screen.getByLabelText("examForm.description"), "En ayunas");
    await userEvent.upload(fileInput(container, "orderFiles"), [fileOfSize("enorme.pdf", 5 * 1024 * 1024 + 1)]);
    await userEvent.click(screen.getByRole("button", { name: "examForm.submit" }));

    expect(screen.getByText("examForm.fileSizeTitle")).toBeInTheDocument();
    expect(screen.getByText("examForm.fileSizeError")).toBeInTheDocument();
    expect(mocks.uploadPrescriptionFile).not.toHaveBeenCalled();
    expect(mocks.createExam).not.toHaveBeenCalled();
  });

  it("no permite que un paciente indique estudios", async () => {
    mocks.currentUser.role = "PATIENT";

    render(<CreateExamPage />);

    expect(await screen.findByText("examForm.forbidden")).toBeInTheDocument();
    expect(screen.queryByRole("button", { name: "examForm.submit" })).not.toBeInTheDocument();
  });
});

describe("carga de resultados de un estudio", () => {
  beforeEach(() => {
    mocks.currentUser.role = "PATIENT";
  });

  it("sube cada archivo y los asocia a la revisión del estudio que se abrió", async () => {
    mocks.updateExam.mockResolvedValue(exam);
    const { container } = render(<UploadExamResultsPage examId="exam-id" />);

    expect(await screen.findByText("Ana Pérez")).toBeInTheDocument();
    await userEvent.upload(fileInput(container, "resultFiles"), [fileOfSize("a.pdf", 10), fileOfSize("b.png", 20)]);
    await userEvent.click(screen.getByRole("button", { name: "examUpload.submit" }));

    expect(mocks.updateExam).toHaveBeenCalledWith(
      "/api/exams/exam-id",
      { resultFileIds: ["stored-a.pdf", "stored-b.png"] },
      '"exam-v1"',
    );
    expect(mocks.push).toHaveBeenCalledWith("/exams/detail?id=exam-id");
  });

  it("avisa que el estudio cambió si la revisión quedó desactualizada", async () => {
    mocks.updateExam.mockRejectedValue(new ApiError("Precondition Failed", 412, null));
    const { container } = render(<UploadExamResultsPage examId="exam-id" />);

    await screen.findByText("Ana Pérez");
    await userEvent.upload(fileInput(container, "resultFiles"), [fileOfSize("a.pdf", 10)]);
    await userEvent.click(screen.getByRole("button", { name: "examUpload.submit" }));

    expect(await screen.findByText("validation.versionConflict")).toBeInTheDocument();
    expect(screen.getByRole("button", { name: "examUpload.submit" })).toBeEnabled();
    expect(mocks.push).not.toHaveBeenCalled();
  });

  it("rechaza archivos de más de 5 MB sin subirlos", async () => {
    const { container } = render(<UploadExamResultsPage examId="exam-id" />);

    await screen.findByText("Ana Pérez");
    await userEvent.upload(fileInput(container, "resultFiles"), [fileOfSize("enorme.pdf", 5 * 1024 * 1024 + 1)]);
    await userEvent.click(screen.getByRole("button", { name: "examUpload.submit" }));

    expect(screen.getByText("examUpload.fileSizeError")).toBeInTheDocument();
    expect(mocks.uploadPrescriptionFile).not.toHaveBeenCalled();
    expect(mocks.updateExam).not.toHaveBeenCalled();
  });

  it("muestra el estado de error si no encuentra el estudio", async () => {
    mocks.getExam.mockRejectedValue(new ApiError("Not Found", 404, null));

    render(<UploadExamResultsPage examId="exam-id" />);

    expect(await screen.findByText("examUpload.unavailable")).toBeInTheDocument();
  });

  it("no permite que un médico cargue resultados", async () => {
    mocks.currentUser.role = "MEDIC";

    render(<UploadExamResultsPage examId="exam-id" />);

    expect(await screen.findByText("examUpload.forbidden")).toBeInTheDocument();
    expect(mocks.getExam).not.toHaveBeenCalled();
  });
});

describe("observaciones del estudio", () => {
  it("explica por qué todavía no se puede comentar desde el detalle", async () => {
    mocks.getExam.mockResolvedValue({ ...exam, status: "PENDING_PATIENT" });

    render(<ExamDetailPage examId="exam-id" />);

    expect(await screen.findByText("examComment.awaitingResults")).toBeInTheDocument();
    expect(screen.queryByRole("link", { name: "examDetail.addComment" })).not.toBeInTheDocument();
  });

  it("bloquea el formulario si se abre directamente antes de recibir resultados", async () => {
    mocks.getExam.mockResolvedValue({ ...exam, status: "PENDING_PATIENT" });

    render(<ExamCommentPage examId="exam-id" />);

    expect(await screen.findByText("examComment.awaitingResults")).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "examComment.backToExam" }))
      .toHaveAttribute("href", "/exams/detail?id=exam-id");
    expect(screen.queryByRole("button", { name: "examComment.submit" })).not.toBeInTheDocument();
    expect(mocks.updateExam).not.toHaveBeenCalled();
  });

  it.each([
    { status: "PENDING_DOCTOR", resultResponse: null, label: "examDetail.addComment" },
    { status: "COMPLETED", resultResponse: "Observación anterior", label: "examDetail.updateComment" },
  ])("permite abrir las observaciones con el estado $status", async ({ status, resultResponse, label }) => {
    mocks.getExam.mockResolvedValue({ ...exam, status, resultResponse });

    render(<ExamDetailPage examId="exam-id" />);

    expect(await screen.findByRole("link", { name: label }))
      .toHaveAttribute("href", "/exams/comment?id=exam-id");
  });

  it("guarda la observación una vez recibidos los resultados", async () => {
    mocks.getExam.mockResolvedValue({ ...exam, status: "PENDING_DOCTOR", resultResponse: null });
    mocks.updateExam.mockResolvedValue(exam);

    render(<ExamCommentPage examId="exam-id" />);

    await userEvent.type(await screen.findByRole("textbox"), "Observación de prueba");
    await userEvent.click(screen.getByRole("button", { name: "examComment.submit" }));

    expect(mocks.updateExam).toHaveBeenCalledWith(
      "/api/exams/exam-id",
      { resultComment: "Observación de prueba" },
      '"exam-v1"',
    );
    expect(mocks.push).toHaveBeenCalledWith("/exams/detail?id=exam-id");
  });
});

it("descarga el adjunto una vez por doble clic y permite volver a descargarlo", async () => {
  mocks.listExamFiles.mockResolvedValueOnce([{
    id: "order-file",
    filename: "orden.pdf",
    contentType: "application/pdf",
    sizeBytes: 10,
    links: { content: "/api/files/order-file/content" },
  }]);
  mocks.fetchBlobFromFile.mockResolvedValue({ blob: new Blob(), headers: new Headers() });
  vi.stubGlobal("URL", class extends URL {
    static createObjectURL = () => "blob:order-file";
    static revokeObjectURL = () => {};
  });
  const clock = vi.spyOn(performance, "now").mockReturnValue(0);
  const startDownload = vi.spyOn(HTMLAnchorElement.prototype, "click").mockImplementation(() => {});

  render(<ExamDetailPage examId="exam-id" />);

  const button = await screen.findByRole("button", { name: "examDetail.downloadFile" });
  fireEvent.click(button, { detail: 1 });
  await waitFor(() => expect(button).toBeEnabled());
  fireEvent.click(button, { detail: 2 });

  expect(mocks.fetchBlobFromFile).toHaveBeenCalledTimes(1);
  expect(startDownload).toHaveBeenCalledTimes(1);

  clock.mockReturnValue(700);
  fireEvent.click(button, { detail: 1 });
  await waitFor(() => expect(startDownload).toHaveBeenCalledTimes(2));
});
