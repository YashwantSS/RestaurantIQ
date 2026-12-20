"use client";
import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api } from "@/lib/api";
import { Badge } from "@/components/ui/badge";
import { BarChart3, ChefHat, ChevronDown, ClipboardList, LayoutDashboard, LogOut, Settings2, Utensils } from "lucide-react";

const links = [
  { href: "/dashboard", label: "Overview", icon: LayoutDashboard },
  { href: "/orders", label: "Orders", icon: ClipboardList },
  { href: "/menu", label: "Menu", icon: Utensils },
  { href: "/analytics", label: "Analytics", icon: BarChart3 },
  { href: "/workspace", label: "Workspace", icon: Settings2 },
];

export function AppShell({ children, title, description, action }: { children: React.ReactNode; title: string; description: string; action?: React.ReactNode }) {
  const path = usePathname(); const router = useRouter(); const qc = useQueryClient();
  const session = useQuery({ queryKey: ["session"], queryFn: api.session, retry: false });
  const logout = useMutation({ mutationFn: api.logout, onSettled: async () => { await qc.clear(); router.replace("/login"); } });
  return <div className="min-h-screen">
    <aside className="sidebar fixed inset-y-0 left-0 z-20 flex w-[248px] flex-col border-r border-slate-200/80 bg-white px-4 py-5">
      <Link href="/dashboard" className="mb-9 flex items-center gap-3 px-2"><span className="grid h-10 w-10 place-items-center rounded-xl bg-[#c94f35] text-white"><ChefHat size={22}/></span><span><strong className="block text-[16px] tracking-tight">Restaurant<span className="text-[#c94f35]">IQ</span></strong><span className="text-[11px] text-slate-400">OPERATIONS, MADE CLEAR</span></span></Link>
      <div className="px-3 pb-2 text-[10px] font-bold tracking-[.12em] text-slate-400">WORKSPACE</div>
      <nav className="space-y-1">{links.filter(({ href }) => href !== "/workspace" || session.data?.role === "OWNER" || session.data?.role === "MANAGER").map(({href,label,icon:Icon}) => <Link key={href} href={href} className={`nav-link ${path.startsWith(href) ? "active" : ""}`}><Icon size={18}/>{label}</Link>)}</nav>
      <div className="mt-auto space-y-4">
        <div className="rounded-xl border border-orange-100 bg-orange-50/70 p-3"><div className="flex items-center gap-2 text-sm font-semibold text-slate-700"><span className="h-2 w-2 rounded-full bg-emerald-500"/>{session.data?.role === "DEMO" ? "Read-only demo" : "Branch-scoped session"}</div><p className="mt-1 text-xs leading-5 text-slate-500">{session.data?.role === "DEMO" ? "Explore sample menus, orders and analytics. Changes are disabled." : "Your login is tied to one branch. Sign in with a user assigned to another branch to switch."}</p></div>
        <button onClick={() => logout.mutate()} className="nav-link w-full text-left"><LogOut size={17}/>Sign out</button>
        <div className="flex items-center gap-3 border-t border-slate-100 px-2 pt-4"><div className="grid h-9 w-9 place-items-center rounded-full bg-slate-100 text-sm font-bold text-slate-600">{session.data?.role?.slice(0,1) ?? "R"}</div><div className="min-w-0 flex-1"><p className="truncate text-sm font-semibold">Restaurant team</p><p className="text-xs text-slate-400">{session.data?.role?.toLowerCase() ?? "Workspace"}</p></div><ChevronDown size={15} className="text-slate-400"/></div>
      </div>
    </aside>
    <div className="md:pl-[248px]">
      <header className="sticky top-0 z-10 flex h-[68px] items-center justify-between border-b border-slate-200/80 bg-white/90 px-5 backdrop-blur md:px-8"><div className="flex items-center gap-3"><span className="grid h-9 w-9 place-items-center rounded-xl bg-orange-50 text-[#c94f35] md:hidden"><ChefHat size={19}/></span><span className="hidden text-xs text-slate-400 md:inline">Workspace</span><span className="hidden text-slate-300 md:inline">/</span><span className="text-sm font-semibold text-slate-700">{title}</span></div><div className="flex items-center gap-2"><Badge className="bg-emerald-50 text-emerald-700">●&nbsp; API data</Badge></div></header>
      <nav className="flex gap-1 overflow-x-auto border-b border-slate-200/80 bg-white px-3 py-2 md:hidden">{links.filter(({ href }) => href !== "/workspace" || session.data?.role === "OWNER" || session.data?.role === "MANAGER").map(({ href, label, icon: Icon }) => <Link key={href} href={href} className={`flex shrink-0 items-center gap-2 rounded-lg px-3 py-2 text-xs font-semibold ${path.startsWith(href) ? "bg-orange-50 text-[#b84831]" : "text-slate-500"}`}><Icon size={15}/>{label}</Link>)}</nav>
      <main className="mx-auto max-w-[1480px] px-5 pb-12 pt-7 md:px-8"><div className="mb-7 flex flex-wrap items-end justify-between gap-4"><div><h1 className="text-[26px] font-bold tracking-[-.04em] text-slate-900">{title}</h1><p className="mt-1 text-sm text-slate-500">{description}</p></div>{action}</div>{children}</main>
    </div>
  </div>;
}
