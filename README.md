# N Clothes: Customer app + Admin app (native Android, Kotlin + Jetpack Compose)

Three Gradle modules:
- `core`  shared theme (black + gold + white, dark and light), Bangla/English helper `t("English","বাংলা")`, sample products, models, reusable components
- `app`   Customer app (`com.nclothes.app`)
- `admin` Admin app (`com.nclothes.admin`), separate APK

## Status in one line
Both apps are **UI + local demo only**. There is no backend: the two apps do not talk to each other, and nothing is sent online. Firebase is intentionally not added yet.

## Build
- **GitHub Actions:** upload the whole folder (keep the hidden `.github` folder), then Actions > Build APK. Two artifacts: `N-Clothes-Customer-debug-apk` and `N-Clothes-Admin-debug-apk`.
- **Android Studio:** JDK 17, open the folder, run `app` or `admin`.
- Versions: Gradle 8.7 (the workflow installs it; there is no Gradle wrapper in this ZIP), AGP 8.5.2, Kotlin 1.9.24, Compose compiler 1.5.14, Compose BOM 2024.09.00, compileSdk/targetSdk 34, minSdk 23.
- **This code has not been compiled by the author.** No compiler was available while writing it. The files were checked by hand and with a script (brackets, strings, icon names), but the first real build may still show small errors. Please send the build log if it does.

## Customer app: what works (local demo)
Splash, Onboarding, Login/Register/Forgot (demo, no real accounts), Home, Search, Categories, Listing + sort, Product Details, **Ratings & Reviews**, Cart, Wishlist, Flash Sale, Address book, Checkout, Coupon, Payment method (COD / bKash / Nagad with TrxID), Order confirmation, My Orders, Order Details (cancel, reorder, rate products), Order Tracking, Notifications (local list), Support (WhatsApp / call / FAQ), Edit Profile, Settings (language, **theme**, clear data).

### Ratings and reviews (new)
- Product page shows average stars, review count, two latest reviews and a link to all reviews.
- Reviews screen: average, 5-to-1 star bars, filter by stars, sort (newest / highest / lowest), "Verified purchase" badge.
- Write / edit / delete your review (logged-in only, one per product, 10-500 characters). "My reviews" is in Account. Delivered orders have a "Rate your products" section.
- Product cards show the average rating.
- **Sample reviews are generated in code (fake names, fixed texts). Your own reviews are saved on this phone only.** They are not shared with other customers or the Admin app.

### Dark / light theme (new)
Settings > Appearance (customer) and Settings or login screen (admin): System / Light / Dark. Default is Dark (the original black + gold look). Light uses ivory/white with deep gold and black text. Banners, product tiles and the logo stay dark in both themes because the logo image has a black background. The choice is saved on the phone.

## Admin app: what works (in-memory demo)
Login (demo), Dashboard, Products (add / edit / delete / show-hide / photos / price + discount / stock per size and colour), Categories (add / rename / delete; renaming moves its products), Orders (search, filter, status steps, cancel, verify payment; Cash on Delivery becomes paid when delivered), Customers (block / unblock), Coupons (add / edit / delete / on-off), Banners and Flash Sale (add / edit / delete / on-off), Sales Reports, Notifications (saved as "Not sent"), Settings.
**All admin data is in memory and resets when the app closes**, except the theme choice.

## NOT built (be aware before showing this to anyone)
- **Firebase / any backend:** no Auth, Firestore, Storage or FCM. Login is a demo in both apps; any valid-looking email + 6 characters gets in. Admin has no real protection.
- **The apps do not share data.** Admin changes (products, prices, stock, coupons, banners, flash sale, settings, order status) never reach the customer app. Customer orders never reach the admin app. The admin orders list is sample data.
- **Customer app uses fixed sample products** (`PRODUCTS` in core), drawn as shaded tiles with an "N". There are no real product photos. Admin can pick photos, but they stay on the admin phone and are lost on restart.
- **Payments:** no bKash/Nagad gateway. The customer sends money manually and types a TrxID; nothing is verified. COD only records the choice.
- **Placeholders you must replace** (`core/.../Models.kt`, object `Cfg`): `SUPPORT_WHATSAPP`, `SUPPORT_PHONE`, `BKASH_NUMBER`, `NAGAD_NUMBER` (contain `X`; the app shows a warning). `FEE_DHAKA` and `FEE_OUTSIDE` are example values.
- **Coupons in the customer app** come from `SAMPLE_COUPONS` in code, not from the admin's coupon list.
- **Push notifications:** none. The customer notification list is local. The "Offers and flash sales" switch does nothing yet. Admin "send" only saves a message as "Not sent".
- **Reviews:** no moderation, no admin view of reviews, no real reviewer identity. Sample reviews are fake.
- **Order tracking:** statuses change only through a "Demo only" button on the tracking screen (and the customer cancel button). Real updates need the backend.
- **Stock:** the customer app does not check or reduce stock.
- **Home flash-sale countdown** is a fake 6-hour timer that restarts each time Home opens. Home banners are fixed text.
- **Product descriptions** are short sample text per category.
- **Search** is a simple name/category match. No filters beyond category and price sort.
- **Admin reports** are computed from sample orders.
- **Not done:** release signing, app icon/branding review, Play Store setup, automated tests, accessibility audit, tablets/landscape polish.

See `docs/AUDIT.md` for the screen-by-screen navigation check and the full list of placeholders and incomplete UI.
