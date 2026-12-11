"use client";

import { useRef, type MouseEvent, type ReactNode } from "react";

const REPEATED_CLICK_WINDOW_MS = 600;

export function DownloadButton({ children, className, disabled, onDownload }: {
  children: ReactNode;
  className: string;
  disabled: boolean;
  onDownload: () => Promise<void>;
}) {
  const inProgress = useRef(false);
  const lastClickAt = useRef(-Infinity);

  async function handleClick(event: MouseEvent<HTMLButtonElement>) {
    const now = performance.now();
    if (event.detail > 1 || inProgress.current || now - lastClickAt.current < REPEATED_CLICK_WINDOW_MS) return;

    inProgress.current = true;
    lastClickAt.current = now;
    try {
      await onDownload();
    } catch (error) {
      lastClickAt.current = -Infinity;
      throw error;
    } finally {
      inProgress.current = false;
    }
  }

  return (
    <button className={className} disabled={disabled} onClick={handleClick} type="button">
      {children}
    </button>
  );
}
