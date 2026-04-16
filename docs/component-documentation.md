# Hospital Management System - Component Documentation

## STEP 1 - Project Structure

1. Component Name: Maven Build Configuration (pom.xml)
2. Layer: N/A (Project Setup)
3. Description: Defines Spring Boot, JPA, MySQL, Thymeleaf, and validation dependencies required for all modules.
4. Related Feature: All Features
5. Team Member Responsible: Shared (All Members)
6. Design Pattern Used (if any): None
7. Why this design was used (short explanation for viva): Centralized dependency management keeps setup simple, consistent, and easy to explain.

1. Component Name: Application Bootstrap (HospitalManagementApplication)
2. Layer: N/A (Application Entry)
3. Description: Main Spring Boot entry point that starts the MVC application context.
4. Related Feature: All Features
5. Team Member Responsible: Shared (All Members)
6. Design Pattern Used (if any): None
7. Why this design was used (short explanation for viva): A single startup class is standard in Spring Boot and improves project readability.

1. Component Name: Model Package Structure (com.hospital.management.model)
2. Layer: Model
3. Description: Placeholder package for JPA entity classes to be created in STEP 2.
4. Related Feature: All Features
5. Team Member Responsible: Shared (All Members)
6. Design Pattern Used (if any): None
7. Why this design was used (short explanation for viva): Keeps domain objects isolated from business logic and controllers (SRP).

1. Component Name: Repository Package Structure (com.hospital.management.repository)
2. Layer: Repository
3. Description: Placeholder package for Spring Data JPA repositories to be created in STEP 3.
4. Related Feature: All Features
5. Team Member Responsible: Shared (All Members)
6. Design Pattern Used (if any): None
7. Why this design was used (short explanation for viva): Cleanly separates data access from service logic (DIP).

1. Component Name: Service Package Structure (com.hospital.management.service)
2. Layer: Service
3. Description: Placeholder package for feature-specific business services to be created in STEP 4.
4. Related Feature: All Features
5. Team Member Responsible: Shared (All Members)
6. Design Pattern Used (if any): None
7. Why this design was used (short explanation for viva): Centralizes business rules and prevents controller-level logic overload (SRP, ISP).

1. Component Name: API Controller Package Structure (com.hospital.management.controller.api)
2. Layer: Controller
3. Description: Placeholder package for REST endpoints for each module.
4. Related Feature: All Features
5. Team Member Responsible: Shared (All Members)
6. Design Pattern Used (if any): None
7. Why this design was used (short explanation for viva): Supports API testing and demonstrates REST capability as required.

1. Component Name: View Controller Package Structure (com.hospital.management.controller.view)
2. Layer: Controller
3. Description: Placeholder package for Thymeleaf page navigation controllers.
4. Related Feature: All Features
5. Team Member Responsible: Shared (All Members)
6. Design Pattern Used (if any): None
7. Why this design was used (short explanation for viva): Separates page rendering flow from JSON API flow for clarity in MVC.

1. Component Name: Thymeleaf Templates Folder (src/main/resources/templates)
2. Layer: View
3. Description: Placeholder folder for UI pages to be built in STEP 7.
4. Related Feature: All Features
5. Team Member Responsible: Shared (All Members)
6. Design Pattern Used (if any): None
7. Why this design was used (short explanation for viva): Provides a dedicated view layer required by MVC architecture.

1. Component Name: Pattern Package Structure (factory/prototype/singleton/builder)
2. Layer: Service
3. Description: Dedicated folders for creational patterns mapped to each team feature.
4. Related Feature: All Features
5. Team Member Responsible: Shared (All Members)
6. Design Pattern Used (if any): Factory, Prototype, Singleton, Builder
7. Why this design was used (short explanation for viva): Makes pattern ownership explicit and simplifies pattern demonstration during viva.

## STEP 2 - Model Classes (Entities)

1. Component Name: User
2. Layer: Model
3. Description: Stores login credentials, role, and profile linkage required for authentication and role-based flow.
4. Related Feature: Authentication System
5. Team Member Responsible: Harsha
6. Design Pattern Used (if any): Prototype (planned in STEP 6)
7. Why this design was used (short explanation for viva): Keeps authentication data centralized so login and authorization checks remain simple.

