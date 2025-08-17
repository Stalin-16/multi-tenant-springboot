# multi-tenant-springboot
An Test Application with multiple tenant access the same server with isolated data

Multi-Tenant Resource Management System

=>Overview

This project is a multi-tenant resource management system built with Spring Boot, Hibernate, and JWT-based security. It supports schema-per-tenant isolation, ensuring that each tenant (organization) has its own independent set of users, resources, and audit logs.

The system provides role-based access control (RBAC) with ADMIN, MANAGER, and EMPLOYEE roles, enabling fine-grained authorization within each tenant. All user actions are logged for auditing, and strict tenant isolation is enforced across all layers.

=> Key Features
* Multi-Tenancy

Schema-per-tenant approach using Hibernate’s dynamic schema switching.

Each tenant is uniquely identified by a tenantId passed in the request header.

Data is fully isolated across tenants.

* Authentication & Authorization

JWT-based authentication with tenant-aware claims.

Roles and permissions:

SUPER_ADMIN  allows to create tenant 

ADMIN: Manage users & resources within the tenant.

MANAGER: Manage resources only.

EMPLOYEE: View resources only.

* Entities & Relationships

Tenant → Manages isolated schema for each organization.

User → Linked to a tenant, with unique username per tenant.

Resource → Belongs to a tenant, owned by a user.

AuditLog → Tracks all create, update, and delete actions.

* APIs
Tenant Management (Super Admin Only)

POST /tenants → Create a new tenant.

DELETE /tenants/{id} → Remove a tenant (cascade delete all data).

Authentication

POST /auth/login → Generate tenant-aware JWT token.

User Management (Admin Only)

POST /users → Create a new user in the tenant.

DELETE /users/{id} → Soft-delete a user.

Resource Management

Admin/Manager:

POST /resources → Create a resource.

PUT /resources/{id} → Update a resource.

DELETE /resources/{id} → Soft-delete a resource.

Employee:

GET /resources → List all resources.

GET /resources/{id} → View resource details.

Audit Logs (Admin Only)

GET /audit-logs → Retrieve tenant-specific audit logs.

=> Business Rules & Constraints

> Tenant isolation strictly enforced.

> Maximum 10 resources per user.

> Maximum 50 users and 500 resources per tenant.

> Every create, update, and delete action is logged in AuditLog.

 => Advanced Features

Dynamic Schema Switching → Hibernate automatically switches tenant schema based on tenantId.

Soft Deletes → Users and resources are soft deleted instead of permanent removal.

Search & Filtering → Resource search with filters (name, ownerId) and pagination.

Performance Optimization → Indexed queries, batch inserts, and tenant-specific optimizations.

=> Tech Stack

Backend: Spring Boot, Hibernate ORM

Database: MySQL/PostgreSQL (schema-per-tenant)

Authentication: JWT (JSON Web Token)

Logging & Auditing: Custom AuditLog entity

Build Tool: Maven

=> Example Flow

Super Admin creates a new tenant (/tenants).

Admin of that tenant creates users (/users).

Managers create and manage resources (/resources).

Employees can view resources only.

All actions are logged in AuditLog.
