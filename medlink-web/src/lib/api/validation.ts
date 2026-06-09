import { ApiError } from "@/src/lib/api/http";

export type ApiFieldErrors = Record<string, string>;

type ApiErrorPayload = {
  detail?: string;
  fieldErrors?:
    | Record<string, string>
    | Array<{ field?: string; message?: string }>
    | { entry?: Array<{ key?: string; value?: string }> };
  errors?: Array<{ field?: string; message?: string }>;
};

export function getApiFieldErrors(error: unknown): ApiFieldErrors {
  if (!(error instanceof ApiError) || typeof error.payload !== "object" || error.payload === null) {
    return {};
  }

  const payload = error.payload as ApiErrorPayload;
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
    return payload.fieldErrors;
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
  if (!(error instanceof ApiError) || typeof error.payload !== "object" || error.payload === null) {
    return null;
  }

  const payload = error.payload as ApiErrorPayload;
  return payload.detail ?? null;
}