1. Component Name: UserRole
2. Layer: Model
3. Description: Enum defining fixed system roles ADMIN, DOCTOR, and PATIENT.
4. Related Feature: Authentication System
5. Team Member Responsible: Harsha
6. Design Pattern Used (if any): Prototype (planned in STEP 6)
7. Why this design was used (short explanation for viva): Prevents invalid role strings and makes role checks readable.

1. Component Name: Patient
2. Layer: Model
3. Description: Holds patient profile details used by appointments, medical records, and billing.
4. Related Feature: Appointment Booking, Medical Records, Billing and Payment
5. Team Member Responsible: Shared (Supports Vishnu, Teja, Deepak)
6. Design Pattern Used (if any): None
7. Why this design was used (short explanation for viva): Reuses a single patient record across modules and avoids duplicate data.

1. Component Name: Doctor
2. Layer: Model
3. Description: Holds doctor profile and specialization used in appointment booking and medical updates.
4. Related Feature: Appointment Booking, Medical Records
5. Team Member Responsible: Shared (Supports Vishnu, Teja)
6. Design Pattern Used (if any): None
7. Why this design was used (short explanation for viva): Keeps doctor data modular and separate from appointment transaction data.

1. Component Name: Appointment
2. Layer: Model
3. Description: Represents booking details between patient and doctor with date, time, type, and status.
4. Related Feature: Appointment Booking Module
5. Team Member Responsible: Vishnu
6. Design Pattern Used (if any): Factory (planned in STEP 6)
7. Why this design was used (short explanation for viva): Captures all booking details in one entity, keeping appointment operations cohesive.

1. Component Name: AppointmentType
2. Layer: Model
3. Description: Enum defining appointment categories used by factory-based object creation.
4. Related Feature: Appointment Booking Module
5. Team Member Responsible: Vishnu
6. Design Pattern Used (if any): Factory (planned in STEP 6)
7. Why this design was used (short explanation for viva): Supports extensibility by adding new appointment types without modifying core flow (OCP).

1. Component Name: AppointmentStatus
2. Layer: Model
3. Description: Enum defining lifecycle states for appointment tracking.
4. Related Feature: Appointment Booking Module
5. Team Member Responsible: Vishnu
6. Design Pattern Used (if any): None
7. Why this design was used (short explanation for viva): Standardizes booking status transitions and avoids invalid text values.

1. Component Name: MedicalRecord
2. Layer: Model
3. Description: Stores diagnosis, prescription, and notes linked to one appointment and responsible doctor.
4. Related Feature: Medical Record Management
5. Team Member Responsible: Teja
6. Design Pattern Used (if any): Singleton (planned in STEP 6)
7. Why this design was used (short explanation for viva): Separates clinical notes from appointment transaction data, improving clarity and SRP.

1. Component Name: Bill
2. Layer: Model
3. Description: Stores generated billing breakdown and total for a patient appointment.
4. Related Feature: Billing and Payment System
5. Team Member Responsible: Deepak
6. Design Pattern Used (if any): Builder (planned in STEP 6)
7. Why this design was used (short explanation for viva): Keeps all bill-related amounts together and prepares for builder-based bill construction.

1. Component Name: BillStatus
2. Layer: Model
3. Description: Enum for bill lifecycle states such as GENERATED, PAID, and PENDING.
4. Related Feature: Billing and Payment System
5. Team Member Responsible: Deepak
6. Design Pattern Used (if any): Builder (planned in STEP 6)
7. Why this design was used (short explanation for viva): Improves readability and validity of billing state management.

1. Component Name: Payment
2. Layer: Model
3. Description: Stores payment transaction data against one generated bill.
4. Related Feature: Billing and Payment System
5. Team Member Responsible: Deepak
6. Design Pattern Used (if any): Builder (planned in STEP 6)
7. Why this design was used (short explanation for viva): Decouples payment transaction details from bill generation details.

