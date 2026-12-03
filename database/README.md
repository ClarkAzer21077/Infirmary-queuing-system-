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
4. Execute `database/schema/create_tables.sql`.
5. To use the default demo login and populate fictional records, execute
   `database/seed/insert_sample_data.sql`. It is optional and must never be
   run against production data.
6. Verify that all four tables have been created successfully.

5. Database Connection

The Java application connects to PostgreSQL using JDBC.

Connection configuration is handled by:

- "com.infirmary.config.DatabaseConfig"
- "com.infirmary.database.DatabaseConnection"

The application uses the following connection details:

- Host: "localhost"
- Port: "5432"
- Database: "infirmary_db"
- URL: Configurable with the `DB_URL` environment variable.
- Username: Configurable with `DB_USER` (defaults to "postgres").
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

- "AppointmentRepository.java"
- "PatientRepository.java"
- "DoctorRepository.java"
- "UserRepository.java"

The database integration tests are disabled by default. To run them, set
`RUN_DB_TESTS=true`, set `DB_URL` to a dedicated database named
`infirmary_test_db`, and configure `DB_PASSWORD` (and `DB_USER`, if needed).
Create that database and apply the schema before enabling the tests. The JDBC
connection uses `DB_URL`, so the test-database guard applies to the actual
connection.

The JavaFX screens use `JdbcClinicGateway` by default. It preserves the
existing screen fields while the schema stores those values alongside the
repository's normalized patient and doctor fields. The existing UI statuses
map to database statuses as follows: Pending → PENDING, Ongoing → CONFIRMED,
and Done → COMPLETED. CANCELLED appointments are retained in the database but
not shown in the current UI, which has no cancelled state.

The UI asks for age rather than date of birth or contact number. For UI-created
records, the gateway stores the entered age and uses an age-derived birth date
and an empty contact number for the existing repository fields. Edits preserve
the stored birth date and contact number. Records created directly through the
repositories display age derived from birth date when no UI age was recorded.

The optional sample database credential is `admin` / `admin123`, matching the
existing demo login. It is for local demonstration only. Set
`MEDIQU_STORAGE=local` to use the previous local-file backend. Existing
local-file records are not automatically imported into PostgreSQL; they remain
available when local storage is selected.

8. Maintenance

Database changes should be coordinated with the team before modifying the
schema. Keep the schema and repository SQL in sync, especially appointment
statuses and the one-doctor-per-time-slot rule. If an existing database has
duplicate doctor/time slots, resolve them before re-running the schema script,
which creates a unique index for that rule.