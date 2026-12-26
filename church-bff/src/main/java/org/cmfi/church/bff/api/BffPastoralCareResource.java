package org.cmfi.church.bff.api;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.cmfi.church.bff.client.ChurchCoreClient;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.List;
import java.util.UUID;

@Path("/api/v1")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BffPastoralCareResource {

    @Inject
    @RestClient
    ChurchCoreClient coreClient;

    @GET @Path("/absence-alerts") public List<Object> listAlerts(@QueryParam("memberId") UUID memberId) { return coreClient.listAbsenceAlerts(memberId); }
    @POST @Path("/absence-alerts/{id}/resolve") public Object resolveAlert(@PathParam("id") UUID id) { return coreClient.resolveAbsenceAlert(id); }
    @GET @Path("/pastoral-visits") public List<Object> listVisits(@QueryParam("memberId") UUID memberId) { return coreClient.listPastoralVisits(memberId); }
    @POST @Path("/pastoral-visits") public Object createVisit(Object request) { return coreClient.createPastoralVisit(request); }
}
