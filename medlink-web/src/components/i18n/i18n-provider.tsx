"use client";

import {
  createContext,
  useContext,
  useEffect,
  useMemo,
  useSyncExternalStore,
  type ReactNode,
} from "react";

import { DEFAULT_LOCALE, messagesByLocale } from "@/src/i18n";
import type { Locale, Messages } from "@/src/i18n/types";

type I18nContextValue = {
  locale: Locale;
  t: (key: string, params?: Record<string, string | number>) => string;
};

const I18nContext = createContext<I18nContextValue | null>(null);

function readLocale(): Locale {
  if (typeof window === "undefined") {
    return DEFAULT_LOCALE;
  }

  const browserLanguages = [
    window.navigator.language,
    ...(window.navigator.languages ?? []),
  ]
    .filter(Boolean)
    .map((language) => language.toLowerCase());

  if (browserLanguages.some((language) => language.startsWith("en"))) {
    return "en";
  }

  return browserLanguages.some((language) => language.startsWith("es")) ? "es" : DEFAULT_LOCALE;
}

function readServerLocale(): Locale {
  return DEFAULT_LOCALE;
}

function subscribeToBrowserLocale(onStoreChange: () => void) {
  if (typeof window === "undefined") {
    return () => {};
  }

  const timeoutId = window.setTimeout(onStoreChange, 0);
  window.addEventListener("languagechange", onStoreChange);
  return () => {
    window.clearTimeout(timeoutId);
    window.removeEventListener("languagechange", onStoreChange);
  };
}

function getMessage(messages: Messages, key: string): string | null {
  const parts = key.split(".");
  let current: string | Messages | undefined = messages;

  for (const part of parts) {
    if (typeof current !== "object" || current === null || !(part in current)) {
      return null;
    }
    current = current[part];
  }

  return typeof current === "string" ? current : null;
}

function interpolate(template: string, params?: Record<string, string | number>) {
  if (!params) {
    return template;
  }

  return template.replace(/\{(\w+)\}/g, (_, paramName: string) => {
    const value = params[paramName];
    return value === undefined ? `{${paramName}}` : String(value);
  });
}

export function I18nProvider({ children }: { children: ReactNode }) {
  const locale = useSyncExternalStore(subscribeToBrowserLocale, readLocale, readServerLocale);

  useEffect(() => {
    document.documentElement.lang = locale;
  }, [locale]);

  const value = useMemo<I18nContextValue>(() => {
    return {
      locale,
      t(key, params) {
        const currentMessage =
          getMessage(messagesByLocale[locale], key) ??
          getMessage(messagesByLocale[DEFAULT_LOCALE], key) ??
          key;

        return interpolate(currentMessage, params);
      },
    };
  }, [locale]);

  return <I18nContext.Provider value={value}>{children}</I18nContext.Provider>;
}

export function useI18n() {
  const context = useContext(I18nContext);

  if (!context) {
    throw new Error("useI18n must be used within I18nProvider");
  }

  return context;
}
