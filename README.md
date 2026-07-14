# Squared — informal loan / IOU tracker

An Android app for tracking money you've lent to (and borrowed from) friends
and family. Built for speed: logging an entry takes a handful of taps and
under ten seconds. Feels like a notes app, not a bank app.

**Core model:** each person is a contact with a running **net balance**
(green = they owe you, red = you owe them). The balance is never stored —
it is always computed live as the SUM over the chronological transaction
list, so it can't drift out of sync.

## Tech stack

- Kotlin + Jetpack Compose (Material 3, dynamic color, dark mode)
- Room for local storage — the on-device source of truth
- Hilt for DI, MVVM with `StateFlow`
- Firebase (Firestore + anonymous Auth) — *only* for the shareable live
  ledger links; the app is fully functional offline without Firebase
- Glance for the home-screen widget, `TileService` for the quick-settings tile

## Project structure

```
loan-tracker/
├── app/src/main/java/com/squared/ledger/
│   ├── SquaredApp.kt                  # Hilt application
│   ├── MainActivity.kt                # Single activity + nav graph + deep link
│   ├── data/
│   │   ├── local/
│   │   │   ├── AppDatabase.kt         # Room DB (contacts, transactions)
│   │   │   ├── Converters.kt          # enum <-> String
│   │   │   ├── dao/                   # ContactDao, TransactionDao (Flow-based)
│   │   │   └── entity/                # ContactEntity, TransactionEntity
│   │   ├── model/                     # TransactionDirection, Category,
│   │   │                              #   ContactWithBalance (SUM projection)
│   │   ├── remote/
│   │   │   └── LedgerSyncService.kt   # Firestore snapshot publish/revoke
│   │   └── repository/
│   │       └── LedgerRepository.kt    # single mutation entry point;
│   │                                  #   republishes shared ledgers
│   ├── di/AppModule.kt
│   ├── ui/
│   │   ├── theme/                     # Material3 theme + balance colors
│   │   ├── components/                # Avatar, BalanceText
│   │   ├── home/                      # contact list, totals, sort, undo
│   │   ├── quickadd/                  # THE speed-critical screen (also edit)
│   │   └── detail/                    # history, settle up, share links
│   └── widget/                        # Glance widget + quick-settings tile
├── app/src/test/                      # balance math unit tests
└── web/                               # Firebase Hosting: share-link viewer
    ├── firebase.json                  # /ledger/** rewrite
    ├── firestore.rules                # read-by-token, append-only responses
    └── public/ledger.html             # live, no-login ledger page
```

## The share-link feature

From a contact's screen: **Share → Create link** generates an unguessable
token, publishes a read-only snapshot to Firestore at `ledgers/{token}`, and
hands you `https://<your-hosting-domain>/ledger/{token}` to send. After that,
every local add/edit/delete republishes the snapshot in the background, so
the page is a **live source of truth**, not a stale export.

The web page (no login, mobile-friendly) shows both names, the full history,
and the balance stated plainly ("Alex owes Jamie $45"), all updating in real
time via `onSnapshot`. Visitors can:

- **Flag a dispute or leave a comment** — written to an append-only
  `responses` subcollection; it can never silently edit your ledger
- **Confirm the balance** with one tap, timestamped, as lightweight mutual
  acknowledgment

**Revoke / regenerate** from the app's ⋮ menu deletes the Firestore document,
so old URLs immediately stop resolving.

## Building

Plain build (no Firebase needed — sharing is simply disabled):

```
./gradlew assembleDebug
```

### Enabling the share-link feature

1. Create a Firebase project; add an Android app with package
   `com.squared.ledger`; download `google-services.json` into `app/`
   (it is gitignored). The Google Services plugin is applied automatically
   when the file exists.
2. Enable **Anonymous** sign-in (Authentication → Sign-in method) and
   **Firestore**.
3. Deploy the rules and the viewer page from `web/`:
   `firebase deploy --only firestore:rules,hosting`
   after pasting your web-app config into `public/ledger.html`.
4. Point `LedgerSyncService.SHARE_BASE_URL` at your Hosting domain.

## Feature status

**Done:** quick add (autocomplete, auto-keypad, big direction buttons, voice
note, default-today date, zero confirmations) · home list with totals, sort
toggle, long-press add · undo snackbar on add & delete · contact detail with
edit/delete, settle up (full or partial) · live share links with disputes,
confirmations, revocation · home-screen widget + quick-settings tile · dark
mode + dynamic color · archive contacts · category tags.

**Stretch (not yet built):** reminders/nudges · multi-currency ·
split/group expenses · CSV/PDF export · global search UI (DAO query exists) ·
PIN/biometric app lock · Room backup/restore · recurring entries · receipt
photo attachment UI (schema field exists) · device-contacts linking (schema
field exists).

## Non-goals

No payment processing and no real login system — this is a record-keeping
tool, and the only "account" is an invisible anonymous Firebase user that
owns your published share links.