1. Component Name: PaymentStatus
2. Layer: Model
3. Description: Enum for payment result states such as SUCCESS, FAILED, and PENDING.
4. Related Feature: Billing and Payment System
5. Team Member Responsible: Deepak
6. Design Pattern Used (if any): None
7. Why this design was used (short explanation for viva): Keeps payment status values controlled and easy to validate.

## STEP 3 - Repository Layer

1. Component Name: UserRepository
2. Layer: Repository
3. Description: Provides user lookup by username for login validation and uniqueness check for registration.
4. Related Feature: Authentication System
5. Team Member Responsible: Harsha
6. Design Pattern Used (if any): Prototype (planned in STEP 6)
7. Why this design was used (short explanation for viva): Keeps authentication data access isolated from service logic (DIP).

1. Component Name: PatientRepository
2. Layer: Repository
3. Description: Provides CRUD operations for patient records shared across modules.
4. Related Feature: Appointment Booking, Medical Records, Billing and Payment
5. Team Member Responsible: Shared (Supports Vishnu, Teja, Deepak)
6. Design Pattern Used (if any): None
7. Why this design was used (short explanation for viva): Reuses one data source for patient details and avoids duplication.

1. Component Name: DoctorRepository
2. Layer: Repository
3. Description: Provides CRUD operations for doctor records used in booking and record updates.
4. Related Feature: Appointment Booking, Medical Records
5. Team Member Responsible: Shared (Supports Vishnu, Teja)
6. Design Pattern Used (if any): None
7. Why this design was used (short explanation for viva): Keeps doctor data retrieval simple and independent.

1. Component Name: AppointmentRepository
2. Layer: Repository
3. Description: Supports appointment persistence and filters by patient, doctor, and status.
4. Related Feature: Appointment Booking Module
5. Team Member Responsible: Vishnu
6. Design Pattern Used (if any): Factory (planned in STEP 6)
7. Why this design was used (short explanation for viva): Provides focused query methods matching booking use cases (ISP).

1. Component Name: MedicalRecordRepository
2. Layer: Repository
3. Description: Supports medical record retrieval by appointment and patient for doctor workflows.
4. Related Feature: Medical Record Management
5. Team Member Responsible: Teja
6. Design Pattern Used (if any): Singleton (planned in STEP 6)
7. Why this design was used (short explanation for viva): Exposes only required methods for clinical updates and lookup.

1. Component Name: BillRepository
2. Layer: Repository
3. Description: Persists generated bills and supports lookup by appointment and patient.
4. Related Feature: Billing and Payment System
5. Team Member Responsible: Deepak
6. Design Pattern Used (if any): Builder (planned in STEP 6)
7. Why this design was used (short explanation for viva): Keeps billing data access modular and ready for builder-based generation.

1. Component Name: PaymentRepository
2. Layer: Repository
3. Description: Persists payment transactions and supports lookup by bill.
4. Related Feature: Billing and Payment System
5. Team Member Responsible: Deepak
6. Design Pattern Used (if any): Builder (planned in STEP 6)
7. Why this design was used (short explanation for viva): Maintains separation between bill generation and payment transaction access.

## STEP 4 - Service Layer

1. Component Name: AuthenticationService and AuthenticationServiceImpl
2. Layer: Service
3. Description: Handles login, registration, and user retrieval operations.
4. Related Feature: Authentication System
5. Team Member Responsible: Harsha
6. Design Pattern Used (if any): Prototype (planned in STEP 6)
7. Why this design was used (short explanation for viva): Keeps authentication business rules out of controller classes (SRP, DIP).

1. Component Name: AppointmentService and AppointmentServiceImpl
2. Layer: Service
3. Description: Handles appointment booking, listing, and completion status updates.
4. Related Feature: Appointment Booking Module
5. Team Member Responsible: Vishnu
6. Design Pattern Used (if any): Factory (planned in STEP 6)
7. Why this design was used (short explanation for viva): Encapsulates booking logic in one place and keeps controllers thin.

