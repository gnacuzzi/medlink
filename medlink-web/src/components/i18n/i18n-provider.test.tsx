import { act, render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";

import { I18nProvider, useI18n } from "@/src/components/i18n/i18n-provider";

function Probe() {
  const { locale, setLocale, t } = useI18n();
  return (
    <div>
      <span data-testid="locale">{locale}</span>
      <span data-testid="title">{t("login.title")}</span>
      <span data-testid="interpolated">{t("examsPage.pageIndicator", { page: 2, total: 5 })}</span>
      <button onClick={() => setLocale("en")} type="button">
        switch
      </button>
    </div>
  );
}

describe("I18nProvider", () => {
  it("usa el locale guardado en localStorage, traduce e interpola parámetros", () => {
    window.localStorage.setItem("medlink.locale", "es");

    render(
      <I18nProvider>
        <Probe />
      </I18nProvider>,
    );

    expect(screen.getByTestId("locale").textContent).toBe("es");
    expect(screen.getByTestId("title").textContent).toBe("Iniciar Sesión");
    expect(screen.getByTestId("interpolated").textContent).toBe("Página 2 de 5");
  });

  it("setLocale cambia el idioma y lo persiste en localStorage", () => {
    window.localStorage.setItem("medlink.locale", "es");

    render(
      <I18nProvider>
        <Probe />
      </I18nProvider>,
    );

    expect(screen.getByTestId("title").textContent).toBe("Iniciar Sesión");

    act(() => {
      screen.getByRole("button", { name: "switch" }).click();
    });

    expect(screen.getByTestId("locale").textContent).toBe("en");
    expect(screen.getByTestId("title").textContent).not.toBe("Iniciar Sesión");
    expect(window.localStorage.getItem("medlink.locale")).toBe("en");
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
