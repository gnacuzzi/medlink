import { describe, expect, it } from "vitest";

import { PAGE_SIZE_OPTIONS, pageFromSearchParams, pageSizeFromSearchParams } from "@/src/lib/hooks/use-url-list-state";

describe("URL list state parsers", () => {
  it("reads valid pagination values", () => {
    const params = new URLSearchParams("page=3&pageSize=20");

    expect(pageFromSearchParams(params)).toBe(3);
    expect(pageSizeFromSearchParams(params)).toBe(20);
  });

  it.each(["", "0", "11", "100", "invalid"])("falls back to the default page size for %j", (pageSize) => {
    const params = new URLSearchParams(pageSize ? `pageSize=${pageSize}` : "");

    expect(pageSizeFromSearchParams(params)).toBe(PAGE_SIZE_OPTIONS[0]);
  });
});