1. Component Name: MedicalRecordService and MedicalRecordServiceImpl
2. Layer: Service
3. Description: Handles creation and update of medical records based on appointment context.
4. Related Feature: Medical Record Management
5. Team Member Responsible: Teja
6. Design Pattern Used (if any): Singleton (planned in STEP 6)
7. Why this design was used (short explanation for viva): Focused clinical logic in one service simplifies maintenance and explanation.

1. Component Name: BillingService and BillingServiceImpl
2. Layer: Service
3. Description: Generates bills from appointment context and fee components.
4. Related Feature: Billing and Payment System
5. Team Member Responsible: Deepak
6. Design Pattern Used (if any): Builder (planned in STEP 6)
7. Why this design was used (short explanation for viva): Centralizes billing calculations and supports future builder integration cleanly.

1. Component Name: PaymentService and PaymentServiceImpl
2. Layer: Service
3. Description: Handles payment recording and bill status transition to PAID.
4. Related Feature: Billing and Payment System
5. Team Member Responsible: Deepak
6. Design Pattern Used (if any): Builder (planned in STEP 6)
7. Why this design was used (short explanation for viva): Decouples payment execution from controller and enforces consistent payment flow.

## STEP 5 - Controller Layer

1. Component Name: Authentication DTOs (LoginRequest, RegisterRequest)
2. Layer: Controller
3. Description: Transfer login and registration data from UI/API to service layer.
4. Related Feature: Authentication System
5. Team Member Responsible: Harsha
6. Design Pattern Used (if any): Prototype (planned in STEP 6)
7. Why this design was used (short explanation for viva): Keeps controller method signatures clean and easy to validate.

1. Component Name: AuthRestController
2. Layer: Controller
3. Description: Exposes authentication REST APIs for login, register, logout, and session details.
4. Related Feature: Authentication System
5. Team Member Responsible: Harsha
6. Design Pattern Used (if any): Prototype (planned in STEP 6)
7. Why this design was used (short explanation for viva): Demonstrates REST-based authentication while keeping logic delegated to service.

1. Component Name: AuthViewController and HomeViewController
2. Layer: Controller
3. Description: Handles Thymeleaf view navigation for login, registration, logout, and dashboard.
4. Related Feature: Authentication System
5. Team Member Responsible: Harsha
6. Design Pattern Used (if any): Prototype (planned in STEP 6)
7. Why this design was used (short explanation for viva): Separates page rendering behavior from API behavior for MVC clarity.

1. Component Name: AppointmentRequest DTO
2. Layer: Controller
3. Description: Carries appointment booking form/API data to appointment service.
4. Related Feature: Appointment Booking Module
5. Team Member Responsible: Vishnu
6. Design Pattern Used (if any): Factory (planned in STEP 6)
7. Why this design was used (short explanation for viva): Makes request input explicit and easier to validate.

1. Component Name: AppointmentRestController
2. Layer: Controller
3. Description: Exposes APIs for booking, listing, and completing appointments.
4. Related Feature: Appointment Booking Module
5. Team Member Responsible: Vishnu
6. Design Pattern Used (if any): Factory (planned in STEP 6)
7. Why this design was used (short explanation for viva): Provides clean endpoint boundaries while keeping business logic in services.

1. Component Name: AppointmentViewController
2. Layer: Controller
3. Description: Handles Thymeleaf booking form and appointment list views.
4. Related Feature: Appointment Booking Module
5. Team Member Responsible: Vishnu
6. Design Pattern Used (if any): Factory (planned in STEP 6)
7. Why this design was used (short explanation for viva): Supports a functional UI flow for live booking demonstration.

1. Component Name: MedicalRecordRequest DTO
2. Layer: Controller
3. Description: Carries diagnosis, prescription, and notes data for record updates.
4. Related Feature: Medical Record Management
5. Team Member Responsible: Teja
6. Design Pattern Used (if any): Singleton (planned in STEP 6)
7. Why this design was used (short explanation for viva): Keeps medical update payload clearly defined and decoupled from entities.

1. Component Name: MedicalRecordRestController
2. Layer: Controller
3. Description: Exposes APIs to create/update records and fetch records by patient/appointment.
4. Related Feature: Medical Record Management
5. Team Member Responsible: Teja
6. Design Pattern Used (if any): Singleton (planned in STEP 6)
7. Why this design was used (short explanation for viva): Makes clinical operations API-friendly with minimal endpoint complexity.

