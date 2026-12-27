package org.cmfi.church.bff.api;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.cmfi.church.bff.client.ChurchCoreClient;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.List;
import java.util.UUID;

import static org.cmfi.church.bff.api.Roles.*;

@Path("/api/v1/events")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({ADMIN, MISSIONARY, PASTOR, SECRETARY, ASSEMBLY, REPORTER, MINISTRY, EVENTS, MEMBER})
public class BffEventResource {

    @Inject
    @RestClient
    ChurchCoreClient coreClient;

    @GET
    public List<Object> listEvents() { return coreClient.listEvents(); }

    @POST @RolesAllowed({ADMIN, MISSIONARY, PASTOR, SECRETARY, EVENTS})
    public Object createEvent(Object req) { return coreClient.createEvent(req); }

    @GET @Path("/{eventId}/teams")
    public List<Object> listTeams(@PathParam("eventId") UUID eventId) { return coreClient.listEventTeams(eventId); }

    @POST @Path("/{eventId}/teams") @RolesAllowed({ADMIN, MISSIONARY, PASTOR, SECRETARY, EVENTS})
    public Object createTeam(@PathParam("eventId") UUID eventId, Object req) { return coreClient.createEventTeam(eventId, req); }
}
