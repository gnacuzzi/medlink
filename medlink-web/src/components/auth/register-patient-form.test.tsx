import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";

import { RegisterPatientForm } from "@/src/components/auth/register-patient-form";
import { I18nProvider } from "@/src/components/i18n/i18n-provider";
import { ApiError } from "@/src/lib/api/http";
import { registerPatient } from "@/src/lib/api/registration";
import { clearAccessToken, clearRefreshToken } from "@/src/lib/auth/access-token";

vi.mock("@/src/lib/api/registration", () => ({ registerPatient: vi.fn() }));
const replace = vi.fn();
vi.mock("next/navigation", () => ({ useRouter: () => ({ replace }) }));

const registerPatientMock = vi.mocked(registerPatient);

beforeEach(() => {
  registerPatientMock.mockReset();
  replace.mockReset();
  Object.defineProperty(window.navigator, "language", { configurable: true, value: "es-AR" });
  Object.defineProperty(window.navigator, "languages", { configurable: true, value: ["es-AR"] });
});

afterEach(() => {
  vi.unstubAllGlobals();
  clearAccessToken();
  clearRefreshToken();
});

describe("RegisterPatientForm", () => {
  it("inicia sesión después de que el alta se confirma", async () => {
    registerPatientMock.mockResolvedValueOnce({});
    vi.stubGlobal("fetch", vi.fn().mockResolvedValueOnce(new Response('{"tokenType":"Bearer"}', {
      headers: { "Content-Type": "application/json", "X-Access-Token": "access", "X-Refresh-Token": "refresh" },
    })));
    render(<I18nProvider><RegisterPatientForm /></I18nProvider>);
    await userEvent.type(screen.getByLabelText("Correo electrónico"), "patient@example.com");
    await userEvent.type(screen.getByLabelText("Contraseña", { exact: true }), "password");
    await userEvent.type(screen.getByLabelText("Confirmar contraseña"), "password");

    await userEvent.click(screen.getByRole("button", { name: "Registrarse" }));

    await waitFor(() => expect(replace).toHaveBeenCalledWith("/dashboard"));
    expect(window.localStorage.getItem("medlink.accessToken")).toBe("access");
    expect(window.localStorage.getItem("medlink.refreshToken")).toBe("refresh");
  });

  it("ofrece el login manual si el alta se confirmó y falla el inicio automático", async () => {
    registerPatientMock.mockResolvedValueOnce({});
    vi.stubGlobal("fetch", vi.fn().mockResolvedValueOnce(new Response(null, { status: 503 })));
    render(<I18nProvider><RegisterPatientForm /></I18nProvider>);

    await userEvent.click(screen.getByRole("button", { name: "Registrarse" }));

    await waitFor(() => expect(replace).toHaveBeenCalledWith("/login?registered=patient"));
    expect(registerPatientMock).toHaveBeenCalledTimes(1);
    expect(window.localStorage.getItem("medlink.accessToken")).toBeNull();
  });
  it("muestra varios errores localizados junto a sus campos en un solo envío", async () => {
    registerPatientMock.mockRejectedValueOnce(new ApiError("fail", 422, {
      detail: "Internal validation details",
      errors: [
        { field: "email", message: "alreadyExists" },
        { field: "mobile", message: "Mobile is required" },
        { field: "repeatPassword", message: "Passwords must match" },
      ],
    }));

    render(<I18nProvider><RegisterPatientForm /></I18nProvider>);
    await userEvent.click(screen.getByRole("button", { name: "Registrarse" }));

    expect(await screen.findByText("Este correo electrónico ya está registrado.")).toBeInTheDocument();
    expect(screen.getByText("Este campo es obligatorio.")).toBeInTheDocument();
    expect(screen.getByText("Las contraseñas no coinciden.")).toBeInTheDocument();
    expect(screen.queryByText("Internal validation details")).not.toBeInTheDocument();
    expect(registerPatientMock).toHaveBeenCalledTimes(1);
  });
});
