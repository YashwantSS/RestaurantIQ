import type { BranchSummary, Category, DailyOverview, MenuItem, Order, RegisterInput, RegisterResult, Session, StaffSummary, WorkspaceResource } from "@/lib/types";

export class ApiError extends Error {
  constructor(message: string, public status: number) { super(message); this.name = "ApiError"; }
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(`/api/backend${path}`, { ...init, headers: { "Content-Type": "application/json", ...init?.headers }, cache: "no-store" });
  if (!response.ok) {
    const body = await response.json().catch(() => null);
    throw new ApiError(body?.message ?? `Request failed (${response.status})`, response.status);
  }
  if (response.status === 204) return undefined as T;
  return response.json() as Promise<T>;
}

export const api = {
  register: (body: RegisterInput) => request<RegisterResult>("/auth/register", { method: "POST", body: JSON.stringify(body) }),
  login: (body: { organizationId: string; email: string; password: string }) => request<Session>("/auth/login", { method: "POST", body: JSON.stringify(body) }),
  demo: () => request<Session>("/auth/demo", { method: "POST" }),
  logout: () => request<{ ok: true }>("/auth/logout", { method: "POST" }),
  session: () => request<Session | null>("/auth/session"),
  categories: () => request<Category[]>("/menu/categories"),
  createCategory: (body: { name: string; sortOrder: number }) => request<Category>("/menu/categories", { method: "POST", body: JSON.stringify(body) }),
  items: () => request<MenuItem[]>("/menu/items"),
  createItem: (body: { categoryId: string; name: string; description?: string; price: number }) => request<MenuItem>("/menu/items", { method: "POST", body: JSON.stringify(body) }),
  updateItem: (itemId: string, body: { categoryId: string; name: string; description?: string; price: number; available: boolean }) => request<MenuItem>(`/menu/items/${itemId}`, { method: "PUT", body: JSON.stringify(body) }),
  archiveItem: (itemId: string) => request<void>(`/menu/items/${itemId}`, { method: "DELETE" }),
  orders: () => request<Order[]>("/orders"),
  createOrder: (body: { items: { menuItemId: string; quantity: number }[]; taxRate: number }) => request<Order>("/orders", { method: "POST", body: JSON.stringify(body) }),
  payment: (orderId: string, body: { amount: number; method: "CASH" | "CARD" | "UPI" | "OTHER"; reference?: string }) => request<{ id: string }>(`/orders/${orderId}/payments`, { method: "POST", body: JSON.stringify(body) }),
  overview: (date: string, timezone: string) => request<DailyOverview>(`/analytics/daily-overview?date=${date}&timezone=${encodeURIComponent(timezone)}`),
  createBranch: (body: { name: string; currency?: string }) => request<WorkspaceResource>("/workspace/branches", { method: "POST", body: JSON.stringify(body) }),
  createUser: (body: { branchId: string; name: string; email: string; password: string; role: "MANAGER" | "CASHIER" }) => request<WorkspaceResource>("/workspace/users", { method: "POST", body: JSON.stringify(body) }),
  branches: () => request<BranchSummary[]>("/workspace/branches"),
  staff: () => request<StaffSummary[]>("/workspace/users"),
};
