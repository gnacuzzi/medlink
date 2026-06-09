"use client";

import { createContext, useContext } from "react";

import type { CurrentUser } from "@/src/types/auth";

const SessionContext = createContext<CurrentUser | null>(null);

export function SessionProvider({
  children,
  currentUser,
}: {
  children: React.ReactNode;
  currentUser: CurrentUser | null;
}) {
  return <SessionContext.Provider value={currentUser}>{children}</SessionContext.Provider>;
}

export function useCurrentUser() {
  return useContext(SessionContext);
}

