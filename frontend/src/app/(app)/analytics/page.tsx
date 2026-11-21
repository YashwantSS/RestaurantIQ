"use client";
import { useMemo, useState } from "react";
import { useQuery } from "@tanstack/react-query";
import {
  Activity,
  CalendarDays,
  CircleDollarSign,
  ClipboardCheck,
  CreditCard,
} from "lucide-react";
import { api } from "@/lib/api";
import { currency, dateInput } from "@/lib/utils";
import { AppShell } from "@/components/layout/app-shell";
import { MetricCard } from "@/components/dashboard/metric-card";
import { LoadingState, ErrorState } from "@/components/layout/page-state";
import { OrderTrend } from "@/components/dashboard/order-trend";

export default function AnalyticsPage() {
  const [date, setDate] = useState(() => dateInput());
  const timezone = useMemo(
    () => Intl.DateTimeFormat().resolvedOptions().timeZone || "UTC",
    [],
  );
  const overview = useQuery({
    queryKey: ["overview", date, timezone],
    queryFn: () => api.overview(date, timezone),
  });
  const orders = useQuery({ queryKey: ["orders"], queryFn: api.orders });
  const code = overview.data?.currency ?? "USD";
  return (
    <AppShell
      title="Analytics"
      description="Daily sales and order performance for your selected date."
      action={
        <label className="flex items-center gap-2 rounded-xl border border-slate-200 bg-white px-3">
          <CalendarDays size={16} className="text-slate-400" />
          <input
            className="py-2 text-sm outline-none"
            type="date"
            value={date}
            max={dateInput()}
            onChange={(e) => setDate(e.target.value)}
          />
        </label>
      }
    >
      {overview.isPending ? (
        <LoadingState />
      ) : overview.isError ? (
        <ErrorState message={overview.error.message} />
      ) : (
        <>
          <div className="mb-5 flex items-center gap-2 rounded-xl border border-slate-200 bg-white px-4 py-3 text-xs text-slate-500">
            <CalendarDays size={15} /> Metrics for{" "}
            <strong className="text-slate-700">
              {new Intl.DateTimeFormat(undefined, { dateStyle: "full" }).format(
                new Date(`${date}T12:00:00`),
              )}
            </strong>
            <span>·</span>
            <span>Timezone: {timezone}</span>
          </div>
          <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
            <MetricCard
              title="Gross sales"
              value={currency(overview.data.grossSales, code)}
              note="Payments recorded on this date"
              icon={CircleDollarSign}
            />
            <MetricCard
              title="Orders placed"
              value={String(overview.data.orderCount)}
              note={`${overview.data.paidOrderCount} orders fully paid`}
              icon={ClipboardCheck}
              accent="blue"
            />
            <MetricCard
              title="Payments recorded"
              value={String(overview.data.paymentCount)}
              note="Includes multiple records for split payments"
              icon={CreditCard}
              accent="green"
            />
            <MetricCard
              title="Average paid order"
              value={currency(overview.data.averagePaidOrderValue, code)}
              note="Average total of paid orders placed this date"
              icon={Activity}
              accent="violet"
            />
          </div>
          <div className="mt-5 grid gap-5 xl:grid-cols-[1.4fr_1fr]">
            <section className="surface p-5 md:p-6">
              <div>
                <h2 className="font-bold text-slate-800">
                  Recent order activity
                </h2>
                <p className="mt-1 text-xs text-slate-400">
                  Order count per day, from the latest 100 orders
                </p>
              </div>
              {orders.isPending ? (
                <div className="mt-5">
                  <LoadingState />
                </div>
              ) : orders.isError ? (
                <div className="mt-5">
                  <ErrorState message={orders.error.message} />
                </div>
              ) : (
                <div className="mt-4">
                  <OrderTrend orders={orders.data} />
                </div>
              )}
            </section>
            <section className="surface p-6">
              <div className="grid h-10 w-10 place-items-center rounded-xl bg-orange-50 text-[#c94f35]">
                <CircleDollarSign size={19} />
              </div>
              <h2 className="mt-4 text-lg font-bold text-slate-800">
                How daily totals work
              </h2>
              <p className="mt-2 text-sm leading-6 text-slate-500">
                Gross sales are based on payments recorded during the selected
                local day. Paid order count and average paid order value are
                based on orders created that day and currently marked paid.
              </p>
              <p className="mt-3 text-xs leading-5 text-slate-400">
                Your backend provides daily totals rather than a full historical
                time series. Order activity above is derived from the latest 100
                orders.
              </p>
            </section>
          </div>
        </>
      )}
    </AppShell>
  );
}
