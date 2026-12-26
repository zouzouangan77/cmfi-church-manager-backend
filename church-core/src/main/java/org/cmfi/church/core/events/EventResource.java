package org.cmfi.church.core.events;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.UUID;

@Path("/api/v1/events")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EventResource {

    @GET
    public List<EventEntity> listEvents() {
        return EventEntity.listAll();
    }

    @POST
    @Transactional
    public Response createEvent(EventEntity request) {
        EventEntity entity = new EventEntity();
        entity.id = UUID.randomUUID();
        entity.title = request.title;
        entity.level = request.level != null ? request.level : "LOCAL";
        entity.startDate = request.startDate;
        entity.endDate = request.endDate != null ? request.endDate : request.startDate;
        entity.location = request.location;
        entity.coordinatorUserId = request.coordinatorUserId;
        entity.status = request.status != null ? request.status : "PLANNED";
        entity.persist();
        return Response.status(Response.Status.CREATED).entity(entity).build();
    }

    @GET
    @Path("/{eventId}/teams")
    public List<EventTeamEntity> listTeams(@PathParam("eventId") UUID eventId) {
        return EventTeamEntity.list("eventId", eventId);
    }

    @POST
    @Path("/{eventId}/teams")
    @Transactional
    public Response createTeam(@PathParam("eventId") UUID eventId, EventTeamEntity request) {
        EventTeamEntity team = new EventTeamEntity();
        team.id = UUID.randomUUID();
        team.eventId = eventId;
        team.name = request.name;
        team.persist();
        return Response.status(Response.Status.CREATED).entity(team).build();
    }
}
