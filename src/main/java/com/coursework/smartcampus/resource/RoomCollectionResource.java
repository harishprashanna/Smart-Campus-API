package com.coursework.smartcampus.resource;

import com.coursework.smartcampus.exception.RoomDeletionBlockedException;
import com.coursework.smartcampus.model.Room;
import com.coursework.smartcampus.store.CampusMemoryStore;
import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RoomCollectionResource {
    @Context
    private UriInfo uriInfo;

    @GET
    public Response getRooms() {
        return Response.ok(new ArrayList<Room>(CampusMemoryStore.ROOMS.values())).build();
    }

    @POST
    public Response addRoom(Room room) {
        if (room == null || isBlank(room.getId()) || isBlank(room.getName())) {
            return Response.status(Response.Status.BAD_REQUEST).entity(simpleMessage("Room id and name are required.")).build();
        }
        if (room.getCapacity() <= 0) {
            return Response.status(Response.Status.BAD_REQUEST).entity(simpleMessage("Capacity must be greater than zero.")).build();
        }
        if (CampusMemoryStore.ROOMS.containsKey(room.getId())) {
            return Response.status(Response.Status.CONFLICT).entity(simpleMessage("A room with id '" + room.getId() + "' already exists.")).build();
        }
        if (room.getSensorIds() == null) {
            room.setSensorIds(new ArrayList<String>());
        }
        CampusMemoryStore.ROOMS.put(room.getId(), room);
        URI createdUri = uriInfo.getAbsolutePathBuilder().path(room.getId()).build();
        return Response.created(createdUri).entity(room).build();
    }

    @GET
    @Path("/{roomId}")
    public Response getRoom(@PathParam("roomId") String roomId) {
        Room room = CampusMemoryStore.ROOMS.get(roomId);
        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND).entity(simpleMessage("Room not found: " + roomId)).build();
        }
        return Response.ok(room).build();
    }

    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        Room room = CampusMemoryStore.ROOMS.get(roomId);
        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND).entity(simpleMessage("Room not found: " + roomId)).build();
        }
        if (room.getSensorIds() != null && !room.getSensorIds().isEmpty()) {
            throw new RoomDeletionBlockedException("Room '" + roomId + "' cannot be deleted because sensors are still assigned to it.");
        }
        CampusMemoryStore.ROOMS.remove(roomId);
        return Response.ok(simpleMessage("Room deleted successfully.")).build();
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
