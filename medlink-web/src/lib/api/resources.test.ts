import { describe, expect, it } from "vitest";

import { toApiPath } from "@/src/lib/api/resources";

describe("toApiPath", () => {
  it("removes the deployed WAR context path from absolute API links", () => {
    expect(
      toApiPath("http://localhost:8080/paw2025b-09/api/medics/2c71bb6e-e700-4d51-8c5d-66641341744c"),
    ).toBe("/medics/2c71bb6e-e700-4d51-8c5d-66641341744c");
  });

  it("preserves query parameters from collection links", () => {
    expect(
      toApiPath("/paw2025b-09/api/exams?medicId=2c71bb6e-e700-4d51-8c5d-66641341744c&page=1"),
    ).toBe("/exams?medicId=2c71bb6e-e700-4d51-8c5d-66641341744c&page=1");
  });
});
