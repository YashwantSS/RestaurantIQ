"use client";
import Link from "next/link";
import { z } from "zod";
import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { ArrowRight, LoaderCircle } from "lucide-react";
import { api } from "@/lib/api";

const schema = z.object({ organizationId: z.string().uuid("Enter the workspace ID from setup"), email: z.string().email("Enter a valid email"), password: z.string().min(1, "Enter your password") });
type FormValues = z.infer<typeof schema>;
export function LoginForm() {
  const router = useRouter(); const qc = useQueryClient(); const [error, setError] = useState("");
  const form = useForm<FormValues>({ resolver: zodResolver(schema), defaultValues: { organizationId: "", email: "", password: "" } });
  useEffect(() => { const id = new URLSearchParams(window.location.search).get("organizationId"); if (id) form.setValue("organizationId", id); }, [form]);
  const mutation = useMutation({ mutationFn: api.login, onSuccess: (session) => { setError(""); qc.setQueryData(["session"], session); router.replace("/dashboard"); }, onError: (e: Error) => setError(e.message) });
  const demo = useMutation({ mutationFn: api.demo, onSuccess: (session) => { qc.clear(); qc.setQueryData(["session"], session); router.replace("/dashboard"); }, onError: (e: Error) => setError(e.message) });
  return <form onSubmit={form.handleSubmit((v) => mutation.mutate(v))} className="w-full max-w-[410px]">
    <div className="mb-8"><p className="eyebrow">Welcome back</p><h2 className="mt-2 text-3xl font-bold tracking-[-.04em]">Sign in to your workspace</h2><p className="mt-2 text-sm leading-6 text-slate-500">Use the workspace ID you received when you set up RestaurantIQ.</p></div>
    {error && <p role="alert" className="mb-4 rounded-xl border border-rose-200 bg-rose-50 p-3 text-sm text-rose-700">{error}</p>}
    <label className="mb-4 block text-sm font-semibold text-slate-700">Workspace ID<input className="input mt-2 font-mono text-sm" placeholder="xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx" {...form.register("organizationId")}/>{form.formState.errors.organizationId && <span className="mt-1 block text-xs text-rose-600">{form.formState.errors.organizationId.message}</span>}</label>
    <label className="mb-4 block text-sm font-semibold text-slate-700">Email address<input className="input mt-2" type="email" placeholder="you@restaurant.com" autoComplete="email" {...form.register("email")}/>{form.formState.errors.email && <span className="mt-1 block text-xs text-rose-600">{form.formState.errors.email.message}</span>}</label>
    <label className="mb-6 block text-sm font-semibold text-slate-700">Password<input className="input mt-2" type="password" placeholder="Your password" autoComplete="current-password" {...form.register("password")}/>{form.formState.errors.password && <span className="mt-1 block text-xs text-rose-600">{form.formState.errors.password.message}</span>}</label>
    <button className="btn btn-primary w-full py-3" disabled={mutation.isPending}>{mutation.isPending ? <LoaderCircle className="animate-spin" size={17}/> : <>Sign in <ArrowRight size={16}/></>}</button>
    {process.env.NEXT_PUBLIC_DEMO_ENABLED === "true" && <button type="button" className="btn btn-secondary mt-3 w-full py-3" disabled={demo.isPending} onClick={() => demo.mutate()}>{demo.isPending ? "Opening demo…" : "Explore read-only demo"}</button>}
    {process.env.NEXT_PUBLIC_DEMO_ENABLED !== "true" && <p className="mt-6 text-center text-sm text-slate-500">New to RestaurantIQ? <Link className="font-semibold text-[#b84831] hover:underline" href="/register">Create a workspace</Link></p>}
  </form>;
}
