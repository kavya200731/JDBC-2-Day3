CREATE DATABASE IF NOT EXISTS library_db;
CREATE DATABASE IF NOT EXISTS hospital_db;
CREATE DATABASE IF NOT EXISTS bank_db;
CREATE DATABASE IF NOT EXISTS course_db;
CREATE DATABASE IF NOT EXISTS vehicle_db;

USE library_db;
CREATE TABLE IF NOT EXISTS books (
    book_id INT PRIMARY KEY AUTO_INCREMENT,
    book_name VARCHAR(100),
    author VARCHAR(100),
    price DOUBLE,
    available_copies INT
);

USE hospital_db;
CREATE TABLE IF NOT EXISTS patients (
    patient_id INT PRIMARY KEY AUTO_INCREMENT,
    patient_name VARCHAR(100),
    age INT,
    disease VARCHAR(100),
    doctor_name VARCHAR(100),
    consultation_fee DOUBLE
);

USE bank_db;
CREATE TABLE IF NOT EXISTS accounts (
    account_id INT PRIMARY KEY AUTO_INCREMENT,
    account_holder VARCHAR(100),
    account_number VARCHAR(30) UNIQUE,
    balance DECIMAL(12,2)
);

USE course_db;
CREATE TABLE IF NOT EXISTS enrollments (
    enrollment_id INT PRIMARY KEY AUTO_INCREMENT,
    student_name VARCHAR(100),
    email VARCHAR(100),
    course_name VARCHAR(100),
    course_fee DOUBLE,
    amount_paid DOUBLE,
    status VARCHAR(30)
);

USE vehicle_db;
CREATE TABLE IF NOT EXISTS vehicle_services (
    service_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_name VARCHAR(100),
    vehicle_number VARCHAR(30),
    vehicle_model VARCHAR(100),
    service_type VARCHAR(100),
    service_charge DOUBLE,
    service_status VARCHAR(30)
);
