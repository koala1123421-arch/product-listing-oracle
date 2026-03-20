# 🛒 Product Listing with Filters — Spring Boot + Thymeleaf
> **Bidyut Placement Drive – Task 3 | Java Full-Stack (No separate frontend framework)**

A fully server-rendered product listing app using **Spring Boot MVC + Thymeleaf** templates.  
No React, no npm — the frontend is rendered entirely by Java on the server.

---

## 🛠️ Tech Stack

| Layer      | Technology                              |
|------------|-----------------------------------------|
| Backend    | Java 17, Spring Boot 3.2, Spring MVC    |
| Template   | Thymeleaf 3 (server-side HTML rendering)|
| Database   | H2 in-memory (zero setup) / MySQL ready |
| ORM        | Spring Data JPA + Hibernate             |
| Validation | Jakarta Bean Validation                 |
| Styling    | Pure CSS (custom, no Bootstrap)         |
| JS         | Vanilla JS (debounced search only)      |

---

## 📁 Project Structure

```
src/main/
├── java/com/productlisting/
│   ├── ProductListingApplication.java     # Entry point
│   ├── model/
│   │   └── Product.java                   # JPA Entity (name, price, category, desc, stock)
│   ├── repository/
│   │   └── ProductRepository.java         # JPQL filter queries + Pageable
│   ├── dto/
│   │   ├── FilterForm.java                # Bound to filter form via th:object
│   │   └── ProductRequest.java            # Bound to add/edit form
│   ├── service/
│   │   └── ProductService.java            # Business logic
│   └── controller/
│       └── ProductController.java         # Spring MVC @Controller
│
└── resources/
    ├── templates/
    │   └── products/
    │       ├── index.html                 # Product listing page (Thymeleaf)
    │       └── form.html                  # Add / Edit product form (Thymeleaf)
    ├── static/
    │   ├── css/style.css                  # All styling
    │   └── js/app.js                      # Debounced search, flash dismiss
    ├── application.properties             # H2 / MySQL config
    └── data.sql                           # 20 seeded products
```

---

## ⚙️ Setup & Run

### Prerequisites
- Java 17+
- Maven 3.8+

### Run the app

```bash
mvn spring-boot:run
```

Open **http://localhost:8080** in your browser.

> ✅ No database setup needed — H2 runs in-memory with 20 seeded products.  
> ✅ No npm, no Node.js — pure Java frontend with Thymeleaf.

### H2 Console
Access at **http://localhost:8080/h2-console**  
JDBC URL: `jdbc:h2:mem:productdb` | User: `sa` | Password: *(empty)*

---

## 🌐 URL Routes

| Method | URL                     | Description              |
|--------|-------------------------|--------------------------|
| GET    | `/`                     | Product listing + filters |
| GET    | `/products/new`         | Add product form          |
| POST   | `/products`             | Submit new product        |
| GET    | `/products/{id}/edit`   | Edit product form         |
| POST   | `/products/{id}/edit`   | Submit product update     |
| POST   | `/products/{id}/delete` | Delete product            |

---

## 🔍 Filter Query Parameters (GET /)

| Param      | Description                          | Example          |
|------------|--------------------------------------|------------------|
| `category` | Filter by category                   | `Electronics`    |
| `minPrice` | Minimum price                        | `1000`           |
| `maxPrice` | Maximum price                        | `50000`          |
| `search`   | Product name partial search          | `iphone`         |
| `sortBy`   | price \| name \| category \| stock   | `price`          |
| `sortDir`  | asc \| desc                          | `desc`           |
| `page`     | 0-based page number                  | `0`              |
| `size`     | Page size (default 12)               | `12`             |

---

## ✅ Deliverables Checklist

- [x] Products listed with name, price, category, description, stock
- [x] Filter by category (sidebar category buttons)
- [x] Filter by price range (min/max inputs)
- [x] Search by product name (debounced, auto-submits)
- [x] Sort by price asc/desc (and name, stock, category)
- [x] Filtered UI updates dynamically (form GET, server-side render)
- [x] Efficient DB-level filtering via JPQL (not brute-force)
- [x] Server-side pagination
- [x] Add / Edit / Delete products
- [x] Jakarta Bean Validation on forms
- [x] Flash success messages
- [x] 20 seeded products across 5 categories
- [x] Pure Java frontend — **Thymeleaf** (no React/Vue/Angular)

---

## 🗄️ Switch to MySQL

Edit `src/main/resources/application.properties`:

```properties
# Comment out H2 block, uncomment these:
spring.datasource.url=jdbc:mysql://localhost:3306/product_db?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.jpa.hibernate.ddl-auto=update
```