1. Component Name: MedicalRecordViewController
2. Layer: Controller
3. Description: Handles Thymeleaf screens for updating and viewing medical records.
4. Related Feature: Medical Record Management
5. Team Member Responsible: Teja
6. Design Pattern Used (if any): Singleton (planned in STEP 6)
7. Why this design was used (short explanation for viva): Enables a doctor-focused UI flow that is easy to demonstrate.

1. Component Name: Billing DTOs (BillRequest, PaymentRequest)
2. Layer: Controller
3. Description: Carries bill generation and payment form/API input values.
4. Related Feature: Billing and Payment System
5. Team Member Responsible: Deepak
6. Design Pattern Used (if any): Builder (planned in STEP 6)
7. Why this design was used (short explanation for viva): Keeps billing and payment inputs structured and controller code readable.

1. Component Name: BillingRestController and PaymentRestController
2. Layer: Controller
3. Description: Exposes APIs to generate bills, retrieve bills, create payments, and fetch payment status.
4. Related Feature: Billing and Payment System
5. Team Member Responsible: Deepak
6. Design Pattern Used (if any): Builder (planned in STEP 6)
7. Why this design was used (short explanation for viva): Splits billing and payment API responsibilities for better modularity (ISP).

1. Component Name: BillingViewController
2. Layer: Controller
3. Description: Handles Thymeleaf pages for bill generation, payment processing, and payment history.
4. Related Feature: Billing and Payment System
5. Team Member Responsible: Deepak
6. Design Pattern Used (if any): Builder (planned in STEP 6)
7. Why this design was used (short explanation for viva): Provides complete end-user billing demo flow with minimal pages.

## STEP 6 - Design Pattern Implementation

1. Component Name: UserPrototype, DefaultUserPrototype, UserPrototypeRegistry
2. Layer: Service
3. Description: Prototype-based cloning utilities for creating authentication users from a source object.
4. Related Feature: Authentication System
5. Team Member Responsible: Harsha
6. Design Pattern Used (if any): Prototype
7. Why this design was used (short explanation for viva): Cloning keeps user object creation reusable and demonstrates Prototype clearly in login/register flow.

1. Component Name: AuthenticationServiceImpl (Pattern Integration)
2. Layer: Service
3. Description: Uses UserPrototypeRegistry to clone user input before persistence.
4. Related Feature: Authentication System
5. Team Member Responsible: Harsha
6. Design Pattern Used (if any): Prototype
7. Why this design was used (short explanation for viva): Shows real pattern usage instead of standalone demo-only code.

1. Component Name: AppointmentFactory, DefaultAppointmentFactory
2. Layer: Service
3. Description: Factory classes that centralize appointment object creation based on booking inputs.
4. Related Feature: Appointment Booking Module
5. Team Member Responsible: Vishnu
6. Design Pattern Used (if any): Factory
7. Why this design was used (short explanation for viva): Decouples appointment instantiation from service logic and supports extensibility (OCP).

1. Component Name: AppointmentServiceImpl (Pattern Integration)
2. Layer: Service
3. Description: Uses AppointmentFactory to create new appointments instead of direct constructor usage.
4. Related Feature: Appointment Booking Module
5. Team Member Responsible: Vishnu
6. Design Pattern Used (if any): Factory
7. Why this design was used (short explanation for viva): Keeps booking workflow focused on process while factory handles object creation.

1. Component Name: MedicalRecordAccessManager
2. Layer: Service
3. Description: Explicit singleton manager that tracks and centralizes medical record access calls.
4. Related Feature: Medical Record Management
5. Team Member Responsible: Teja
6. Design Pattern Used (if any): Singleton
7. Why this design was used (short explanation for viva): Guarantees one shared access manager instance across application runtime.

