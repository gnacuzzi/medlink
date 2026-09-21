import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";

import { RegisterPatientForm } from "@/src/components/auth/register-patient-form";
import { I18nProvider } from "@/src/components/i18n/i18n-provider";
import { ApiError } from "@/src/lib/api/http";
import { registerPatient } from "@/src/lib/api/registration";

vi.mock("@/src/lib/api/registration", () => ({ registerPatient: vi.fn() }));
vi.mock("next/navigation", () => ({ useRouter: () => ({ push: vi.fn() }) }));

const registerPatientMock = vi.mocked(registerPatient);

beforeEach(() => {
  registerPatientMock.mockReset();
  Object.defineProperty(window.navigator, "language", { configurable: true, value: "es-AR" });
  Object.defineProperty(window.navigator, "languages", { configurable: true, value: ["es-AR"] });
});

describe("RegisterPatientForm", () => {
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
