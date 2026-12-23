SWEET CRUMBS - BAKERY ORDER AND DELIVERY SYSTEM  (3-tier version)
=================================================================

REQUIREMENTS
- Java JDK 11 or later
- MySQL running on localhost:3306 (XAMPP, MySQL Workbench/Server, etc.)
- VS Code with "Extension Pack for Java" (or any Java IDE)

HOW TO RUN
1. Start MySQL. The app logs in as user "root" with an empty password
   (change this in src/dao/DB.java, or set the environment variables
   BAKERY_DB_URL, BAKERY_DB_USER, BAKERY_DB_PASSWORD).
2. You do NOT need to create anything by hand. On first start the app creates the
   "bakery" database, all tables and the starter data (sql/schema.sql shows the same SQL).
3. VS Code: File > Open Folder > choose THIS folder (the one containing src, lib, sql).
   Open src/Main.java and press Run (or F5).
   Terminal alternatives:  run.bat (Windows)   or   ./run.sh (Linux/macOS)

DEMO ACCOUNTS
- Admin:    admin / admin123
- Supplier: supplier / supplier123
- Customer: sign up first, then login.

THE THREE TIERS  (each tier only talks to the one directly below it)
  Presentation  src/ui          Windows, panels, buttons. Calls controllers only.
        |
  Business      src/controller  Rules, validation, permissions. Calls DAOs only.
        |
  Data          src/dao         All SQL and the MySQL connection. Nothing else touches the database.
        |
     MySQL database "bakery"

  src/model     Plain data classes (Product, BakeryOrder, User) passed between the tiers.
  src/Main.java Starts the app.

UI (ui)
  MainFrame, WelcomePanel, GuestPanel, CustomerPanel, AdminPanel, SupplierPanel,
  LoginScreen, SignupScreen, AuthWindow, ProductGrid, plus look-and-feel helpers
  (Theme, UI, Art, RoundButton, RoundPanel).

CONTROLLERS (controller)
  AuthController      login, sign up, session, page access by role
  ProductController   list, add, remove products
  OrderController     place orders, advance booking, payment reference, view orders
  DeliveryController  Order Placed -> Out for Delivery -> Delivered
  AdminController     categories, delivery areas, discounts, deals
  AppController       start-up (prepares the database)

DATA ACCESS (dao)
  DB               opens the connection
  UserDAO          users table
  ProductDAO       products table
  OrderDAO         orders table
  ListDAO          categories / delivery areas / discounts / deals (list_items table)
  SchemaDAO        creates tables and starter data on first start
  DataAccessException  database failure shown to the user as "Database error: ..."

IMPORTANT CHECKS (unchanged from the earlier version)
- Sign up: full name, username (3-30 chars, no spaces), password (6-64 chars, not the same as the
  username), matching confirmation, no duplicate username.
- Dashboards only open for the matching role; going back to the welcome page logs out.
- Only admin can add/remove products and manage lists; only a supplier can change delivery status;
  only a customer can order.
- Products: name and positive price (max Rs. 100000), no duplicate names, cannot remove a product
  with an undelivered order.
- Orders: quantity 1-100, valid name, address inside a delivery area, booking date a real future
  date (within 90 days), online payment reference 4-30 characters and never reused.
- Customers see only their own orders.
- Delivery: cannot skip "Out for Delivery", cannot change a delivered order, advance bookings
  cannot go out before their date.

NOTES
- All data (users, products, orders, lists) is now saved in MySQL and stays after the app closes.
- Passwords are stored as plain text (same as before). For a real system, hash them in
  AuthController before saving.
- Online payment is a demo reference only; there is no real payment gateway.
