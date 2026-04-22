# Smart Campus NetBeans JAX-RS API

This is a JAX-RS coursework project structured as a **NetBeans Maven Web Application**.

## What was changed from your current code
- converted the project to **WAR packaging** for NetBeans web application use
- changed from **Jakarta + Grizzly executable JAR** to **JAX-RS / Jersey servlet deployment**
- moved code into proper `src/main/java` and `src/main/webapp` folders
- used `javax.ws.rs` imports for better compatibility with common NetBeans Java EE web app setup
- kept everything in memory using `ConcurrentHashMap`, `ArrayList`, and synchronized reading lists
- included discovery endpoint, room management, sensor management, sub-resource locator, exception mappers, and request/response logging

## Endpoints
- `GET /api/v1`
- `GET /api/v1/rooms`
- `POST /api/v1/rooms`
- `GET /api/v1/rooms/{roomId}`
- `DELETE /api/v1/rooms/{roomId}`
- `GET /api/v1/sensors`
- `POST /api/v1/sensors`
- `GET /api/v1/sensors/{sensorId}`
- `GET /api/v1/sensors/{sensorId}/readings`
- `POST /api/v1/sensors/{sensorId}/readings`

## How to open in NetBeans
1. Open NetBeans.
2. Choose **File > Open Project**.
3. Select this folder.
4. NetBeans should recognise it as a Maven Web Application.
5. Clean and build the project.
6. Run it on Tomcat, GlassFish, or Payara.

## Sample curl commands
```bash
curl http://localhost:8080/smart-campus-netbeans/api/v1

curl -X GET http://localhost:8080/smart-campus-netbeans/api/v1/rooms

curl -X POST http://localhost:8080/smart-campus-netbeans/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{"id":"ENG-201","name":"Engineering Studio","capacity":40}'

curl -X POST http://localhost:8080/smart-campus-netbeans/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id":"CO2-900","type":"CO2","status":"ACTIVE","currentValue":420.0,"roomId":"ENG-201"}'

curl "http://localhost:8080/smart-campus-netbeans/api/v1/sensors?type=CO2"

curl -X POST http://localhost:8080/smart-campus-netbeans/api/v1/sensors/CO2-900/readings \
  -H "Content-Type: application/json" \
  -d '{"value":515.4}'
```
