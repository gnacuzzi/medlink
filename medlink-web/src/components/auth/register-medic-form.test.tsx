import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";

import { RegisterMedicForm } from "@/src/components/auth/register-medic-form";
import { I18nProvider } from "@/src/components/i18n/i18n-provider";
import { ApiError } from "@/src/lib/api/http";
import { registerMedic } from "@/src/lib/api/registration";
import { clearAccessToken, clearRefreshToken } from "@/src/lib/auth/access-token";

vi.mock("@/src/lib/api/registration", () => ({ registerMedic: vi.fn() }));
const replace = vi.fn();
vi.mock("next/navigation", () => ({ useRouter: () => ({ replace }) }));

const registerMedicMock = vi.mocked(registerMedic);

beforeEach(() => {
  registerMedicMock.mockReset();
  replace.mockReset();
  Object.defineProperty(window.navigator, "language", { configurable: true, value: "es-AR" });
  Object.defineProperty(window.navigator, "languages", { configurable: true, value: ["es-AR"] });
});

afterEach(() => {
  vi.unstubAllGlobals();
  clearAccessToken();
  clearRefreshToken();
});

describe("RegisterMedicForm", () => {
  it("inicia sesión después de que el alta se confirma", async () => {
    registerMedicMock.mockResolvedValueOnce({});
    vi.stubGlobal("fetch", vi.fn().mockResolvedValueOnce(new Response('{"tokenType":"Bearer"}', {
      headers: { "Content-Type": "application/json", "X-Access-Token": "access", "X-Refresh-Token": "refresh" },
    })));
    render(<I18nProvider><RegisterMedicForm /></I18nProvider>);
    await userEvent.type(screen.getByLabelText("Correo electrónico"), "medic@example.com");
    await userEvent.type(screen.getByLabelText("Contraseña", { exact: true }), "password");
    await userEvent.type(screen.getByLabelText("Confirmar contraseña"), "password");

    await userEvent.click(screen.getByRole("button", { name: "Registrarse" }));

    await waitFor(() => expect(replace).toHaveBeenCalledWith("/dashboard"));
    expect(window.localStorage.getItem("medlink.accessToken")).toBe("access");
    expect(window.localStorage.getItem("medlink.refreshToken")).toBe("refresh");
  });
  it("preselecciona 30 minutos y permite elegir una duración recomendada", async () => {
    render(<I18nProvider><RegisterMedicForm /></I18nProvider>);

    const durationInput = screen.getByRole("spinbutton", { name: "Duración de turno (minutos)" });
    expect(durationInput).toHaveValue(30);
    expect(screen.getByRole("button", { name: "30 min" })).toHaveAttribute("aria-pressed", "true");

    await userEvent.click(screen.getByRole("button", { name: "45 min" }));

    expect(durationInput).toHaveValue(45);
    expect(screen.getByRole("button", { name: "45 min" })).toHaveAttribute("aria-pressed", "true");
  });

  it("muestra formato, regla cruzada y unicidad juntos y localizados", async () => {
    registerMedicMock.mockRejectedValueOnce(new ApiError("fail", 422, {
      detail: "Internal validation details",
      errors: [
        { field: "email", message: "alreadyExists" },
        { field: "mobile", message: "Invalid mobile format" },
        { field: "repeatPassword", message: "Passwords must match" },
      ],
    }));

    render(<I18nProvider><RegisterMedicForm /></I18nProvider>);
    await userEvent.click(screen.getByRole("button", { name: "Registrarse" }));

    expect(await screen.findByText("Este correo electrónico ya está registrado.")).toBeInTheDocument();
    expect(screen.getByText("Revisá el valor de este campo.")).toBeInTheDocument();
    expect(screen.getByText("Las contraseñas no coinciden.")).toBeInTheDocument();
    expect(screen.queryByText("Internal validation details")).not.toBeInTheDocument();
    expect(registerMedicMock).toHaveBeenCalledTimes(1);
  });
});
