# Smart Campus — Sensor & Room Management API

RESTful web service implemented using JAX-RS (Jersey 2.32) and Java 8 within the scope of 5COSC022W Client-Server Architectures module of University of Westminster. The API is designed to provide a scalable way to interact with campus rooms and IoT sensors by applying REST principles with versioning, correct usage of HTTP verbs, error handling, and logging of requests and responses.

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

## Technology Stack:
- Java 8
- JAX-RS via Jersey 2.32 (Servlet container)
- Jackson (JSON serialisation)
- Maven (build tool)
- In-memory storage using ConcurrentHashMap and Collections.synchronizedList

## Key Design Decisions:
- The system stores all data in-memory through thread-safe data structures (ConcurrentHashMap) – there’s no need for a database.
- Responses are always returned in application/json format.
- Exception mappers prevent the exposure of any stack trace in plain text.
- Logging is performed by one single JAX-RS filter for both requests and responses.
- Sample data (2 rooms, 2 sensors) is pre-loaded on startup.

```
SmartCampus-NetBeans-JAXRS/
├── pom.xml
└── src/main/java/com/coursework/smartcampus/
    ├── config/
    │   └── SmartCampusApplication.java       # @ApplicationPath("/api/v1")
    ├── model/
    │   ├── Room.java
    │   ├── Sensor.java
    │   ├── SensorReading.java
    │   └── ApiError.java
    ├── store/
    │   └── CampusMemoryStore.java            # Global in-memory data store
    ├── resource/
    │   ├── RootDiscoveryResource.java        # GET /api/v1
    │   ├── RoomCollectionResource.java       # /api/v1/rooms
    │   ├── SensorCatalogResource.java        # /api/v1/sensors
    │   └── SensorReadingHistoryResource.java # Sub-resource for readings
    ├── exception/
    │   ├── RoomDeletionBlockedException.java + Mapper  → 409 Conflict
    │   ├── LinkedRoomMissingException.java  + Mapper  → 422 Unprocessable Entity
    │   ├── SensorStateException.java        + Mapper  → 403 Forbidden
    │   └── GenericFailureMapper.java                  → 500 Internal Server Error
    └── filter/
        └── ApiTrafficFilter.java             # Logs all requests and responses
```
## Prerequisites
| Tool                                          |  Minimum Version| 
|-----------------------------------------------|-----------------|
| Java JDK                                      |        8        | 
| Apache Maven                                  |       3.6+      | 
| Apache Tomcat (or any Servlet 3.1+ container) | 9.x recommended | 

## How to Build and Run

