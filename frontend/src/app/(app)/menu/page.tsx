"use client";
import { useState } from "react";
import { z } from "zod";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Archive, Pencil, Plus, Search, Utensils } from "lucide-react";
import { api } from "@/lib/api";
import { currency, dateInput } from "@/lib/utils";
import { AppShell } from "@/components/layout/app-shell";
import { LoadingState, ErrorState, EmptyState } from "@/components/layout/page-state";
import { Badge } from "@/components/ui/badge";
import { Dialog, DialogContent, DialogTitle, DialogTrigger } from "@/components/ui/dialog";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";

const categorySchema = z.object({ name: z.string().trim().min(1).max(100), sortOrder: z.coerce.number().int().min(0) });
const itemSchema = z.object({ categoryId: z.string().uuid(), name: z.string().trim().min(1).max(120), description: z.string().max(500), price: z.coerce.number().positive().multipleOf(0.01), available: z.boolean() });
type CategoryValues = z.output<typeof categorySchema>;
type CategoryInput = z.input<typeof categorySchema>;
type ItemValues = z.output<typeof itemSchema>;
type ItemInput = z.input<typeof itemSchema>;

export default function MenuPage() {
  const qc = useQueryClient();
  const [search, setSearch] = useState("");
  const [categoryOpen, setCategoryOpen] = useState(false);
  const [itemOpen, setItemOpen] = useState(false);
  const [editingId, setEditingId] = useState<string | null>(null);
  const [error, setError] = useState("");
  const categories = useQuery({ queryKey: ["categories"], queryFn: api.categories });
  const items = useQuery({ queryKey: ["items"], queryFn: api.items });
  const session = useQuery({ queryKey: ["session"], queryFn: api.session });
  const timezone = Intl.DateTimeFormat().resolvedOptions().timeZone || "UTC";
  const overview = useQuery({ queryKey: ["overview", dateInput(), timezone], queryFn: () => api.overview(dateInput(), timezone) });
  const code = overview.data?.currency ?? "USD";
  const categoryForm = useForm<CategoryInput, unknown, CategoryValues>({ resolver: zodResolver(categorySchema), defaultValues: { name: "", sortOrder: 0 } });
  const itemForm = useForm<ItemInput, unknown, ItemValues>({ resolver: zodResolver(itemSchema), defaultValues: { categoryId: "", name: "", description: "", price: 0, available: true } });
  const canManage = session.data?.role === "OWNER" || session.data?.role === "MANAGER";
  const createCategory = useMutation({ mutationFn: api.createCategory, onSuccess: async () => { await qc.invalidateQueries({ queryKey: ["categories"] }); categoryForm.reset(); setCategoryOpen(false); setError(""); }, onError: (e: Error) => setError(e.message) });
  const saveItem = useMutation({ mutationFn: async (v: ItemValues) => editingId ? api.updateItem(editingId, { ...v, description: v.description || undefined }) : api.createItem({ ...v, description: v.description || undefined }), onSuccess: async () => { await qc.invalidateQueries({ queryKey: ["items"] }); itemForm.reset({ categoryId: categories.data?.[0]?.id ?? "", name: "", description: "", price: 0, available: true }); setItemOpen(false); setEditingId(null); setError(""); }, onError: (e: Error) => setError(e.message) });
  const archiveItem = useMutation({ mutationFn: api.archiveItem, onSuccess: () => qc.invalidateQueries({ queryKey: ["items"] }), onError: (e: Error) => setError(e.message) });
  const filtered = items.data?.filter((item) => `${item.name} ${item.categoryName} ${item.description ?? ""}`.toLowerCase().includes(search.toLowerCase())) ?? [];
  function openNewItem() { setEditingId(null); setError(""); itemForm.reset({ categoryId: categories.data?.[0]?.id ?? "", name: "", description: "", price: 0, available: true }); setItemOpen(true); }
  function openEditItem(item: NonNullable<typeof items.data>[number]) { setEditingId(item.id); setError(""); itemForm.reset({ categoryId: item.categoryId, name: item.name, description: item.description ?? "", price: item.price, available: item.available }); setItemOpen(true); }
  const action = canManage ? <div className="flex gap-2"><Dialog open={categoryOpen} onOpenChange={setCategoryOpen}><DialogTrigger asChild><button className="btn btn-secondary"><Plus size={16}/> Category</button></DialogTrigger><DialogContent><DialogTitle className="text-lg font-bold">Add menu category</DialogTitle><p className="mb-5 mt-1 text-sm text-slate-500">Keep your menu easy to browse.</p><form className="space-y-4" onSubmit={categoryForm.handleSubmit((v) => createCategory.mutate(v))}><label className="block text-sm font-semibold">Category name<input className="input mt-1.5" placeholder="Main course" {...categoryForm.register("name")}/></label><label className="block text-sm font-semibold">Display order<input className="input mt-1.5" type="number" min={0} {...categoryForm.register("sortOrder")}/></label>{error && <p role="alert" className="text-sm text-rose-600">{error}</p>}<button className="btn btn-primary w-full" disabled={createCategory.isPending}>Create category</button></form></DialogContent></Dialog><Dialog open={itemOpen} onOpenChange={(open) => { setItemOpen(open); if (!open) setEditingId(null); }}><DialogTrigger asChild><button onClick={openNewItem} className="btn btn-primary" disabled={!categories.data?.length}><Plus size={16}/> Add item</button></DialogTrigger><DialogContent><DialogTitle className="text-lg font-bold">{editingId ? "Edit menu item" : "Add menu item"}</DialogTitle><p className="mb-5 mt-1 text-sm text-slate-500">Changes apply to future orders. Existing order history keeps its recorded prices.</p><form className="space-y-4" onSubmit={itemForm.handleSubmit((v) => saveItem.mutate(v))}><label className="block text-sm font-semibold">Category<div className="mt-1.5"><Select value={itemForm.watch("categoryId")} onValueChange={(v) => itemForm.setValue("categoryId", v, { shouldDirty: true })}><SelectTrigger><SelectValue placeholder="Choose category"/></SelectTrigger><SelectContent>{categories.data?.map((c) => <SelectItem value={c.id} key={c.id}>{c.name}</SelectItem>)}</SelectContent></Select></div></label><label className="block text-sm font-semibold">Item name<input className="input mt-1.5" placeholder="Classic burger" {...itemForm.register("name")}/></label><label className="block text-sm font-semibold">Description <span className="font-normal text-slate-400">(optional)</span><textarea className="input mt-1.5 min-h-20 resize-y" placeholder="A short description" {...itemForm.register("description")}/></label><label className="block text-sm font-semibold">Price<input className="input mt-1.5" type="number" min="0.01" step="0.01" {...itemForm.register("price")}/></label><label className="flex items-center gap-2 text-sm font-medium text-slate-700"><input type="checkbox" className="accent-[#c94f35]" {...itemForm.register("available")}/> Available to order</label>{error && <p role="alert" className="text-sm text-rose-600">{error}</p>}<button className="btn btn-primary w-full" disabled={saveItem.isPending}>{editingId ? "Save changes" : "Create menu item"}</button></form></DialogContent></Dialog></div> : undefined;
  return <AppShell title="Menu" description="Organize the categories and items available to this branch." action={action}>
    {!canManage && !session.isPending && <div className="mb-4 rounded-xl border border-amber-200 bg-amber-50 p-3 text-sm text-amber-800">Your role can view the menu. An owner or manager can edit menu items.</div>}
    {error && <p role="alert" className="mb-4 rounded-xl border border-rose-200 bg-rose-50 p-3 text-sm text-rose-700">{error}</p>}
    {categories.isPending || items.isPending || overview.isPending ? <LoadingState/> : categories.isError ? <ErrorState message={categories.error.message}/> : items.isError ? <ErrorState message={items.error.message}/> : overview.isError ? <ErrorState message={overview.error.message}/> : <>
      <div className="mb-5 flex flex-wrap items-center justify-between gap-3"><div className="flex flex-wrap gap-2">{categories.data.map((category) => <Badge key={category.id} className={category.active ? "bg-white text-slate-600 ring-1 ring-slate-200" : "bg-slate-100 text-slate-400"}>{category.name}<span className="ml-1 text-slate-400">{items.data.filter((i) => i.categoryId === category.id).length}</span></Badge>)}</div><label className="relative block w-full sm:w-64"><Search size={16} className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400"/><input className="input pl-9" value={search} onChange={(e) => setSearch(e.target.value)} placeholder="Search menu"/></label></div>
      {!filtered.length ? <div className="surface"><EmptyState title={search ? "No matches" : "Your menu is empty"} message={search ? "Try a different search." : "Create a category, then add the items your team can sell."}/></div> : <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">{filtered.map((item) => <article key={item.id} className="surface flex min-h-[166px] flex-col p-5"><div className="flex items-start justify-between gap-3"><span className="grid h-10 w-10 place-items-center rounded-xl bg-orange-50 text-[#c94f35]"><Utensils size={18}/></span><div className="flex items-center gap-2"><Badge className={item.available ? "bg-emerald-50 text-emerald-700" : "bg-slate-100 text-slate-500"}>{item.available ? "Available" : "Unavailable"}</Badge>{canManage && <><button type="button" onClick={() => openEditItem(item)} className="rounded-lg p-2 text-slate-500 hover:bg-slate-100" aria-label={`Edit ${item.name}`} title="Edit item"><Pencil size={15}/></button>{item.available && <button type="button" onClick={() => { if (window.confirm(`Archive ${item.name}? It will no longer appear in new orders; past orders are kept.`)) archiveItem.mutate(item.id); }} className="rounded-lg p-2 text-slate-500 hover:bg-rose-50 hover:text-rose-600" aria-label={`Archive ${item.name}`} title="Archive item"><Archive size={15}/></button>}</>}</div></div><div className="mt-4 flex items-start justify-between gap-4"><div><h3 className="font-bold text-slate-800">{item.name}</h3><p className="mt-1 text-xs text-slate-400">{item.categoryName}</p></div><p className="shrink-0 font-bold text-slate-800">{currency(item.price, code)}</p></div>{item.description && <p className="mt-3 line-clamp-2 text-sm text-slate-500">{item.description}</p>}</article>)}</div>}
      <p className="mt-5 text-xs text-slate-400">Archiving makes an item unavailable for new orders while preserving past order records. Owners and managers can restore an archived item by editing it.</p>
    </>}
  </AppShell>;
}
