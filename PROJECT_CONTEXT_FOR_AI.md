# Project Context Dossier — La Pulga (Restaurant Management System)

## 1) One-line summary
`La Pulga` is a Java 11 web application (Servlets + JSP + JDBC + MySQL) for managing customers, menu items, orders, billing, stock, and optional SMS/MMS receipt delivery.

## 2) Tech stack
- **Language:** Java 11
- **Backend:** Java Servlets (`javax.servlet`)
- **View layer:** JSP + JSTL + static HTML/CSS/JS
- **Database:** MySQL 8 (recommended)
- **Build:** Maven (`war` packaging)
- **Deploy target:** Tomcat 9
- **Client JS libs:** `jspdf`, `html2canvas` (for bill PDF)

## 3) Build/deploy basics
- Build: `mvn clean package`
- Output WAR: `target/restaurant-management.war`
- Default app URL: `http://localhost:8080/restaurant-management/`

## 4) Core routes
- `GET /` -> splash/home (`index.html`)
- `GET/POST /customers` -> customer CRUD
- `GET/POST /menu` -> menu CRUD + search (`?q=`)
- `GET/POST /orders` -> place/delete orders, list bills
- `GET /orders/receipt?orderId=...` -> receipt JSON
- `POST /orders/receipt-sms` -> send SMS via Twilio or return fallback URI
- `GET /orders/receipt-media?orderId=...&t=...` -> signed PNG receipt (for MMS/download)

## 5) Database schema (high-level)
Tables:
- `customer(customer_id, name, phone)`
- `menu(item_id, item_name, price, stock_qty)`  
  - `stock_qty` defaults to `50`
- `orders(order_id, customer_id, order_date)`
- `order_items(order_id, item_id, quantity)` (join table)
- `bill(bill_id, order_id, total_amount)` (1:1 with order)

Constraints:
- non-negative menu price
- non-negative stock quantity
- order item quantity > 0
- FK constraints prevent invalid deletes
- `bill.order_id` unique

## 6) Layered architecture
### Data layer
- `DbConnection` reads `db.properties` and opens JDBC connections.
- DAO classes:
  - `CustomerDao`
  - `MenuDao`
  - `OrderDao`
- SQL via `PreparedStatement` (no ORM).

### Service/util layer
- `SmsService` handles:
  - Twilio SMS integration
  - fallback `sms:` URI construction
  - signed receipt-media URLs
  - config from `sms.properties` + optional `sms.local.properties` + env overrides
- `ReceiptImageRenderer` creates PNG receipt images for MMS/download.
- `MenuImageUtil` resolves menu images by name/slug.
- `ReceiptMediaToken` signs/verifies media URLs.
- Formatting helpers: `TimeDisplay`, `MoneyUtil`, `SqlUtil`.

### HTTP/controller layer
- `CustomerServlet`, `MenuServlet`, `OrderServlet`
- `OrderReceiptServlet` (JSON)
- `ReceiptSmsServlet` (SMS API)
- `ReceiptMediaServlet` (signed PNG)
- `CharacterEncodingFilter` forces UTF-8.

### UI layer
- JSP pages:
  - `customers.jsp`
  - `menu.jsp`
  - `orders.jsp`
  - shared nav: `nav.jspf`
- Home splash: `index.html`
- Styling: `css/style.css`
- Client logic: `js/app.js`

## 7) Key business logic
### Orders and billing transaction flow
When placing an order (`OrderDao.createOrder`):
1. Validate non-empty lines.
2. Start DB transaction.
3. Verify stock availability for all requested items.
4. Insert row in `orders`.
5. Insert rows in `order_items`.
6. Decrement `menu.stock_qty`.
7. Compute bill total from `(quantity * price)`.
8. Insert row in `bill`.
9. Commit or rollback on failure.

If stock is insufficient:
- throws `InsufficientStockException`
- servlet redirects with user-friendly error params (`item`, `requested`, `available`).

### Menu stock behavior
- Every menu item has `stock_qty`.
- Defaults to 50 in schema/seed.
- Menu modal supports both:
  - update price
  - update stock
- Orders page quantity input uses `max=stock_qty`; stock zero disables that input.

### Receipt generation
- Bill modal fetches JSON from `/orders/receipt`.
- PDF download generated client-side via `html2canvas` + `jsPDF`, scaled to A4 with pagination for long receipts.
- SMS endpoint can send Twilio SMS and include signed receipt image link (MMS mode).

## 8) Current UX capabilities
- **Customers**
  - Add / update / delete
  - Update currently uses prompt-driven edit in JS
- **Menu**
  - Search/filter by name
  - Category tabs (front-end filtering)
  - Menu item detail modal with image, current price/stock, update forms, delete
- **Orders**
  - Select customer + enter item quantities
  - Live total updates on client side
  - Stock-aware validation
  - Order history table with delete
  - Click row to open styled bill modal
  - Bill actions: PDF + SMS/Text

## 9) Branding + assets status
- Brand name used across app: **La Pulga**
- Bill currently uses **white logo** image:
  - web path: `src/main/webapp/images/La Pulga white logo.png`
  - classpath copy for Java PNG renderer: `src/main/resources/brand/la-pulga-white-logo.png`
- Menu item photos are in `src/main/webapp/images/`.
- Fallback image: `menu-placeholder.svg`.

## 10) Important config files
- `src/main/resources/db.properties`
  - `db.url`, `db.username`, `db.password`
- `src/main/resources/sms.properties.example`
- optional local override: `src/main/resources/sms.local.properties`
- `src/main/webapp/WEB-INF/web.xml` sets welcome file and display name.

## 11) Migration/helper SQL files
- `sql/schema.sql` -> full schema + seed
- `sql/add_menu_stock.sql` -> add `stock_qty` safely to existing DBs
- `sql/insert_menu_gaps_6_8_15.sql` -> helper insert script for missing menu IDs (if needed)

## 12) Known operational notes
- MySQL versions may differ in support for `CHECK` and `IF NOT EXISTS` DDL.
- FK constraints intentionally block deletes when referenced by historical data.
- JSPs in `target/...` are generated/deploy outputs; source of truth is `src/main/...`.
- After UI/code changes, rebuild/redeploy WAR to ensure Tomcat serves latest files.
- Browser hard refresh may be required after CSS/JS updates.

## 13) Security and robustness considerations
- SQL injection risk is mitigated by prepared statements.
- Input validation is basic; most checks are non-null/non-negative.
- Authentication/authorization is **not implemented**.
- JSON is manually built in some servlets (custom string escaping is present).
- SMS/media endpoints rely on external configuration and shared-secret token signing.
