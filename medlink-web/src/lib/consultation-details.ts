import type { Locale } from "@/src/i18n/types";

export type ConsultationForm = {
  price: string;
  coverages: string;
};

export type ConsultationPayload = {
  appointmentPrice?: number;
  acceptedCoverageNames?: string[];
};

export function parseConsultationForm({ price, coverages }: ConsultationForm) {
  const amount = price.trim().replace(",", ".");
  const names = coverages.split(/\r?\n/).map((name) => name.trim()).filter(Boolean);
  return {
    price: amount === "" ? undefined : Number(amount),
    names,
    invalidPrice: amount !== "" && !/^\d{1,8}(?:\.\d{1,2})?$/.test(amount),
    invalidCoverages: names.length > 20 || names.some((name) => name.length > 100),
  };
}

export function formatConsultationPrice(price: number | string | null | undefined, locale: Locale) {
  const amount = Number(price);
  return Number.isFinite(amount) && amount > 0
    ? new Intl.NumberFormat(locale === "es" ? "es-AR" : "en", {
        style: "currency", currency: "ARS", currencyDisplay: "code",
      }).format(amount)
    : null;
}
