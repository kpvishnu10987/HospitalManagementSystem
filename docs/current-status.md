# Current Status (April 2026)

## What is working

- Spring Boot MVC + Thymeleaf + MySQL + JPA project builds and runs.
- Modules implemented:
  - Authentication (session-based)
  - Appointment booking
  - Medical record management
  - Billing and payment
- Required design patterns remain integrated (Prototype/Factory/Singleton/Builder).

## What was removed

- Demo Flow feature was removed completely (controller, template, checklist, and dashboard button).

## Role-Based Access Control (RBAC) — Session Based (No Spring Security)

### Roles
- PATIENT
- DOCTOR
- ADMIN

### Where RBAC is enforced
- Backend (mandatory): Controller-level checks before executing logic.
- UI (supporting): Thymeleaf hides buttons/links that the current role must not use.

### Session attributes used
- loggedInUserId
- loggedInUsername
- loggedInUserRole
- loggedInFullName
- loggedInLinkedPatientId
- loggedInLinkedDoctorId

### Link creation behavior
- PATIENT and DOCTOR accounts are automatically linked to a real Patient/Doctor row if one is missing.
- Public registration no longer depends on the user knowing an internal database ID.
- Existing accounts are repaired at application startup if their linked master record is missing.

### Access rules implemented

PATIENT:
- Allowed:
  - Book appointment (for self)
  - View own medical records
  - Pay bill (for own bills)
- Denied:
  - Update medical records
  - Generate bill
  - Manage users / view reports

DOCTOR:
- Allowed:
  - View own appointments
  - Update medical records (only for appointments assigned to the doctor)
  - View records for own patients
- Denied:
  - Book appointment
  - Generate bill
  - Manage users / view reports

ADMIN:
- Allowed:
  - Generate bill
  - Manage users
  - View reports
- Denied:
  - Book appointment
  - Update medical records

### Why RBAC matters (viva points)
- Prevents unauthorized actions (patient changing diagnosis, doctor generating bills, etc.).
- Protects sensitive healthcare data (records + payments).
- Ensures correctness and separation of responsibilities.

## How to create users correctly (important)

- Public / normal registration creates a PATIENT user only.
- PATIENT registration auto-creates a Patient record if needed.
- DOCTOR registration auto-creates a Doctor record if needed (ADMIN-only).
- To create a DOCTOR or ADMIN user:
  1. Login as admin: admin / admin123
  2. Open /register
  3. Select role DOCTOR or ADMIN and provide linkedDoctorId / linkedPatientId as required.

If a PATIENT or DOCTOR account is not linked (linkedPatientId/linkedDoctorId is NULL), dashboard actions that require linkage are hidden and access will be denied at controller level.

## How the first ADMIN exists (bootstrap)

- This academic project uses a standard bootstrap approach:
  - Seeded admin in data.sql (admin/admin123)
  - Plus a startup bootstrap runner that creates a default admin if the database has no ADMIN user.

## What is intentionally not included

- Spring Security (explicitly not used by requirement).
- Advanced authorization framework, filters/interceptors, or JWT.
- Auto-creation of Patient/Doctor entities during registration (kept minimal for academic clarity).
