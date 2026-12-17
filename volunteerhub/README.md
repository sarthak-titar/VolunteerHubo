# VolunteerHub – Mini Project

Volunteers browse community events and sign up; the admin manages the events.

## Tech stack
Spring Boot 3 (Maven) · Thymeleaf · MySQL + Spring Data JPA · Spring Security + JWT

## How to run
1. Install Java 17+, Maven and MySQL. Start MySQL.
2. Edit `src/main/resources/application.properties` → set your MySQL username/password.
   (The database `volunteerhub` and all tables are created automatically.)
3. Run `mvn spring-boot:run` and open http://localhost:8080

## Project workflow map
Start the app and open [http://localhost:8080/workflow.html](http://localhost:8080/workflow.html) for an animated, interactive map of startup, authentication, user/admin journeys, and the data model. Select a file chip in the diagram to jump to its source on GitHub.

Ready-made accounts: **Admin** `admin@volunteerhub.com` / `admin123`. Users: use *Sign up*.

## Database (4 tables)
```
Category 1 ──< Event 1 ──< Registration >── 1 User
```
- `users` (id, name, email, password, role)
- `category` (id, name)
- `event` (id, title, description, location, eventDate, maxVolunteers, category_id)
- `registration` (id, user_id, event_id, registeredOn) – unique (user_id, event_id)

One-to-many: Category→Event, Event→Registration, User→Registration.

## Business rules (UserController.register)
1. A user cannot register twice for the same event (no duplicates).
2. An event cannot take more volunteers than `maxVolunteers` (slot limit).

## Requirements checklist
| Requirement | Where |
|---|---|
| Sign up / login / logout | `AuthController`, `SecurityConfig` (logout) |
| 2 roles (Admin, User) | `User.role`, `/admin/**` allowed only for ADMIN |
| Admin add / edit / delete / list | `AdminController` + `templates/admin/` |
| User view + search | `UserController.list` (search by title/location) |
| User performs main action | `UserController.register` (volunteer for event) |
| User sees own records | `/my-registrations` (+ cancel) |

## How JWT works (explain this to faculty)
1. Login → server checks the BCrypt password → `JwtUtil.generate()` creates a signed token (email + role, expires in 1 hour).
2. Token is saved in an **HttpOnly cookie** named `jwt`.
3. On every request `JwtFilter` reads the cookie, verifies the signature, and tells Spring Security who the user is and their role.
4. `SecurityConfig` decides access: `/login`, `/signup` public; `/admin/**` only ADMIN; everything else needs login.
5. Logout deletes the cookie.

## Suggested work split (5 members)
1. **Models + repositories** (4 entities, relationships, DB)
2. **Security** (`JwtUtil`, `JwtFilter`, `SecurityConfig`)
3. **Auth** (`AuthController`, login & signup pages)
4. **Admin module** (`AdminController`, admin pages)
5. **User module** (`UserController`, events / my-registrations pages, business rules)
