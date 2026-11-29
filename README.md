# Smart Village Management System (SVMS)

A full-stack **Community Service Project (CSP)** web application built with **Java Spring Boot**, **MySQL**, **Spring Security (JWT)**, **Spring Data JPA**, and **Bootstrap 5 + HTML/CSS/JavaScript**, featuring **English & Telugu (తెలుగు)** bilingual support.

## Core Modules
1. **User Registration & Login**: Citizen signup, role-based access (`CITIZEN` / `ADMIN`), BCrypt password hashing, JWT authentication, and profile updates.
2. **Complaint Management**: Submit grievances with category, location, and optional image upload; filter/search complaints; admin status management.
3. **Admin Dashboard**: Live KPIs (citizens, total/pending/in-progress/resolved/rejected complaints), category-wise statistics, user directory.
4. **Government Schemes Information**: Browse schemes with eligibility criteria, required documents, and official application links (Admin CRUD).
5. **Village Information**: Village profile, population, schools, health centers, drinking water, and road/public facilities (Admin editable).
6. **Announcements & Notices**: Gram Sabha meetings, health camps, water supply updates (Admin CRUD).
7. **Complaint Tracking & Feedback**: Full `complaint_updates` audit timeline with admin remarks + citizen 5-star feedback on resolved complaints.

## Demo Credentials
- **Admin**: `admin@smartvillage.in` / `Admin@123`
- **Citizen**: `citizen@smartvillage.in` / `Citizen@123`

## Local Setup
1. Create MySQL database (optional — `createDatabaseIfNotExist=true` creates it automatically):
   ```sql
   CREATE DATABASE smart_village_db;
   ```
2. Configure environment variables or edit `src/main/resources/application.properties` (`MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE`, `MYSQLUSER`, `MYSQLPASSWORD`).
3. Run tests and start the app:
   ```bash
   mvn test
   mvn spring-boot:run
   ```
4. Open `http://localhost:8080`.
