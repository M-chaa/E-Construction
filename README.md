# E-Construction Building Permit Backend

Spring Boot 3 backend for managing the nominal building permit application workflow:

1. Citizen registers and logs in.
2. Citizen creates an application.
3. Citizen uploads required documents.
4. Technical service validates the application.
5. General secretary approves the application.
6. General secretary generates a report.
7. Citizen downloads the generated report.

## Stack

- Java 21
- Spring Boot 3.x
- Spring Data JPA
- Spring Security with JWT
- PostgreSQL
- Bean Validation
- MapStruct
- Lombok
- Springdoc OpenAPI
- JasperReports dependency included for later report templates

## Configuration

Update `src/main/resources/application.properties` with your PostgreSQL credentials:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/econstruction
spring.datasource.username=postgres
spring.datasource.password=admin
```

Create the local PostgreSQL database once:

```powershell
& 'C:\Program Files\PostgreSQL\18\bin\createdb.exe' -h localhost -p 5432 -U postgres econstruction
```

Then start the application from IntelliJ or with Maven:

```powershell
mvn spring-boot:run
```

## Swagger / Test API

After starting the backend, open Swagger UI to test the REST endpoints:

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON is also available at:

```text
http://localhost:8080/v3/api-docs
```

## Frontend React

The React 19 frontend is in `frontend/`.

Open the project with Visual Studio Code:

```powershell
code .
```

Start the Spring Boot backend first on port `8080`, then start the frontend:

```powershell
cd frontend
npm install
npm run dev
```

The React app is available at:

```text
http://localhost:5173
```

During development, Vite proxies `/api` requests to `http://localhost:8080`, so Axios can call the backend with the base URL `/api`.

## Main Endpoints

- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/applications`
- `GET /api/applications`
- `GET /api/applications/{id}`
- `PUT /api/applications/{id}`
- `DELETE /api/applications/{id}`
- `POST /api/applications/{id}/documents`
- `GET /api/applications/{id}/documents`
- `DELETE /api/documents/{id}`
- `GET /api/technical/applications`
- `PUT /api/technical/applications/{id}/validate`
- `GET /api/secretary/applications`
- `PUT /api/secretary/applications/{id}/approve`
- `POST /api/secretary/applications/{id}/generate-report`
- `GET /api/applications/{id}/report/download`

## Notes

Citizen registration is implemented through the public auth API. Technical service and general secretary users can be inserted by an administrator or database seed using the `TechnicalService` and `GeneralSecretary` joined inheritance tables.

Because the requested API does not include a separate submit endpoint, an application moves from `DRAFT` to `SUBMITTED` automatically when all required document types are uploaded: `ID_CARD`, `LAND_TITLE`, `ARCHITECTURAL_PLAN`, and `AUTHORIZATION`.
