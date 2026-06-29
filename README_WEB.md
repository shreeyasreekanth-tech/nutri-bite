# NutriBite - Smart Healthy Food Ordering System (Web Version)

## Overview

NutriBite is a modern web application for ordering healthy food with detailed nutritional information. This is the **web version** converted from the original desktop Swing application.

## Features

- **User Authentication**: Register and login with email/password
- **Menu Browsing**: Browse food items by category with nutritional details
- **Shopping Cart**: Add items to cart and manage quantities
- **Order Management**: Place orders with delivery address
- **Admin Features**: Manage menu items and order status
- **Responsive Design**: Works on desktop and mobile devices

## Technology Stack

### Backend
- **Spring Boot 3.2.0** - Web framework
- **Spring Data JPA** - ORM and database access
- **MySQL 8.0** - Database
- **Maven** - Build tool
- **Java 17** - Programming language

### Frontend
- **HTML5** - Markup
- **CSS3** - Styling
- **Vanilla JavaScript** - Interactivity

## Project Structure

```
nutri-bite/
├── src/main/java/com/nutribite/
│   ├── NutriBiteApplication.java      # Spring Boot entry point
│   ├── model/                          # JPA entities
│   │   ├── User.java
│   │   ├── MenuItem.java
│   │   ├── Order.java
│   │   └── OrderItem.java
│   ├── repository/                     # Data access layer
│   │   ├── UserRepository.java
│   │   ├── MenuItemRepository.java
│   │   └── OrderRepository.java
│   ├── service/                        # Business logic
│   │   ├── UserService.java
│   │   ├── MenuService.java
│   │   └── OrderService.java
│   └── controller/                     # REST API endpoints
│       ├── AuthController.java
│       ├── MenuController.java
│       └── OrderController.java
├── src/main/resources/
│   ├── application.yml                 # Spring Boot configuration
│   └── static/
│       └── index.html                  # Frontend
├── pom.xml                             # Maven dependencies
└── nixpacks.toml                       # Railway deployment config
```

## API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login user
- `GET /api/auth/profile/{id}` - Get user profile
- `PUT /api/auth/profile/{id}` - Update user profile

### Menu
- `GET /api/menu/items` - Get all available items
- `GET /api/menu/categories` - Get all categories
- `GET /api/menu/category/{category}` - Get items by category
- `GET /api/menu/item/{id}` - Get item details
- `POST /api/menu/item` - Add menu item (admin)
- `PUT /api/menu/item/{id}` - Update menu item (admin)
- `DELETE /api/menu/item/{id}` - Delete menu item (admin)

### Orders
- `POST /api/orders/create` - Create new order
- `GET /api/orders/{id}` - Get order details
- `GET /api/orders/user/{userId}` - Get user's orders
- `PUT /api/orders/{id}/status` - Update order status (admin)
- `PUT /api/orders/{id}/cancel` - Cancel order

## Running Locally

### Prerequisites
- Java 17+
- Maven 3.6+
- MySQL 8.0+

### Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/shreeyasreekanth-tech/nutri-bite.git
   cd nutri-bite
   ```

2. **Create MySQL database**
   ```sql
   CREATE DATABASE nutribite;
   ```

3. **Configure database connection**
   
   Create `src/main/resources/application-local.yml`:
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/nutribite
       username: root
       password: your_password
   ```

4. **Build the project**
   ```bash
   mvn clean package
   ```

5. **Run the application**
   ```bash
   java -jar target/nutribite-1.0.0.jar
   ```

6. **Access the application**
   - Open browser and go to `http://localhost:8080`

## Deploying to Railway

### Prerequisites
- Railway account
- GitHub repository connected

### Steps

1. **Push code to GitHub**
   ```bash
   git add .
   git commit -m "Convert to Spring Boot web application"
   git push origin main
   ```

2. **Create Railway project**
   - Go to railway.com
   - Create new project
   - Connect GitHub repository

3. **Add MySQL database**
   - In Railway dashboard, add MySQL service
   - Copy the `DATABASE_URL` from MySQL service variables

4. **Configure environment variables**
   - Set `DATABASE_URL` from MySQL service
   - Set `PORT` to 8080 (optional, defaults to 8080)

5. **Deploy**
   - Railway will automatically detect `nixpacks.toml`
   - Build and deploy automatically

## Environment Variables

- `DATABASE_URL` - MySQL connection string (format: `jdbc:mysql://host:port/database`)
- `DB_USER` - Database username (default: root)
- `DB_PASSWORD` - Database password (default: empty)
- `PORT` - Server port (default: 8080)

## Database Schema

### Users Table
- id (PK)
- email (unique)
- password (hashed with BCrypt)
- firstName
- lastName
- phone (unique)
- address
- role (CUSTOMER, ADMIN)
- createdAt
- updatedAt

### Menu Items Table
- id (PK)
- name
- description
- price
- category
- calories
- protein
- carbs
- fat
- available
- imageUrl
- createdAt
- updatedAt

### Orders Table
- id (PK)
- userId (FK)
- totalPrice
- status (PENDING, CONFIRMED, PREPARING, READY, DELIVERED, CANCELLED)
- deliveryAddress
- createdAt
- updatedAt

### Order Items Table
- id (PK)
- orderId (FK)
- menuItemId (FK)
- quantity
- price

## Security Notes

- Passwords are hashed using BCrypt
- No authentication tokens implemented yet (consider adding JWT)
- CORS is enabled for all origins (restrict in production)
- Input validation should be enhanced for production

## Future Enhancements

- [ ] JWT authentication
- [ ] Role-based access control (RBAC)
- [ ] Payment integration
- [ ] Order tracking with real-time updates
- [ ] User reviews and ratings
- [ ] Dietary preferences and allergies
- [ ] Admin dashboard
- [ ] Email notifications
- [ ] Mobile app

## License

MIT License

## Support

For issues or questions, please create an issue on GitHub.

