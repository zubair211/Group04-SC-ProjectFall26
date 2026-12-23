SWEET CRUMBS - BAKERY ORDER AND DELIVERY SYSTEM
================================================

REQUIREMENTS
- Java JDK 8 or later
- NetBeans, IntelliJ IDEA, Eclipse, or any Java IDE

HOW TO RUN
1. Extract BakeryOrderDeliverySystem.zip.
2. Open the folder as a Java project, or create a Java project and copy all .java files into its src folder.
3. Keep all Java files in the same (default) package. Do not add package declarations.
4. Run Main.java.

DEMO ACCOUNTS
- Admin: username admin | password admin123
- Supplier: username supplier | password supplier123
- Customer: sign up first, then login.

LOGIN AND SIGN UP SCREENS
- LoginScreen.java is the separate login window.
- SignupScreen.java is the separate sign up window (password needs at least 6 characters).
- They replace LoginPanel.java and RegisterPanel.java.

DESIGN
- Theme.java holds the colours and fonts.
- AuthWindow.java is the shared design of the login and sign up windows.
- RoundButton.java, RoundPanel.java, ProductGrid.java and Art.java draw the buttons, cards and pictures.

CONTROLLERS (they control the flow and hold all the checks; the panels only show messages)
- AuthController.java: login, sign up, logged-in session, page access by role.
- ProductController.java: select, add and remove products.
- OrderController.java: place orders, advance booking, payment reference, view orders.
- DeliveryController.java: Order Placed -> Out for Delivery -> Delivered.
- AdminController.java: categories, delivery areas, discounts and deals.

IMPORTANT CHECKS
- Sign up: full name, username (3-30 chars, no spaces), password (6-64 chars, not the same as the username), matching confirmation, no duplicate username.
- Dashboards only open for the matching role; going back to the welcome page logs out.
- Only admin can add/remove products and manage lists; only a supplier can change delivery status; only a customer can order.
- Products: name and positive price (max Rs. 100000), no duplicate names, cannot remove a product with an undelivered order.
- Orders: quantity 1-100, valid name, address inside a delivery area, booking date must be a real future date (within 90 days), online payment reference 4-30 characters and never reused.
- Customers see only their own orders.
- Delivery: cannot skip "Out for Delivery", cannot change a delivered order, advance bookings cannot go out before their date.
- To allow any delivery address, remove the delivery area check in OrderController.validateAddress.

FEATURES
- Guest product browsing
- Customer registration and login
- Product selection, cart summary, order placement
- Cash on Delivery and demo online payment reference
- Advance booking
- Order tracking
- Admin product/category/delivery-area/discount/deal management
- Supplier delivery-status updates

IMPORTANT
This is a desktop demonstration with in-memory data. It does not connect to a real payment gateway
or database. Data is reset when the application closes. For a production system, add a database,
secure password handling, and a real payment provider.
