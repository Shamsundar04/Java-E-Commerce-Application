# Mini Amazon – Java Console-Based E-Commerce System

A **Java console application** that simulates a mini e-commerce platform similar to Amazon.  
It supports **Admin and Customer roles**, **product management**, **shopping cart**, and **order handling** — all connected to a **MySQL database** using JDBC.

---

# Features

# User Module
- **Register** a new user (default role: `customer`)
- **Login** for both Admin and Customer
- **Logout** with cart reset

# Customer Module
- Browse all available products  
- Add products to cart  
- View and remove items from cart  
- Place orders (Cash/Card payment options)  
- View order history  

# Admin Module
- Add new products  
- Update existing product details (price, stock)  
- View all products in inventory  
- Track total sales of each product  

---

# Project Structure


com.ecommerce
│
├── MainApp.java # Main entry point of the application
├── DatabaseManager.java # Handles database connection and closing
│
├── dao/ # Data Access Layer
│ ├── UserDao.java
│ ├── ProductDao.java
│ └── OrderDao.java
│
├── model/ # Model/Entity Layer
│ ├── User.java
│ ├── Product.java
│ └── CartItem.java


# Clone the repository
git clone https://github.com/your-username/mini-amazon.git
cd mini-amazon
