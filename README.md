PC Gaming Cafe Management System

This is a Java Swing desktop app that uses a MySQL database. It helps run a PC gaming cafe. It keeps track of customers, PC stations, gaming sessions, food and drink menu items, and item orders. It also makes two monthly reports: a Monthly Revenue Report and a PC Station Usage Report.

This is a Database Application Project for De La Salle University Manila, Term 1, A.Y. 2026 to 2027.

How the app is built

The app has three tiers.

Presentation tier: CustomerPanel, StationPanel, SessionPanel, MenuItemPanel, OrderPanel and ReportPanel in CafeApp.java. These are the screens, forms, tables and date pickers.
Logic tier: CafeLogic in CafeApp.java. It checks the input and applies the rules between the screens and the database.
Data tier: The Database class in CafeApp.java, and the tables and stored procedures in cafe.sql. It handles the JDBC connection, the records, the transactions and the reports.
What you need
Operating system: The steps below are for Windows. Notes for macOS and Linux are in Step 5.
MySQL Server 8.0 and MySQL Workbench. You also need the password of your MySQL root account.
JDK version 11 or newer. A JRE is not enough because the project is compiled with javac. To check, run this in a terminal:
javac -version
MySQL Connector/J. This is the JDBC driver. You will download it in Step 3.
Project files
CafeApp.java
cafe.sql
mysql-connector-j-9.x.x.jar

You add the jar file yourself in Step 3.

Setup
Step 1: Make sure MySQL is running
Press Win + R, type services.msc, and press Enter.
Find the service named MySQL80.
If its Status is not Running, right click it and choose Start.
Step 2: Run the database script
Open MySQL Workbench.
On the Home tab, double click Local instance MySQL80 and type your root password.
Go to File, then Open SQL Script, and choose cafe.sql.
Click the lightning bolt icon to run the whole script.
Look at the Output panel. You should see green checkmarks and no red errors.
Open the Schemas tab and refresh it. You should see pc_gaming_cafe.

The script makes five tables: customer, pc_station, gaming_session, menu_item and item_order. It also makes the stored procedures that the app calls. It adds sample data too: 12 customers, 12 PC stations, 16 gaming sessions, 12 menu items and 14 item orders.

Step 3: Get the MySQL driver
Go to https://dev.mysql.com/downloads/connector/j/
Choose Platform Independent and download the ZIP Archive. Then click No thanks, just start my download.
Unzip the file. Copy the jar file into your project folder, next to CafeApp.java. The jar file has a name like mysql-connector-j-9.x.x.jar.
Step 4: Put your password in the code

Open CafeApp.java in any text editor. Find the Database class near the top:

java
private String user = "root";
private String password = "";

Change the password to your MySQL root password and save the file:

java
private String password = "yourpassword";

The app expects MySQL at localhost on port 3306, with the database pc_gaming_cafe. If your setup is different, change the url line in the same class.

Step 5: Compile and run

Open a Command Prompt in the project folder. In File Explorer, open the folder, click the address bar, type cmd, and press Enter.

Compile the code:

javac CafeApp.java

Run it on Windows. Use the exact name of your jar file:

java -cp ".;mysql-connector-j-9.x.x.jar" CafeApp

Run it on macOS or Linux. Use a colon instead of a semicolon:

java -cp ".:mysql-connector-j-9.x.x.jar" CafeApp

The PC Gaming Cafe Management System window opens with six tabs.

What each tab does

Customers, PC stations, gaming sessions, menu items and item orders can all be added, updated, deleted, viewed one by one, and listed with filters.

Customers
What you can do: Add, update, delete, and view a customer with their sessions and orders.
Filters: Active or inactive, membership month and year, and sessions on a date.
PC Stations
What you can do: Add, update, delete, and view a station with its session history.
Filters: PC tier and status.
Gaming Sessions
What you can do: Check in, check out, fix the payment status, delete an open session that was made by mistake, and view a session with its customer, station and orders.
Filters: Session date, PC tier, payment status and customer.
Menu Items
What you can do: Add, update, delete, and view an item with the orders it appears in.
Filters: Category, discontinued items, and stock below a number.
Item Orders
What you can do: Add an order, change the quantity, cancel an order, and view an order with its session, customer, station and menu item.
Filters: Session, menu item and order date.
Reports
What you can do: Make the Monthly Revenue Report and the PC Station Usage Report.
Filters: Month and year dropdown lists.
Rules the app follows
A PC station is locked during check in. This means two check ins cannot give the same station to two active sessions, even if they happen at the same moment.
A customer must be active to check in. The customer must also not have an open session already.
A record that is already in use is not removed when you delete it. The customer becomes inactive, the station becomes Retired, and the menu item becomes discontinued.
An order lowers the stock right away. The app rejects an order if the item is discontinued or if there is not enough stock. When you cancel an order, the quantity goes back to stock.
Authors
Basas, Jeremy S.
Bobadilla, James Ron G.
Letran, Jessica C.
Villanueva, Zak N.

Submitted to Dr. Michelle Renee Ching, De La Salle University Manila, on December 1, 2026.

References
Oracle. Creating a GUI with Swing. The Java tutorials. https://docs.oracle.com/javase/tutorial/uiswing/index.html
Oracle. How to use spinners. The Java tutorials. https://docs.oracle.com/javase/tutorial/uiswing/components/spinner.html
Oracle. JDBC basics. The Java tutorials. https://docs.oracle.com/javase/tutorial/jdbc/basics
Oracle Corporation. MySQL 8.4 reference manual: CREATE PROCEDURE and CREATE FUNCTION statements. https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/create-procedure.html
Oracle Corporation. MySQL 8.4 reference manual: InnoDB locking. https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/innodb-locking.html
Oracle Corporation. MySQL 8.4 reference manual: Locking reads. https://dev.mysql.com/doc/refman/8.4/en/innodb-locking-reads.html
Oracle Corporation. MySQL 8.4 reference manual: START TRANSACTION, COMMIT, and ROLLBACK statements. https://docs.oracle.com/cd/E17952_01/mysql-8.4-en/commit.html
Oracle Corporation. MySQL Connector/J developer guide: Connecting to MySQL using the JDBC DriverManager interface. https://dev.mysql.com/doc/connector-j/en/connector-j-usagenotes-connect-drivermanager.html
