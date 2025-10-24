Library Management Application and it contains both the Library Management System Frontend JavaFX Desktop Application
(This project is a standalone JavaFX application designed to provide a graphical user interface (GUI) for managing books in a library system. It communicates with a separate RESTful backend API.)  and the Library Management System - Backend
(A lightweight Spring Boot REST API for managing library books with CRUD operations, search functionality, and complete API documentation.)



Prerequisites
To build and run this application, you must have the following software installed:

Java Development Kit (JDK): Version 21 or later.
JavaFX SDK: Version 21 or later (typically handled by Maven dependencies).
Apache Maven: (Optional, as the project uses the Maven Wrapper: mvnw/mvnw.cmd).
IntelliJ IDEA: (Recommended IDE for development).


Installation and Setup
Step 1: Set up the Backend API
This frontend requires the corresponding backend API to be running locally on your machine.

1. Clone the Repository
git clone https://github.com/akintoyesodeinde/library-management-solution-javafx.git

open the library-management-solution Folder and you will see two folders inside

you will the backend folder and the frontend folder
inside the library-management-solution Folder



2. Build the project, run unit and integration tests
```bash
mvn clean install
```

3. Run the application
From IDE or terminal:

mvn spring-boot:run
Or using the packaged JAR:

java -jar target/library-management-0.0.1-SNAPSHOT.jar
Once started, the backend runs at: http://localhost:8085

Sample books are automatically loaded into the in-memory H2 database when the application starts. This makes it easy to test immediately without manual data entry.

API Documentation
Postman Collection
Import the Postman collection to test all API endpoints: Collection

API Endpoints Overview
Method	Endpoint	Description
GET	/api/books	Retrieve all books (supports pagination and filtering by title, author or isbn)
GET	/api/books/{id}	Get a specific book by ID
POST	/api/books	Add a new book
PUT	/api/books/{id}	Update existing book details
DELETE	/api/books/{id}	Delete a book by ID
Database Access
Access the in-memory H2 Console at:
http://localhost:8085/h2-console

JDBC URL: jdbc:h2:mem:librarydb
Username: sa
Password: (leave blank)

Technology Used
Java: 21
Spring Boot: 3.5.6
Database: H2 (in-memory)
ORM: Spring Data JPA (Hibernate)
Build Tool: Maven
Lombok: To reduce boilerplate code





 Library Management System Frontend JavaFX Desktop Application
Follow the Backend Instructions: follow its README instructions to set up and run the Spring Boot application (ensure it is running on http://localhost:8085).
Step 2: open the library-management-solution Folder and you will see two folders inside

you will the backend folder and the frontend folder
inside the library-management-solution Folder


open the frontend folder

Step 3: Update API Configuration
You must ensure the frontend knows where to connect to your local backend server.

Open the configuration file: src/main/resources/application.properties.
Verify or update the api.book-url property to match your local backend server's URL.
application.properties Example:

api.book-url=http://localhost:8085/api/books
Running the Application
Step 1: Open and Build the Project
Open the project in IntelliJ IDEA (or your preferred IDE).
In your IDE terminal (or your system terminal), navigate to the project root directory.
Run the Maven build command to download dependencies and compile the project:

.\mvnw clean


This is the Second Maven build command you must run below
```bash
.\mvnw install -U


Step 2: Launch the GUI
Locate the Main Class
In your IDE, navigate to: src/main/java/chrisimoni/com/librarymanagementfrontend/LibraryApplication.java
Run the Application
Execute the main() method directly from your IDE’s run options.
Once launched, the JavaFX application window will open, displaying the book management interface and automatically connect to your local backend API.