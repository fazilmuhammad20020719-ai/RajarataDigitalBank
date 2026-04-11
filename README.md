# 🏦 Rajarata Digital Bank — Digital Banking Application

## Overview
A comprehensive Java Swing banking application built with NetBeans IDE, FlatLaf dark theme, and MySQL database. Implements full banking operations with role-based access control.

---

## Technology Stack

| Component       | Technology                    |
|----------------|-------------------------------|
| Language        | Java 17+                      |
| UI Framework    | Java Swing + FlatLaf 3.x      |
| Database        | MySQL 8.0+                    |
| Build Tool      | Apache Ant (NetBeans project) |
| Password Hash   | jBCrypt 0.4                   |
| JDBC Driver     | MySQL Connector/J 8.x         |

---

## Project Structure

```
RajarataDigitalBank/
├── src/main/java/com/rajarata/bank/
│   ├── BankApplication.java          ← Entry point
│   ├── models/                        ← POJO models
│   │   ├── User.java
│   │   ├── Account.java
│   │   ├── Transaction.java
│   │   └── Loan.java
│   ├── dao/                           ← Database access layer
│   │   ├── UserDAO.java
│   │   ├── AccountDAO.java
│   │   └── TransactionDAO.java
│   ├── service/                       ← Business logic
│   │   ├── AuthService.java
│   │   ├── BankingService.java
│   │   ├── LoanService.java
│   │   ├── BillPaymentService.java
│   │   └── NotificationService.java
│   ├── security/
│   │   ├── SecurityUtil.java          ← BCrypt, validation, token
│   │   └── SessionManager.java        ← Login session tracking
│   ├── ui/
│   │   ├── LoginFrame.java
│   │   ├── MainFrame.java             ← Shell with sidebar nav
│   │   ├── RegistrationDialog.java
│   │   └── panels/
│   │       ├── DashboardPanel.java
│   │       ├── AccountsPanel.java
│   │       ├── TransferPanel.java     ← Also contains TransactionsPanel
│   │       ├── LoansPanel.java
│   │       ├── BillPaymentPanel.java  ← Also contains Statements, Notifications, Profile
│   │       └── LoanApprovalPanel.java ← Also contains UserMgmt, AuditLog, Reports
│   └── util/
│       └── DatabaseConnection.java
└── sql/
    └── rajarata_bank.sql              ← Full DB schema + seed data
```

---

## Setup Instructions

### Step 1 — MySQL Database
```sql
-- Run the SQL file in MySQL Workbench or CLI:
mysql -u root -p < sql/rajarata_bank.sql
```
Or open MySQL Workbench → Open Script → `sql/rajarata_bank.sql` → Execute All.

### Step 2 — Configure Database Connection
Edit `src/main/java/com/rajarata/bank/util/DatabaseConnection.java`:
```java
private static final String HOST     = "localhost";
private static final String PORT     = "3306";
private static final String USER     = "root";
private static final String PASSWORD = "your_password_here";
```

### Step 3 — Add Required JARs to NetBeans
Create a `lib/` folder and add these JARs:

| JAR                            | Download From                                           |
|--------------------------------|---------------------------------------------------------|
| `flatlaf-3.5.4.jar`            | https://www.formdev.com/flatlaf/                        |
| `mysql-connector-j-8.4.0.jar`  | https://dev.mysql.com/downloads/connector/j/           |
| `jbcrypt-0.4.jar`              | https://github.com/mindrot/jBCrypt/releases            |

In NetBeans: Right-click Project → Properties → Libraries → Add JAR/Folder

### Step 4 — Run the Application
- Main class: `com.rajarata.bank.BankApplication`
- NetBeans: Right-click `BankApplication.java` → Run File
- Or: `ant run` from project root

---

## Default Login Credentials

| Role          | Email                        | Password    |
|---------------|------------------------------|-------------|
| Administrator | admin@rajaratabank.lk        | Admin@123   |

> Create customer accounts via the **"Create Account"** button on the login screen.
> Staff accounts must be created by an Admin in User Management.

---

## Feature Summary

### Customer Features
- ✅ Secure registration with NIC, phone, email validation
- ✅ BCrypt password hashing with account lockout (5 attempts)
- ✅ Dashboard with account balances and recent transactions
- ✅ Open multiple accounts (Savings, Checking, Student, Fixed Deposit)
- ✅ Deposit & Withdrawal with daily limit enforcement
- ✅ Fund transfers between accounts
- ✅ Complete transaction history with filtering
- ✅ Loan application with EMI schedule preview
- ✅ Bill payments (Electricity, Water, Internet, Telephone)
- ✅ Monthly account statements
- ✅ In-app notifications (low balance, transfer alerts, loan updates)
- ✅ Profile management & password change

### Staff Features
- ✅ All customer features
- ✅ Loan approval / rejection workflow
- ✅ View all loans (pending, active, closed)
- ✅ User management (activate/deactivate accounts)

### Admin Features
- ✅ All staff features
- ✅ Full system audit log (all user actions)
- ✅ Compliance reports (transactions, customers, loans, accounts, interest)
- ✅ Failed transaction monitoring

---

## Account Types & Rules

| Type         | Interest | Min Balance | Overdraft | Withdrawal Limit/Day | Notes                          |
|--------------|----------|-------------|-----------|----------------------|--------------------------------|
| Savings      | 5.00%    | Rs. 1,000   | No        | Rs. 50,000           | Standard savings               |
| Checking     | 1.00%    | None        | Rs. 10,000| Rs. 200,000          | Overdraft protection           |
| Student      | 3.50%    | None        | No        | Rs. 10,000           | No minimum balance             |
| Fixed Deposit| 8.50%    | Rs. 5,000   | No        | N/A                  | Locked until maturity date     |

---

## Security Features
- BCrypt password hashing (12 rounds)
- Account lockout after 5 failed login attempts (15 minutes)
- Session timeout after 30 minutes of inactivity
- Input sanitization on all user inputs
- Regex validation: email, NIC, phone, password strength
- Role-based access control (Customer / Staff / Admin)
- Full audit trail of all system actions

---

## Loan Types

| Type           | Interest | Max Amount       | Max Term | Late Penalty |
|----------------|----------|------------------|----------|--------------|
| Personal Loan  | 12.00%   | Rs. 1,000,000    | 60 mo    | 2.00%        |
| Home Loan      | 8.50%    | Rs. 50,000,000   | 360 mo   | 1.50%        |
| Vehicle Loan   | 10.00%   | Rs. 5,000,000    | 84 mo    | 2.00%        |
| Education Loan | 7.00%    | Rs. 2,000,000    | 120 mo   | 1.00%        |
| Business Loan  | 11.00%   | Rs. 10,000,000   | 84 mo    | 2.50%        |

EMI calculated using reducing balance method:
> EMI = P × r × (1+r)^n / [(1+r)^n - 1]

---

## Database Views
- `v_account_summary`    — Joined account + user + type info
- `v_recent_transactions`— Latest transactions with account/user info
- `v_loan_status`        — Loan overview with installment counts

---

## Supported Bill Providers
- Ceylon Electricity Board (CEB)
- Lanka Electricity Company (LECO)
- National Water Supply Board
- Sri Lanka Telecom (SLT)
- Dialog Axiata
- Airtel Lanka
- Mobitel
