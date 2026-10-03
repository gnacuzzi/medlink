import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";

import { I18nProvider } from "@/src/components/i18n/i18n-provider";
import { LoginForm } from "@/src/components/auth/login-form";
import { ApiError } from "@/src/lib/api/http";
import { login } from "@/src/lib/api/auth";

vi.mock("@/src/lib/api/auth", () => ({
  login: vi.fn(),
}));

const replaceMock = vi.fn();
vi.mock("next/navigation", () => ({
  useRouter: () => ({ replace: replaceMock, push: vi.fn(), refresh: vi.fn() }),
}));

const loginMock = vi.mocked(login);

function renderForm() {
  Object.defineProperty(window.navigator, "languages", {
    configurable: true,
    value: ["es-AR"],
  });
  Object.defineProperty(window.navigator, "language", {
    configurable: true,
    value: "es-AR",
  });

  return render(
    <I18nProvider>
      <LoginForm />
    </I18nProvider>,
  );
}

beforeEach(() => {
  loginMock.mockReset();
  replaceMock.mockReset();
});

describe("LoginForm", () => {
  it("ofrece el acceso al recupero de contraseña", () => {
    renderForm();

    expect(screen.getByRole("link", { name: /olvidaste tu contraseña/i })).toHaveAttribute(
      "href",
      "/forgot-password",
    );
  });

  it("muestra los field errors de la API (422) en el campo exacto", async () => {
    loginMock.mockRejectedValueOnce(
      new ApiError("fail", 422, {
        errors: [
          { field: "email", message: "Email is required" },
          { field: "password", message: "Password is required" },
        ],
      }),
    );

    renderForm();
    await userEvent.click(screen.getByRole("button", { name: /iniciar sesión|sign in|ingresar/i }));

    expect((await screen.findAllByText("Este campo es obligatorio.")).length).toBe(2);
    expect(replaceMock).not.toHaveBeenCalled();
  });

  it("muestra mensaje de credenciales inválidas ante un 401", async () => {
    loginMock.mockRejectedValueOnce(new ApiError("fail", 401, null));

    renderForm();
    await userEvent.type(screen.getByRole("textbox"), "medico@gmail.com");
    await userEvent.click(screen.getByRole("button", { name: /iniciar sesión|sign in|ingresar/i }));

    expect(await screen.findByText(/credenciales inválidas/i)).toBeInTheDocument();
  });

  it("guarda los tokens y navega al dashboard cuando el login es exitoso", async () => {
    loginMock.mockResolvedValueOnce({
      accessToken: "access-jwt",
      refreshToken: "refresh-jwt",
      tokenType: "Bearer",
      expiresIn: 900,
    });

    renderForm();
    await userEvent.click(screen.getByRole("button", { name: /iniciar sesión|sign in|ingresar/i }));

    await waitFor(() => expect(replaceMock).toHaveBeenCalledWith("/dashboard"));
    expect(window.localStorage.getItem("medlink.accessToken")).toBe("access-jwt");
    expect(window.localStorage.getItem("medlink.refreshToken")).toBe("refresh-jwt");
  });
});
