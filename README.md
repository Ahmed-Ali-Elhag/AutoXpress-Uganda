# AutoXpress Uganda Limited — Minimalist Spring Boot MVC Monolith
**Ready4IT Java Capstone Project**  
*Client:* AutoXpress Uganda Limited (Kisenyi, Kampala, Uganda)

## Minimalist Architecture (Easy to Explain Line-by-Line)
- **Database (4 Short, Clean Tables in XAMPP MySQL `autoxpress_db`):**
  1. `stock` — New/used tires and spare parts (origin country, quantity, unit cost, resale price, arrival date).
  2. `sales` — Cash & Deferred credit sales linked to `stock(id)` via `stock_id` with automatic profit & balance tracking.
  3. `clinic` — Simple log for motorists' tire repairs, fees, and payment status.
  4. `login` — Database-backed user credentials (`id`, `username`, `password`) with default account `root` / `root` and live password updates.
  - Full SQL schema script: `database/autoxpress_schema.sql`.
- **Backend (Standard Spring Boot MVC — Zero REST API / Zero JSON / Zero JavaScript):**
  - 4 Entities: `Inventory` (`stock`), `Sale` (`sales`), `TireClinic` (`clinic`), `LoginUser` (`login`)
  - 4 Repositories: `InventoryRepository`, `SaleRepository`, `TireClinicRepository`, `LoginRepository`
  - 1 Controller: `AutoXpressController` (handles `/login`, `/logout`, `/password`, `/`, `/inventory`, `/sales`, `/clinic`)
  - 2 Config classes: `WebConfig` (bilingual `EN`/`AR` session locale + login session guard) and `DataSeeder` (sample Kisenyi/Kampala rows + default `root`/`root` user)
- **Frontend (Plain Thymeleaf HTML + Single Dark-Mode CSS — Zero JS Frameworks):**
  - `src/main/resources/templates/login.html` (centered card + globe language switch)
  - `src/main/resources/templates/password.html` (change password directly in MySQL `login` table)
  - `src/main/resources/templates/dashboard.html`
  - `src/main/resources/templates/inventory.html`
  - `src/main/resources/templates/sales.html`
  - `src/main/resources/templates/clinic.html`
  - `src/main/resources/static/css/style.css` (responsive desktop + mobile 2×2 grid + full `LTR`/`RTL` support)
  - `src/main/resources/messages.properties` (English) & `messages_ar.properties` (Arabic)

## Running Locally on Windows 11 + XAMPP
1. Start **MySQL** in the **XAMPP Control Panel** (`localhost:3306`). *(Apache is not required for Spring Boot.)*
2. Optionally initialize a fresh schema via `database/autoxpress_schema.sql` (or let Hibernate `ddl-auto=update` create tables automatically).
3. Run from **IntelliJ IDEA** (`AutoXpressApplication`) OR double-click `start-autoxpress.bat` OR run in PowerShell from `E:\java`:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
4. Open **http://localhost:8080** and sign in (default: `root` / `root`, updatable via the key icon in the top bar).

## Documentation & Study Guides
- Word Guide (Arabic): `docs/AutoXpress_Uganda_Capstone_Guide_AR.docx`
- Word Guide (English): `docs/AutoXpress_Uganda_Capstone_Guide_EN.docx`
