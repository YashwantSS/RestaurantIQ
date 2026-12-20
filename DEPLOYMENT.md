# Render resume demo

The `render.yaml` Blueprint provisions a Next.js web service, a Spring Boot web service and PostgreSQL in Oregon. The frontend URL is the link to share. Render generates the JWT signing secret and database credentials.

1. Push this repository to GitHub.
2. In Render, choose **New → Blueprint**, connect the repository and select the branch containing `render.yaml`.
3. Review the resources and plans before applying the Blueprint. The supplied plans use free instances. Free web services sleep after inactivity and free PostgreSQL expires 30 days after creation. For a durable resume link, upgrade the database and consider paid web services for faster first loads.
4. Open the frontend service URL and select **Explore read-only demo**. Check Menu, Orders and Analytics. The API seeds an isolated sample workspace on first startup. Public registration and writes are disabled on this deployment.

The demo is enabled only when `PUBLIC_DEMO=true`. Normal local development keeps it disabled by default. The Docker frontend enables the demo button at build time. Do not use the public demo database for private customer data.
