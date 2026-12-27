package org.cmfi.church.bff.api;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.cmfi.church.bff.client.ChurchCoreClient;
import org.cmfi.church.core.contract.model.ActivityDto;
import org.cmfi.church.core.contract.model.CreateActivityRequest;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.List;
import java.util.UUID;

@Path("/api/v1/activities")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BffActivityResource {

    @Inject
    @RestClient
    ChurchCoreClient coreClient;

    @Inject
    JwtScopeHelper scopeHelper;

    @GET public List<ActivityDto> listActivities(@QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId) { return coreClient.listActivities(scopeHelper.resolvePastoralLeadershipId(pastoralLeadershipId)); }
    @POST public ActivityDto createActivity(CreateActivityRequest req) { return coreClient.createActivity(req); }
    @POST @Path("/{id}/report/submit") public ActivityDto submitReport(@PathParam("id") UUID id) { return coreClient.submitActivityReport(id); }
    @POST @Path("/{id}/report/validate") public ActivityDto validateReport(@PathParam("id") UUID id) { return coreClient.validateActivityReport(id); }
}
