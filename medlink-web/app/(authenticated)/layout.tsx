import { Suspense } from "react";

import { AuthenticatedShell } from "@/src/components/auth/authenticated-shell";

export default function AuthenticatedLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <Suspense>
      <AuthenticatedShell>{children}</AuthenticatedShell>
    </Suspense>
  );
}
