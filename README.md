# TraceCart Basic — Syllabus-Integrated Java Project

A beginner-friendly Java 17 console application using MySQL + JDBC. Existing customer/admin workflows are retained. An optional learning mode demonstrates additional topics from the supplied Java course outline using TraceCart product data.

## Run the normal application

1. Install JDK 17+ and Apache Maven.
2. Open this folder (the folder containing `pom.xml`) in VS Code or IntelliJ.
3. Run:

   ```shell
   mvn clean compile exec:java
   ```

   Windows users can also use `run-windows.bat`.

Before the first run, install MySQL Server and make sure the MySQL service is running. The application connects to the `tracecart` database and creates its tables and starter products automatically.

The SQL schema is also provided at `sql/tracecart_schema.sql`. Open this file in MySQL Workbench and run it to view/create the database and tables manually. Refresh the Schemas panel and expand `tracecart` → `Tables`.

By default, the application connects to `localhost:3306` as user `root` with an empty password. If your MySQL setup uses a different username or password, set these environment variables before running:

- `TRACECART_DB_USER` — MySQL username
- `TRACECART_DB_PASSWORD` — MySQL password
- `TRACECART_DB_URL` — optional full JDBC URL if your MySQL host/port/database differs

Windows PowerShell example (for the current terminal only):

```powershell
$env:TRACECART_DB_USER="root"
$env:TRACECART_DB_PASSWORD="your_mysql_password"
mvn clean compile exec:java
```

## Run the syllabus practice mode

```shell
mvn clean compile exec:java -Dexec.args="--learning-demo"
```

This runs small demonstrations using the products stored in TraceCart. It exports `data/products-export.csv` and a byte-stream backup `data/products-backup.csv`.

## Course-outline topic map

| Course outline topic | Where it appears |
|---|---|
| ArrayList, LinkedList, HashSet, LinkedHashSet, TreeSet | `learning/CollectionExamples.java` |
| HashMap, LinkedHashMap, TreeMap | `learning/CollectionExamples.java` |
| Queue, Deque, PriorityQueue | `learning/CollectionExamples.java` |
| Iterator and ListIterator | `learning/CollectionExamples.java` |
| Comparable/Comparator, sorting, Collections utility methods | `model/Product.java`, `learning/CollectionExamples.java` |
| Lambda expressions, functional interfaces, method references | `learning/StreamReport.java`; `StockCoordinator.java` |
| Stream source/pipeline, lazy intermediate operations, filter, map, sorted, distinct, limit, skip | `learning/StreamReport.java` |
| Generic classes/methods, type safety, diamond operator, bounded wildcard (`? extends`) | `learning/GenericBox.java`, `learning/LearningShowcase.java` |
| Byte streams and character streams | `learning/ProductFileService.java` |
| FileInputStream, FileOutputStream, FileReader, FileWriter | `learning/ProductFileService.java` |
| StreamTokenizer | `learning/ProductFileService.java` |
| Text/CSV export and collection-to-file integration | `learning/ProductFileService.java` |
| Thread and Runnable/lambda Runnable, start(), sleep(), join(), interrupt(), priorities | `learning/StockCoordinator.java` |
| Shared data, race-condition prevention, synchronized methods, intrinsic monitor lock | `learning/StockCoordinator.java` |
| wait(), notifyAll(), guarded block and producer-consumer coordination | `learning/StockCoordinator.java` |
| JDBC architecture, DriverManager, Connection, MySQL Connector/J driver | `db/Database.java`, `pom.xml` |
| Statement, PreparedStatement, executeQuery(), executeUpdate(), parameter binding | `dao/*.java` |
| CRUD, ResultSet iteration, typed getters, Java-object mapping | `dao/*.java` |
| Exception-safe JDBC resource management | `dao/*.java` uses try-with-resources |
| Email format validation and normalization before login/registration | `util/Validator.java`, `service/AuthService.java` |
| Shopping cart with ArrayList, add/remove, totals | `service/ShoppingCart.java`, `model/CartItem.java` |
| Product search using Stream filter | `service/ProductSearch.java` |
| Product sorting with Comparator | `util/ProductSorter.java` |
| Price and discount calculations with validation | `util/PriceCalculator.java` |
| CSV product import with validation and exception-safe reading | `learning/CsvProductReader.java` |
| Enum-based order lifecycle example | `model/OrderStatus.java` |
| Timestamped application messages | `util/AppLogger.java` |
| Thread lifecycle state observation | `learning/ThreadStateReporter.java` |
| Project planning, package/class structure, data model, persistence | Existing `app`, `model`, `dao`, `db`, `service`, `ui` packages |

