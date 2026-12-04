import { PAGE_SIZE_OPTIONS, type PageSize } from "@/src/lib/hooks/use-url-list-state";

type PageSizeSelectorProps = {
  label: string;
  onChange: (pageSize: PageSize) => void;
  value: PageSize;
};

export function PageSizeSelector({ label, onChange, value }: PageSizeSelectorProps) {
  return (
    <label className="flex items-center gap-2 text-sm text-slate-600">
      <span>{label}</span>
      <span className="relative inline-flex text-slate-700">
        <select
          aria-label={label}
          className="h-10 appearance-none rounded-xl border border-slate-200 bg-white pr-11 pl-3 text-sm outline-none transition focus:border-[#0d47a1]"
          onChange={(event) => onChange(Number(event.target.value) as PageSize)}
          value={value}
        >
          {PAGE_SIZE_OPTIONS.map((option) => (
            <option key={option} value={option}>
              {option}
            </option>
          ))}
        </select>
        <svg
          aria-hidden="true"
          className="pointer-events-none absolute top-1/2 right-4 size-3 -translate-y-1/2"
          fill="none"
          viewBox="0 0 12 12"
        >
          <path d="M2 4l4 4 4-4" stroke="currentColor" strokeLinecap="round" strokeLinejoin="round" />
        </svg>
      </span>
    </label>
  );
}
