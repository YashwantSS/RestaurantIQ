import { cookies } from "next/headers";
import { NextRequest, NextResponse } from "next/server";

const COOKIE = "riq_session";
const backend = () => (process.env.BACKEND_API_URL ?? (process.env.BACKEND_HOST ? `http://${process.env.BACKEND_HOST}` : "http://localhost:8080")).replace(/\/$/, "");
type RouteContext = { params: Promise<{ path: string[] }> };

async function handler(request: NextRequest, context: RouteContext) {
  const { path } = await context.params;
  const route = path.join("/");
  if (route === "auth/logout" && request.method === "POST") {
    (await cookies()).delete(COOKIE);
    return NextResponse.json({ ok: true });
  }
  if (route === "auth/session" && request.method === "GET") {
    const token = (await cookies()).get(COOKIE)?.value;
    if (!token) return NextResponse.json(null);
    try {
      const response = await fetch(`${backend()}/api/v1/menu/categories`, { headers: { Authorization: `Bearer ${token}` }, cache: "no-store" });
      if (response.status === 401) { const invalid = NextResponse.json(null); invalid.cookies.delete(COOKIE); return invalid; }
      if (!response.ok) return NextResponse.json(null);
      const payload = JSON.parse(Buffer.from(token.split(".")[1], "base64url").toString("utf8")) as { org: string; branch: string; role: SessionRole; exp: number };
      return NextResponse.json({ organizationId: payload.org, branchId: payload.branch, role: payload.role, expiresInSeconds: Math.max(0, payload.exp - Math.floor(Date.now() / 1000)) });
    } catch { return NextResponse.json({ message: "Could not connect to the RestaurantIQ API" }, { status: 503 }); }
  }

  const isLogin = (route === "auth/login" || route === "auth/demo") && request.method === "POST";
  const jar = await cookies();
  const token = jar.get(COOKIE)?.value;
  if (!isLogin && route !== "auth/register" && !token) return NextResponse.json({ message: "Authentication required" }, { status: 401 });

  const body = request.method === "GET" || request.method === "HEAD" ? undefined : await request.text();
  let upstream: Response;
  try {
    upstream = await fetch(`${backend()}/api/v1/${route}${request.nextUrl.search}`, {
      method: request.method,
      headers: { ...(body ? { "Content-Type": "application/json" } : {}), ...(!isLogin && route !== "auth/register" && token ? { Authorization: `Bearer ${token}` } : {}) },
      body,
      cache: "no-store",
    });
  } catch { return NextResponse.json({ message: "Could not connect to the RestaurantIQ API. Check BACKEND_API_URL and ensure the backend is running." }, { status: 503 }); }

  const text = await upstream.text();
  let data: unknown = null;
  try { data = text ? JSON.parse(text) : null; } catch { data = { message: text || "Unexpected backend response" }; }
  const response = upstream.status === 204 ? new NextResponse(null, { status: 204 }) : NextResponse.json(data, { status: upstream.status });
  if (isLogin && upstream.ok && data && typeof data === "object" && "accessToken" in data) {
    const login = data as { accessToken: string; expiresInSeconds: number; organizationId: string; branchId: string; role: SessionRole };
    const sanitized = NextResponse.json({ organizationId: login.organizationId, branchId: login.branchId, role: login.role, expiresInSeconds: login.expiresInSeconds }, { status: upstream.status });
    sanitized.cookies.set(COOKIE, login.accessToken, { httpOnly: true, secure: process.env.NODE_ENV === "production", sameSite: "lax", path: "/", maxAge: login.expiresInSeconds });
    return sanitized;
  }
  if (upstream.status === 401 && token) response.cookies.delete(COOKIE);
  return response;
}
type SessionRole = "OWNER" | "MANAGER" | "CASHIER" | "DEMO";
export { handler as GET, handler as POST, handler as PUT, handler as PATCH, handler as DELETE };
