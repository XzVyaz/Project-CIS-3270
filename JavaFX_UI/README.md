# FlightSync — CIS 3270 Airline Reservation System

FlightSync is a JavaFX desktop airline reservation application backed by an Azure MySQL database. It supports customer account registration, password recovery via security questions, flight search and booking, reservation cancellation, and administrative flight management.

## Team Members (Group 3)
* *Phuong Nguyen*, *Hari Manivannan*, *XzVyaz Robinson*

## Tech Stack
* **Language & Runtime:** Java 21
* **UI Framework:** JavaFX 21 (FXML + Scene Builder)
* **Build Tool:** Apache Maven
* **Database:** Azure Database for MySQL (`group3` schema) via JDBC

## Prerequisites
* Java Development Kit (JDK) 21
* IntelliJ IDEA (with Maven support enabled)
* Network access to the course Azure MySQL server (`cis3270db.mysql.database.azure.com`)

## Database Environment Variable Setup (Required)
Database credentials are loaded from environment variables in `DatabaseConnection.java` rather than hardcoded in source control. Before running the application in IntelliJ IDEA:

1. Open the project in IntelliJ IDEA and ensure Maven dependencies are loaded (`JavaFX_UI/pom.xml`).
2. Click the **Run Configuration** dropdown in the top-right toolbar (`Application` or `Launcher`) and select **Edit Configurations...**.
3. Locate the **Environment variables** field (click **Modify options -> Environment variables** if it is hidden).
4. Add the following three variables (using the course-provided Azure MySQL credentials):
    * `DB_URL` = `jdbc:mysql://cis3270db.mysql.database.azure.com:3306/group3?useSSL=true&requireSSL=true`
    * `DB_USER` = `<your_azure_mysql_username>`
    * `DB_PASSWORD` = `<your_azure_mysql_password>`
5. Click **Apply** -> **OK**.

## How to Run
1. Select the **`Application`** (or **`Launcher`**) Run Configuration in IntelliJ IDEA.
2. Click **Run** (`Shift + F10`).
3. Wait for the FlightSync splash screen to transition to the Main Menu, then **Login** or **Register** a new account.

## Key Features
* **Customer Portal:**
    * Account registration with security question recovery
    * Browse available flights and real-time seat availability
    * Book and cancel flight reservations with automatic seat count updates
* **Admin Portal:**
    * View all scheduled flights
    * Add new flights, update flight details/capacity, and delete flights