# Leave & Timesheet Portal (Spring Boot + React + Oracle + Keycloak)

## Run (local)
### 1) Infra
```bash
docker compose up -d
```

Keycloak: http://localhost:8080 (admin/admin)  
Oracle (Docker): localhost:1522 / FREEPDB1 (ltp_user/ltp_pass)

### 2) Backend
```bash
cd backend
mvn spring-boot:run
```
Backend: http://localhost:8082  
Swagger: http://localhost:8082/swagger-ui.html

### 3) Frontend
```bash
cd frontend
npm install
npm run dev
```
Frontend: http://localhost:5174

## Keycloak users (already imported)
- employee1 / password (EMPLOYEE)
- manager1 / password  (MANAGER)
- hr1 / password       (HR)

## Demo flow
- employee1 submits leave + timesheet
- manager1 approves/rejects pending items
- hr1 can view all leaves