1. Component Name: MedicalRecordServiceImpl (Pattern Integration)
2. Layer: Service
3. Description: Uses the singleton access manager before processing medical record updates.
4. Related Feature: Medical Record Management
5. Team Member Responsible: Teja
6. Design Pattern Used (if any): Singleton
7. Why this design was used (short explanation for viva): Demonstrates centralized control point for record access behavior.

1. Component Name: BillBuilder
2. Layer: Service
3. Description: Builder class to construct bill objects with fee components and computed totals.
4. Related Feature: Billing and Payment System
5. Team Member Responsible: Deepak
6. Design Pattern Used (if any): Builder
7. Why this design was used (short explanation for viva): Simplifies creation of complex bill objects with readable chained methods.

1. Component Name: BillingServiceImpl (Pattern Integration)
2. Layer: Service
3. Description: Uses BillBuilder to generate bill entities from appointment and fee inputs.
4. Related Feature: Billing and Payment System
5. Team Member Responsible: Deepak
6. Design Pattern Used (if any): Builder
7. Why this design was used (short explanation for viva): Keeps bill generation logic maintainable and easy to extend.

## STEP 7 - Frontend (Thymeleaf Pages)

1. Component Name: login.html and register.html
2. Layer: View
3. Description: Provides login and registration pages for authentication entry flow.
4. Related Feature: Authentication System
5. Team Member Responsible: Harsha
6. Design Pattern Used (if any): Prototype (indirect via service)
7. Why this design was used (short explanation for viva): Keeps authentication UI simple and directly mapped to controller actions.

1. Component Name: dashboard.html
2. Layer: View
3. Description: Central navigation page for triggering all core module flows.
4. Related Feature: All Features
5. Team Member Responsible: Shared (All Members)
6. Design Pattern Used (if any): None
7. Why this design was used (short explanation for viva): Simplifies viva demo by giving one starting point for all required actions.

1. Component Name: appointment-book.html and appointment-list.html
2. Layer: View
3. Description: Supports appointment creation and list visualization for booking workflow.
4. Related Feature: Appointment Booking Module
5. Team Member Responsible: Vishnu
6. Design Pattern Used (if any): Factory (indirect via service)
7. Why this design was used (short explanation for viva): Enables end-to-end patient booking demonstration from UI.

1. Component Name: medical-record-update.html and medical-record-list.html
2. Layer: View
3. Description: Supports doctor-side record update and patient record listing.
4. Related Feature: Medical Record Management
5. Team Member Responsible: Teja
6. Design Pattern Used (if any): Singleton (indirect via service)
7. Why this design was used (short explanation for viva): Keeps clinical data update and review pages straightforward and independent.

1. Component Name: bill-generate.html, payment-form.html, payment-history.html
2. Layer: View
3. Description: Supports admin billing workflow: generate bill, submit payment, and view payment history.
4. Related Feature: Billing and Payment System
5. Team Member Responsible: Deepak
6. Design Pattern Used (if any): Builder (indirect via service)
7. Why this design was used (short explanation for viva): Completes the billing and payment lifecycle in a minimal UI flow.

1. Component Name: style.css
2. Layer: View
3. Description: Shared stylesheet for consistent form, table, alert, and navigation styling across pages.
4. Related Feature: All Features
5. Team Member Responsible: Shared (All Members)
6. Design Pattern Used (if any): None
7. Why this design was used (short explanation for viva): Keeps UI consistent and readable without adding frontend complexity.

## STEP 8 - Database Configuration

1. Component Name: application.properties
2. Layer: Repository
3. Description: Configures MySQL datasource, JPA behavior, SQL initialization, and application port.
4. Related Feature: All Features
5. Team Member Responsible: Shared (All Members)
6. Design Pattern Used (if any): None
7. Why this design was used (short explanation for viva): Centralized database settings make environment setup repeatable and easy to explain.

1. Component Name: data.sql
2. Layer: Repository
3. Description: Seeds demo users, patient, doctor, and appointments required for end-to-end demonstration.
4. Related Feature: Authentication, Appointment Booking, Medical Records, Billing and Payment
5. Team Member Responsible: Shared (All Members)
6. Design Pattern Used (if any): None
7. Why this design was used (short explanation for viva): Preloaded data ensures stable demo flow without manual setup during viva.

