import type { LucideIcon } from "lucide-react";
export function MetricCard({ title, value, note, icon: Icon, accent = "orange" }: { title: string; value: string; note: string; icon: LucideIcon; accent?: "orange" | "green" | "blue" | "violet" }) {
  const styles = { orange: "bg-orange-50 text-[#c94f35]", green: "bg-emerald-50 text-emerald-600", blue: "bg-blue-50 text-blue-600", violet: "bg-violet-50 text-violet-600" };
  return <div className="surface p-5"><div className="flex items-start justify-between"><div><p className="text-sm font-medium text-slate-500">{title}</p><p className="mt-3 text-[28px] font-bold tracking-[-.04em] text-slate-900">{value}</p></div><div className={`grid h-10 w-10 place-items-center rounded-xl ${styles[accent]}`}><Icon size={19}/></div></div><p className="mt-3 text-xs text-slate-400">{note}</p></div>;
}
