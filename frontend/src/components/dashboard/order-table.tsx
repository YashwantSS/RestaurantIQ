import Link from "next/link";
import { ArrowUpRight } from "lucide-react";
import { Badge } from "@/components/ui/badge";
import { currency, dateTime } from "@/lib/utils";
import type { Order } from "@/lib/types";
export function OrderTable({ orders, code }: { orders: Order[]; code: string }) {
  const list = orders.slice(0, 6);
  if (!list.length) return <div className="p-8 text-center text-sm text-slate-500">No orders yet. Create your first order from the Orders page.</div>;
  return <div className="overflow-x-auto"><table className="w-full text-left text-sm"><thead className="border-y border-slate-100 bg-slate-50/70 text-[11px] font-semibold uppercase tracking-wide text-slate-400"><tr><th className="px-5 py-3">Order</th><th className="px-5 py-3">Placed</th><th className="px-5 py-3">Items</th><th className="px-5 py-3">Total</th><th className="px-5 py-3">Status</th></tr></thead><tbody className="divide-y divide-slate-100">{list.map((o) => <tr key={o.id} className="hover:bg-slate-50/60"><td className="px-5 py-3.5 font-semibold text-slate-700">#{o.id.slice(0, 8).toUpperCase()}</td><td className="whitespace-nowrap px-5 py-3.5 text-slate-500">{dateTime(o.createdAt)}</td><td className="px-5 py-3.5 text-slate-500">{o.items.reduce((n, i) => n + i.quantity, 0)} items</td><td className="px-5 py-3.5 font-semibold text-slate-800">{currency(o.total, code)}</td><td className="px-5 py-3.5"><Badge className={o.status === "PAID" ? "bg-emerald-50 text-emerald-700" : o.status === "CANCELLED" ? "bg-slate-100 text-slate-500" : "bg-amber-50 text-amber-700"}>{o.status === "OPEN" ? "Awaiting payment" : o.status.toLowerCase()}</Badge></td></tr>)}</tbody></table><div className="border-t border-slate-100 px-5 py-3"><Link href="/orders" className="inline-flex items-center gap-1 text-xs font-semibold text-[#b84831] hover:underline">All orders <ArrowUpRight size={13}/></Link></div></div>;
}
