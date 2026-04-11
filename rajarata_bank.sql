-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Apr 11, 2026 at 09:35 AM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `rajarata_bank`
--

-- --------------------------------------------------------

--
-- Table structure for table `accounts`
--

CREATE TABLE `accounts` (
  `account_id` int(11) NOT NULL,
  `account_number` varchar(20) NOT NULL,
  `user_id` int(11) NOT NULL,
  `type_id` int(11) NOT NULL,
  `balance` decimal(15,2) NOT NULL DEFAULT 0.00,
  `is_active` tinyint(1) DEFAULT 1,
  `maturity_date` date DEFAULT NULL,
  `interest_rate` decimal(5,4) NOT NULL,
  `opened_date` datetime DEFAULT current_timestamp(),
  `last_interest` date DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `accounts`
--

INSERT INTO `accounts` (`account_id`, `account_number`, `user_id`, `type_id`, `balance`, `is_active`, `maturity_date`, `interest_rate`, `opened_date`, `last_interest`) VALUES
(1, 'RDB1775546332640', 2, 1, 1000.00, 1, NULL, 0.0500, '2026-04-07 12:48:52', NULL),
(2, 'RDB1775546353500', 2, 3, 1000.00, 1, NULL, 0.0350, '2026-04-07 12:49:13', NULL),
(3, 'RDB1775546476516', 2, 1, 4000.00, 1, NULL, 0.0500, '2026-04-07 12:51:16', NULL);

-- --------------------------------------------------------

--
-- Table structure for table `account_types`
--

CREATE TABLE `account_types` (
  `type_id` int(11) NOT NULL,
  `type_name` varchar(50) NOT NULL,
  `interest_rate` decimal(5,4) NOT NULL DEFAULT 0.0500,
  `min_balance` decimal(15,2) NOT NULL DEFAULT 0.00,
  `overdraft_allowed` tinyint(1) DEFAULT 0,
  `overdraft_limit` decimal(15,2) DEFAULT 0.00,
  `withdrawal_limit_day` decimal(15,2) DEFAULT 100000.00,
  `penalty_rate` decimal(5,4) DEFAULT 0.0000,
  `description` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `account_types`
--

INSERT INTO `account_types` (`type_id`, `type_name`, `interest_rate`, `min_balance`, `overdraft_allowed`, `overdraft_limit`, `withdrawal_limit_day`, `penalty_rate`, `description`) VALUES
(1, 'SAVINGS', 0.0500, 1000.00, 0, 0.00, 50000.00, 0.0000, 'Standard savings account with 5% annual interest'),
(2, 'CHECKING', 0.0100, 0.00, 1, 10000.00, 200000.00, 0.0000, 'Checking account with overdraft protection'),
(3, 'STUDENT', 0.0350, 0.00, 0, 0.00, 10000.00, 0.0000, 'Student account with no minimum balance'),
(4, 'FIXED_DEPOSIT', 0.0850, 5000.00, 0, 0.00, 0.00, 0.0500, 'Fixed deposit with 8.5% interest, early withdrawal penalty');

-- --------------------------------------------------------

--
-- Table structure for table `audit_log`
--

CREATE TABLE `audit_log` (
  `log_id` bigint(20) NOT NULL,
  `user_id` int(11) DEFAULT NULL,
  `action` varchar(100) NOT NULL,
  `details` text DEFAULT NULL,
  `ip_address` varchar(50) DEFAULT NULL,
  `status` enum('SUCCESS','FAILURE','WARNING') DEFAULT 'SUCCESS',
  `logged_at` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `audit_log`
--

INSERT INTO `audit_log` (`log_id`, `user_id`, `action`, `details`, `ip_address`, `status`, `logged_at`) VALUES
(1, NULL, 'LOGIN_FAILED', 'Email: adb@gmail.com | Role: Customer | Reason: User not found', NULL, 'FAILURE', '2026-04-07 12:35:43'),
(2, 2, 'LOGIN_SUCCESS', 'Role: Customer', NULL, 'SUCCESS', '2026-04-07 12:39:05'),
(3, 1, 'LOGIN_SUCCESS', 'Role: Administrator', NULL, 'SUCCESS', '2026-04-07 12:46:04'),
(4, 2, 'LOGIN_SUCCESS', 'Role: Customer', NULL, 'SUCCESS', '2026-04-07 12:48:25'),
(5, 2, 'ACCOUNT_OPENED', 'Type: Savings | Deposit: 1000.0', NULL, 'SUCCESS', '2026-04-07 12:48:52'),
(6, 2, 'ACCOUNT_OPENED', 'Type: Student | Deposit: 1000.0', NULL, 'SUCCESS', '2026-04-07 12:49:13'),
(7, 2, 'ACCOUNT_OPENED', 'Type: Savings | Deposit: 1000.0', NULL, 'SUCCESS', '2026-04-07 12:51:16'),
(8, 2, 'LOGIN_SUCCESS', 'Role: Customer', NULL, 'SUCCESS', '2026-04-07 12:53:28'),
(9, 2, 'LOGIN_SUCCESS', 'Role: Customer', NULL, 'SUCCESS', '2026-04-07 13:01:14'),
(10, 2, 'LOGIN_FAILED', 'Wrong password. Attempt #1', NULL, 'FAILURE', '2026-04-07 13:04:56'),
(11, 2, 'LOGIN_SUCCESS', 'Role: Customer', NULL, 'SUCCESS', '2026-04-07 13:05:08'),
(12, 2, 'DEPOSIT', 'Account: RDB1775546476516 | Amount: 5000.0', NULL, 'SUCCESS', '2026-04-07 13:05:17'),
(13, 2, 'LOGIN_SUCCESS', 'Role: Customer', NULL, 'SUCCESS', '2026-04-07 13:14:19'),
(14, 2, 'LOGIN_SUCCESS', 'Role: Customer', NULL, 'SUCCESS', '2026-04-07 13:30:21'),
(15, 2, 'WITHDRAWAL', 'Account: RDB1775546476516 | Amount: 2000.0', NULL, 'SUCCESS', '2026-04-07 13:37:28'),
(16, 2, 'LOGIN_SUCCESS', 'Role: Customer', NULL, 'SUCCESS', '2026-04-07 13:41:40'),
(17, 2, 'LOGIN_SUCCESS', 'Role: Customer', NULL, 'SUCCESS', '2026-04-07 13:47:33'),
(18, 2, 'LOAN_APPLIED', 'Type: PERSONAL | Amount: 20000.0 | Term: 12mo', NULL, 'SUCCESS', '2026-04-07 13:50:04'),
(19, 2, 'LOGIN_FAILED', 'Wrong password. Attempt #1', NULL, 'FAILURE', '2026-04-07 13:50:49'),
(20, 2, 'LOGIN_SUCCESS', 'Role: Customer', NULL, 'SUCCESS', '2026-04-07 13:50:59'),
(21, 2, 'LOGIN_SUCCESS', 'Role: Customer', NULL, 'SUCCESS', '2026-04-07 13:52:23'),
(22, 2, 'LOGIN_SUCCESS', 'Role: Customer', NULL, 'SUCCESS', '2026-04-07 13:55:20'),
(23, 2, 'LOGIN_SUCCESS', 'Role: Customer', NULL, 'SUCCESS', '2026-04-07 13:57:23'),
(24, 1, 'LOGIN_SUCCESS', 'Role: Administrator', NULL, 'SUCCESS', '2026-04-07 14:00:02'),
(25, 1, 'LOGIN_SUCCESS', 'Role: Administrator', NULL, 'SUCCESS', '2026-04-07 14:20:42'),
(26, 2, 'LOGIN_SUCCESS', 'Role: Customer', NULL, 'SUCCESS', '2026-04-08 18:08:24'),
(27, 1, 'LOGIN_FAILED', 'Wrong password. Attempt #1', NULL, 'FAILURE', '2026-04-08 18:09:40'),
(28, 1, 'LOGIN_FAILED', 'Wrong password. Attempt #2', NULL, 'FAILURE', '2026-04-08 18:09:51'),
(29, 1, 'LOGIN_SUCCESS', 'Role: Administrator', NULL, 'SUCCESS', '2026-04-08 18:10:28'),
(30, 1, 'LOGIN_SUCCESS', 'Role: Administrator', NULL, 'SUCCESS', '2026-04-08 18:24:00');

-- --------------------------------------------------------

--
-- Table structure for table `billers`
--

CREATE TABLE `billers` (
  `biller_id` int(11) NOT NULL,
  `biller_name` varchar(100) NOT NULL,
  `biller_type` enum('ELECTRICITY','WATER','INTERNET','TELEPHONE','OTHER') NOT NULL,
  `account_code` varchar(50) NOT NULL,
  `is_active` tinyint(1) DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `billers`
--

INSERT INTO `billers` (`biller_id`, `biller_name`, `biller_type`, `account_code`, `is_active`) VALUES
(1, 'Ceylon Electricity Board', 'ELECTRICITY', 'CEB-001', 1),
(2, 'Lanka Electricity Company', 'ELECTRICITY', 'LECO-001', 1),
(3, 'National Water Supply Board', 'WATER', 'NWS-001', 1),
(4, 'Sri Lanka Telecom', 'TELEPHONE', 'SLT-001', 1),
(5, 'Dialog Axiata', 'INTERNET', 'DIALOG-001', 1),
(6, 'Airtel Lanka', 'INTERNET', 'AIRTEL-001', 1),
(7, 'Mobitel', 'TELEPHONE', 'MOBITEL-001', 1);

-- --------------------------------------------------------

--
-- Table structure for table `bill_payments`
--

CREATE TABLE `bill_payments` (
  `payment_id` int(11) NOT NULL,
  `account_id` int(11) NOT NULL,
  `biller_id` int(11) NOT NULL,
  `amount` decimal(15,2) NOT NULL,
  `bill_reference` varchar(50) NOT NULL,
  `status` enum('PENDING','SUCCESS','FAILED') DEFAULT 'PENDING',
  `payment_date` datetime DEFAULT current_timestamp(),
  `txn_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `loans`
--

CREATE TABLE `loans` (
  `loan_id` int(11) NOT NULL,
  `loan_reference` varchar(20) NOT NULL,
  `user_id` int(11) NOT NULL,
  `account_id` int(11) NOT NULL,
  `loan_type_id` int(11) NOT NULL,
  `principal` decimal(15,2) NOT NULL,
  `interest_rate` decimal(5,2) NOT NULL,
  `term_months` int(11) NOT NULL,
  `monthly_payment` decimal(15,2) NOT NULL,
  `outstanding` decimal(15,2) NOT NULL,
  `status` enum('PENDING','APPROVED','REJECTED','ACTIVE','CLOSED') DEFAULT 'PENDING',
  `applied_date` datetime DEFAULT current_timestamp(),
  `approved_date` datetime DEFAULT NULL,
  `approved_by` int(11) DEFAULT NULL,
  `start_date` date DEFAULT NULL,
  `end_date` date DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `loans`
--

INSERT INTO `loans` (`loan_id`, `loan_reference`, `user_id`, `account_id`, `loan_type_id`, `principal`, `interest_rate`, `term_months`, `monthly_payment`, `outstanding`, `status`, `applied_date`, `approved_date`, `approved_by`, `start_date`, `end_date`) VALUES
(1, 'LN1775550004200', 2, 3, 1, 20000.00, 12.00, 12, 1776.98, 20000.00, 'PENDING', '2026-04-07 13:50:04', NULL, NULL, NULL, NULL);

-- --------------------------------------------------------

--
-- Table structure for table `loan_schedule`
--

CREATE TABLE `loan_schedule` (
  `schedule_id` int(11) NOT NULL,
  `loan_id` int(11) NOT NULL,
  `installment_no` int(11) NOT NULL,
  `due_date` date NOT NULL,
  `principal_amt` decimal(15,2) NOT NULL,
  `interest_amt` decimal(15,2) NOT NULL,
  `total_due` decimal(15,2) NOT NULL,
  `paid_amount` decimal(15,2) DEFAULT 0.00,
  `paid_date` date DEFAULT NULL,
  `status` enum('PENDING','PAID','OVERDUE','PARTIAL') DEFAULT 'PENDING',
  `penalty_amt` decimal(15,2) DEFAULT 0.00
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `loan_types`
--

CREATE TABLE `loan_types` (
  `loan_type_id` int(11) NOT NULL,
  `type_name` varchar(50) NOT NULL,
  `interest_rate` decimal(5,4) NOT NULL,
  `max_amount` decimal(15,2) NOT NULL,
  `max_term_months` int(11) NOT NULL,
  `late_penalty` decimal(5,4) DEFAULT 0.0200
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `loan_types`
--

INSERT INTO `loan_types` (`loan_type_id`, `type_name`, `interest_rate`, `max_amount`, `max_term_months`, `late_penalty`) VALUES
(1, 'PERSONAL LOAN', 0.1200, 1000000.00, 60, 0.0200),
(2, 'HOME LOAN', 0.0850, 50000000.00, 360, 0.0150),
(3, 'VEHICLE LOAN', 0.1000, 5000000.00, 84, 0.0200),
(4, 'EDUCATION LOAN', 0.0700, 2000000.00, 120, 0.0100),
(5, 'BUSINESS LOAN', 0.1100, 10000000.00, 84, 0.0250);

-- --------------------------------------------------------

--
-- Table structure for table `monthly_statements`
--

CREATE TABLE `monthly_statements` (
  `stmt_id` int(11) NOT NULL,
  `account_id` int(11) NOT NULL,
  `stmt_month` varchar(7) NOT NULL,
  `opening_balance` decimal(15,2) NOT NULL,
  `closing_balance` decimal(15,2) NOT NULL,
  `total_credits` decimal(15,2) DEFAULT 0.00,
  `total_debits` decimal(15,2) DEFAULT 0.00,
  `interest_earned` decimal(15,2) DEFAULT 0.00,
  `generated_at` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `notifications`
--

CREATE TABLE `notifications` (
  `notif_id` bigint(20) NOT NULL,
  `user_id` int(11) NOT NULL,
  `title` varchar(150) NOT NULL,
  `message` text NOT NULL,
  `notif_type` enum('INFO','WARNING','ALERT','SUCCESS','ERROR') DEFAULT 'INFO',
  `is_read` tinyint(1) DEFAULT 0,
  `created_at` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `notifications`
--

INSERT INTO `notifications` (`notif_id`, `user_id`, `title`, `message`, `notif_type`, `is_read`, `created_at`) VALUES
(1, 2, 'Account Opened', 'Savings Account successfully opened with initial balance of Rs. 1000.00', 'INFO', 1, '2026-04-07 12:48:52'),
(2, 2, 'Account Opened', 'Student Account successfully opened with initial balance of Rs. 1000.00', 'INFO', 1, '2026-04-07 12:49:13'),
(3, 2, 'Account Opened', 'Savings Account successfully opened with initial balance of Rs. 1000.00', 'INFO', 1, '2026-04-07 12:51:16'),
(4, 2, 'Deposit Successful', 'Rs. 5000.00 deposited to RDB1775546476516. Balance: Rs. 6000.00', 'INFO', 1, '2026-04-07 13:05:17'),
(5, 2, 'Loan Application Submitted', 'Your PERSONAL loan application for Rs. 20000.00 is under review.', 'INFO', 0, '2026-04-07 13:50:04');

-- --------------------------------------------------------

--
-- Table structure for table `roles`
--

CREATE TABLE `roles` (
  `role_id` int(11) NOT NULL,
  `role_name` varchar(30) NOT NULL,
  `created_at` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `roles`
--

INSERT INTO `roles` (`role_id`, `role_name`, `created_at`) VALUES
(1, 'CUSTOMER', '2026-04-04 23:06:27'),
(2, 'STAFF', '2026-04-04 23:06:27'),
(3, 'ADMIN', '2026-04-04 23:06:27');

-- --------------------------------------------------------

--
-- Table structure for table `transactions`
--

CREATE TABLE `transactions` (
  `txn_id` bigint(20) NOT NULL,
  `txn_reference` varchar(30) NOT NULL,
  `account_id` int(11) NOT NULL,
  `to_account_id` int(11) DEFAULT NULL,
  `txn_type` enum('DEPOSIT','WITHDRAWAL','TRANSFER_IN','TRANSFER_OUT','INTEREST','LOAN_DISBURSEMENT','LOAN_REPAYMENT','BILL_PAYMENT','PENALTY','FEE') NOT NULL,
  `amount` decimal(15,2) NOT NULL,
  `balance_after` decimal(15,2) NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `status` enum('PENDING','COMPLETED','FAILED','REVERSED') DEFAULT 'COMPLETED',
  `initiated_by` int(11) DEFAULT NULL,
  `txn_date` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `transactions`
--

INSERT INTO `transactions` (`txn_id`, `txn_reference`, `account_id`, `to_account_id`, `txn_type`, `amount`, `balance_after`, `description`, `status`, `initiated_by`, `txn_date`) VALUES
(1, 'TXN1775547317733634', 3, NULL, 'DEPOSIT', 5000.00, 6000.00, 'Customer deposit', 'COMPLETED', NULL, '2026-04-07 13:05:17'),
(2, 'TXN177554924842262', 3, NULL, 'WITHDRAWAL', 2000.00, 4000.00, 'Customer withdrawal', 'COMPLETED', NULL, '2026-04-07 13:37:28');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `user_id` int(11) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `email` varchar(150) NOT NULL,
  `phone` varchar(20) NOT NULL,
  `nic_number` varchar(20) NOT NULL,
  `address` text DEFAULT NULL,
  `date_of_birth` date DEFAULT NULL,
  `password_hash` varchar(255) NOT NULL,
  `role_id` int(11) NOT NULL DEFAULT 1,
  `is_active` tinyint(1) DEFAULT 1,
  `failed_logins` int(11) DEFAULT 0,
  `locked_until` datetime DEFAULT NULL,
  `created_at` datetime DEFAULT current_timestamp(),
  `updated_at` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`user_id`, `full_name`, `email`, `phone`, `nic_number`, `address`, `date_of_birth`, `password_hash`, `role_id`, `is_active`, `failed_logins`, `locked_until`, `created_at`, `updated_at`) VALUES
(1, 'System Administrator', 'admin@rajaratabank.lk', '0112345678', '199012345678', '', NULL, '$2a$12$Si/DSG84FI5aR7a0E33Q5ub7XbZ0yhGVYtlm51ghVP022jwfMe.Wa', 3, 1, 0, NULL, '2026-04-04 23:06:27', '2026-04-08 18:10:28'),
(2, 'fazil', 'adb@gmail.com', '0727677310', '200220110130', '', NULL, '$2a$12$Si/DSG84FI5aR7a0E33Q5ub7XbZ0yhGVYtlm51ghVP022jwfMe.Wa', 1, 1, 0, NULL, '2026-04-07 12:31:18', '2026-04-07 13:50:59');

-- --------------------------------------------------------

--
-- Stand-in structure for view `v_account_summary`
-- (See below for the actual view)
--
CREATE TABLE `v_account_summary` (
`account_id` int(11)
,`account_number` varchar(20)
,`full_name` varchar(100)
,`email` varchar(150)
,`account_type` varchar(50)
,`balance` decimal(15,2)
,`interest_rate` decimal(5,4)
,`is_active` tinyint(1)
,`opened_date` datetime
,`min_balance` decimal(15,2)
,`overdraft_allowed` tinyint(1)
,`overdraft_limit` decimal(15,2)
);

-- --------------------------------------------------------

--
-- Stand-in structure for view `v_loan_status`
-- (See below for the actual view)
--
CREATE TABLE `v_loan_status` (
`loan_reference` varchar(20)
,`full_name` varchar(100)
,`type_name` varchar(50)
,`principal` decimal(15,2)
,`outstanding` decimal(15,2)
,`monthly_payment` decimal(15,2)
,`status` enum('PENDING','APPROVED','REJECTED','ACTIVE','CLOSED')
,`applied_date` datetime
,`start_date` date
,`end_date` date
,`total_installments` bigint(21)
,`paid_installments` decimal(22,0)
,`overdue_installments` decimal(22,0)
);

-- --------------------------------------------------------

--
-- Stand-in structure for view `v_recent_transactions`
-- (See below for the actual view)
--
CREATE TABLE `v_recent_transactions` (
`txn_reference` varchar(30)
,`txn_type` enum('DEPOSIT','WITHDRAWAL','TRANSFER_IN','TRANSFER_OUT','INTEREST','LOAN_DISBURSEMENT','LOAN_REPAYMENT','BILL_PAYMENT','PENALTY','FEE')
,`amount` decimal(15,2)
,`balance_after` decimal(15,2)
,`description` varchar(255)
,`status` enum('PENDING','COMPLETED','FAILED','REVERSED')
,`txn_date` datetime
,`account_number` varchar(20)
,`full_name` varchar(100)
);

-- --------------------------------------------------------

--
-- Structure for view `v_account_summary`
--
DROP TABLE IF EXISTS `v_account_summary`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `v_account_summary`  AS SELECT `a`.`account_id` AS `account_id`, `a`.`account_number` AS `account_number`, `u`.`full_name` AS `full_name`, `u`.`email` AS `email`, `at`.`type_name` AS `account_type`, `a`.`balance` AS `balance`, `a`.`interest_rate` AS `interest_rate`, `a`.`is_active` AS `is_active`, `a`.`opened_date` AS `opened_date`, `at`.`min_balance` AS `min_balance`, `at`.`overdraft_allowed` AS `overdraft_allowed`, `at`.`overdraft_limit` AS `overdraft_limit` FROM ((`accounts` `a` join `users` `u` on(`a`.`user_id` = `u`.`user_id`)) join `account_types` `at` on(`a`.`type_id` = `at`.`type_id`)) ;

-- --------------------------------------------------------

--
-- Structure for view `v_loan_status`
--
DROP TABLE IF EXISTS `v_loan_status`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `v_loan_status`  AS SELECT `l`.`loan_reference` AS `loan_reference`, `u`.`full_name` AS `full_name`, `lt`.`type_name` AS `type_name`, `l`.`principal` AS `principal`, `l`.`outstanding` AS `outstanding`, `l`.`monthly_payment` AS `monthly_payment`, `l`.`status` AS `status`, `l`.`applied_date` AS `applied_date`, `l`.`start_date` AS `start_date`, `l`.`end_date` AS `end_date`, count(`ls`.`schedule_id`) AS `total_installments`, sum(case when `ls`.`status` = 'PAID' then 1 else 0 end) AS `paid_installments`, sum(case when `ls`.`status` = 'OVERDUE' then 1 else 0 end) AS `overdue_installments` FROM (((`loans` `l` join `users` `u` on(`l`.`user_id` = `u`.`user_id`)) join `loan_types` `lt` on(`l`.`loan_type_id` = `lt`.`loan_type_id`)) left join `loan_schedule` `ls` on(`l`.`loan_id` = `ls`.`loan_id`)) GROUP BY `l`.`loan_id` ;

-- --------------------------------------------------------

--
-- Structure for view `v_recent_transactions`
--
DROP TABLE IF EXISTS `v_recent_transactions`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `v_recent_transactions`  AS SELECT `t`.`txn_reference` AS `txn_reference`, `t`.`txn_type` AS `txn_type`, `t`.`amount` AS `amount`, `t`.`balance_after` AS `balance_after`, `t`.`description` AS `description`, `t`.`status` AS `status`, `t`.`txn_date` AS `txn_date`, `a`.`account_number` AS `account_number`, `u`.`full_name` AS `full_name` FROM ((`transactions` `t` join `accounts` `a` on(`t`.`account_id` = `a`.`account_id`)) join `users` `u` on(`a`.`user_id` = `u`.`user_id`)) ORDER BY `t`.`txn_date` DESC ;

--
-- Indexes for dumped tables
--

--
-- Indexes for table `accounts`
--
ALTER TABLE `accounts`
  ADD PRIMARY KEY (`account_id`),
  ADD UNIQUE KEY `account_number` (`account_number`),
  ADD KEY `user_id` (`user_id`),
  ADD KEY `type_id` (`type_id`);

--
-- Indexes for table `account_types`
--
ALTER TABLE `account_types`
  ADD PRIMARY KEY (`type_id`),
  ADD UNIQUE KEY `type_name` (`type_name`);

--
-- Indexes for table `audit_log`
--
ALTER TABLE `audit_log`
  ADD PRIMARY KEY (`log_id`),
  ADD KEY `user_id` (`user_id`);

--
-- Indexes for table `billers`
--
ALTER TABLE `billers`
  ADD PRIMARY KEY (`biller_id`);

--
-- Indexes for table `bill_payments`
--
ALTER TABLE `bill_payments`
  ADD PRIMARY KEY (`payment_id`),
  ADD KEY `account_id` (`account_id`),
  ADD KEY `biller_id` (`biller_id`),
  ADD KEY `txn_id` (`txn_id`);

--
-- Indexes for table `loans`
--
ALTER TABLE `loans`
  ADD PRIMARY KEY (`loan_id`),
  ADD UNIQUE KEY `loan_reference` (`loan_reference`),
  ADD KEY `user_id` (`user_id`),
  ADD KEY `account_id` (`account_id`),
  ADD KEY `loan_type_id` (`loan_type_id`),
  ADD KEY `approved_by` (`approved_by`);

--
-- Indexes for table `loan_schedule`
--
ALTER TABLE `loan_schedule`
  ADD PRIMARY KEY (`schedule_id`),
  ADD KEY `loan_id` (`loan_id`);

--
-- Indexes for table `loan_types`
--
ALTER TABLE `loan_types`
  ADD PRIMARY KEY (`loan_type_id`);

--
-- Indexes for table `monthly_statements`
--
ALTER TABLE `monthly_statements`
  ADD PRIMARY KEY (`stmt_id`),
  ADD UNIQUE KEY `uq_stmt` (`account_id`,`stmt_month`);

--
-- Indexes for table `notifications`
--
ALTER TABLE `notifications`
  ADD PRIMARY KEY (`notif_id`),
  ADD KEY `user_id` (`user_id`);

--
-- Indexes for table `roles`
--
ALTER TABLE `roles`
  ADD PRIMARY KEY (`role_id`),
  ADD UNIQUE KEY `role_name` (`role_name`);

--
-- Indexes for table `transactions`
--
ALTER TABLE `transactions`
  ADD PRIMARY KEY (`txn_id`),
  ADD UNIQUE KEY `txn_reference` (`txn_reference`),
  ADD KEY `account_id` (`account_id`),
  ADD KEY `to_account_id` (`to_account_id`),
  ADD KEY `initiated_by` (`initiated_by`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`user_id`),
  ADD UNIQUE KEY `email` (`email`),
  ADD UNIQUE KEY `nic_number` (`nic_number`),
  ADD KEY `role_id` (`role_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `accounts`
--
ALTER TABLE `accounts`
  MODIFY `account_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `account_types`
--
ALTER TABLE `account_types`
  MODIFY `type_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `audit_log`
--
ALTER TABLE `audit_log`
  MODIFY `log_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=31;

--
-- AUTO_INCREMENT for table `billers`
--
ALTER TABLE `billers`
  MODIFY `biller_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `bill_payments`
--
ALTER TABLE `bill_payments`
  MODIFY `payment_id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `loans`
--
ALTER TABLE `loans`
  MODIFY `loan_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `loan_schedule`
--
ALTER TABLE `loan_schedule`
  MODIFY `schedule_id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `loan_types`
--
ALTER TABLE `loan_types`
  MODIFY `loan_type_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `monthly_statements`
--
ALTER TABLE `monthly_statements`
  MODIFY `stmt_id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `notifications`
--
ALTER TABLE `notifications`
  MODIFY `notif_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `roles`
--
ALTER TABLE `roles`
  MODIFY `role_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `transactions`
--
ALTER TABLE `transactions`
  MODIFY `txn_id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `user_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `accounts`
--
ALTER TABLE `accounts`
  ADD CONSTRAINT `accounts_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  ADD CONSTRAINT `accounts_ibfk_2` FOREIGN KEY (`type_id`) REFERENCES `account_types` (`type_id`);

--
-- Constraints for table `audit_log`
--
ALTER TABLE `audit_log`
  ADD CONSTRAINT `audit_log_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE SET NULL;

--
-- Constraints for table `bill_payments`
--
ALTER TABLE `bill_payments`
  ADD CONSTRAINT `bill_payments_ibfk_1` FOREIGN KEY (`account_id`) REFERENCES `accounts` (`account_id`),
  ADD CONSTRAINT `bill_payments_ibfk_2` FOREIGN KEY (`biller_id`) REFERENCES `billers` (`biller_id`),
  ADD CONSTRAINT `bill_payments_ibfk_3` FOREIGN KEY (`txn_id`) REFERENCES `transactions` (`txn_id`);

--
-- Constraints for table `loans`
--
ALTER TABLE `loans`
  ADD CONSTRAINT `loans_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  ADD CONSTRAINT `loans_ibfk_2` FOREIGN KEY (`account_id`) REFERENCES `accounts` (`account_id`),
  ADD CONSTRAINT `loans_ibfk_3` FOREIGN KEY (`loan_type_id`) REFERENCES `loan_types` (`loan_type_id`),
  ADD CONSTRAINT `loans_ibfk_4` FOREIGN KEY (`approved_by`) REFERENCES `users` (`user_id`);

--
-- Constraints for table `loan_schedule`
--
ALTER TABLE `loan_schedule`
  ADD CONSTRAINT `loan_schedule_ibfk_1` FOREIGN KEY (`loan_id`) REFERENCES `loans` (`loan_id`);

--
-- Constraints for table `monthly_statements`
--
ALTER TABLE `monthly_statements`
  ADD CONSTRAINT `monthly_statements_ibfk_1` FOREIGN KEY (`account_id`) REFERENCES `accounts` (`account_id`);

--
-- Constraints for table `notifications`
--
ALTER TABLE `notifications`
  ADD CONSTRAINT `notifications_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`);

--
-- Constraints for table `transactions`
--
ALTER TABLE `transactions`
  ADD CONSTRAINT `transactions_ibfk_1` FOREIGN KEY (`account_id`) REFERENCES `accounts` (`account_id`),
  ADD CONSTRAINT `transactions_ibfk_2` FOREIGN KEY (`to_account_id`) REFERENCES `accounts` (`account_id`),
  ADD CONSTRAINT `transactions_ibfk_3` FOREIGN KEY (`initiated_by`) REFERENCES `users` (`user_id`);

--
-- Constraints for table `users`
--
ALTER TABLE `users`
  ADD CONSTRAINT `users_ibfk_1` FOREIGN KEY (`role_id`) REFERENCES `roles` (`role_id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