## STEP 9 - Role-Based Access Control (RBAC) using Session (No Spring Security)

1. Component Name: SessionRoleUtil
2. Layer: Config/Controller Support
3. Description: Central helper for session-based authentication checks and role checks (PATIENT / DOCTOR / ADMIN).
4. Related Feature: Role-Based Access Control (RBAC)
5. Team Member Responsible: Shared (All Members)
6. Role restrictions applied: Enforces allowed roles consistently across controllers.
7. Explanation (viva): RBAC prevents unauthorized operations (e.g., patient updating records). We store logged-in user metadata in HTTP session and verify role before executing controller logic.

1. Component Name: access-denied.html
2. Layer: View
3. Description: Displays a clear “Access Denied” message when a user attempts to open an unauthorized page.
4. Related Feature: Role-Based Access Control (RBAC)
5. Team Member Responsible: Shared (All Members)
6. Role restrictions applied: Used as the common redirect/response view for unauthorized access.
7. Explanation (viva): UI buttons can be hidden, but backend checks are mandatory. This page is the user-facing result when backend denies access.

1. Component Name: AppointmentViewController, AppointmentRestController
2. Layer: Controller (View + API)
3. Description: Enforces that only PATIENT can book appointments (for self) and only DOCTOR can view/complete doctor-side appointment lists.
4. Related Feature: Appointment Booking Module + RBAC
5. Team Member Responsible: Vishnu (module) + Shared (RBAC)
6. Role restrictions applied:
	- PATIENT: book appointment, view own appointments
	- DOCTOR: view own appointments, mark completed
	- ADMIN: denied
7. Explanation (viva): Controller validates session role and uses linkedPatientId/linkedDoctorId to scope data to the current user.

1. Component Name: MedicalRecordViewController, MedicalRecordRestController
2. Layer: Controller (View + API)
3. Description: Enforces DOCTOR-only record updates and PATIENT-only self record viewing.
4. Related Feature: Medical Record Management + RBAC
5. Team Member Responsible: Teja (module) + Shared (RBAC)
6. Role restrictions applied:
	- DOCTOR: update records (only for own appointments), view records for own patients
	- PATIENT: view own medical records
	- ADMIN: denied
7. Explanation (viva): Backend checks appointment ownership before allowing medical record creation/update.

1. Component Name: BillingViewController, BillingRestController, PaymentRestController
2. Layer: Controller (View + API)
3. Description: Enforces ADMIN-only bill generation and PATIENT-only payment.
4. Related Feature: Billing and Payment System + RBAC
5. Team Member Responsible: Deepak (module) + Shared (RBAC)
6. Role restrictions applied:
	- ADMIN: generate bill, manage users, view reports
	- PATIENT: pay bill, view own payments
	- DOCTOR: denied
7. Explanation (viva): Prevents users from paying/generating bills for others by validating bill ownership using the linkedPatientId.

## STEP 10 - Additional Enhancements

1. Component Name: NotificationEventManager, NotificationListener, EmailNotificationListener, SmsNotificationListener
2. Layer: Service (Cross-cutting)
3. Description: A fully decoupled notification system that dispatches simulated Email/SMS alerts upon appointment success.
4. Related Feature: Notification System
5. Team Member Responsible: Vishnu
6. Design Pattern Used (if any): Observer Pattern
7. Why this design was used (short explanation for viva): Adheres to the Open/Closed Principle (OCP). We can add new notification types (like Push notifications) without modifying `AppointmentServiceImpl`.

1. Component Name: DoctorSearchContext, DoctorSearchStrategy, SearchByNameStrategy, SearchBySpecializationStrategy
2. Layer: Service (Strategy context)
3. Description: Abstraction layers to filter doctor listings based on user search criteria (name vs specialization).
4. Related Feature: Search Doctor System
5. Team Member Responsible: Teja
6. Design Pattern Used (if any): Strategy Pattern
7. Why this design was used (short explanation for viva): Adheres to the Single Responsibility Principle (SRP) by moving complex search filtering out of `AppointmentViewController` into dedicated, interchangeable strategy classes.
