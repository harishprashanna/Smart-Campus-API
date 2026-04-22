package com.coursework.smartcampus.exception;

import com.coursework.smartcampus.model.ApiError;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class LinkedRoomMissingMapper implements ExceptionMapper<LinkedRoomMissingException> {
    @Override
    public Response toResponse(LinkedRoomMissingException exception) {
        ApiError error = new ApiError(422, "Unprocessable Entity", exception.getMessage());
        return Response.status(422).type(MediaType.APPLICATION_JSON).entity(error).build();
    }
}
