# FinTrack - Personal Expense Tracker

FinTrack is an Android app for recording income and expenses, checking the available balance and keeping spending within a monthly budget. It is written in **Java** with **XML** layouts and stores all data on the device.

## Contents
- [Features](#features)
- [How to use](#how-to-use)
- [Calculations](#calculations)
- [Navigation flow](#navigation-flow)
- [Data storage](#data-storage)
- [Project structure](#project-structure)
- [Setup](#setup)
- [Testing checklist](#testing-checklist)
- [Limitations](#limitations)

## Features

### Accounts and screens
- Splash screen
- Registration with input and password validation
- Login and logout
- Forgot password and reset password
- Dashboard and profile
- Adding expenses

### Data and navigation
| Feature | Description |
|---|---|
| Custom adapter | `ExpenseAdapter` (RecyclerView) with a custom row layout |
| Transactions | Add, view, edit and delete income and expenses |
| Options menu | Profile, Transactions, Settings, Logout |
| Context menu | Long-press a transaction: Edit, Delete |
| Popup menu | Three-dot button on a row: View Details, Edit, Delete |
| Tabs | Dashboard, Transactions, Budget, Profile |
| Navigation drawer | Dashboard, All Transactions, Add Expense, Budget, Profile, Logout |
| Budget | Monthly limit with spent and remaining amounts |
| Multiple accounts | Separate transactions and budget for each user |

## How to use
1. Tap **Get Started**, then register an account.
2. Log in with your email and password.
3. Tap **+ Add Transaction**, choose Income or Expense, enter a title, amount and category, then save.
4. The dashboard shows the 3 latest transactions. Tap **View All Transactions** or the Transactions tab to see all of them.
5. Use the three dots or long-press a row to change or delete it.
6. Open the **Budget** tab to set a monthly budget.
7. Open the **Settings** option in the top-right menu to delete all of your transactions.

**Password rules:** at least 8 characters, with an uppercase letter, a lowercase letter, a number and a special character.

**Categories**
- Expense: Food, Bills, Travel, Shopping, Health, Education, Other
- Income: Salary, Business, Gift, Other

## Calculations
- Total income = sum of all income transactions
- Total expenses = sum of all expense transactions
- Balance = total income - total expenses
- Budget remaining = monthly budget - this month's expenses

## Navigation flow
```
Splash
  └── Login
        ├── Register
        ├── Forgot Password ── Reset Password
        └── Main screen (tabs, drawer, options menu)
              ├── Dashboard
              ├── Transactions
              ├── Budget
              └── Profile
```
`DashboardActivity` is the main screen. It switches between four fragments, so sections are not opened as duplicate activities.

## Data storage
The data source is Android **SharedPreferences** (internal local storage). No internet or backend is needed.

| File name | Contents | Managed by |
|---|---|---|
| `FinTrackUsers` | Registered accounts | `UserStore` |
| `FinTrackData` | Logged-in user's name and email | `UserStore` |
| `FinTrackExpenses` | Each user's transactions, saved as JSON | `ExpenseStorage` |
| `FinTrackBudget` | Each user's budget | `BudgetFragment` |

Each transaction has an ID, title, category, amount, date and type. Data remains after logout and app restart. Uninstalling the app or clearing its data can remove it.

## Project structure
Java files are in `app/src/main/java/com/example/personalexpensetracker/`.

| File | Purpose |
|---|---|
| `splashActivity` | Opening screen |
| `LoginActivity`, `RegisterActivity` | Sign in and sign up |
| `ForgotpasswordActivity`, `ResetpasswordActivity` | Password recovery |
| `DashboardActivity` | Toolbar, tabs, drawer and options menu |
| `DashboardFragment` | Totals and latest transactions |
| `TransactionsFragment` | Full transaction list |
| `BudgetFragment` | Monthly budget |
| `ProfileFragment` | User details and logout |
| `Expense` | Transaction model |
| `ExpenseAdapter` | Displays rows, popup and context menus |
| `ExpenseStorage` | Saves, loads, updates and deletes transactions |
| `TransactionDialog` | Add and edit form |
| `TransactionActions` | View, edit and delete actions |
| `UserStore` | Account management |

Layouts are in `app/src/main/res/layout/`, and menus are in `app/src/main/res/menu/`.

## Setup
1. Clone this repository.
2. Open the project in Android Studio.
3. Wait for Gradle sync to finish.
4. Run it on an emulator or phone with Android 7.0 (API 24) or newer.

**Libraries:** AndroidX AppCompat, Activity, ConstraintLayout, RecyclerView and Material Components.

## Testing checklist
- [ ] Register, log in, log out and log in again
- [ ] Reset a password
- [ ] Add, edit and delete income and expenses
- [ ] Check totals and budget after each change
- [ ] Confirm the dashboard shows only 3 transactions and the list shows all
- [ ] Try the options, context and popup menus
- [ ] Try every tab and drawer item
- [ ] Confirm one user cannot see another user's transactions

## Limitations
- Passwords are stored as plain text on the device, so do not use a real password.
- Password recovery only checks that the email is registered. No verification email is sent.
- There is no cloud backup or syncing between devices.