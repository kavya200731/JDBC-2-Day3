# JDBC CRUD Applications (Tasks 6–10)

This project contains five menu-driven MySQL applications:

- `jdbc.crud.LibraryBookApp`
- `jdbc.crud.HospitalPatientApp`
- `jdbc.crud.BankingTransactionApp`
- `jdbc.crud.CourseEnrollmentApp`
- `jdbc.crud.VehicleServiceApp`

## Database setup

Run `schema.sql` in MySQL Workbench or another MySQL client. Configure credentials in PowerShell:

```powershell
$env:MYSQL_HOST = "localhost"
$env:MYSQL_PORT = "3306"
$env:MYSQL_USER = "your_mysql_username"
$env:MYSQL_PASSWORD = "your_mysql_password"
```

The configured user needs access to all five databases.

## Build and run

From this directory:

```powershell
mvn compile
```

Run one application at a time:

```powershell
mvn exec:java "-Dexec.mainClass=jdbc.crud.LibraryBookApp"
mvn exec:java "-Dexec.mainClass=jdbc.crud.HospitalPatientApp"
mvn exec:java "-Dexec.mainClass=jdbc.crud.BankingTransactionApp"
mvn exec:java "-Dexec.mainClass=jdbc.crud.CourseEnrollmentApp"
mvn exec:java "-Dexec.mainClass=jdbc.crud.VehicleServiceApp"
```

Bank account deposits and withdrawals use a transaction and lock the account row while validating and changing its balance.
# JDBC-2-Day3
# JDBC-3-day-3
