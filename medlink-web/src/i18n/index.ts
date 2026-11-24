import { enMessages } from "@/src/i18n/messages/en";
import { esMessages } from "@/src/i18n/messages/es";
import type { Locale, Messages } from "@/src/i18n/types";

export const DEFAULT_LOCALE: Locale = "es";

export const messagesByLocale: Record<Locale, Messages> = {
  es: esMessages,
  en: enMessages,
};

