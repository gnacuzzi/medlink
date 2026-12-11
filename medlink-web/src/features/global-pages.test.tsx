import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, describe, expect, it, vi } from "vitest";

import ErrorPage from "@/app/error";
import NotFound from "@/app/not-found";

vi.mock("next/link", () => ({
  default: ({ children, href }: { children: React.ReactNode; href: string }) => <a href={href}>{children}</a>,
}));
vi.mock("@/src/components/i18n/i18n-provider", () => {
  const t = (key: string) => key;
  return { useI18n: () => ({ t, locale: "es" }) };
});

afterEach(() => {
  vi.restoreAllMocks();
});

describe("páginas globales", () => {
  it("muestra el error global y permite reintentar o volver al inicio", async () => {
    vi.spyOn(console, "error").mockImplementation(() => {});
    const reset = vi.fn();

    render(<ErrorPage error={new Error("boom")} reset={reset} />);

    expect(screen.getByRole("heading", { name: "errorPage.title" })).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "errorPage.backHome" })).toHaveAttribute("href", "/dashboard");
    await userEvent.click(screen.getByRole("button", { name: "errorPage.retry" }));
    expect(reset).toHaveBeenCalledTimes(1);
    expect(screen.queryByText("boom")).not.toBeInTheDocument();
  });

  it("muestra la página 404 con un camino de vuelta al inicio", () => {
    render(<NotFound />);

    expect(screen.getByText("404")).toBeInTheDocument();
    expect(screen.getByRole("heading", { name: "notFound.title" })).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "notFound.backHome" })).toHaveAttribute("href", "/dashboard");
  });
});