Step 1 — Clone the repository
git clone https:[//github.com/<your-username>/SmartCampus-NetBeans-JAXRS.git](https://github.com/harishprashanna/Smart-Campus-API.git)
cd SmartCampus-NetBeans-JAXRS

Step 2 — Build the WAR file
mvn clean package

The build output will be located at:
target/smart-campus-netbeans-1.0-SNAPSHOT.war

Step 3 — Deploy to Tomcat

1.Copy the WAR file into your Tomcat webapps directory:
cp target/smart-campus-netbeans-1.0-SNAPSHOT.war /path/to/tomcat/webapps/SmartCampus.war

Start Tomcat:
/path/to/tomcat/bin/startup.bat  

Step 4 — Verify the server is running
Open your browser or run: curl http://localhost:8080/SmartCampus/api/v1

## Sample curl Commands
```bash
curl -X GET http://localhost:8080/SmartCampus/api/v1 \
  -H "Accept: application/json"
```
**Expected response (200 OK)**

```json
{
  "name": "Smart Campus Sensor and Room Management API",
  "version": "v1",
  "adminContact": "smartcampus-admin@westminster.ac.uk",
  "collections": {
    "rooms": "/api/v1/rooms",
    "sensors": "/api/v1/sensors"
  },
  "links": {
    "self": "/api/v1"
  }
}
```

markdown### 2. Create a new Room

```bash
curl -X POST http://localhost:8080/SmartCampus/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{
    "id": "ENG-205",
    "name": "Engineering Seminar Room",
    "capacity": 40
  }'
```

**Expected response (201 Created):**
```json
{
  "id": "ENG-205",
  "name": "Engineering Seminar Room",
  "capacity": 40,
  "sensorIds": []
}
```

---

### 3. Register a Sensor linked to an existing Room

```bash
curl -X POST http://localhost:8080/SmartCampus/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{
    "id": "OCC-003",
    "type": "Occupancy",
    "status": "ACTIVE",
    "currentValue": 0.0,
    "roomId": "ENG-205"
  }'
```

**Expected response (201 Created):**
```json
{
  "id": "OCC-003",
  "type": "Occupancy",
  "status": "ACTIVE",
  "currentValue": 0.0,
  "roomId": "ENG-205"
}
```

---

### 4. Get all CO2 sensors using the type filter

```bash
curl -X GET "http://localhost:8080/SmartCampus/api/v1/sensors?type=CO2" \
  -H "Accept: application/json"
```

**Expected response (200 OK):**
```json
[
  {
    "id": "CO2-001",
    "type": "CO2",
    "status": "ACTIVE",
    "currentValue": 410.0,
    "roomId": "LIB-301"
  }
]
```

---

### 5. Post a new reading for a sensor

```bash
curl -X POST http://localhost:8080/SmartCampus/api/v1/sensors/CO2-001/readings \
  -H "Content-Type: application/json" \
  -d '{
    "value": 425.5
  }'
```

**Expected response (201 Created):**
```json
{
  "id": "a3f9b21c-...",
  "timestamp": 1714000000000,
  "value": 425.5
}
```

---

### 6. Attempt to delete a Room that still has Sensors (409 error demo)

```bash
curl -X DELETE http://localhost:8080/SmartCampus/api/v1/rooms/LIB-301 \
  -H "Accept: application/json"
```

**Expected response (409 Conflict):**
```json
{
  "status": 409,
  "error": "Conflict",
  "message": "Room 'LIB-301' cannot be deleted because sensors are still assigned to it."
}
```

---

### 7. Attempt to add a reading to a MAINTENANCE sensor (403 error demo)

```bash
curl -X POST http://localhost:8080/SmartCampus/api/v1/sensors/TEMP-002/readings \
  -H "Content-Type: application/json" \
  -d '{"value": 22.0}'
```

**Expected response (403 Forbidden):**
```json
{
  "status": 403,
  "error": "Forbidden",
  "message": "Sensor 'TEMP-002' is in MAINTENANCE mode and cannot accept new readings."
}
```

---

### 8. Attempt to register a sensor with a non-existent roomId (422 error demo)

```bash
curl -X POST http://localhost:8080/SmartCampus/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{
    "id": "TEMP-999",
    "type": "Temperature",
    "roomId": "DOES-NOT-EXIST"
  }'
```

**Expected response (422 Unprocessable Entity):**
```json
{
  "status": 422,
  "error": "Unprocessable Entity",
  "message": "The provided roomId 'DOES-NOT-EXIST' does not exist."
}
```

---

## Error Handling Strategy

All errors are returned as structured JSON using custom `ExceptionMapper` implementations — raw Java stack traces are never exposed.

| Exception | HTTP Status | Scenario |
|-----------|-------------|----------|
| `RoomDeletionBlockedException` | 409 Conflict | Deleting a room that still has sensors |
| `LinkedRoomMissingException` | 422 Unprocessable Entity | Creating a sensor with a non-existent `roomId` |
| `SensorStateException` | 403 Forbidden | Posting a reading to a sensor in MAINTENANCE |
| `Throwable` (catch-all) | 500 Internal Server Error | Any unexpected runtime exception |

All error bodies follow this consistent schema:

```json
{
  "status": 409,
  "error": "Conflict",
  "message": "Human-readable explanation of the error."
}
```


## Report — Answers to Coursework Questions

### Part 1 — Service Architecture & Setup

**Q1: Explain the default lifecycle of a JAX-RS Resource class. Is a new instance instantiated for every incoming request, or does the runtime treat it as a singleton? Elaborate on how this architectural decision affects how you manage and synchronize your in-memory data structures (maps/lists) to prevent data loss or race conditions.**

The instances for the resources will be instantiated on a per-request basis by default. Hence, a new instance will be created each time the request is made for the resource class instead of using the same singleton object again. This method is ideal because specific information for the request will not need to be stored within the resource object.

In my design, the resource objects, such as RoomResource, SensorResource, and ReadingResource, are lightweight and serve as controllers in my program. Data management has been done in such a way that a separate module manages the data in shared memory. For this reason, I have chosen to keep the variables static within the CampusMemoryStore class rather than instance variables of the resource classes.

Thread safety issues should also be taken into account. Due to the possibility of multiple threads accessing in-memory data simultaneously, there will be the danger of inconsistency if we do not implement any thread-safe solutions. For dealing with rooms, sensors, and sensor histories, we can use ConcurrentHashMap, while a synchronized list will be used for history reading. This will enable us to have both thread-safe code and request-based services offered by JAX-RS.

---

**Q2: Why is the provision of "Hypermedia" (links and navigation within responses) considered a hallmark of advanced RESTful design (HATEOAS)? How does this approach benefit client developers compared to static documentation?**

Hypermedia is crucial since it makes it more straightforward to use the API. Rather than requiring the client to memorize all the endpoints through static documentation, the server can provide links indicating which resources are accessible and how to proceed further. It is commonly associated with HATEOAS, whereby links for navigating the API are included in the API's response data structure.

This is helpful to the client developers in that they do not have to make many hard-coded assumptions. Should there be changes to the API, then all the client developers need to do is access the links provided by the server, as opposed to having URLs coded directly into the application. For instance, in my discovery endpoint, I provide the metadata about the API, including information regarding the version, administrator's details, and links to collections such as rooms and sensors.

---

### Part 2 — Room Management

**Q3: When returning a list of rooms, what are the implications of returning only IDs versus returning the full room objects? Consider network bandwidth and client side processing.**

Returning only room IDs is lighter since less information is sent in the body, thus consuming less network traffic. Returning only room IDs might be beneficial in cases when a client does not require any additional information except for IDs that would then be used to obtain more information later on.

On the other hand, returning full room objects is more convenient for clients since they can receive all necessary information at once. Thus, there is no need to create many API requests. Since my dataset consists of a small number of items, I am returning full objects rather than only IDs, as it helps in providing a more clear response for the purpose of facilities management. Every room contains attributes such as id, name, capacity, and sensor IDs.

---

**Q4: Is the DELETE operation idempotent in your implementation? Provide a detailed justification by describing what happens if a client mistakenly sends the exact same DELETE request for a room multiple times.**

Yes, the DELETE method is idempotent in the practical REST style. This property implies that sending a repeated request must result in the same state of the server being reached as by the initial send.

As far as my implementation is concerned, in situations where the room is present but has no sensors attached, the room is deleted on the very first send. In the second attempt to use a DELETE request for the same room, a 404 error response is obtained because the room has already been deleted. While the response varies depending upon whether this is the first send or a subsequent one, the important thing is that there is no difference in the end state of the server.

When the room has sensors attached, the request will always be denied with an error status code, and the server state will remain the same. Thus, the DELETE method is idempotent since repeated identical requests do not cause anything except for the same result obtained on the first attempt.

---

### Part 3 — Sensor Operations & Linking

**Q5: We explicitly use the `@Consumes(MediaType.APPLICATION_JSON)` annotation on the POST method. Explain the technical consequences if a client attempts to send data in a different format, such as `text/plain` or `application/xml`. How does JAX-RS handle this mismatch?**

`@Consumes(MediaType.APPLICATION_JSON)` annotation implies that the JAX-RS framework recognizes this POST method as being able to handle JSON format requests. On the contrary, in case the content type used by the client for sending data is another one, like `text/plain` or `application/xml`, JAX-RS looks for a possible match between the content type specified in the client's request and the content type declared as consumable in the method.

My POST method can only receive JSON data due to the `@Consumes` annotation. The mismatched content type causes the error code to be returned — HTTP 415 Unsupported Media Type. This feature allows avoiding receiving data in an unsupported format and ensures its successful parsing into Java objects.

---

**Q6: You implemented this filtering using `@QueryParam`. Contrast this with an alternative design where the type is part of the URL path (e.g., `/api/v1/sensors/type/CO2`). Why is the query parameter approach generally considered superior for filtering and searching collections?**

In this situation, it will be better to use `@QueryParam`; in this way, the URI will focus only on the resource, and the query string will contain more details about filtering of the resource. In REST API, it is common practice to do so.

In case you include a filter in a URI like `/api/v1/sensors/type/CO2`, then the URI will imply that the filter is a resource, but in reality, it is just a filtering of the resource. Also, by using a query parameter, there will be an advantage of adding more filters, like `status` or `roomId`, without changing the resource structure much.

---

### Part 4 — Deep Nesting with Sub-Resources

**Q7: Discuss the architectural benefits of the Sub-Resource Locator pattern. How does delegating logic to separate classes help manage complexity in large APIs compared to defining every nested path in one massive controller class?**

Sub-Resource Locator makes the codebase more organized and maintainable by assigning responsibilities of nested paths to another class. In my case, the sensor resource class is responsible for sensor-level actions, whereas the readings history resource class takes care of `/sensors/{sensorId}/readings`. Both classes are concerned with only one task each.

By incorporating all the nested paths into one controller class, the controller will soon grow to accommodate more paths and actions, making it difficult to maintain and test. Having room logic, sensor logic, readings history logic, and nested paths in one class will make the codebase complex, whereas delegating nested paths to another resource class will make the code more modular and extendable in the future. It will also help model the domain better since readings are a child resource of a particular sensor.

---

### Part 5 — Advanced Error Handling & Logging

**Q8: Why is HTTP 422 often considered more semantically accurate than a standard 404 when the issue is a missing reference inside a valid JSON payload?**

HTTP 422 Unprocessable Entity appears to be a more appropriate status code here because the request is semantically invalid in spite of being a valid JSON. More precisely, it means that while creating a sensor, a user provides all fields in the proper format, but the `roomId` specified in the JSON does not belong to any actual room.

In case the resource that the client wanted to get was simply non-existent (e.g., `GET /rooms/XYZ`), then 404 Not Found would be more suitable. On the other hand, if a wrong reference is provided in the body of the request that otherwise looks good, then HTTP 422 is more suitable here. That is why exception mapping was the better way to go here.

---

**Q9: From a cybersecurity standpoint, explain the risks associated with exposing internal Java stack traces to external API consumers. What specific information could an attacker gather from such a trace?**

The reason why exposing internal stack traces from Java back-end code is a threat to the security of the application lies in the possibility of revealing sensitive information. Such a stack trace may contain not only package names but also classes and methods, files, and lines used inside the back-end. The version of the used frameworks can also be identified from the stack trace.

Therefore, an adversary may use such information for reconnaissance to get a deeper insight into the inner architecture and find the vulnerable parts that can be further exploited. That is why my API has been set up in a way that the global exception mapper will return a general response code 500 instead of a stack trace.

---

**Q10: Why is it advantageous to use JAX-RS filters for cross-cutting concerns like logging, rather than manually inserting `Logger.info()` statements inside every single resource method?**

JAX-RS filters are a better choice since logging is a cross-cutting concern and hence involves several methods in the system. Putting `Logger.info()` in each of those methods manually is repetitive work that makes the code less maintainable as well as prone to forgetting. Having the request/response filter makes sure that logging code stays in one place, where all requests/responses can be handled and logging done in a consistent manner without messing up the resource class business logic.

Additionally, if any changes are ever to be made to the logging logic, they will only need to be done in one place, which increases the maintainability even more.

  
