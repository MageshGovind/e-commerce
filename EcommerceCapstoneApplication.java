package com.example.ecommerce;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * ============================================================================
 * JAVA CAPSTONE PROJECT: E-COMMERCE BACKEND & STOREFRONT API (SINGLE FILE)
 * ============================================================================
 * Features:
 * 1. Multi-Tiered Enterprise Architecture (Controller -> Service -> Repository -> Entity)
 * 2. Relational Database Schema (Customers, Products, Orders with Foreign Keys)
 * 3. ACID Transactional Order Processing & Real-Time Inventory Stock Deduction
 * 4. Built-in Interactive Web UI (http://localhost:8080) + REST API (/api/*)
 * 5. Bean Validation (@Valid) & Global Exception Handling (@RestControllerAdvice)
 *
 * Dependencies Required (Maven pom.xml / Gradle):
 *   - spring-boot-starter-web
 *   - spring-boot-starter-data-jpa
 *   - spring-boot-starter-validation
 *   - com.h2database:h2 (or mysql-connector-j for MySQL)
 *
 * Endpoints & Live Web Interface:
 *   - Web UI   : http://localhost:8080/
 *   - Products : GET / POST / PUT / DELETE  -> /api/products
 *   - Customers: GET / POST                 -> /api/customers
 *   - Orders   : GET / POST / PATCH         -> /api/orders
 * ============================================================================
 */
@SpringBootApplication
public class EcommerceCapstoneApplication {

    public static void main(String[] args) {
        // Configure embedded H2 database & JPA settings programmatically for single-file portability
        String port = System.getenv().getOrDefault("PORT", "8080");
        System.setProperty("server.port", port);
        System.setProperty("spring.datasource.url", "jdbc:h2:mem:ecommerce_capstone_db;DB_CLOSE_DELAY=-1");
        System.setProperty("spring.datasource.driverClassName", "org.h2.Driver");
        System.setProperty("spring.datasource.username", "sa");
        System.setProperty("spring.datasource.password", "");
        System.setProperty("spring.jpa.hibernate.ddl-auto", "update");
        System.setProperty("spring.jpa.show-sql", "true");
        System.setProperty("spring.h2.console.enabled", "true");

        SpringApplication.run(EcommerceCapstoneApplication.class, args);
        System.out.println("\n===============================================================");
        System.out.println("  E-COMMERCE CAPSTONE SYSTEM RUNNING ON PORT " + port);
        System.out.println("  Live Storefront UI : http://localhost:" + port + "/");
        System.out.println("  REST API Base URL  : http://localhost:" + port + "/api");
        System.out.println("===============================================================\n");
    }

    // Automatically seed initial catalog, customers, and sample order on startup
    @Bean
    CommandLineRunner seedCapstoneData(
            CustomerRepository customerRepo,
            ProductRepository productRepo,
            OrderService orderService) {
        return args -> {
            if (productRepo.count() == 0 && customerRepo.count() == 0) {
                Customer c1 = customerRepo.save(new Customer("Magesh G", "magesh.g@example.com", "Chennai, India"));
                Customer c2 = customerRepo.save(new Customer("Priya Nair", "priya.nair@example.com", "Bengaluru, India"));

                Product p1 = productRepo.save(new Product("Mechanical Keyboard Pro", "Electronics", new BigDecimal("4999.00"), 25));
                Product p2 = productRepo.save(new Product("27-Inch 4K Monitor", "Displays", new BigDecimal("24999.00"), 12));
                Product p3 = productRepo.save(new Product("USB-C Docking Station", "Accessories", new BigDecimal("3499.00"), 40));
                Product p4 = productRepo.save(new Product("Noise-Cancelling Headphones", "Audio", new BigDecimal("8999.00"), 18));

                orderService.placeOrder(new OrderRequest(c1.getId(), p1.getId(), 2));
                orderService.placeOrder(new OrderRequest(c2.getId(), p3.getId(), 1));
                System.out.println("Sample customers, products, and initial orders seeded successfully.");
            }
        };
    }

    // ========================================================================
    // 1. RELATIONAL ENTITIES (Customer, Product, Order)
    // ========================================================================
    @Entity
    @Table(name = "customers")
    public static class Customer {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @NotBlank(message = "Customer name is required")
        @Column(nullable = false)
        private String fullName;

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        @Column(nullable = false, unique = true)
        private String email;

        @NotBlank(message = "Shipping address is required")
        @Column(nullable = false)
        private String shippingAddress;

        public Customer() {}

        public Customer(String fullName, String email, String shippingAddress) {
            this.fullName = fullName;
            this.email = email;
            this.shippingAddress = shippingAddress;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getShippingAddress() { return shippingAddress; }
        public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }
    }

    @Entity
    @Table(name = "products")
    public static class Product {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @NotBlank(message = "Product name is required")
        @Column(nullable = false)
        private String name;

        @NotBlank(message = "Category is required")
        @Column(nullable = false)
        private String category;

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01", message = "Price must be greater than zero")
        @Column(nullable = false, precision = 10, scale = 2)
        private BigDecimal price;

        @NotNull(message = "Stock quantity is required")
        @Min(value = 0, message = "Stock cannot be negative")
        @Column(nullable = false)
        private Integer stockQuantity;

        public Product() {}

        public Product(String name, String category, BigDecimal price, Integer stockQuantity) {
            this.name = name;
            this.category = category;
            this.price = price;
            this.stockQuantity = stockQuantity;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }

        public BigDecimal getPrice() { return price; }
        public void setPrice(BigDecimal price) { this.price = price; }

        public Integer getStockQuantity() { return stockQuantity; }
        public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }
    }

    @Entity
    @Table(name = "customer_orders")
    public static class CustomerOrder {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @ManyToOne(optional = false)
        @JoinColumn(name = "customer_id", nullable = false)
        private Customer customer;

        @ManyToOne(optional = false)
        @JoinColumn(name = "product_id", nullable = false)
        private Product product;

        @Column(nullable = false)
        private Integer quantity;

        @Column(nullable = false, precision = 12, scale = 2)
        private BigDecimal totalAmount;

        @Column(nullable = false)
        private String status;

        @Column(updatable = false)
        private LocalDateTime orderDate;

        @PrePersist
        protected void onOrderCreate() {
            this.orderDate = LocalDateTime.now();
            if (this.status == null) {
                this.status = "CONFIRMED";
            }
        }

        public CustomerOrder() {}

        public CustomerOrder(Customer customer, Product product, Integer quantity, BigDecimal totalAmount, String status) {
            this.customer = customer;
            this.product = product;
            this.quantity = quantity;
            this.totalAmount = totalAmount;
            this.status = status;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public Customer getCustomer() { return customer; }
        public void setCustomer(Customer customer) { this.customer = customer; }

        public Product getProduct() { return product; }
        public void setProduct(Product product) { this.product = product; }

        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }

        public BigDecimal getTotalAmount() { return totalAmount; }
        public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public LocalDateTime getOrderDate() { return orderDate; }
        public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }
    }

    // DTO for Order Placement
    public static class OrderRequest {
        @NotNull(message = "Customer ID is required")
        private Long customerId;

        @NotNull(message = "Product ID is required")
        private Long productId;

        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be at least 1")
        private Integer quantity;

        public OrderRequest() {}

        public OrderRequest(Long customerId, Long productId, Integer quantity) {
            this.customerId = customerId;
            this.productId = productId;
            this.quantity = quantity;
        }

        public Long getCustomerId() { return customerId; }
        public void setCustomerId(Long customerId) { this.customerId = customerId; }

        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }

        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
    }

    // ========================================================================
    // 2. REPOSITORY LAYER (Spring Data JPA)
    // ========================================================================
    @Repository
    public interface CustomerRepository extends JpaRepository<Customer, Long> {
        Optional<Customer> findByEmail(String email);
        boolean existsByEmail(String email);
    }

    @Repository
    public interface ProductRepository extends JpaRepository<Product, Long> {
        List<Product> findByCategoryIgnoreCase(String category);
    }

    @Repository
    public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {
        List<CustomerOrder> findByCustomerId(Long customerId);
    }

    // ========================================================================
    // 3. SERVICE LAYER (Business Logic & ACID Transactions)
    // ========================================================================
    @Service
    public static class ProductService {
        private final ProductRepository productRepository;

        public ProductService(ProductRepository productRepository) {
            this.productRepository = productRepository;
        }

        public Product addProduct(Product product) {
            return productRepository.save(product);
        }

        public List<Product> getAllProducts() {
            return productRepository.findAll();
        }

        public Product getProductById(Long id) {
            return productRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));
        }

        public Product updateProduct(Long id, Product details) {
            Product existing = getProductById(id);
            existing.setName(details.getName());
            existing.setCategory(details.getCategory());
            existing.setPrice(details.getPrice());
            existing.setStockQuantity(details.getStockQuantity());
            return productRepository.save(existing);
        }

        public void deleteProduct(Long id) {
            Product existing = getProductById(id);
            productRepository.delete(existing);
        }
    }

    @Service
    public static class CustomerService {
        private final CustomerRepository customerRepository;

        public CustomerService(CustomerRepository customerRepository) {
            this.customerRepository = customerRepository;
        }

        public Customer registerCustomer(Customer customer) {
            if (customerRepository.existsByEmail(customer.getEmail())) {
                throw new BusinessRuleException("Customer email already exists: " + customer.getEmail());
            }
            return customerRepository.save(customer);
        }

        public List<Customer> getAllCustomers() {
            return customerRepository.findAll();
        }

        public Customer getCustomerById(Long id) {
            return customerRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));
        }
    }

    @Service
    public static class OrderService {
        private final CustomerOrderRepository orderRepository;
        private final CustomerService customerService;
        private final ProductService productService;
        private final ProductRepository productRepository;

        public OrderService(CustomerOrderRepository orderRepository,
                            CustomerService customerService,
                            ProductService productService,
                            ProductRepository productRepository) {
            this.orderRepository = orderRepository;
            this.customerService = customerService;
            this.productService = productService;
            this.productRepository = productRepository;
        }

        @Transactional
        public CustomerOrder placeOrder(OrderRequest request) {
            Customer customer = customerService.getCustomerById(request.getCustomerId());
            Product product = productService.getProductById(request.getProductId());

            if (product.getStockQuantity() < request.getQuantity()) {
                throw new BusinessRuleException("Insufficient stock for '" + product.getName()
                        + "'. Available: " + product.getStockQuantity() + ", Requested: " + request.getQuantity());
            }

            // Deduct inventory atomically within transaction
            product.setStockQuantity(product.getStockQuantity() - request.getQuantity());
            productRepository.save(product);

            BigDecimal total = product.getPrice().multiply(BigDecimal.valueOf(request.getQuantity()));
            CustomerOrder order = new CustomerOrder(customer, product, request.getQuantity(), total, "CONFIRMED");
            return orderRepository.save(order);
        }

        public List<CustomerOrder> getAllOrders() {
            return orderRepository.findAll();
        }

        @Transactional
        public CustomerOrder updateOrderStatus(Long orderId, String newStatus) {
            CustomerOrder order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));
            order.setStatus(newStatus.toUpperCase());
            return orderRepository.save(order);
        }
    }

    // ========================================================================
    // 4. REST CONTROLLER LAYER + BUILT-IN LIVE DASHBOARD FRONTEND
    // ========================================================================
    @RestController
    @RequestMapping("/api/products")
    public static class ProductController {
        private final ProductService productService;

        public ProductController(ProductService productService) {
            this.productService = productService;
        }

        @PostMapping
        public ResponseEntity<Product> createProduct(@Valid @RequestBody Product product) {
            return new ResponseEntity<>(productService.addProduct(product), HttpStatus.CREATED);
        }

        @GetMapping
        public ResponseEntity<List<Product>> getAllProducts() {
            return ResponseEntity.ok(productService.getAllProducts());
        }

        @GetMapping("/{id}")
        public ResponseEntity<Product> getProduct(@PathVariable Long id) {
            return ResponseEntity.ok(productService.getProductById(id));
        }

        @PutMapping("/{id}")
        public ResponseEntity<Product> updateProduct(@PathVariable Long id, @Valid @RequestBody Product product) {
            return ResponseEntity.ok(productService.updateProduct(id, product));
        }

        @DeleteMapping("/{id}")
        public ResponseEntity<Map<String, String>> deleteProduct(@PathVariable Long id) {
            productService.deleteProduct(id);
            return ResponseEntity.ok(Map.of("message", "Product deleted", "id", String.valueOf(id)));
        }
    }

    @RestController
    @RequestMapping("/api/customers")
    public static class CustomerController {
        private final CustomerService customerService;

        public CustomerController(CustomerService customerService) {
            this.customerService = customerService;
        }

        @PostMapping
        public ResponseEntity<Customer> createCustomer(@Valid @RequestBody Customer customer) {
            return new ResponseEntity<>(customerService.registerCustomer(customer), HttpStatus.CREATED);
        }

        @GetMapping
        public ResponseEntity<List<Customer>> getAllCustomers() {
            return ResponseEntity.ok(customerService.getAllCustomers());
        }
    }

    @RestController
    @RequestMapping("/api/orders")
    public static class OrderController {
        private final OrderService orderService;

        public OrderController(OrderService orderService) {
            this.orderService = orderService;
        }

        @PostMapping
        public ResponseEntity<CustomerOrder> createOrder(@Valid @RequestBody OrderRequest request) {
            return new ResponseEntity<>(orderService.placeOrder(request), HttpStatus.CREATED);
        }

        @GetMapping
        public ResponseEntity<List<CustomerOrder>> getAllOrders() {
            return ResponseEntity.ok(orderService.getAllOrders());
        }

        @PatchMapping("/{id}/status")
        public ResponseEntity<CustomerOrder> updateStatus(@PathVariable Long id, @RequestParam String status) {
            return ResponseEntity.ok(orderService.updateOrderStatus(id, status));
        }
    }

    // Embedded Interactive Web Dashboard (Serves Live Website directly at "/")
    @RestController
    public static class DashboardController {

        @GetMapping(value = "/", produces = "text/html")
        public String homeDashboard() {
            return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Java Capstone — E-Commerce Backend & Storefront</title>
                    <style>
                        body { font-family: system-ui, -apple-system, sans-serif; background: #f4f6f9; color: #1e293b; margin: 0; padding: 24px; }
                        .container { max-width: 1100px; margin: auto; }
                        header { background: #0f172a; color: #fff; padding: 20px 28px; border-radius: 10px; margin-bottom: 24px; }
                        header h1 { margin: 0 0 6px 0; font-size: 22px; }
                        header p { margin: 0; color: #94a3b8; font-size: 14px; }
                        .grid { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; margin-bottom: 24px; }
                        .card { background: #fff; padding: 20px; border-radius: 10px; box-shadow: 0 1px 4px rgba(0,0,0,0.08); }
                        h2 { margin-top: 0; font-size: 17px; border-bottom: 1px solid #e2e8f0; padding-bottom: 10px; }
                        input, select, button { width: 100%; padding: 9px 12px; margin-top: 8px; border-radius: 6px; border: 1px solid #cbd5e1; box-sizing: border-box; }
                        button { background: #2563eb; color: #fff; font-weight: 600; border: none; cursor: pointer; margin-top: 12px; }
                        button:hover { background: #1d4ed8; }
                        table { width: 100%; border-collapse: collapse; margin-top: 10px; font-size: 14px; }
                        th, td { text-align: left; padding: 10px; border-bottom: 1px solid #e2e8f0; }
                        th { background: #f8fafc; color: #475569; }
                        .badge { background: #dcfce7; color: #166534; padding: 3px 8px; border-radius: 999px; font-size: 12px; font-weight: 600; }
                        .msg { margin-top: 10px; font-size: 13px; color: #0f766e; font-weight: 500; }
                    </style>
                </head>
                <body>
                <div class="container">
                    <header>
                        <h1>E-Commerce Capstone System (Spring Boot + JPA)</h1>
                        <p>Multi-Tiered REST API • Transactional Inventory Management • Live Storefront</p>
                    </header>

                    <div class="grid">
                        <div class="card">
                            <h2>Add New Product</h2>
                            <input id="pName" placeholder="Product Name (e.g., Wireless Mouse)">
                            <input id="pCat" placeholder="Category (e.g., Accessories)">
                            <input id="pPrice" type="number" step="0.01" placeholder="Price (INR)">
                            <input id="pStock" type="number" placeholder="Initial Stock Quantity">
                            <button onclick="addProduct()">Save Product</button>
                            <div id="pMsg" class="msg"></div>
                        </div>

                        <div class="card">
                            <h2>Place Customer Order (Transactional)</h2>
                            <select id="oCust"></select>
                            <select id="oProd"></select>
                            <input id="oQty" type="number" value="1" min="1" placeholder="Quantity">
                            <button onclick="placeOrder()">Place Order</button>
                            <div id="oMsg" class="msg"></div>
                        </div>
                    </div>

                    <div class="card" style="margin-bottom: 24px;">
                        <h2>Live Product Catalog</h2>
                        <table>
                            <thead><tr><th>ID</th><th>Product</th><th>Category</th><th>Price (₹)</th><th>Stock</th></tr></thead>
                            <tbody id="prodTable"></tbody>
                        </table>
                    </div>

                    <div class="card">
                        <h2>Order History</h2>
                        <table>
                            <thead><tr><th>Order ID</th><th>Customer</th><th>Product</th><th>Qty</th><th>Total (₹)</th><th>Status</th></tr></thead>
                            <tbody id="orderTable"></tbody>
                        </table>
                    </div>
                </div>

                <script>
                    async function loadAll() {
                        const [prods, custs, orders] = await Promise.all([
                            fetch('/api/products').then(r => r.json()),
                            fetch('/api/customers').then(r => r.json()),
                            fetch('/api/orders').then(r => r.json())
                        ]);

                        document.getElementById('prodTable').innerHTML = prods.map(p =>
                            `<tr><td>${p.id}</td><td>${p.name}</td><td>${p.category}</td><td>₹${p.price}</td><td>${p.stockQuantity}</td></tr>`
                        ).join('');

                        document.getElementById('oCust').innerHTML = custs.map(c =>
                            `<option value="${c.id}">${c.fullName} (${c.email})</option>`
                        ).join('');

                        document.getElementById('oProd').innerHTML = prods.map(p =>
                            `<option value="${p.id}">${p.name} — ₹${p.price} (${p.stockQuantity} in stock)</option>`
                        ).join('');

                        document.getElementById('orderTable').innerHTML = orders.map(o =>
                            `<tr><td>#${o.id}</td><td>${o.customer.fullName}</td><td>${o.product.name}</td><td>${o.quantity}</td><td>₹${o.totalAmount}</td><td><span class="badge">${o.status}</span></td></tr>`
                        ).join('');
                    }

                    async function addProduct() {
                        const res = await fetch('/api/products', {
                            method: 'POST',
                            headers: {'Content-Type': 'application/json'},
                            body: JSON.stringify({
                                name: document.getElementById('pName').value,
                                category: document.getElementById('pCat').value,
                                price: parseFloat(document.getElementById('pPrice').value),
                                stockQuantity: parseInt(document.getElementById('pStock').value)
                            })
                        });
                        const data = await res.json();
                        document.getElementById('pMsg').innerText = res.ok ? 'Product added!' : (data.message || 'Validation error');
                        loadAll();
                    }

                    async function placeOrder() {
                        const res = await fetch('/api/orders', {
                            method: 'POST',
                            headers: {'Content-Type': 'application/json'},
                            body: JSON.stringify({
                                customerId: parseInt(document.getElementById('oCust').value),
                                productId: parseInt(document.getElementById('oProd').value),
                                quantity: parseInt(document.getElementById('oQty').value)
                            })
                        });
                        const data = await res.json();
                        document.getElementById('oMsg').innerText = res.ok ? 'Order confirmed & stock updated!' : (data.message || 'Order failed');
                        loadAll();
                    }

                    loadAll();
                </script>
                </body>
                </html>
                """;
        }
    }

    // ========================================================================
    // 5. CUSTOM EXCEPTIONS & GLOBAL EXCEPTION HANDLER
    // ========================================================================
    public static class ResourceNotFoundException extends RuntimeException {
        public ResourceNotFoundException(String message) {
            super(message);
        }
    }

    public static class BusinessRuleException extends RuntimeException {
        public BusinessRuleException(String message) {
            super(message);
        }
    }

    @RestControllerAdvice
    public static class GlobalExceptionHandler {

        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<Map<String, Object>> handleNotFound(ResourceNotFoundException ex) {
            return buildError(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage());
        }

        @ExceptionHandler(BusinessRuleException.class)
        public ResponseEntity<Map<String, Object>> handleBusinessRule(BusinessRuleException ex) {
            return buildError(HttpStatus.BAD_REQUEST, "Business Rule Violation", ex.getMessage());
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
            Map<String, String> errors = new HashMap<>();
            for (FieldError err : ex.getBindingResult().getFieldErrors()) {
                errors.put(err.getField(), err.getDefaultMessage());
            }
            Map<String, Object> body = new HashMap<>();
            body.put("timestamp", LocalDateTime.now());
            body.put("status", HttpStatus.BAD_REQUEST.value());
            body.put("error", "Validation Failed");
            body.put("details", errors);
            return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<Map<String, Object>> handleGeneral(Exception ex) {
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", ex.getMessage());
        }

        private ResponseEntity<Map<String, Object>> buildError(HttpStatus status, String error, String message) {
            Map<String, Object> body = new HashMap<>();
            body.put("timestamp", LocalDateTime.now());
            body.put("status", status.value());
            body.put("error", error);
            body.put("message", message);
            return new ResponseEntity<>(body, status);
        }
    }
}
