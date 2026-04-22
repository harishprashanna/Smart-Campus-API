package com.coursework.smartcampus.resource;

import java.util.LinkedHashMap;
import java.util.Map;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/")
@Produces(MediaType.APPLICATION_JSON)
public class RootDiscoveryResource {
    @GET
    public Response getApiInfo() {
        Map<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("name", "Smart Campus Sensor and Room Management API");
        payload.put("version", "v1");
        payload.put("adminContact", "smartcampus-admin@westminster.ac.uk");

        Map<String, String> collections = new LinkedHashMap<String, String>();
        collections.put("rooms", "/api/v1/rooms");
        collections.put("sensors", "/api/v1/sensors");
        payload.put("collections", collections);

        Map<String, String> links = new LinkedHashMap<String, String>();
        links.put("self", "/api/v1");
        payload.put("links", links);
        return Response.ok(payload).build();
    }
}
