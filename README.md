# Inventory Control System (ICS)

A simple web-based inventory control prototype built by migrating the existing Java Swing + SQLite project to HTML/CSS/JavaScript, Java Spring Boot and MongoDB Atlas.

## Features

- Product creation, editing, deletion and SKU search
- Category management, including protection against deleting a category still assigned to products
- Supplier management and duplicate-name validation
- Stock inward and outward with quantity validation and transaction timestamps
- Transaction history
- Current inventory and low-stock indicators
- Dashboard summary
- Reports with inventory valuation, inward/outward totals, date-filtered transaction history, and CSV exports

Registration and login are not included in this prototype because the faculty demonstration instruction explicitly excludes them from the minimum implementation requirement. **The deployed demonstration is therefore unauthenticated: anyone who can access the public URL can view and change its records. Use dummy/sample data only; do not store real supplier contact details or confidential business information.**

## Technology

- Java 21
- Spring Boot 3.5.x
- Spring Web / REST
- Spring Data MongoDB (MongoDB Java Driver underneath)
- MongoDB Atlas
- HTML5, CSS3 and vanilla JavaScript
- Maven
- Docker for Render deployment

## Project structure

```text
InventoryControlSystem/
├── Dockerfile
├── render.yaml
├── pom.xml
└── src/
    ├── main/java/com/ics/
    │   ├── config/       MongoDB transaction configuration
    │   ├── dao/          MongoDB-backed ProductDao (keeps the original UML dependency)
    │   ├── model/        Product, Category, Supplier, StockTransaction, Counter
    │   ├── repository/   Spring Data MongoDB repositories
    │   ├── service/      Inventory business logic
    │   └── web/          REST controllers and API error handling
    ├── main/resources/
    │   ├── application.properties
    │   └── static/       index.html, styles.css, app.js
    └── test/java/com/ics/service/
```

The original Swing GUI, legacy SQLite DAOs and database classes are retained as reference source but excluded from the web application's Maven compilation. The new `ProductDao` is MongoDB-backed and preserves the `ProductService -> ProductDao` dependency shown in the existing class diagram. The old `ics.db` is not used by the web application.

## Requirements for local development

