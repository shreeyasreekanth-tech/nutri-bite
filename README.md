# 🥗 NutriBite – Smart Healthy Food Ordering System

> A Java Swing desktop application with MySQL backend for ordering healthy food based on BMI analysis.

---

## 📁 Project Structure

```
NutriBite/
├── pom.xml                              # Maven configuration
├── README.md                            # This file
├── .gitignore
└── src/
    └── main/
        ├── java/
        │   └── com/nutribite/
        │       ├── Main.java            # Application entry point
        │       ├── config/
        │       │   └── DatabaseConnection.java
        │       ├── model/               # Data models (POJO)
        │       │   ├── User.java
        │       │   ├── Admin.java
        │       │   ├── Food.java
        │       │   ├── Order.java
        │       │   ├── OrderItem.java
        │       │   ├── CartItem.java
        │       │   ├── Payment.java
        │       │   └── Feedback.java
        │       ├── dao/                 # Data Access Objects (JDBC)
        │       │   ├── UserDAO.java
        │       │   ├── AdminDAO.java
        │       │   ├── FoodDAO.java
        │       │   ├── CartDAO.java
        │       │   ├── OrderDAO.java
        │       │   ├── PaymentDAO.java
        │       │   └── FeedbackDAO.java
        │       ├── service/             # Business logic
        │       │   ├── AuthService.java
        │       │   ├── BMIService.java
        │       │   ├── RecommendationEngine.java
        │       │   ├── OrderService.java
        │       │   └── BillGenerator.java
        │       ├── util/                # Utility classes
        │       │   ├── SessionManager.java
        │       │   ├── ValidationUtil.java
        │       │   └── FormatUtil.java
        │       └── view/                # Swing UI screens
        │           ├── SplashScreen.java
        │           ├── LoginFrame.java
        │           ├── RegisterFrame.java
        │           ├── DashboardFrame.java
        │           ├── HomePanel.java
        │           ├── FoodCatalogPanel.java
        │           ├── BMIPanel.java
        │           ├── RecommendedFoodPanel.java
        │           ├── CartPanel.java
        │           ├── OrderHistoryPanel.java
        │           ├── FeedbackPanel.java
        │           ├── ProfilePanel.java
        │           └── admin/
        │               ├── AdminLoginFrame.java
        │               ├── AdminDashboardFrame.java
        │               ├── AdminFoodPanel.java
        │               ├── AdminOrdersPanel.java
        │               ├── AdminCustomersPanel.java
        │               └── AdminReportPanel.java
        └── resources/
            └── sql/
                ├── schema.sql           # Database schema
                └── seed_data.sql        # Sample food data + admin account
```

---

## ⚙️ Prerequisites

| Tool              | Version      |
|-------------------|--------------|
| Java JDK          | 17 or higher |
| Apache Maven      | 3.8+         |
| MySQL Server      | 8.0+         |
| IDE               | IntelliJ IDEA / NetBeans |

---

## 🚀 Setup & Run

### Step 1 – Database Setup

1. Start MySQL Server.
2. Open MySQL Workbench or CLI and run:

```sql
-- Create database and tables
SOURCE src/main/resources/sql/schema.sql;

-- Insert sample food items and admin account
SOURCE src/main/resources/sql/seed_data.sql;
```

### Step 2 – Configure Database Credentials

Edit `src/main/java/com/nutribite/config/DatabaseConnection.java`:

```java
private static final String DB_USER = "root";   // ← your MySQL username
private static final String DB_PASS = "";        // ← your MySQL password
```

### Step 3 – Build the Project

```bash
mvn clean install
```

### Step 4 – Run the Application

```bash
# Option 1: Via Maven
mvn exec:java -Dexec.mainClass="com.nutribite.Main"

# Option 2: Run the fat JAR
java -jar target/NutriBite-1.0.0.jar
```

Or open in IntelliJ IDEA and run `Main.java` directly.

---

## 🔐 Default Admin Login

| Field    | Value       |
|----------|-------------|
| Username | `admin`     |
| Password | `Admin@123` |

---

## 🧰 Technology Stack

| Layer       | Technology              |
|-------------|-------------------------|
| Frontend    | Java Swing + FlatLaf    |
| Backend     | Java 17                 |
| Database    | MySQL 8.x               |
| Connectivity| JDBC                    |
| Auth        | jBCrypt (password hash) |
| Build       | Apache Maven            |

---

## 📦 Key Dependencies (pom.xml)

| Dependency            | Purpose                    |
|-----------------------|----------------------------|
| `mysql-connector-j`   | MySQL JDBC driver          |
| `flatlaf`             | Modern dark theme for Swing|
| `jbcrypt`             | BCrypt password hashing    |
| `junit-jupiter`       | Unit testing               |

---

## 👤 User Features

- ✅ Register / Login (BCrypt encrypted passwords)
- ✅ BMI Calculator with health advice
- ✅ Personalised food recommendations by BMI category
- ✅ Browse full food catalog with search & filter
- ✅ Add to cart, adjust quantities, remove items
- ✅ Place orders with automatic GST calculation
- ✅ View order history with bill/receipt
- ✅ Submit star ratings and reviews
- ✅ View & edit profile

## 🛡️ Admin Features

- ✅ Secure admin login (separate portal)
- ✅ Dashboard with real-time statistics
- ✅ Add / Edit / Delete food items
- ✅ Manage food availability and stock
- ✅ View and update all customer orders
- ✅ View all registered customers with health data
- ✅ Sales report with revenue analytics and top-selling items

---

## 🎓 College Project Details

- **Title:** NutriBite – Smart Healthy Food Ordering System
- **Course:** Artificial Intelligence and Machine Learning (AIML)
- **Year:** First Year Mini Project
- **Architecture:** MVC (Model-View-Controller)

---

*Built with ❤️ for AIML Mini Project*
