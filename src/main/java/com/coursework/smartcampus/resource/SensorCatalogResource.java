package com.coursework.smartcampus.resource;

import com.coursework.smartcampus.exception.LinkedRoomMissingException;
import com.coursework.smartcampus.model.Room;
import com.coursework.smartcampus.model.Sensor;
import com.coursework.smartcampus.store.CampusMemoryStore;
import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorCatalogResource {
    @Context
    private UriInfo uriInfo;

    @GET
    public Response getSensors(@QueryParam("type") String type) {
        List<Sensor> results = new ArrayList<Sensor>();
        for (Sensor sensor : CampusMemoryStore.SENSORS.values()) {
            if (type == null || type.trim().isEmpty() || sensor.getType().equalsIgnoreCase(type.trim())) {
                results.add(sensor);
            }
        }
        return Response.ok(results).build();
    }

    @POST
    public Response createSensor(Sensor sensor) {
        if (sensor == null || isBlank(sensor.getId()) || isBlank(sensor.getType()) || isBlank(sensor.getRoomId())) {
            return Response.status(Response.Status.BAD_REQUEST).entity(simpleMessage("Sensor id, type and roomId are required.")).build();
        }
        if (CampusMemoryStore.SENSORS.containsKey(sensor.getId())) {
            return Response.status(Response.Status.CONFLICT).entity(simpleMessage("A sensor with id '" + sensor.getId() + "' already exists.")).build();
        }
        Room room = CampusMemoryStore.ROOMS.get(sensor.getRoomId());
        if (room == null) {
            throw new LinkedRoomMissingException("The provided roomId '" + sensor.getRoomId() + "' does not exist.");
        }
        if (isBlank(sensor.getStatus())) {
            sensor.setStatus("ACTIVE");
        }
        CampusMemoryStore.SENSORS.put(sensor.getId(), sensor);
        room.getSensorIds().add(sensor.getId());
        CampusMemoryStore.readingsFor(sensor.getId());
        URI createdUri = uriInfo.getAbsolutePathBuilder().path(sensor.getId()).build();
        return Response.created(createdUri).entity(sensor).build();
    }

    @GET
    @Path("/{sensorId}")
    public Response getSensor(@PathParam("sensorId") String sensorId) {
        Sensor sensor = CampusMemoryStore.SENSORS.get(sensorId);
        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND).entity(simpleMessage("Sensor not found: " + sensorId)).build();
        }
        return Response.ok(sensor).build();
    }

    @Path("/{sensorId}/readings")
    public SensorReadingHistoryResource locateReadingResource(@PathParam("sensorId") String sensorId) {
        return new SensorReadingHistoryResource(sensorId, CampusMemoryStore.SENSORS.get(sensorId));
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private Map<String, String> simpleMessage(String text) {
        Map<String, String> response = new LinkedHashMap<String, String>();
        response.put("message", text);
        return response;
    }
}
