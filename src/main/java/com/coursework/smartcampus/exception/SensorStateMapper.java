package com.coursework.smartcampus.exception;

import com.coursework.smartcampus.model.ApiError;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class SensorStateMapper implements ExceptionMapper<SensorStateException> {
    @Override
    public Response toResponse(SensorStateException exception) {
        ApiError error = new ApiError(403, "Forbidden", exception.getMessage());
        return Response.status(Response.Status.FORBIDDEN).type(MediaType.APPLICATION_JSON).entity(error).build();
    }
}
