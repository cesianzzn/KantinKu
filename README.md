# KantinKu – Campus Canteen Pre-Order (Android, Java, SQLite)

**Problem:** at break time, campus canteens have long queues and students lose half of their
break waiting. KantinKu lets students and staff browse the menu, customise a dish, choose a
pickup time and pay at pickup, so the order is ready when they arrive.

## How to open and run
1. Install Android Studio (Hedgehog or newer) with JDK 17+.
2. `File > Open` and select this folder. Let Gradle sync (it downloads Gradle 8.7, AGP 8.5.2 and the
   Android 14 / API 34 SDK platform if missing). If Studio offers to upgrade the Android Gradle Plugin, you can accept.
3. Run on an emulator or phone (Android 8.0 / API 26 or newer).
4. Tap "Create an account", fill in the form, tap "Continue", and order.

Package name: `com.example.kantinku`. To rename it, use Studio's Refactor > Rename on the package and change `namespace` / `applicationId` in `app/build.gradle`.

## Requirement checklist
| Requirement | Where |
|---|---|
| Activities + Intents (explicit, with extras, flags, `startActivities`) | 10 activities, see below |
| Form: text input | `activity_register.xml` (name, ID, email), `activity_checkout.xml` (note) |
| Form: password input | `activity_register.xml`, `activity_login.xml` (`textPassword` + show/hide toggle) |
| Form: Spinner | study program (Register, Profile), pickup time (Checkout) |
| Form: Checkbox / Radio | role radios + terms checkbox (Register); dine-in/payment radios + eco checkbox (Checkout); extras checkboxes (Item detail) |
| Form: Button | every screen |
| Form: SeekBar | preferred spice level (Register, Profile); spice or sugar level (Item detail) |
| SQLite database | `db/DatabaseHelper.java` (4 tables) |

## Screens (Activities) and the Intent flow
```
SplashActivity ──> LoginActivity ──> RegisterActivity (logs in and continues to MainActivity)
      │                 │
      └─ (logged in) ───┴──> MainActivity (menu, search, categories)
                              ├─> ItemDetailActivity  (EXTRA_FOOD_ID)  -> adds to cart
                              ├─> CartActivity ──> CheckoutActivity ──> OrderDetailActivity (EXTRA_ORDER_ID, EXTRA_NEW_ORDER)
                              ├─> OrderHistoryActivity ──> OrderDetailActivity
                              └─> ProfileActivity ──> Login (logout)
```

## Database schema
- `users(id, name, student_id, email UNIQUE, password [SHA-256 hash], faculty, role, spice_pref, created_at)`
- `foods(id, name, description, category, stall, emoji, price)` – 16 menu items seeded on first run
- `orders(id, user_id, total, pickup_time, order_type, payment, notes, status, created_at)`
- `order_items(id, order_id, food_id, name, emoji, qty, unit_price, options)`

Orders are saved in one SQLite transaction (`placeOrder`). Order status flow: Pending, Preparing,
Ready for pickup, Completed (or Cancelled while Pending). A "Demo" button on the order screen
moves the status forward so you can show the whole workflow in a presentation.

## Source code map
- `*Activity.java` – one class per screen
- `adapter/` – RecyclerView adapters (menu, cart, orders)
- `db/DatabaseHelper.java` – all SQL
- `model/` – plain data classes (User, Food, CartItem, Order, OrderLine)
- `util/` – `SessionManager` (SharedPreferences login), `CartManager` (in-memory cart), `Util` (formatting, hashing)
- `res/layout/` – XML screens, `res/values/themes.xml` – Material 3 theme in pandan green and turmeric yellow

## Screenshots to take for the report
Login, Register (scroll to show all components), Menu (with cart button), Item detail, Cart,
Checkout, Order detail (new order banner and after "Demo" status change), My orders, Profile.
