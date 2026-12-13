
# CampusFind – Campus Lost & Found Management System

CampusFind is a web-based Campus Lost & Found Management System designed to help students and staff report lost and found belongings, identify potential matches, and manage the claiming and handover process.

## Features

- Report lost items.
- Report found items.
- View lost and found items.
- Identify potential matches between lost and found items.
- Submit claims for found items.
- Verify submitted claims.
- Manage item handovers.
- Receive notifications.
- View item history and claim information.
- Staff dashboard for managing the process.

## Technology Stack

**Frontend**
- HTML
- CSS
- JavaScript

**Backend**
- Java 21
- Spring Boot 3.5.6
- Maven
- JDBC

**Database**
- MySQL

## Project Structure
## Project Structure

```text
CampusFind/
│
├── backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/campuslostfound/
│   │       └── resources/
│   │           ├── application.properties
│   │           └── static/
│   └── pom.xml
│
├── frontend/
│   ├── index.html
│   ├── script.js
│   └── style.css
│
├── screenshots/
│   ├── dashboard.png
│   ├── lost-items.png
│   ├── report-lost-item.png
│   ├── found-items.png
│   ├── report-found-item.png
│   ├── matches.png
│   ├── submit-claim.png
│   └── staff-dashboard.png
│
├── schema.sql
├── .gitignore
└── README.md
```

## Application Workflow

1. A user reports a lost or found item.
2. The system identifies potential matches.
3. A user submits a claim for a matching found item.
4. Staff can verify the claim.
5. The handover process is recorded.
6. Notifications and history help users track the process.

## Prerequisites

- Java JDK 21
- Maven
- MySQL Server
- A web browser

## Database Configuration

CampusFind uses a MySQL database named `campus_lost_found`.

### 1. Create the Database

The database schema is provided in the root directory as `schema.sql`.

Open MySQL Workbench, connect to your MySQL server, open `schema.sql`, and execute the script.

### 2. Configure Database Credentials

The application uses environment variables:

- `DB_USERNAME`
- `DB_PASSWORD`

For Windows PowerShell:

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your_mysql_password"
```

Replace `your_mysql_password` with your own local MySQL password.

**Security:** Never upload actual database credentials to GitHub.