"use client";
import Link from "next/link";
import { useState } from "react";
import { z } from "zod";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { useMutation } from "@tanstack/react-query";
import { ArrowRight, Check, Copy, LoaderCircle } from "lucide-react";
import { api } from "@/lib/api";
import type { RegisterResult } from "@/lib/types";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";

const schema = z.object({ organizationName: z.string().trim().min(1).max(160), branchName: z.string().trim().min(1).max(120), ownerName: z.string().trim().min(1).max(100), email: z.string().email().max(254), password: z.string().min(10).max(100), currency: z.string().length(3) });
type Values = z.infer<typeof schema>;
export function RegisterForm() {
  const [result, setResult] = useState<RegisterResult | null>(null); const [error, setError] = useState(""); const [copied, setCopied] = useState(false);
  const form = useForm<Values>({ resolver: zodResolver(schema), defaultValues: { organizationName: "", branchName: "", ownerName: "", email: "", password: "", currency: "INR" } });
  const mutation = useMutation({ mutationFn: api.register, onSuccess: (value) => { setError(""); setResult(value); }, onError: (e: Error) => setError(e.message) });
  if (result) return <section className="w-full max-w-[430px]"><div className="mb-5 grid h-12 w-12 place-items-center rounded-full bg-emerald-50 text-emerald-600"><Check size={23}/></div><p className="eyebrow">Workspace created</p><h2 className="mt-2 text-3xl font-bold tracking-[-.04em]">You’re ready to sign in.</h2><p className="mt-3 text-sm leading-6 text-slate-500">Registration created your workspace and owner account. The backend requires this organization ID at sign-in, so save it somewhere safe.</p><div className="mt-6 rounded-xl border border-slate-200 bg-slate-50 p-4"><p className="eyebrow">Organization ID</p><div className="mt-2 flex items-center gap-2"><code className="min-w-0 flex-1 break-all text-sm text-slate-800">{result.organizationId}</code><button className="btn btn-secondary shrink-0 px-3 py-2" onClick={async () => { await navigator.clipboard.writeText(result.organizationId); setCopied(true); }} aria-label="Copy organization ID">{copied ? <Check size={16}/> : <Copy size={16}/>}</button></div></div><Link href={`/login?organizationId=${result.organizationId}`} className="btn btn-primary mt-5 w-full py-3">Continue to sign in <ArrowRight size={16}/></Link></section>;
  return <form onSubmit={form.handleSubmit((v) => mutation.mutate(v))} className="w-full max-w-[430px]">
    <div className="mb-6"><p className="eyebrow">Get started</p><h2 className="mt-2 text-3xl font-bold tracking-[-.04em]">Create your workspace</h2><p className="mt-2 text-sm leading-6 text-slate-500">Start with your restaurant and first branch. You can add staff and more branches later.</p></div>
    {error && <p role="alert" className="mb-4 rounded-xl border border-rose-200 bg-rose-50 p-3 text-sm text-rose-700">{error}</p>}
    <label className="mb-3 block text-sm font-semibold text-slate-700">Restaurant name<input className="input mt-1.5" placeholder="The Good Plate" {...form.register("organizationName")}/></label>
    <div className="mb-3 grid grid-cols-2 gap-3"><label className="block text-sm font-semibold text-slate-700">First branch<input className="input mt-1.5" placeholder="Downtown" {...form.register("branchName")}/></label><label className="block text-sm font-semibold text-slate-700">Currency<div className="mt-1.5"><Select value={form.watch("currency")} onValueChange={(v) => form.setValue("currency", v)}><SelectTrigger><SelectValue/></SelectTrigger><SelectContent>{["INR","USD","EUR","GBP","AUD","CAD","SGD","AED"].map((v)=><SelectItem value={v} key={v}>{v}</SelectItem>)}</SelectContent></Select></div></label></div>
    <label className="mb-3 block text-sm font-semibold text-slate-700">Your name<input className="input mt-1.5" placeholder="Alex Morgan" autoComplete="name" {...form.register("ownerName")}/></label>
    <label className="mb-3 block text-sm font-semibold text-slate-700">Work email<input className="input mt-1.5" type="email" placeholder="you@restaurant.com" autoComplete="email" {...form.register("email")}/></label>
    <label className="mb-5 block text-sm font-semibold text-slate-700">Password<input className="input mt-1.5" type="password" placeholder="At least 10 characters" autoComplete="new-password" {...form.register("password")}/></label>
    <button className="btn btn-primary w-full py-3" disabled={mutation.isPending}>{mutation.isPending ? <LoaderCircle className="animate-spin" size={17}/> : <>Create workspace <ArrowRight size={16}/></>}</button><p className="mt-5 text-center text-sm text-slate-500">Already have a workspace? <Link className="font-semibold text-[#b84831] hover:underline" href="/login">Sign in</Link></p>
  </form>;
}
