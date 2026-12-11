import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";

import { I18nProvider } from "@/src/components/i18n/i18n-provider";
import { PasswordResetConfirmationForm, PasswordResetRequestForm } from "@/src/components/auth/password-reset-forms";
import { confirmPasswordReset, requestPasswordReset } from "@/src/lib/api/auth";
import { ApiError } from "@/src/lib/api/http";

vi.mock("@/src/lib/api/auth", () => ({
  confirmPasswordReset: vi.fn(),
  requestPasswordReset: vi.fn(),
}));

const replaceMock = vi.fn();
vi.mock("next/navigation", () => ({
  useRouter: () => ({ replace: replaceMock }),
}));

const requestMock = vi.mocked(requestPasswordReset);
const confirmMock = vi.mocked(confirmPasswordReset);

function renderWithI18n(node: React.ReactNode) {
  Object.defineProperty(window.navigator, "language", { configurable: true, value: "es-AR" });
  Object.defineProperty(window.navigator, "languages", { configurable: true, value: ["es-AR"] });
  return render(<I18nProvider>{node}</I18nProvider>);
}

beforeEach(() => {
  requestMock.mockReset();
  confirmMock.mockReset();
  replaceMock.mockReset();
  window.localStorage.clear();
});

describe("password reset forms", () => {
  it("muestra una respuesta neutra después de solicitar recuperación", async () => {
    requestMock.mockResolvedValueOnce(null);
    renderWithI18n(<PasswordResetRequestForm />);

    await userEvent.type(screen.getByRole("textbox", { name: /correo electrónico/i }), "patient@example.com");
    await userEvent.click(screen.getByRole("button", { name: /enviar enlace/i }));

    expect(await screen.findByRole("status")).toHaveTextContent(/si el email corresponde a una cuenta/i);
    expect(requestMock).toHaveBeenCalledWith("patient@example.com");
  });

  it("no envía contraseñas distintas", async () => {
    renderWithI18n(<PasswordResetConfirmationForm token="valid-token" />);
    const passwordInputs = screen.getAllByLabelText(/contraseña/i);
    await userEvent.type(passwordInputs[0], "first-password");
    await userEvent.type(passwordInputs[1], "second-password");
    await userEvent.click(screen.getByRole("button", { name: /guardar contraseña/i }));

    expect(await screen.findByRole("alert")).toHaveTextContent(/no coinciden/i);
    expect(confirmMock).not.toHaveBeenCalled();
  });

  it("confirma con token, guarda la sesión y abre el dashboard", async () => {
    confirmMock.mockResolvedValueOnce({
      accessToken: "new-access",
      refreshToken: "new-refresh",
      tokenType: "Bearer",
      expiresIn: 900,
    });
    renderWithI18n(<PasswordResetConfirmationForm token="valid-token" />);
    const passwordInputs = screen.getAllByLabelText(/contraseña/i);
    await userEvent.type(passwordInputs[0], "new-password");
    await userEvent.type(passwordInputs[1], "new-password");
    await userEvent.click(screen.getByRole("button", { name: /guardar contraseña/i }));

    await waitFor(() => expect(replaceMock).toHaveBeenCalledWith("/dashboard"));
    expect(confirmMock).toHaveBeenCalledWith("valid-token", "new-password", "new-password");
    expect(window.localStorage.getItem("medlink.accessToken")).toBe("new-access");
    expect(window.localStorage.getItem("medlink.refreshToken")).toBe("new-refresh");
  });

  it("vuelve al login si el reset terminó pero no se pudo emitir la sesión", async () => {
    confirmMock.mockResolvedValueOnce(null);
    renderWithI18n(<PasswordResetConfirmationForm token="valid-token" />);
    const passwordInputs = screen.getAllByLabelText(/contraseña/i);
    await userEvent.type(passwordInputs[0], "new-password");
    await userEvent.type(passwordInputs[1], "new-password");
    await userEvent.click(screen.getByRole("button", { name: /guardar contraseña/i }));

    await waitFor(() => expect(replaceMock).toHaveBeenCalledWith("/login?reset=success"));
  });

  it("explica tokens inválidos, vencidos o utilizados", async () => {
    confirmMock.mockRejectedValueOnce(new ApiError("invalid", 400, null));
    renderWithI18n(<PasswordResetConfirmationForm token="invalid-token" />);
    const passwordInputs = screen.getAllByLabelText(/contraseña/i);
    await userEvent.type(passwordInputs[0], "new-password");
    await userEvent.type(passwordInputs[1], "new-password");
    await userEvent.click(screen.getByRole("button", { name: /guardar contraseña/i }));

    expect(await screen.findByRole("alert")).toHaveTextContent(/inválido, venció o ya fue utilizado/i);
  });
});
