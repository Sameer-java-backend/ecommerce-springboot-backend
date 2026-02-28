# 🛒 E-Commerce Backend REST API

A robust, fully functional RESTful backend API for an E-commerce application built with **Spring Boot**. It features secure user authentication via **JWT**, Role-Based Access Control (RBAC), and comprehensive endpoints for product management, cart operations, and order processing.

## 🚀 Tech Stack
* **Language:** Java
* **Framework:** Spring Boot 3
* **Security:** Spring Security 6, JWT (JSON Web Tokens), BCrypt Password Hashing
* **Database & ORM:** Spring Data JPA, Hibernate
* **API Documentation:** Swagger UI / OpenAPI 3

## ✨ Key Features
1. **User Authentication & Authorization:**
   * Secure registration and login.
   * Stateless session management using JWT.
   * **RBAC:** `ADMIN` role for inventory management, `CUSTOMER` role for shopping.
2. **Product Management (Admin Only):**
   * Add, update, delete, and fetch products.
3. **Cart & Checkout System:**
   * Dynamic cart calculation.
   * Add/Remove items and place final orders.
   * Automatic inventory/stock deduction upon order placement.
4. **Exception Handling:** Custom global error handling for clean HTTP responses.

## 📚 API Documentation (Swagger)
The API is fully documented using OpenAPI 3. Once the application is running, you can interact with the APIs via the Swagger UI interface.
* **Swagger UI URL:** `http://localhost:8080/swagger-ui/index.html`

---
*Developed as a showcase of modern backend architecture and secure API design.*
