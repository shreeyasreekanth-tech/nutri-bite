-- ============================================================
-- NutriBite - Smart Healthy Food Ordering System
-- Database Schema v1.0
-- ============================================================

CREATE DATABASE IF NOT EXISTS nutribite_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE nutribite_db;

-- ============================================================
-- TABLE: users
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    user_id        INT AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(100)        NOT NULL,
    email          VARCHAR(150)        NOT NULL UNIQUE,
    phone          VARCHAR(15)         NOT NULL,
    password_hash  VARCHAR(255)        NOT NULL,
    age            INT                 NOT NULL CHECK (age BETWEEN 5 AND 120),
    gender         ENUM('Male','Female','Other') NOT NULL,
    height_cm      DECIMAL(5,2)        NOT NULL,
    weight_kg      DECIMAL(5,2)        NOT NULL,
    bmi_value      DECIMAL(4,1)        DEFAULT NULL,
    bmi_category   ENUM('Underweight','Normal','Overweight','Obese') DEFAULT NULL,
    created_at     DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME            DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    is_active      TINYINT(1)          NOT NULL DEFAULT 1,
    INDEX idx_email (email),
    INDEX idx_bmi_category (bmi_category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- TABLE: admin
-- ============================================================
CREATE TABLE IF NOT EXISTS admin (
    admin_id       INT AUTO_INCREMENT PRIMARY KEY,
    username       VARCHAR(50)         NOT NULL UNIQUE,
    password_hash  VARCHAR(255)        NOT NULL,
    email          VARCHAR(150)        NOT NULL UNIQUE,
    full_name      VARCHAR(100)        NOT NULL,
    created_at     DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_login     DATETIME            DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- TABLE: food
-- ============================================================
CREATE TABLE IF NOT EXISTS food (
    food_id        INT AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(150)        NOT NULL,
    description    TEXT                NOT NULL,
    price          DECIMAL(8,2)        NOT NULL,
    category       VARCHAR(50)         NOT NULL,
    calories       INT                 NOT NULL DEFAULT 0,
    protein_g      DECIMAL(5,2)        DEFAULT 0.00,
    carbs_g        DECIMAL(5,2)        DEFAULT 0.00,
    fat_g          DECIMAL(5,2)        DEFAULT 0.00,
    is_available   TINYINT(1)          NOT NULL DEFAULT 1,
    stock_qty      INT                 NOT NULL DEFAULT 100,
    image_path     VARCHAR(255)        DEFAULT NULL,
    bmi_suitable   VARCHAR(100)        NOT NULL DEFAULT 'Underweight,Normal,Overweight,Obese',
    created_at     DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME            DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category (category),
    INDEX idx_available (is_available)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- TABLE: cart
-- ============================================================
CREATE TABLE IF NOT EXISTS cart (
    cart_id        INT AUTO_INCREMENT PRIMARY KEY,
    user_id        INT                 NOT NULL,
    food_id        INT                 NOT NULL,
    quantity       INT                 NOT NULL DEFAULT 1,
    added_at       DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_user_food (user_id, food_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (food_id) REFERENCES food(food_id) ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- TABLE: orders
-- ============================================================
CREATE TABLE IF NOT EXISTS orders (
    order_id       INT AUTO_INCREMENT PRIMARY KEY,
    user_id        INT                 NOT NULL,
    order_date     DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status         ENUM('Placed','Preparing','Ready','Delivered','Cancelled') NOT NULL DEFAULT 'Placed',
    subtotal       DECIMAL(10,2)       NOT NULL DEFAULT 0.00,
    gst_amount     DECIMAL(10,2)       NOT NULL DEFAULT 0.00,
    total_amount   DECIMAL(10,2)       NOT NULL DEFAULT 0.00,
    payment_status ENUM('Pending','Paid','Refunded') NOT NULL DEFAULT 'Pending',
    notes          TEXT                DEFAULT NULL,
    updated_at     DATETIME            DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_order_date (order_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- TABLE: order_items
-- ============================================================
CREATE TABLE IF NOT EXISTS order_items (
    item_id        INT AUTO_INCREMENT PRIMARY KEY,
    order_id       INT                 NOT NULL,
    food_id        INT                 NOT NULL,
    quantity       INT                 NOT NULL,
    unit_price     DECIMAL(8,2)        NOT NULL,
    line_total     DECIMAL(10,2)       NOT NULL DEFAULT 0.00,
    FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (food_id)  REFERENCES food(food_id)   ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- TABLE: payments
-- ============================================================
CREATE TABLE IF NOT EXISTS payments (
    payment_id     INT AUTO_INCREMENT PRIMARY KEY,
    order_id       INT                 NOT NULL UNIQUE,
    amount         DECIMAL(10,2)       NOT NULL,
    payment_method ENUM('Cash','Card','UPI','Wallet') NOT NULL DEFAULT 'Cash',
    payment_status ENUM('Success','Failed','Pending','Refunded') NOT NULL DEFAULT 'Success',
    transaction_id VARCHAR(100)        DEFAULT NULL,
    payment_date   DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- TABLE: feedback
-- ============================================================
CREATE TABLE IF NOT EXISTS feedback (
    feedback_id    INT AUTO_INCREMENT PRIMARY KEY,
    user_id        INT                 NOT NULL,
    order_id       INT                 NOT NULL,
    food_id        INT                 NOT NULL,
    rating         TINYINT             NOT NULL,
    review_text    TEXT                DEFAULT NULL,
    created_at     DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_user_order_food (user_id, order_id, food_id),
    FOREIGN KEY (user_id)  REFERENCES users(user_id)  ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (food_id)  REFERENCES food(food_id)   ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX idx_food_id (food_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
