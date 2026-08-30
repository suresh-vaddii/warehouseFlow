\# **WarehouseFlow**



WarehouseFlow is a RESTful Warehouse and Inventory Management application built using Java and Spring Boot.



The application manages warehouses, products, inventory levels, and stock movements such as stock-in and stock-out operations.



\## **Tech Stack**



\- Java 21

\- Spring Boot 4.1.0

\- Spring Web

\- Spring Data JPA

\- Hibernate

\- PostgreSQL

\- Maven

\- JUnit 5

\- Mockito

\- Docker

\- Docker Compose



\## **Features**



\- Warehouse management

\- Product management

\- Inventory management

\- Stock-in and stock-out operations

\- Inventory quantity tracking

\- Insufficient stock validation

\- Duplicate warehouse/product/inventory validation

\- Custom exception handling

\- Global exception handling

\- Pagination

\- Stock movement filtering and searching

\- Unit testing

\- Dockerized application and PostgreSQL database



\## **Project Architecture**



The application follows a layered architecture:



Controller

&#x20;   ↓

Service

&#x20;   ↓

Repository

&#x20;   ↓

PostgreSQL





Controller Layer:

Handles HTTP requests and exposes REST APIs.



Service Layer:

Contains business logic and validations.



Repository Layer:

Uses Spring Data JPA to communicate with PostgreSQL.



Entity Layer:

Contains the JPA entities representing the database tables.



DTO Layer:

Handles request and response data between the API and clients.



Exception Layer:

Contains custom exceptions and centralized exception handling.



**Main Modules**

Warehouse

Manages warehouse information such as:

Warehouse code

Warehouse name

Warehouse location



Product

Manages products with:

Product code

Product name

Description

Unit price



Inventory:

Maintains product stock for a particular warehouse.

Inventory is associated with:

Warehouse + Product



Stock Movement:

Records stock changes.



Supported movement types:

STOCK\_IN

STOCK\_OUT

For STOCK\_IN, inventory quantity increases.

For STOCK\_OUT, inventory quantity decreases only when sufficient stock is available.

If requested stock is greater than available inventory, the application throws an InsufficientStockException.



**REST APIs**

Warehouse APIs:

Method	Endpoint		Purpose

POST	/api/warehouses		Create warehouse

GET	/api/warehouses		Get all warehouses

GET	/api/warehouses/{id}	Get warehouse by ID

PUT	/api/warehouses/{id}	Update warehouse

DELETE	/api/warehouses/{id}	Delete warehouse



Product APIs:

Method	Endpoint		Purpose

POST	/api/products		Create product

GET	/api/products		Get all products

GET	/api/products/{id}	Get product by ID

PUT	/api/products/{id}	Update product

DELETE	/api/products/{id}	Delete product



Inventory APIs:

Method	Endpoint		Purpose

POST	/api/inventory		Create inventory

GET	/api/inventory		Get inventory

GET	/api/inventory/{id}	Get inventory by ID

PUT	/api/inventory/{id}	Update inventory

DELETE	/api/inventory/{id}	Delete inventory



Stock Movement APIs:

Method	Endpoint			Purpose

POST	/api/stock-movements		Create stock movement

GET	/api/stock-movements/{id}	Get stock movement

GET	/api/stock-movements		Search/filter stock movements



Exception Handling:

The application uses custom exceptions for business and resource validation.

Examples:

WarehouseNotFoundException

WarehouseAlreadyExistsException

ProductNotFoundException

ProductAlreadyExistsException

InventoryNotFoundException

InventoryAlreadyExistsException

StockMovementNotFoundException

InsufficientStockException



A global exception handler provides consistent API error responses.



Database:

WarehouseFlow uses PostgreSQL as its relational database.

Main entities:



Warehouse

&#x20;   │

&#x20;   └── Inventory

&#x20;           │

&#x20;           └── Product



Inventory

&#x20;   │

&#x20;   └── StockMovement



The application uses JPA/Hibernate for ORM and database interaction.



Testing:

The project contains unit tests using JUnit and Mockito.

Test coverage includes service-layer scenarios such as:

Successful creation

Successful retrieval

Successful update

Successful deletion

Resource not found

Duplicate resource validation

Insufficient stock validation

Stock-in quantity updates

Stock-out quantity updates

The project currently contains 34 tests.



Running Locally

**Prerequisites**

Install:

Java 21

Maven

PostgreSQL



Configure the PostgreSQL connection in:

src/main/resources/application.properties

Then run:

./mvnw spring-boot:run

On Windows:

.\\mvnw.cmd spring-boot:run



The application runs on:

http://localhost:8080



Running with Docker:

Docker Compose is provided to run the application together with PostgreSQL.



Run:

docker compose up --build

The application will be available at:

http://localhost:8080



To stop the containers:

docker compose down



Project Structure

warehouseFlow

│

├── src

│   ├── main

│   │   ├── java

│   │   │   └── com.warehouseflow

│   │   │       ├── controller

│   │   │       ├── dto

│   │   │       ├── entity

│   │   │       ├── exception

│   │   │       ├── repository

│   │   │       ├── service

│   │   │       ├── specification

│   │   │       └── util

│   │   │

│   │   └── resources

│   │       └── application.properties

│   │

│   └── test

│       └── java

│           └── com.warehouseflow

│

├── Dockerfile

├── docker-compose.yml

├── pom.xml

├── mvnw

├── mvnw.cmd

├── .gitignore

└── README.md



Key Design Decisions

**Layered Architecture**

Business logic is separated from controllers and database access, making the application easier to maintain and test.



DTOs

Request and response DTOs are used instead of exposing API contracts directly through request objects.



Custom Exceptions

Business-specific exceptions make validation failures clear and allow centralized error handling.



Database-Generated IDs

Entity IDs are generated by PostgreSQL/JPA. Deleted IDs are not reused, which is expected behavior for database identity columns.



Docker

Docker Compose allows the application and PostgreSQL database to run in a consistent environment without requiring PostgreSQL to be installed separately for application execution.



Future Improvements



Possible future enhancements include:

Authentication and authorization

API documentation with OpenAPI/Swagger

CI/CD pipeline

Production deployment

Additional integration tests

Monitoring and logging improvements



Author

Suresh Kumar Reddy Vaddi

