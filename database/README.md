Infirmary Queuing System — Database

1. Overview

The Infirmary Queuing System uses PostgreSQL as its relational database management system.

The database stores patient records, doctor information, user credentials, and appointment details.

Database name: "infirmary_db"

Database management system: PostgreSQL 18

Connection method: JDBC

2. Database Structure

The database currently contains four tables:

Table| Description
"patients"| Stores patient information
"doctors"| Stores doctor information and specializations
"users"| Stores staff login credentials
"appointments"| Stores appointment schedules, statuses, and priority levels

3. Database Schema

The database schema is located at:

"database/schema/create_tables.sql"

This script creates the required tables, primary keys, foreign keys, constraints, and indexes.

4. Database Setup

1. Install PostgreSQL and pgAdmin 4.
2. Create a database named "infirmary_db".
3. Open the database in pgAdmin's Query Tool.
4. Execute "schema/create_tables.sql".
5. Verify that all four tables have been created successfully.

5. Database Connection

The Java application connects to PostgreSQL using JDBC.

Connection configuration is handled by:

- "com.infirmary.config.DatabaseConfig"
- "com.infirmary.database.DatabaseConnection"

The application uses the following connection details:

- Host: "localhost"
- Port: "5432"
- Database: "infirmary_db"
- Username: "postgres"
- Password: Configured through the "DB_PASSWORD" environment variable.

Never commit actual database passwords or other credentials to the repository.

6. Technologies Used

- PostgreSQL 18
- pgAdmin 4
- Java Database Connectivity (JDBC)
- PostgreSQL JDBC Driver
- Maven

7. Database Development

Database-related Java classes are located in:

"src/main/java/com/infirmary/repository/"

These repositories handle database operations for the application's entities.

Current repositories:

- "PatientRepository.java"
- "DoctorRepository.java"

Additional repositories will be added as development progresses.

8. Maintenance

Database changes should be coordinated with the team before modifying the schema.

Future database modifications should be documented and organized under the "database/migrations/" directory.