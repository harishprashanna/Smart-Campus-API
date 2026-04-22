package com.coursework.smartcampus.exception;

import com.coursework.smartcampus.model.ApiError;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class RoomDeletionBlockedMapper implements ExceptionMapper<RoomDeletionBlockedException> {
    @Override
    public Response toResponse(RoomDeletionBlockedException exception) {
        ApiError error = new ApiError(409, "Conflict", exception.getMessage());
        return Response.status(Response.Status.CONFLICT).type(MediaType.APPLICATION_JSON).entity(error).build();
    }
}
