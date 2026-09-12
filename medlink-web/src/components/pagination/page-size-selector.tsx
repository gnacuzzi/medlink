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
      <select
        aria-label={label}
        className="h-10 rounded-xl border border-slate-200 bg-white px-3 text-sm text-slate-700 outline-none transition focus:border-[#0d47a1]"
        onChange={(event) => onChange(Number(event.target.value) as PageSize)}
        value={value}
      >
        {PAGE_SIZE_OPTIONS.map((option) => (
          <option key={option} value={option}>
            {option}
          </option>
        ))}
      </select>
    </label>
  );
}
