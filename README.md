# MediQu: Infirmary Queuing System

## Brief Description
MediQu is a desktop-based clinic appointment and queuing management system developed using Java and JavaFX. 
It is designed to facilitate the efficient management of clinic operations by providing a centralized platform for handling patient records, 
doctor information, and appointment schedules. The system aims to streamline appointment processing, improve queue management, 
and enhance the organization of administrative tasks. Through its user-friendly graphical interface, MediQu seeks to minimize manual processes, 
and support a more systematic approach to patient appointment management.

## Features
- User login and logout
- Dashboard showing totals of patients, doctors and appointments
- List of upcoming appointments
- Patient records
- Doctor records
- Appointment management with Pending, Ongoing and Done statuses

## Technologies Used
- Canva (GUI and Logo Designing)
- Java
- JavaFX
- Maven
- CSS (JavaFX styling)
- Git
- PostgreSQL
- GitHub
- VSCode

## Requirements
- Java Development Kit (JDK) – Using the version specified in `pom.xml`.
- Visual Studio Code (VS Code) – With the Extension Pack for Java installed.
- Apache Maven – For project dependency management and build automation.
- PostgreSQL – For database management and storage of patient, doctor, and appointment records.
- PostgreSQL Database Driver (JDBC) – For establishing connectivity between the Java application and PostgreSQL database.
- Git – For version control and project repository management (optional).

## How to Run?
### Option 1: Clone with Git
1. Clone the repository:
   ```
   git clone -b integration https://github.com/ClarkAzer21077/Infirmary-queuing-system-.git
   ```
2. In VS Code, click **File > Open Folder** and select `Infirmary-queuing-system-`.

### Option 2: Download ZIP
1. On the GitHub repository page, select the `integration` branch.
2. Click **Code > Local > Download ZIP**.
3. Right-click the ZIP file and choose **Extract All**.
4. In VS Code, click **File > Open Folder** and select the folder that contains `pom.xml`.

### Run the Application
1. Wait for VS Code to finish loading the Java project.
2. Open `src/main/java/com/infirmary/view/Launcher.java`.
3. Click **Run** above the `main` method.

## Data Storage
The JavaFX interface uses PostgreSQL by default through `JdbcClinicGateway`.
Configure `DB_URL`, `DB_USER`, and `DB_PASSWORD` before signing in. Run
`database/schema/create_tables.sql` and optionally
`database/seed/insert_sample_data.sql`; the sample data retains the demo login
(`admin` / `admin123`). To use the previous local-file backend instead, set
`MEDIQU_STORAGE=local`. Existing local-file records are not imported
automatically into PostgreSQL.

## Package for Windows
On Windows with JDK 21, run this from the project root in PowerShell:

```powershell
.\packaging\package-windows.cmd
```

This creates `target/jpackage/MediQu-portable.zip`. Extract it and launch
`MediQu\MediQu.exe`; Java and the MediQu Windows icon are bundled. To create an
MSI installer instead, install WiX Toolset 3 with administrator privileges and run
`.\packaging\package-windows.cmd msi`.

PostgreSQL is not bundled. The presentation PC must have access to a configured
database and the `DB_URL`, `DB_USER`, and `DB_PASSWORD` environment variables;
never package a database password in the application.


## Project Structure
```
Infirmary-queuing-system-/
├── database/       Database files
├── docs/           Project documentation
├── packaging/      Windows packaging script
├── src/            Source code and resources
├── .env.example    Sample configuration
├── pom.xml         Maven configuration
└── README.md
```

## Team Members
| Name | Role |
|---|---|
| NAVE, Gabriela Mae C. | Technical Writer/Documentation Coordinator, Logo Designer, GUI/Frontend Contributor |
| MARAYAG, Azer Clark Azer A. | Project Lead/Integration, Backend Developer, Integration Specialist |
| ANSELMO, Miguel Benjamin C. | Frontend Developer, UI Designer |
| NUEVA, Gwayne B. | Database, Backend Developer |
| SACLOLO, Samuel Jacob A. | GUI Developer, Frontend Developer |
| TURINGAN, Ashtoinne Kyle M. | Logic and Integration, Frontend Developer |
