# Kpe's Studio MoMo — Java Swing + MySQL (Level 200 learning project)


## Professional interface update

The single `MomoForm.form` contains eight screens: Login, Registration, Dashboard, Transaction, Confirmation, Account Summary, History and the Admin Console. The whole design now lives in the form itself (colours, fonts, sizes, spacing), so what you see in IntelliJ's Design view is what you get when the app runs. `MomoForm.java` only adds what the designer cannot express: flat buttons, dashboard icons, text-box outlines, the coloured transaction rows and the thin scrollbar.

Design tokens used everywhere (change them in the form's Properties panel):

| Use | Colour |
|---|---|
| Header navy | `#102A43` (balance card `#1D4468`) |
| Primary actions (teal) | `#0F8B8D` (dark teal text `#087579`, soft teal `#E6F4F3`) |
| Page background / white cards | `#F4F7FA` / `#FFFFFF` |
| Text / quiet text | `#243B53` / `#627D98` |
| Error red | `#C0392B` |

Cards use white panels with a thin outline on the grey page. Money in is green and money out is red in the transaction lists.

This is an educational demo: use fictional account details and simulated balances only. Do not enter real payment credentials or commit local database passwords to a public repository.

This is an educational mobile-money simulation. It does not connect to a real mobile-money provider and must not be used for real money, real PINs, OTPs, or customer financial information.

## The one-form design

There is **one IntelliJ GUI Designer form** in this project: `MomoForm.form`.

Open `MomoForm.form` in IntelliJ's Design view. Its root panel uses `CardLayout`, which holds the screens below. Each screen is a panel inside the same form, so you can select and redesign each screen without creating a separate `.form` file.

- `loginCard` — sign in
- `registerCard` — create a demo account
- `dashboardCard` — show the demo balance, shortcuts and the recent transaction list
- `actionCard` — enter details for a simulated send, deposit, withdrawal or (for agents) cash-in
- `confirmCard` — the confirmation page: review a send/withdrawal (amount, receiver, balance after) and confirm with the demo PIN. Used by Send, Withdraw and Cash-in. Deposit is done directly, without this page
- `summaryCard` — account summary: money in and out, a share bar, and totals by type (agents also see cash-ins and commission)
- `historyCard` — view saved transaction history
- `adminCard` — the admin console: system totals, a table of every account, and an Unlock button for locked accounts

Keep `MomoForm.form` and `MomoForm.java` together. The component binding names in the form must match the field names declared in `MomoForm.java`. If you rename a bound component in the Designer, update the matching Java field too.

## Three kinds of user (inheritance)

| Role | Class | What they can do |
|---|---|---|
| Customer | `Account` | Send, deposit, withdraw, summary, history |
| Agent | `AgentAccount extends Account` | Everything a customer can, plus **cash-in** for customers. The agent's balance is their float, and every cash-in earns 1% commission |
| Admin | `AdminAccount extends Account` | Sees every account and system totals, and unlocks accounts that were locked after 3 wrong PINs. Has no wallet |

`Account` answers four questions (`getRole()`, `canCashIn()`, `canAdminister()`, `getCommission()`) and the two subclasses override them. This is inheritance and polymorphism. To register as an agent, tick the box on the Register screen. The admin account is created by the app on the first run.

## Main Java files

| File | Responsibility |
|---|---|
| `MomoApp.java` | The single application entry point; opens the form |
| `MomoForm.java` | Handles screen changes, button clicks, and user input |
| `MomoForm.form` | Holds the visual layout of all eight screens |
| `MoMoService.java` | Applies the app rules for registration, login, and simulated transactions |
| `Account.java` | A customer wallet: PIN check (hashed), lock rules, deposit, withdraw, history |
| `AgentAccount.java` | An agent: extends `Account`, adds float handling and commission |
| `AdminAccount.java` | An admin: extends `Account`, can administer the system |
| `TransactionRecord.java` | Reads one saved history line (kind, amount, other person). The single place that understands the text |
| `AccountSummary.java` / `SystemSummary.java` | The totals for the summary screen and the admin console |
| `TransactionRow.java`, `Icons.java`, `Theme.java` | Draw the coloured transaction rows and the line icons |
| `AccountStore.java` | Describes the operations needed to save and load accounts |
| `MySQLStore.java` | Uses JDBC and SQL to store demo data in MySQL |
| `Storage.java` | Creates the MySQL storage object |
| `Database.java` | The one place that opens the database connection (used by `MySQLStore` and `TestConnection`) |
| `schema.sql` | Creates the database and base tables |

The old hand-coded panel classes (`LoginPanel`, `DashboardPanel`, `ActionPanel`, `HistoryPanel` and their helpers) were removed. The running app never used them, because all screens now come from `MomoForm.form`. `Theme.java`, `Icons.java` and `TransactionRow.java` stay because the coloured transaction rows still use them.

## Database configuration

The project uses Maven and MySQL Connector/J. The dependency is declared in `pom.xml`:

- Group: `com.mysql`
- Artifact: `mysql-connector-j`
- Version: `9.5.0`

The default connection URL is `jdbc:mysql://localhost:3306/momo_db` (user `root`, password `1234`). Override any of them with the environment variables `MOMO_DB_URL`, `MOMO_DB_USER` and `MOMO_DB_PASSWORD`.

**Upgrading an existing database:** if your `momo_db` was made by an older version, just run the app. `MySQLStore` adds the new `role` and `commission` columns by itself, and every existing account becomes a customer. Nothing is lost. Set the username and password in your local configuration to match your own MySQL installation. Do not upload database passwords to GitHub. `MySQLStore.java` also supports the `MOMO_DB_URL`, `MOMO_DB_USER`, and `MOMO_DB_PASSWORD` environment variables.

You can use MySQL Workbench to manage the server. XAMPP only needs to run if the database server you intend to use is the one started by XAMPP. The Java URL's port must match the server you are using.

## Open and run in IntelliJ

1. Extract the ZIP to a normal project folder.
2. Open the folder containing `pom.xml` in IntelliJ.
3. Allow IntelliJ to load/reload the Maven project.
4. Confirm the project SDK is set to an installed JDK (the project targets Java 17 or newer).
5. Make sure your MySQL server is running and the `momo_db` database exists.
6. Open `MomoForm.form` to edit the visual screens.
7. Run `MomoApp.java` to start the application.

## Demo accounts

On the first run, if the database has no accounts, the app creates fictional demo accounts:

| Role | Phone | PIN |
|---|---|---|
| Customer (Ama) | `0241111111` | `1234` |
| Customer (Kofi) | `0242222222` | `5678` |
| Agent (Yaw, with a GHS 5,000 float) | `0244444444` | `4444` |
| Admin | `0200000000` | `9999` |

The customer and agent demo data is only seeded when the account store is empty. Later runs load the saved data instead of adding duplicates. The admin is created on a run where no admin exists yet. **Change the admin PIN before you show or share the project.**

## Beginner study order

1. Read `Account.java` to understand a class and its fields, then `AgentAccount.java` and `AdminAccount.java` to see inheritance.
2. Read `AccountStore.java` to understand a Java interface.
3. Read `MySQLStore.java` to learn JDBC, SQL, and `PreparedStatement`.
4. Read `MoMoService.java` to see how application rules use the storage interface.
5. Read `MomoForm.java` to see how Swing buttons call the service and switch between cards.
6. Open `MomoForm.form` in Design view and match each bound component to its Java field.

This is a learning project, not production financial software. A real payment system needs a secure backend, a proper ledger, strong authentication, auditing, and a licensed payment provider.
