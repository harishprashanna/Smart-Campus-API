package com.coursework.smartcampus.resource;

import com.coursework.smartcampus.exception.SensorStateException;
import com.coursework.smartcampus.model.Sensor;
import com.coursework.smartcampus.model.SensorReading;
import com.coursework.smartcampus.store.CampusMemoryStore;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorReadingHistoryResource {
    private final String sensorId;
    private final Sensor sensor;

    public SensorReadingHistoryResource(String sensorId, Sensor sensor) {
        this.sensorId = sensorId;
        this.sensor = sensor;
    }

    @GET
    public Response getHistory() {
        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND).entity(simpleMessage("Sensor not found: " + sensorId)).build();
        }
        List<SensorReading> stored = CampusMemoryStore.readingsFor(sensorId);
        synchronized (stored) {
            return Response.ok(new ArrayList<SensorReading>(stored)).build();
        }
    }

    @POST
    public Response addReading(SensorReading reading) {
        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND).entity(simpleMessage("Sensor not found: " + sensorId)).build();
        }
        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorStateException("Sensor '" + sensorId + "' is in MAINTENANCE mode and cannot accept new readings.");
        }
        if (reading == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity(simpleMessage("Reading payload is required.")).build();
        }

        SensorReading storedReading = new SensorReading();
        storedReading.setId(reading.getId() == null || reading.getId().trim().isEmpty() ? UUID.randomUUID().toString() : reading.getId());
        storedReading.setTimestamp(reading.getTimestamp() <= 0 ? System.currentTimeMillis() : reading.getTimestamp());
        storedReading.setValue(reading.getValue());

        List<SensorReading> history = CampusMemoryStore.readingsFor(sensorId);
        synchronized (history) {
            history.add(storedReading);
        }
        sensor.setCurrentValue(storedReading.getValue());
        CampusMemoryStore.SENSORS.put(sensorId, sensor);
        return Response.status(Response.Status.CREATED).entity(storedReading).build();
    }

    private Map<String, String> simpleMessage(String text) {
        Map<String, String> response = new LinkedHashMap<String, String>();
        response.put("message", text);
        return response;
    }
}
