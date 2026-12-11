import { render, screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";

import LoginPage from "@/app/login/page";
import { I18nProvider } from "@/src/components/i18n/i18n-provider";

vi.mock("next/navigation", () => ({
  useRouter: () => ({ replace: vi.fn(), push: vi.fn(), refresh: vi.fn() }),
  useSearchParams: () => new URLSearchParams(),
}));

function renderPage(language: string) {
  Object.defineProperty(window.navigator, "languages", {
    configurable: true,
    value: [language],
  });
  Object.defineProperty(window.navigator, "language", {
    configurable: true,
    value: language,
  });

  return render(
    <I18nProvider>
      <LoginPage />
    </I18nProvider>,
  );
}

describe("LoginPage", () => {
  it("identifica la aplicación con su logo y un único heading principal", () => {
    const { container } = renderPage("es-AR");

    const logo = container.querySelector("img");
    expect(logo).toBeInTheDocument();
    expect(logo?.getAttribute("src")).toContain("logo.png");
    expect(screen.getByRole("heading", { level: 1, name: "Medlink" })).toBeInTheDocument();
    expect(screen.getAllByRole("heading")).toHaveLength(1);
  });

  it("mantiene internacionalizado el texto del encabezado", () => {
    renderPage("en-US");

    expect(screen.getByRole("heading", { level: 1, name: "Medlink" })).toBeInTheDocument();
    expect(screen.getByText("Access your account")).toBeInTheDocument();
  });
});
