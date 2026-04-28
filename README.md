# Restaurant Management System

Small **MySQL + JDBC + Java Servlets** web app with an **HTML/CSS/JS** UI (JSP is used only to render list pages).

## What you need locally

1. **JDK 11+** (project targets Java 11)
2. **Apache Maven**
3. **MySQL Server 8.x** (recommended; older MySQL may need schema tweaks)
4. **Apache Tomcat 9.x** (`javax.servlet` APIs)

## What I need from you (configuration)

Edit `src/main/resources/db.properties` and set:

- `db.url` (only if your MySQL host/port/database name differs)
- `db.username`
- `db.password`

Then create the schema in MySQL (see below).

## Create the database

From a terminal (PowerShell is fine), run:

```powershell
mysql -u root -p < sql/schema.sql
```

Or open `sql/schema.sql` in MySQL Workbench and execute it.

**Note:** The script includes `CHECK` constraints. Those require **MySQL 8.0.16+**. If your server is older, remove the `CONSTRAINT ... CHECK (...)` lines and re-run.

## Build the WAR

You need **Maven on your PATH** (or use your IDE’s Maven integration).

```powershell
cd c:\Users\Arnav\Restaurant_Management
mvn clean package
```

If `mvn` is not recognized, install Apache Maven, restart your terminal, and try again (or run **Package** from IntelliJ/Eclipse’s Maven panel).

Output:

- `target/restaurant-management.war`

## Deploy to Tomcat 9

1. Copy `target/restaurant-management.war` into Tomcat’s `webapps/` folder.
2. Start Tomcat.
3. Open:

`http://localhost:8080/restaurant-management/`

## App routes

- `GET /restaurant-management/` → welcome page (`index.html`)
- `GET/POST /restaurant-management/customers` → customer CRUD
- `GET/POST /restaurant-management/menu` → menu CRUD + `?q=` search
- `GET/POST /restaurant-management/orders` → place order (auto bill), list/delete orders

## Project structure (high level)

- `sql/schema.sql` — tables + seed rows
- `src/main/java/com/restaurant/db` — JDBC connection helper
- `src/main/java/com/restaurant/dao` — SQL access (`PreparedStatement` / `ResultSet`)
- `src/main/java/com/restaurant/servlet` — HTTP layer
- `src/main/webapp/jsp` — list/detail screens
- `src/main/webapp/css`, `src/main/webapp/js` — styling + light validation

## Troubleshooting

- **404 on `/customers`**: confirm the deployed context path matches `/restaurant-management` (Tomcat uses the WAR filename by default).
- **500 / DB errors**: verify MySQL is running, credentials in `db.properties`, and that `restaurant_db` exists.
- **Cannot delete customer/menu item**: expected when foreign keys still reference the row (the UI shows a short message).
