import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { expect, it, vi } from "vitest";

import { I18nProvider } from "@/src/components/i18n/i18n-provider";
import { PrescriptionRequestDetailPage } from "@/src/features/prescription-requests/prescription-request-detail-page";
import { updatePrescriptionRequest } from "@/src/lib/api/prescription-requests";

vi.mock("next/navigation", () => ({
  useRouter: () => ({ refresh: vi.fn() }),
  useSearchParams: () => new URLSearchParams(),
}));

vi.mock("@/src/components/auth/session-context", () => ({
  useCurrentUser: () => ({ role: "MEDIC" }),
}));

vi.mock("@/src/lib/api/prescription-requests", () => ({
  getPrescriptionRequest: vi.fn(async () => ({
    id: "request-id",
    status: "PENDING",
    createdAt: "2026-12-03T12:00:00Z",
    patientReason: "Requesting a renewal",
    links: { self: "/api/prescription-requests/request-id" },
  })),
  updatePrescriptionRequest: vi.fn(),
}));

it("opens and focuses each decision form without submitting the request", async () => {
  const user = userEvent.setup();
  render(<I18nProvider><PrescriptionRequestDetailPage requestId="request-id" /></I18nProvider>);

  const approve = await screen.findByRole("button", { name: /^(approve|aprobar)$/i });
  const reject = screen.getByRole("button", { name: /^(reject|rechazar)$/i });
  await user.click(approve);
  expect(approve).toHaveAttribute("aria-expanded", "true");
  expect(screen.getByRole("textbox", { name: /^(description|descripción)$/i })).toHaveFocus();

  await user.click(reject);
  expect(reject).toHaveAttribute("aria-expanded", "true");
  expect(screen.getByRole("textbox", { name: /^(doctor notes|notas del médico)$/i })).toHaveFocus();

  await user.click(screen.getByRole("button", { name: /^(cancel|cancelar)$/i }));
  expect(reject).toHaveFocus();
  expect(reject).toHaveAttribute("aria-expanded", "false");
  expect(updatePrescriptionRequest).not.toHaveBeenCalled();
});
