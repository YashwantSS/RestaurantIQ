"use client";
import { Area, AreaChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from "recharts";
import { dateInput, shortDate } from "@/lib/utils";
import type { Order } from "@/lib/types";
export function OrderTrend({ orders }: { orders: Order[] }) {
  const counts = new Map<string, number>();
  for (let i = 13; i >= 0; i--) { const d = new Date(); d.setDate(d.getDate() - i); counts.set(dateInput(d), 0); }
  orders.forEach((o) => { const key = dateInput(new Date(o.createdAt)); if (counts.has(key)) counts.set(key, (counts.get(key) ?? 0) + 1); });
  const data = [...counts].map(([date, orders]) => ({ date, label: shortDate(`${date}T12:00:00`), orders }));
  return <div className="h-[255px] w-full"><ResponsiveContainer width="100%" height="100%"><AreaChart data={data} margin={{ top: 10, right: 8, left: -24, bottom: 0 }}><defs><linearGradient id="ordersFill" x1="0" y1="0" x2="0" y2="1"><stop offset="0%" stopColor="#cf5a40" stopOpacity={0.18}/><stop offset="100%" stopColor="#cf5a40" stopOpacity={0.01}/></linearGradient></defs><CartesianGrid vertical={false} stroke="#eef0f2" strokeDasharray="4 4"/><XAxis dataKey="label" tickLine={false} axisLine={false} tick={{ fontSize: 11, fill: "#999ca6" }} interval={2}/><YAxis allowDecimals={false} tickLine={false} axisLine={false} tick={{ fontSize: 11, fill: "#999ca6" }}/><Tooltip contentStyle={{ borderRadius: 12, border: "1px solid #e8e9ed", boxShadow: "0 6px 18px #10182812", fontSize: 12 }} labelStyle={{ color: "#858894" }}/><Area type="monotone" dataKey="orders" name="Orders" stroke="#c94f35" strokeWidth={2.5} fill="url(#ordersFill)" activeDot={{ r: 5, fill: "#c94f35", stroke: "white", strokeWidth: 3 }}/></AreaChart></ResponsiveContainer></div>;
}
