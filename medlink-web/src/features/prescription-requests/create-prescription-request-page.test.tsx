import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { expect, it, vi } from "vitest";

import { I18nProvider } from "@/src/components/i18n/i18n-provider";
import { CreatePrescriptionRequestPage } from "@/src/features/prescription-requests/create-prescription-request-page";
import { ApiError } from "@/src/lib/api/http";
import { createPrescriptionRequest } from "@/src/lib/api/prescription-requests";

vi.mock("next/navigation", () => ({
  useRouter: () => ({ push: vi.fn() }),
  useSearchParams: () => new URLSearchParams("oldPrescriptionId=prescription-id"),
}));

vi.mock("@/src/components/auth/session-context", () => {
  const patient = { role: "PATIENT" };
  return { useCurrentUser: () => patient };
});

vi.mock("@/src/lib/api/prescriptions", () => ({
  getPrescription: vi.fn(async () => ({ id: "prescription-id", frequency: "Example", links: {} })),
  listPrescriptionFiles: vi.fn(async () => []),
}));

vi.mock("@/src/lib/api/prescription-requests", () => ({
  createPrescriptionRequest: vi.fn(),
}));

it("moves focus to the pending-request alert after submitting a duplicate", async () => {
  vi.mocked(createPrescriptionRequest).mockRejectedValueOnce(new ApiError("Conflict", 409, null));
  const user = userEvent.setup();
  render(<I18nProvider><CreatePrescriptionRequestPage /></I18nProvider>);

  await user.type(await screen.findByRole("textbox"), "Necesito renovar la receta");
  await user.click(screen.getByRole("button", { name: /send request|enviar solicitud/i }));

  const alert = await screen.findByRole("alert");
  expect(alert).toHaveTextContent(/pending renewal request|solicitud de renovación pendiente/i);
  expect(alert).toHaveFocus();
});
