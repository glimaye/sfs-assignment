# SFS Template (Maven)

This project is a starter backend implementing the assessment instructions.

Key features included:
- Maven-based Spring Boot project (Java 17).
- Entities: Employee, Group, Device, TimeLog.
- Plants loaded from application.properties (sfs.plants).
- SSE proxy endpoint for devices at: GET /api/devices/{deviceId}/events
- Basic login/logout time logging and endpoints for assignments.
- Unit test example included for GroupService.
- Helm chart under /helm.

Run:
  mvn spring-boot:run

H2 Console:
  http://localhost:8080/h2-console (JDBC URL: jdbc:h2:mem:testdb)
