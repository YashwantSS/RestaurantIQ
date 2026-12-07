# RestaurantIQ frontend

Next.js App Router frontend for the Spring Boot MVP. The frontend lives in its own folder so the existing Maven backend remains independently runnable.

## Run locally

Use Node.js 20.9 or newer and npm. From this folder:

```sh
cp .env.example .env.local
npm install
npm run dev
```

Set `BACKEND_API_URL` in `.env.local` to the Spring Boot server origin (default `http://localhost:8080`). Start the backend and PostgreSQL separately using the root project instructions, then open `http://localhost:3000`.

## Authentication and API boundary

The backend registration endpoint creates the organization, first branch, and OWNER user, then returns their IDs without issuing a token. The registration screen surfaces the organization ID because the actual login request requires it alongside email and password. Login returns a 12-hour bearer JWT scoped to one organization and branch.

The Next.js route handler under `src/app/api/backend` forwards requests to Spring. It saves the JWT in a server-set, HttpOnly, SameSite=Lax cookie and adds the bearer header server-side for protected requests. The browser receives the session's organization, branch, role, and expiry metadata, never the raw token. Production cookies use the Secure flag. This same-origin proxy also avoids requiring a Spring CORS change for local development.

## Feature structure

- `src/app/(auth)`: registration and sign-in.
- `src/app/(app)`: overview, orders, menu, daily analytics, and workspace administration.
- `src/app/api/backend`: authenticated Spring API proxy.
- `src/lib`: API types, client calls, and shared formatters.
- `src/components`: dashboard, auth, layout, and shadcn-style UI primitives.

TanStack Query owns remote data and mutation invalidation. React Hook Form and Zod validate user input against the field constraints in the Spring DTOs. Recharts draws order activity from the backend's latest-100 order list; daily sales cards use the actual daily-overview endpoint. Lucide supplies the interface icons.

## Role access and branch workspace

- Every login remains scoped to one branch. Owners and managers can list branches and staff for their organization. Owners create branches; owners and managers provision manager or cashier accounts. Sign in with a staff account assigned to another branch to use that branch.
- Owners and managers can create categories and menu items, edit items, and archive items. Archiving sets an item unavailable so new orders cannot use it, while preserving existing order history. Cashiers can view menu data and create orders and payments; they cannot access Workspace or manage the menu.
- Orders return only the latest 100 records. Payment history and outstanding balance are not part of an order response, so the payment form asks for the amount received and leaves the backend to validate it.
- Daily overview provides one selected date, not a historical time series. The order activity chart is derived from the latest 100 orders and is labeled accordingly.

The backend enforces role permissions and organization/branch scoping. The frontend hides management navigation and controls for cashiers for clarity; those controls are not the security boundary.

The UI currently uses a small set of shadcn/ui-compatible components built from Radix primitives and Tailwind utility classes, with the project configured for the shadcn `new-york` style.
