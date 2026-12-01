# PC Gaming Cafe Management System

A Java Swing desktop application that uses a MySQL database to manage a PC gaming cafe. It keeps track of customers, PC stations, gaming sessions, menu items, and item orders. It also generates two monthly reports: a Monthly Revenue Report and a PC Station Usage Report.

Database Application Project — CCINFOM, Term 1, A.Y. 2026–2027

## How the App Is Built

The application follows a three-tier architecture.

- **Presentation Tier:** CustomerPanel, StationPanel, SessionPanel, MenuItemPanel, and ReportPanel, along with OrderPanel in `CafeApp.java`. These handle the screens, forms, tables, and date pickers.
- **Logic Tier:** CafeLogic in `CafeApp.java`. It validates inputs and applies the business rules between the interface and the database.
- **Data Tier:** The Database class in `CafeApp.java` and the tables, views, and stored procedures in `cafe.sql`. These handle the JDBC connection, records, transactions, and reports.

## Requirements

- MySQL Server 8.0 and MySQL Workbench
- Local MySQL account credentials
- JDK 11 or newer
- MySQL Connector/J

To check your installed JDK version, run:

`javac -version`

## Project Files

- `CafeApp.java` — Java application
- `cafe.sql` — Database schema, stored procedures, views, and sample records
- `mysql-connector-j-26.10.0.jar` — MySQL JDBC driver
- DB Application Proposal.pdf — Approved project proposal

## Setup

### Step 1: Start MySQL

1. Press Win + R, type `services.msc`, and press Enter.
2. Find the MySQL service (e.g., MySQL80).
3. If its status is not Running, right-click it and choose Start.

### Step 2: Set Up the Database

1. Open MySQL Workbench.
2. Connect to your local MySQL instance.
3. Go to File > Open SQL Script and select `cafe.sql`.
4. Click the lightning bolt icon to execute the entire script.
5. Refresh the Schemas tab and verify that `pc_gaming_cafe` appears.

**Note:** Running the entire SQL script resets the existing `pc_gaming_cafe` database. Back up any important records before running it again.

The script creates five tables with the following sample records:

| Table | Records |
|---|---:|
| customer | 12 |
| pc_station | 12 |
| gaming_session | 16 |
| menu_item | 12 |
| item_order | 14 |

### Step 3: Prepare the JDBC Driver

Make sure `mysql-connector-j-26.10.0.jar` is in the same folder as `CafeApp.java`.

If the driver is missing, download MySQL Connector/J from https://dev.mysql.com/downloads/connector/j/ and extract the JAR file into the project folder.

### Step 4: Compile and Run

Open a terminal in the project folder.

Compile the application:

`javac CafeApp.java`

For Windows:

`java -cp ".;mysql-connector-j-26.10.0.jar" CafeApp`

For macOS or Linux:

`java -cp ".:mysql-connector-j-26.10.0.jar" CafeApp`

If you are using a different compatible Connector/J version, replace the JAR filename accordingly.

### Step 5: Connect to the Database

1. Enter your MySQL username (root by default).
2. Enter your local MySQL password.
3. Click Connect.

The application connects to the `pc_gaming_cafe` database on `localhost:3306`.

If the connection fails, check your credentials, JDBC driver, and MySQL server status.

Once connected, the application opens with six navigation tabs. No changes to the Java source code are needed to enter your database credentials.

## Application Features

### Customers

- Add, update, delete, and view customer records, including their gaming sessions and orders.
- Filter by active or inactive status, membership month and year, or session date.

### PC Stations

- Add, update, delete, and view PC stations and their session history.
- Filter by PC tier and status.

### Gaming Sessions

- Check in customers, check out customers, update payment status, delete eligible sessions, and view session details.
- Filter by session date, PC tier, payment status, or customer.

### Menu Items

- Add, update, delete, and view menu items and their associated orders.
- Filter by category, discontinued status, or stock quantity.

### Item Orders

- Add orders, update quantities, cancel orders, and view order details.
- Filter by gaming session, menu item, or order date.

### Reports

- Monthly Revenue Report
- PC Station Usage Report

Both reports can be generated using the month and year dropdown menus.

## Business Rules

- PC station and customer records are locked during check-in to prevent conflicting transactions.
- Only active customers without an existing open session can check in.
- Check-in uses database transactions with rollback and exception handling.
- Customers, stations, and menu items with existing dependencies are marked as inactive, retired, or discontinued instead of being permanently deleted.
- Adding an order decreases the available stock.
- Orders are rejected if the item is discontinued or has insufficient stock.
- Updating an order quantity adjusts the available stock.
- Canceling an order restores the corresponding quantity to stock.
- Database credentials are entered through the connection dialog rather than being hardcoded in the source code.

## Authors

- Basas, Jeremy S.
- Bobadilla, James Ron G.
- Letran, Jessica C.
- Villanueva, Zak N.

Submitted to Dr. Michelle Renee Ching

December 1, 2026

## Declaration of Generative AI Use

Generative AI was used to suggest and implement improvements to the graphical user interface, assist in identifying and resolving bugs, and refine the project documentation. The resulting changes were reviewed and tested to ensure that the application functions as intended.

## References

- Oracle. [Creating a GUI with Swing](https://docs.oracle.com/javase/tutorial/uiswing/index.html).
- Oracle. [How to Use Spinners](https://docs.oracle.com/javase/tutorial/uiswing/components/spinner.html).
- Oracle. [JDBC Basics](https://docs.oracle.com/javase/tutorial/jdbc/basics).
- Oracle Corporation. [CREATE PROCEDURE and CREATE FUNCTION Statements](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/create-procedure.html).
- Oracle Corporation. [InnoDB Locking](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/innodb-locking.html).
- Oracle Corporation. [Locking Reads](https://dev.mysql.com/doc/refman/8.4/en/innodb-locking-reads.html).
- Oracle Corporation. [START TRANSACTION, COMMIT, and ROLLBACK Statements](https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/commit.html).
- Oracle Corporation. [Connecting to MySQL Using the JDBC DriverManager Interface](https://dev.mysql.com/doc/connector-j/en/connector-j-usagenotes-connect-drivermanager.html).
