# N Clothes audit (navigation, UI, demo logic, build)

Method: every source file was read. Checks were done by reading the code and by script (bracket/string balance, icon names against `material-icons-core`). **The app was not compiled or run**, so items marked "by reading" are not tested on a device.

## 1. Fixed in this pass
| Area | Problem | Fix |
|---|---|---|
| Both apps | Rotating the phone or changing system theme restarted the app at Home/Splash (navigation stack was lost) | Stack and splash flag now survive restarts (`rememberSaveable`) |
| Both apps | Back from Search/Wishlist/Cart/Account closed the app | Back goes to Home (admin: Dashboard) first |
| Both apps | Keyboard padding was applied twice (Scaffold and `imePadding`), leaving a big gap above the keyboard | Content now consumes the Scaffold insets |
| Customer | Onboarding drew under the status bar | Added safe-area padding |
| Customer | Order IDs could repeat | Checked against existing orders |
| Customer | Same bKash/Nagad TrxID could be used for two orders | Duplicate TrxID is rejected |
| Customer | COD order showed "Pay on delivery" even after delivery | Shows "Paid" when delivered |
| Customer | Colour names in cart/checkout/orders stayed English in Bangla mode | Localised |
| Admin | Renaming a category left its products in the old category (count showed 0) | Products move with the rename |
| Admin | Deleting a product left it in the flash-sale list | Removed from the list too |
| Admin | Coupon rename could duplicate another coupon's code | Duplicate check on rename |
| Admin | Back in the coupon form left the whole Coupons screen | Back closes the form |
| Admin | COD order stayed "Not paid" after delivery | Marked paid on Delivered |
| Admin | Order screen showed an empty bottom bar for delivered/cancelled orders | Bar hidden |
| Admin | Banners could not be edited | Tap a banner to edit |
| Admin | No order search | Search by order no., name, phone |
| Workflow | No timeout, no failure when an APK is missing | Added timeout, `if-no-files-found: error`, `--stacktrace`, PR trigger |
| Repo | No `.gitignore` | Added |

## 2. Navigation check (by reading)
Customer routes (all reachable, all have back): home, search, wish, cart, me (tabs); cats, list, d (product), rvlist, rvwrite, myrv, login, register, forgot, addr, addrmanage, addrform, checkout, coupon, pay, bkash, nagad, cod, done, orders, order, track, notifs, support, editprofile, settings.
Admin routes: dash, products, orders, custs, more (tabs); pform, pimg, pprice, pstock, order, cats, coupons, promo, reports, notifs, settings.
- Checkout flow: Cart > (login) > Address > Checkout > Payment > bKash/Nagad/COD > Confirmation > Track / My orders. After placing, the stack resets to Home + Confirmation.
- Known quirk: Wishlist opened from Account is pushed on top of Account (Back returns to Account). Intended.
- Known quirk: after a system language/theme restart the stack is restored, but text in unsaved form fields is cleared.

## 3. Placeholders and incomplete UI (complete list)
**Config values (`Cfg` in `core/.../Models.kt`)**: SUPPORT_WHATSAPP, SUPPORT_PHONE, BKASH_NUMBER, NAGAD_NUMBER are `X` placeholders. FEE_DHAKA 70 and FEE_OUTSIDE 130 are example values.
**Customer app**
- Product images: generated tiles, no photos (`Tile` in core).
- Products, coupons, home banners, flash-sale timer, FAQ answers, product descriptions: hard-coded sample content.
- Sample reviews: generated fake data.
- Login/Register/Forgot: demo only, no account check. Forgot password sends no email.
- Notifications "Offers and flash sales" switch: saved but has no effect.
- Tracking "Demo only: show next status" button.
- Orders are saved on the phone only and never reach the shop.
**Admin app**
- Login accepts any valid email + 6-character password.
- All data (products, orders, customers, coupons, banners, settings) is sample or in memory and is lost on restart.
- Orders and customers are fake sample records. Reports are computed from them.
- Product photos are phone-local URIs; they may stop loading after a restart.
- Notifications screen cannot send. Settings (numbers, delivery fees, COD switch) do not change the customer app.
- Flash-sale settings and banners are not read by the customer app.
- No review moderation.

## 4. Build configuration check
- Packages: namespaces and `applicationId`s match folder packages (`com.nclothes.core`, `.app`, `.admin`). Activities `.MainActivity` and `.AdminActivity` match the manifests. Theme names match (`Theme.NClothes`, `Theme.NClothesAdmin`).
- Version pairing: AGP 8.5.2 + Gradle 8.7 + JDK 17 + Kotlin 1.9.24 + Compose compiler 1.5.14 is a valid combination. compileSdk 34 is supported by AGP 8.5.
- Dependencies: only `material-icons-core` is used. Every icon in the code was checked against that set (none from the "extended" set).
- `core` now exposes `activity-compose` (needed for the theme's edge-to-edge bars).
- Permissions: none are declared and none are needed today (WhatsApp/phone open through intents). Firebase will need INTERNET later.
- No Gradle wrapper in the ZIP. The workflow installs Gradle 8.7, so Actions works. For Android Studio, it will use its own Gradle or offer to create the wrapper.
- Window background in `themes.xml` is black so the app starts without a white flash. In light theme a brief dark frame may show at launch.
- Release build: not configured (no signing, no shrinking).

## 5. GitHub Actions
`.github/workflows/build-apk.yml` runs `gradle :app:assembleDebug :admin:assembleDebug` and uploads `app/build/outputs/apk/debug/app-debug.apk` and `admin/build/outputs/apk/debug/admin-debug.apk` as two artifacts. The YAML parses correctly and the output paths follow the Gradle naming rule (`<module>-debug.apk`). **It has not been run on GitHub from here.** The `.github` folder must be at the repository root.
