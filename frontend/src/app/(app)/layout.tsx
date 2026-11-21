"use client";
import { useEffect } from "react";
import { useRouter } from "next/navigation";
import { useQuery } from "@tanstack/react-query";
import { api } from "@/lib/api";
import { LoadingState, ErrorState } from "@/components/layout/page-state";

export default function WorkspaceLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  const router = useRouter();
  const { data, isPending, isError, error } = useQuery({
    queryKey: ["session"],
    queryFn: api.session,
    retry: false,
  });
  useEffect(() => {
    if (!isPending && !isError && data === null) router.replace("/login");
    if (isError && (error as { status?: number }).status === 401)
      router.replace("/login");
  }, [data, isPending, isError, error, router]);
  if (isPending || (!data && !isError))
    return (
      <div className="mx-auto max-w-6xl p-8">
        <LoadingState label="Checking your secure session…" />
      </div>
    );
  if (isError && (error as { status?: number }).status !== 401)
    return (
      <div className="mx-auto max-w-6xl p-8">
        <ErrorState
          message={
            error instanceof Error
              ? error.message
              : "Could not check your session."
          }
        />
      </div>
    );
  if (isError || !data)
    return (
      <div className="mx-auto max-w-6xl p-8">
        <LoadingState label="Sending you to sign in…" />
      </div>
    );
  return <>{children}</>;
}
