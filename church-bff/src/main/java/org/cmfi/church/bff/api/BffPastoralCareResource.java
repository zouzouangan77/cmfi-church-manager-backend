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

@Path("/api/v1")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BffPastoralCareResource {

    @Inject
    @RestClient
    ChurchCoreClient coreClient;

    @Inject
    JwtScopeHelper scopeHelper;

    // Absence alerts: aggregated view for the missionary, follow-up by pastors and assembly leaders
    @GET @Path("/absence-alerts") @RolesAllowed({MISSIONARY, PASTOR, SECRETARY, ASSEMBLY})
    public List<Object> listAlerts(@QueryParam("memberId") UUID memberId) {
        JwtScopeHelper.Scope scope = scopeHelper.resolve(null);
        if (scope.denied()) return List.of();
        return coreClient.listAbsenceAlerts(memberId, scope.pastoralLeadershipId(), scope.assemblyId(), scope.country());
    }

    @POST @Path("/absence-alerts/{id}/resolve") @RolesAllowed({PASTOR, ASSEMBLY})
    public Object resolveAlert(@PathParam("id") UUID id) { return coreClient.resolveAbsenceAlert(id); }

    // Pastoral visits contain confidential notes: never exposed to ADMIN_GENERAL
    @GET @Path("/pastoral-visits") @RolesAllowed({PASTOR, ASSEMBLY})
    public List<Object> listVisits(@QueryParam("memberId") UUID memberId) {
        JwtScopeHelper.Scope scope = scopeHelper.resolve(null);
        if (scope.denied()) return List.of();
        return coreClient.listPastoralVisits(memberId, scope.pastoralLeadershipId(), scope.assemblyId(), scope.country());
    }

    @POST @Path("/pastoral-visits") @RolesAllowed({PASTOR, ASSEMBLY})
    public Object createVisit(Object request) { return coreClient.createPastoralVisit(request); }
}
