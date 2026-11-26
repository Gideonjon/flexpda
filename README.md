# FLEX+ PDA (Android, Kotlin + XML)

This is the FLEX+ PDA app built from the Figma screens. It is a single activity app. Each screen is a fragment, and screens are connected by a Jetpack Navigation graph with Safe Args. ViewBinding, ViewModels and StateFlow handle the views and screen state.

## Run it
1. Open the folder in **Android Studio (Ladybug or newer)**. Let Gradle sync. It uses AGP 8.7, Kotlin 2.0, Gradle 8.9 and JDK 17.
2. Run the `app` configuration on a device or emulator with API 26 or higher.

**Demo login:** enter any Client ID and User ID, with a password of 4 or more characters.
- `0000` makes the login fail, so you can see the error state.
- Passwords shorter than 4 characters show a field error.

## Flow (`res/navigation/nav_graph.xml`)
```
Server login (Client ID + password + server)
   └─► User login (User ID + password) ──► Forgot password (bottom sheet)
          └─► Dashboard  (login screens are cleared from the back stack)
                ├─ Quick Action tile ─► Feature screen (title/icon/tint passed as Safe Args)
                ├─ Pending sale row ──► Sale detail ─► "Complete sale" removes it everywhere
                ├─ Pending Sales header ─► Full pending list
                ├─ AI button ─► Flex AI sheet ─► matches text/suggestion to a Quick Action
                └─ Bottom bar: Home · Settings · Subscription · Profile (Profile has Log out)
```
The session is stored in SharedPreferences. When you reopen the app after logging in, it goes straight to the Dashboard.

## Where things live
| Path | What |
|---|---|
| `MainActivity` | Sets up the NavHost, picks the start destination from the session, and runs the floating bottom bar. It also switches status bar icons between light and dark for each screen. |
| `ui/auth` | Both login screens, a shared `BaseLoginViewModel` for validation, loading and events, and the forgot-password sheet. |
| `ui/dashboard` | The header (account year picker, copy phone number, notifications, ⋮ menu), the Quick Actions grid and the Pending Sales preview. |
| `ui/sales`, `ui/feature`, `ui/ai`, `ui/settings`, `ui/subscription`, `ui/profile` | The other screens. |
| `data/` | `AuthRepository` and `SalesRepository` are **fakes**. Replace their bodies with your API calls (Retrofit or Ktor). |
| `util/Extensions.kt` | Edge-to-edge inset helpers, a flow collector that follows the view lifecycle, snackbars, and ₦ formatting. |

## Swap-ins
- **Hero photo:** delete `res/drawable/bg_login_hero.xml`. Then add your photo as `bg_login_hero.jpg` or `.webp`.
- **Font:** the Figma design uses a geometric sans font. Add it under `res/font/` and set `android:fontFamily` in `themes.xml`.
- **Real modules:** add a destination for the real screen (for example `SellFragment`) to `nav_graph.xml`. Then point `DashboardFragment.openQuickAction()` at it.
