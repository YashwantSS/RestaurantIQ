"use client";
import { useMemo, useState } from "react";
import Link from "next/link";
import { useQuery } from "@tanstack/react-query";
import {
  Activity,
  ArrowUpRight,
  CircleDollarSign,
  ClipboardCheck,
  ShoppingBag,
  Utensils,
} from "lucide-react";
import { api } from "@/lib/api";
import { currency, dateInput } from "@/lib/utils";
import { AppShell } from "@/components/layout/app-shell";
import { LoadingState, ErrorState } from "@/components/layout/page-state";
import { MetricCard } from "@/components/dashboard/metric-card";
import { OrderTrend } from "@/components/dashboard/order-trend";
import { OrderTable } from "@/components/dashboard/order-table";
export default function DashboardPage() {
  const [today] = useState(() => dateInput());
  const timezone = useMemo(
    () => Intl.DateTimeFormat().resolvedOptions().timeZone || "UTC",
    [],
  );
  const overview = useQuery({
    queryKey: ["overview", today, timezone],
    queryFn: () => api.overview(today, timezone),
  });
  const orders = useQuery({ queryKey: ["orders"], queryFn: api.orders });
  const menu = useQuery({ queryKey: ["items"], queryFn: api.items });
  const code = overview.data?.currency ?? "INR";
  return (
    <AppShell
      title="Overview"
      description="A quick read on how your restaurant is doing today."
      action={
        <Link href="/orders" className="btn btn-primary">
          <ShoppingBag size={16} /> New order
        </Link>
      }
    >
      {overview.isPending || orders.isPending || menu.isPending ? (
        <LoadingState />
      ) : overview.isError ? (
        <ErrorState message={overview.error.message} />
      ) : orders.isError ? (
        <ErrorState message={orders.error.message} />
      ) : (
        <>
          <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
            <MetricCard
              title="Today's sales"
              value={currency(overview.data.grossSales, code)}
              note={`${overview.data.paymentCount} payment${overview.data.paymentCount === 1 ? "" : "s"} recorded today`}
              icon={CircleDollarSign}
              accent="orange"
            />
            <MetricCard
              title="Orders today"
              value={String(overview.data.orderCount)}
              note={`${overview.data.paidOrderCount} fully paid`}
              icon={ShoppingBag}
              accent="blue"
            />
            <MetricCard
              title="Average paid order"
              value={currency(overview.data.averagePaidOrderValue, code)}
              note="Based on today's paid orders"
              icon={Activity}
              accent="green"
            />
            <MetricCard
              title="Menu items"
              value={menu.isError ? "—" : String(menu.data?.length ?? 0)}
              note={
                menu.isError
                  ? "Menu could not be loaded"
                  : "Items in this branch's menu"
              }
              icon={Utensils}
              accent="violet"
            />
          </div>
          <div className="mt-5 grid gap-5 xl:grid-cols-[1.55fr_1fr]">
            <section className="surface p-5 md:p-6">
              <div className="mb-4 flex items-start justify-between">
                <div>
                  <h2 className="font-bold text-slate-800">Order activity</h2>
                  <p className="mt-1 text-xs text-slate-400">
                    Latest 100 orders · last 14 days
                  </p>
                </div>
                <span className="rounded-lg bg-orange-50 p-2 text-[#c94f35]">
                  <Activity size={17} />
                </span>
              </div>
              <OrderTrend orders={orders.data} />
            </section>
            <section className="surface flex flex-col p-5 md:p-6">
              <div className="flex items-start justify-between">
                <div>
                  <h2 className="font-bold text-slate-800">
                    Today at a glance
                  </h2>
                  <p className="mt-1 text-xs text-slate-400">
                    Live branch summary
                  </p>
                </div>
                <span className="rounded-lg bg-emerald-50 p-2 text-emerald-600">
                  <ClipboardCheck size={17} />
                </span>
              </div>
              <div className="my-5 rounded-xl bg-[#f8f8f7] p-4">
                <p className="text-xs text-slate-500">Paid orders</p>
                <p className="mt-1 text-2xl font-bold text-slate-900">
                  {overview.data.paidOrderCount}
                  <span className="ml-2 text-sm font-normal text-slate-400">
                    of {overview.data.orderCount}
                  </span>
                </p>
                <div className="mt-3 h-1.5 overflow-hidden rounded-full bg-slate-200">
                  <div
                    className="h-full rounded-full bg-emerald-500"
                    style={{
                      width: `${overview.data.orderCount ? Math.min(100, (overview.data.paidOrderCount / overview.data.orderCount) * 100) : 0}%`,
                    }}
                  />
                </div>
              </div>
              <div className="mt-auto space-y-3">
                <Link
                  href="/menu"
                  className="flex items-center justify-between rounded-xl border border-slate-100 p-3 text-sm hover:bg-slate-50"
                >
                  <span className="flex items-center gap-2 text-slate-600">
                    <Utensils size={16} /> Manage your menu
                  </span>
                  <ArrowUpRight size={15} className="text-slate-400" />
                </Link>
                <Link
                  href="/analytics"
                  className="flex items-center justify-between rounded-xl border border-slate-100 p-3 text-sm hover:bg-slate-50"
                >
                  <span className="flex items-center gap-2 text-slate-600">
                    <Activity size={16} /> See daily analytics
                  </span>
                  <ArrowUpRight size={15} className="text-slate-400" />
                </Link>
              </div>
            </section>
          </div>
          <section className="surface mt-5 overflow-hidden">
            <div className="flex items-center justify-between px-5 py-4">
              <div>
                <h2 className="font-bold text-slate-800">Recent orders</h2>
                <p className="mt-1 text-xs text-slate-400">
                  The latest orders from this branch
                </p>
              </div>
              <Link
                href="/orders"
                className="text-xs font-semibold text-[#b84831]"
              >
                View all
              </Link>
            </div>
            <OrderTable orders={orders.data} code={code} />
          </section>
        </>
      )}
    </AppShell>
  );
}
