import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";

import { PageSizeSelector } from "@/src/components/pagination/page-size-selector";

describe("PageSizeSelector", () => {
  it("offers the supported sizes and reports the selected value", async () => {
    const user = userEvent.setup();
    const onChange = vi.fn();

    render(<PageSizeSelector label="Items per page" onChange={onChange} value={10} />);

    const selector = screen.getByRole("combobox", { name: "Items per page" });
    expect(screen.getAllByRole("option").map((option) => option.textContent)).toEqual(["10", "20", "50"]);

    await user.selectOptions(selector, "20");

    expect(onChange).toHaveBeenCalledWith(20);
  });
});
