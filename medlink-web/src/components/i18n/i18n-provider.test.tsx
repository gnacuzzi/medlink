import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";

import { I18nProvider, useI18n } from "@/src/components/i18n/i18n-provider";

function Probe() {
  const { locale, t } = useI18n();
  return (
    <div>
      <span data-testid="locale">{locale}</span>
      <span data-testid="title">{t("login.title")}</span>
      <span data-testid="interpolated">{t("examsPage.pageIndicator", { page: 2, total: 5 })}</span>
    </div>
  );
}

describe("I18nProvider", () => {
  it("usa español cuando el browser solo reporta español", () => {
    Object.defineProperty(window.navigator, "languages", {
      configurable: true,
      value: ["es-AR"],
    });
    Object.defineProperty(window.navigator, "language", {
      configurable: true,
      value: "es-AR",
    });

    render(
      <I18nProvider>
        <Probe />
      </I18nProvider>,
    );

    expect(screen.getByTestId("locale").textContent).toBe("es");
    expect(screen.getByTestId("title").textContent).toBe("Iniciar Sesión");
    expect(screen.getByTestId("interpolated").textContent).toBe("Página 2 de 5");
  });

  it("usa inglés si alguna señal del browser reporta inglés", () => {
    Object.defineProperty(window.navigator, "languages", {
      configurable: true,
      value: ["es-AR", "en-US"],
    });
    Object.defineProperty(window.navigator, "language", {
      configurable: true,
      value: "es-AR",
    });

    render(
      <I18nProvider>
        <Probe />
      </I18nProvider>,
    );

    expect(screen.getByTestId("locale").textContent).toBe("en");
    expect(screen.getByTestId("title").textContent).toBe("Sign in");
  });

  it("devuelve la key cuando no existe la traducción", () => {
    function MissingKey() {
      const { t } = useI18n();
      return <span data-testid="missing">{t("no.existe.esta.key")}</span>;
    }

    render(
      <I18nProvider>
        <MissingKey />
      </I18nProvider>,
    );

    expect(screen.getByTestId("missing").textContent).toBe("no.existe.esta.key");
  });
});