- **JDK 21 (recommended and used by the Docker deployment): [Eclipse Temurin 21 downloads](https://adoptium.net/temurin/releases/?version=21)**
- Maven 3.9 or newer

Use JDK 21 for local development rather than the laptop's Java 26 installation: Spring Boot 3.5.16 officially documents compatibility through Java 25, so Java 26 is outside its stated support range. You can keep Java 26 installed and install JDK 21 alongside it.
- A MongoDB Atlas Free cluster (recommended for local testing and deployment)
- VS Code or another Java IDE

## MongoDB Atlas setup

1. Create a MongoDB Atlas account and a **Free** cluster.
2. Create a database user with a strong password. Give it read/write access only to the `ics` database where possible.
3. Under **Network Access**, allow the IP address of your development machine.
4. Copy the Atlas connection string. Replace the username, password and cluster host. If the password contains characters such as `@`, `:`, `/`, `?`, `#` or `%`, URL-encode those characters.
5. Do not put the real connection string in source code, screenshots, GitHub or this README.

Example environment variables (placeholder only):

```text
MONGODB_URI=mongodb+srv://USERNAME:PASSWORD@YOUR-CLUSTER.mongodb.net/?retryWrites=true&w=majority
MONGODB_DATABASE=ics
PORT=8080
```

See `.env.example` for the placeholder file. The application reads `MONGODB_URI`, `MONGODB_DATABASE` and `PORT` from the environment.

## Run locally on Windows PowerShell

Open a terminal in the `InventoryControlSystem` project root (the folder containing `pom.xml`) and set the variables for that terminal session:

```powershell
$env:MONGODB_URI = "mongodb+srv://USERNAME:PASSWORD@YOUR-CLUSTER.mongodb.net/?retryWrites=true&w=majority"
$env:MONGODB_DATABASE = "ics"
$env:PORT = "8080"
mvn clean verify
mvn spring-boot:run
```

Open `http://localhost:8080`. The health endpoint is `http://localhost:8080/api/health`; it checks connectivity to MongoDB.

To build and run the executable JAR:

```powershell
mvn clean package
java -jar target\InventoryControlSystem-1.0-SNAPSHOT.jar
```

The application creates and uses these MongoDB collections: `products`, `categories`, `suppliers`, `stockTransactions`, and `counters`. It creates a unique index on product SKU and category name. Stock operations use MongoDB multi-document transactions, so use Atlas (a replica-set deployment) rather than a standalone local `mongod` process for full local testing.

### Optional: migrate records from the old SQLite database

The web-ready ZIP intentionally does not include the old `ics.db` file. That file may contain supplier contact information, so keep it private and do not commit it to GitHub. The migration helper is included at `scripts/migrate_sqlite_to_mongodb.py`.

1. Keep a copy of `ics.db` from your previous desktop project outside the GitHub repository.
2. Install the script dependency: `pip install -r requirements-migration.txt`.
3. Set `MONGODB_URI` and `MONGODB_DATABASE` in PowerShell as shown above.
4. Run `python scripts/migrate_sqlite_to_mongodb.py "C:\path\to\old\ics.db"`.
5. The script refuses to overwrite non-empty target collections unless you explicitly pass `--replace`.

It preserves the old integer IDs and updates the MongoDB counters so newly-created records continue with unused IDs.

## Render deployment (single public URL)

This project uses a Docker-based Render Web Service because Render's native language runtimes do not include Java/JVM applications. The Dockerfile builds the Maven project and runs it on Java 21. The Render configuration caps the Java heap to help the application fit the free 512 MB service size. The HTML, CSS and JavaScript are served by the same Spring Boot service, so you do not need a separate static-site deployment.

1. Create a GitHub repository for this project. Upload the **contents of the `InventoryControlSystem` folder**, so `pom.xml`, `Dockerfile` and `render.yaml` are at the repository root.
2. In Render, choose **New → Blueprint** and connect the repository, or create a **Web Service** and select the **Docker** runtime.
3. If using a Blueprint, Render reads `render.yaml`. Otherwise, set the runtime to Docker and use the repository's `Dockerfile`.
4. Add the following environment variables in Render:
   - `MONGODB_URI`: your Atlas connection string (secret; do not commit it)
   - `MONGODB_DATABASE`: `ics`
5. In Atlas Network Access, add an entry that permits connections from Render. Render does not provide a fixed outbound IP on its standard free service; for a small academic prototype, `0.0.0.0/0` is commonly used. Reduce exposure with a dedicated database user restricted to the `ics` database and a strong password. Never use the Atlas admin account in the app.
6. Deploy. When the service is live, open the public `onrender.com` URL and test product creation and stock movements.

The Render health check is configured to use `/api/health`. It reports healthy only when the application can reach MongoDB.

### Free hosting caveats

- Atlas Free clusters have a 512 MB storage limit and are intended for learning and small proof-of-concept applications. They do not automatically expire, but have feature and resource limits.
- Render's free web services can spin down after inactivity and take time to wake up. The application data is stored in Atlas, not on Render's temporary filesystem.
- For the college demonstration, open the public URL before the presentation and allow the service to wake up. Do not treat the free tier as a guaranteed always-on production service.

## API overview

| Method | Endpoint | Purpose |
|---|---|---|
| GET / POST | `/api/products` | List/search or create products |
| PUT / DELETE | `/api/products/{id}` | Update or delete a product |
| GET / POST | `/api/categories` | List or create categories |
| PUT / DELETE | `/api/categories/{id}` | Update or delete a category |
| GET / POST | `/api/suppliers` | List or create suppliers |
| PUT / DELETE | `/api/suppliers/{id}` | Update or delete a supplier |
| POST | `/api/stock/in` | Record stock inward |
| POST | `/api/stock/out` | Record stock outward |
| GET | `/api/stock/transactions` | View transaction history |
| GET | `/api/inventory` | View/search inventory |
| GET | `/api/low-stock` | View low-stock products |
| GET | `/api/dashboard` | Dashboard metrics |
| GET | `/api/reports/summary` | Inventory and stock movement report metrics |
| GET | `/api/health` | Application and MongoDB health check |

## Tests and verification

Run:

```powershell
mvn test
mvn clean verify
```

The included unit tests check core product and stock business rules without requiring Atlas credentials. A final live deployment check must still be performed with your own Atlas cluster and Render account.

## Demonstration checklist

1. Create at least one category and one supplier.
2. Create two products with different minimum stock values.
3. Record stock inward for one product.
4. Record stock outward for that product.
5. Attempt stock outward greater than available quantity and confirm it is rejected.
6. Open Inventory and confirm the quantities and low-stock flags.
7. Open Transaction History and confirm both transactions appear.
8. Open Reports, apply a date range, and download both CSV reports.
9. Open `/api/health` and confirm the JSON response reports `UP` and `connected`.

## UML note

The original conceptual domain classes (Product, Category, Supplier, StockTransaction and TransactionType) and the existing use cases remain the basis of this implementation. Spring REST controllers and MongoDB repository classes are infrastructure added around that domain model; they do not require changing the core use-case diagram.
