"use client";

import { useRef, useState } from "react";

export function useSubmission() {
  const pending = useRef(false);
  const [isSubmitting, setIsSubmitting] = useState(false);

  function startSubmission() {
    if (pending.current) return false;

    pending.current = true;
    setIsSubmitting(true);
    return true;
  }

  function finishSubmission() {
    pending.current = false;
    setIsSubmitting(false);
  }

  return { isSubmitting, startSubmission, finishSubmission };
}
