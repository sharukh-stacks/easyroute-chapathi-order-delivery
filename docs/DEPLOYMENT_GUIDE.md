# EasyRoute public demo deployment

This guide deploys EasyRoute as a public demo while keeping the source repository private.

## Deployment design

- **Docker** builds the Angular site and Java 17 / Spring Boot API into one container. Spring Boot serves the Angular files and REST API from the same public origin.
- **Render** runs that container and gives it a free `onrender.com` address.
- **Neon** provides PostgreSQL separately. The free database is preferable here to Render's free Postgres because Render's free database expires after 30 days.
- **Render's GitHub integration** watches the private GitHub repository and deploys each push to `main`. This is the CI/CD pipeline; Jenkins is not needed.

This free arrangement is for learning and demos, not dependable business operations. Render free web services spin down after 15 minutes idle and may need about a minute to wake. Neon free resources have storage and compute quotas. Export the database regularly and move to a paid plan before storing real customer/order data.

## 1. Create the Neon database

1. Sign in at [Neon](https://neon.tech/) and create a PostgreSQL project. Choose a region close to the Render service.
2. Create or note the database name, role/user, and password.
3. Copy the connection details. Keep the password private; do not add it to GitHub or this repository.
4. For Render environment variables, use:
   - `DB_URL`: `jdbc:postgresql://HOST/DATABASE?sslmode=require`
   - `DB_USERNAME`: the Neon role/user
   - `DB_PASSWORD`: the Neon password
5. The application runs Flyway migrations automatically during startup. Do not manually create the app tables.

## 2. Deploy from GitHub to Render

1. Sign in at [Render](https://render.com/) and choose **New → Blueprint**.
2. Connect GitHub if asked, then select `sharukh-stacks/easyroute-chapathi-order-delivery`.
3. Render reads `render.yaml` and builds the Docker image. Select the **Free** plan.
4. Before creating/deploying the service, fill in the environment variables requested by the blueprint:
   - `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`: values from Neon.
   - `BOOTSTRAP_ADMIN_EMAIL`: the administrator email to use for first startup.
   - `BOOTSTRAP_ADMIN_PASSWORD`: a new unique password of at least 12 characters. Keep it in a password manager.
   - `JWT_SECRET`: Generate a Base64 secret locally with PowerShell: `[Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))`. Paste it only into Render's secret field. Do not rotate it casually; changing it signs out existing sessions.
5. Create the Blueprint and wait for the first deploy. On first startup, Spring Boot applies migrations and creates the initial admin if the database has no admin yet.
6. Open the service's `onrender.com` URL. The public landing/sign-in page is reachable by anyone with the link. Customers can register; an admin must approve new registrations.
7. Sign in as the bootstrap administrator, add/activate products, and configure the ordering schedule.

## 3. CI/CD after first deployment

Render is configured to deploy every new commit pushed to `main` (`autoDeployTrigger: commit`). The normal workflow is:

1. Make and review code changes locally.
2. Commit them with Git.
3. Push to `main`.
4. Render builds a fresh Docker image, deploys it, and reports success or failure in its dashboard and logs.

No Jenkins server or separate pipeline YAML is needed for this small app. The CI/CD integration is Render's GitHub connection. The Dockerfile skips Maven tests to keep deployment setup lightweight.

## 4. URL and custom domain

Render assigns a free provider URL such as `https://easyroute.onrender.com`. That is the no-cost public URL to share. If “my own URL” means a custom domain such as `easyroute.in`, you must own/register that domain (registration usually costs money), then add it under the Render service's **Settings → Custom Domains** and configure the DNS records Render provides. Render can provision HTTPS for a connected custom domain.

## Troubleshooting

- **Build failure:** open the Render deploy log. Check Docker output, especially the Angular compile and Maven package stages.
- **Service starts then exits:** check Render logs for missing environment variables or database errors. Confirm `DB_URL` uses `jdbc:postgresql://...`, includes `sslmode=require`, and the credentials match Neon.
- **Admin sign-in fails on first deployment:** verify the bootstrap variables were set before first successful startup. Bootstrap creation only runs when there is no admin account in the database.
- **Changes are not visible:** confirm the code was pushed to `main` and Render auto-deploy finished. A free service can also be waking from sleep.
- **Database availability:** if Neon pauses the free project for inactivity, restore it in Neon. Free tiers do not provide production-grade availability guarantees.