## Email validation

Registration and login validate the email before accessing the database. The validator checks common email structure, rejects malformed addresses and excessive lengths, and normalizes valid addresses to lowercase so the same address is handled consistently. The database also has a `UNIQUE` constraint on the email column to prevent duplicate registrations. Example valid format: `student@example.com`.

## Existing TraceCart workflow

- Customer: register/login, browse products and batches, place orders, view orders/bills, request return/replacement.
- Admin: review claims, manage batches, recall defective batches, view affected orders.
- MySQL database: users, products, batches, orders, order items, claims and recalls.

There is no preset admin email or password. Create an admin account through registration using an email ending in `@tracecart.com`, then sign in with the password you chose. Customer accounts use an email ending in `@gmail.com`.

## Important syllabus coverage notes

- The project uses JDBC with MySQL. SQL operations are implemented in DAO classes; inspect those classes for prepared statements, result sets and CRUD.
- The learning mode demonstrates the requested collection families and thread coordination without changing the normal shopping workflow.
- `StockCoordinator` is a focused producer-consumer teaching example, not a replacement for database transaction/stock locking.
- The supplied outline mentions `notify()` as well as `notifyAll()`. The guarded-block example uses `notifyAll()` because it is safer when multiple consumers may be waiting.
- `BLOCKED`, `WAITING`, `TIMED_WAITING` and other lifecycle states are JVM-managed states; this project demonstrates transitions through synchronization, wait, sleep and thread completion rather than forcing each state manually.
- The project does not claim to implement a real multithreaded database order service or a production-ready import validator.

## Build

```shell
mvn clean compile
```


## Updated behavior
- Email format validation rejects domain labels beginning with digits (for example `mannat@1gmail.com`).
- An email ending in `@tracecart.com` is treated as an ADMIN account during both registration and login. Customer accounts must use an email ending in `@gmail.com`. Email matching is case-insensitive.
- Product and batch listings include column headings; batch listings show the real product name.
- Admin menu option 7 starts a product recall; option 8 closes or resolves a pending recall.
- Approving/rejecting a claim changes the claim status only. It does not automatically close a batch recall.


## Latest fixes (10 Dec 2026)

- The Add Batch menu now displays the available Product IDs and product names before asking which product to use. Select the ID shown beside the intended product.
- In the sample database, seeded product IDs are: `1 = Laptop`, `2 = Headphones`, `3 = Notebook`. Therefore Product ID `3` correctly creates a Notebook batch; use Product ID `2` to create a Headphones batch.
- Batch creation validates that the selected Product ID exists.
- Batch codes are normalized to uppercase and duplicate detection is case-insensitive. For example, `HEAD-B` and `head-b` are treated as the same code, with a readable error message.
- A recall is created with `PENDING` status and its selected batch is marked `RECALLED`. New purchases from that batch are blocked. Option 8 closes a pending recall.
- Pending claims remain in Option 9; approved/rejected claims appear in Option 10.
- Batch listings join the batch's stored `product_id` to the matching product record to display the actual product name.

## Run from the Maven project folder

Open a terminal inside `TraceCart_Basic_35` (the folder containing `pom.xml`) and run:

```powershell
mvn clean compile exec:java
```


## Latest requested menu and registration updates

- The welcome menu shows examples of the supported email domains. Any valid `@tracecart.com` email is assigned the ADMIN role; a valid `@gmail.com` email is assigned the CUSTOMER role. The same rule is checked during registration and login.
- The Admin menu includes `7. Initiate Product Recall` followed by `8. Close / Resolve Recall`. No sample admin credentials are provided; admins use their own `@tracecart.com` email and chosen password.
- Customer menu option 5 now prints one consolidated bill for all orders belonging to the logged-in customer, including each order amount and a grand total; it no longer asks for an Order ID.
