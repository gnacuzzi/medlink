import { ApiError } from "@/src/lib/api/http";

export type ApiFieldErrors = Record<string, string>;
type Translate = (key: string) => string;

type ApiErrorPayload = {
  detail?: string;
  fieldErrors?:
    | Record<string, string>
    | Array<{ field?: string; message?: string }>
    | { entry?: Array<{ key?: string; value?: string }> };
  errors?: Array<{ field?: string; message?: string }>;
};

type ApiLikeError = {
  status?: number;
  payload?: unknown;
};

function getApiPayload(error: unknown): ApiErrorPayload | null {
  if (error instanceof ApiError && typeof error.payload === "object" && error.payload !== null) {
    return error.payload as ApiErrorPayload;
  }

  if (typeof error !== "object" || error === null) {
    return null;
  }

  const candidate = error as ApiLikeError;
  if (typeof candidate.payload !== "object" || candidate.payload === null) {
    return null;
  }

  return candidate.payload as ApiErrorPayload;
}

export function getApiFieldErrors(error: unknown): ApiFieldErrors {
  const payload = getApiPayload(error);
  if (!payload) {
    return {};
  }

  if (Array.isArray(payload.fieldErrors)) {
    return payload.fieldErrors.reduce<ApiFieldErrors>((acc, item) => {
      if (item.field && item.message && !acc[item.field]) {
        acc[item.field] = item.message;
      }
      return acc;
    }, {});
  }

  if (
    payload.fieldErrors &&
    !Array.isArray(payload.fieldErrors) &&
    "entry" in payload.fieldErrors &&
    Array.isArray(payload.fieldErrors.entry)
  ) {
    return payload.fieldErrors.entry.reduce<ApiFieldErrors>((acc, item) => {
      if (item.key && item.value && !acc[item.key]) {
        acc[item.key] = item.value;
      }
      return acc;
    }, {});
  }

  if (payload.fieldErrors && !Array.isArray(payload.fieldErrors)) {
    return payload.fieldErrors as ApiFieldErrors;
  }

  if (Array.isArray(payload.errors)) {
    return payload.errors.reduce<ApiFieldErrors>((acc, item) => {
      if (item.field && item.message && !acc[item.field]) {
        acc[item.field] = item.message;
      }
      return acc;
    }, {});
  }

  return {};
}

export function getApiDetail(error: unknown): string | null {
  const payload = getApiPayload(error);
  if (!payload) {
    return null;
  }
  return payload.detail ?? null;
}

export function translateApiFieldErrors(
  fieldErrors: ApiFieldErrors,
  t: Translate,
): ApiFieldErrors {
  return Object.fromEntries(
    Object.entries(fieldErrors).map(([field, message]) => [
      field,
      message === "alreadyExists"
        ? t(`validation.alreadyExists.${field}`)
        : message === "scheduleOverlap"
          ? t("schedulesPage.overlapError")
        : message === "Passwords must match"
          ? t("validation.passwordMismatch")
          : message,
    ]),
  );
}
