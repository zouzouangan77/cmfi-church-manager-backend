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
@RolesAllowed({ADMIN, MISSIONARY, PASTOR, SECRETARY, ASSEMBLY, REPORTER, MEMBER})
public class BffPrayerResource {

    @Inject
    @RestClient
    ChurchCoreClient coreClient;

    @Inject
    JwtScopeHelper scopeHelper;

    @GET @Path("/prayer-requests")
    public List<Object> listPrayerRequests() {
        JwtScopeHelper.Scope scope = scopeHelper.resolve(null);
        if (scope.denied()) return List.of();
        return coreClient.listPrayerRequests(scope.pastoralLeadershipId(), scope.assemblyId(), scope.country());
    }

    @POST @Path("/prayer-requests") @RolesAllowed({PASTOR, SECRETARY, ASSEMBLY, REPORTER, MEMBER})
    public Object createPrayerRequest(Object req) { return coreClient.createPrayerRequest(req); }

    @GET @Path("/prayer-requests/{id}/updates")
    public List<Object> listUpdates(@PathParam("id") UUID id) { return coreClient.listPrayerUpdates(id); }

    @POST @Path("/prayer-requests/{id}/updates") @RolesAllowed({PASTOR, SECRETARY, ASSEMBLY, REPORTER})
    public Object addUpdate(@PathParam("id") UUID id, Object req) { return coreClient.addPrayerUpdate(id, req); }

    @GET @Path("/testimonies")
    public List<Object> listTestimonies() {
        JwtScopeHelper.Scope scope = scopeHelper.resolve(null);
        if (scope.denied()) return List.of();
        return coreClient.listTestimonies(scope.pastoralLeadershipId(), scope.assemblyId(), scope.country());
    }

    @POST @Path("/testimonies") @RolesAllowed({PASTOR, SECRETARY, ASSEMBLY, REPORTER, MEMBER})
    public Object createTestimony(Object req) { return coreClient.createTestimony(req); }

    @GET @Path("/thanksgivings")
    public List<Object> listThanksgivings() {
        JwtScopeHelper.Scope scope = scopeHelper.resolve(null);
        if (scope.denied()) return List.of();
        return coreClient.listThanksgivings(scope.pastoralLeadershipId(), scope.assemblyId(), scope.country());
    }

    @POST @Path("/thanksgivings") @RolesAllowed({PASTOR, SECRETARY, ASSEMBLY, REPORTER, MEMBER})
    public Object createThanksgiving(Object req) { return coreClient.createThanksgiving(req); }

    @GET @Path("/prayer-slots")
    public List<Object> listPrayerSlots() {
        JwtScopeHelper.Scope scope = scopeHelper.resolve(null);
        if (scope.denied()) return List.of();
        return coreClient.listPrayerSlots(scope.pastoralLeadershipId(), scope.assemblyId(), scope.country());
    }

    @POST @Path("/prayer-slots") @RolesAllowed({PASTOR, SECRETARY, ASSEMBLY, REPORTER, MEMBER})
    public Object createPrayerSlot(Object req) { return coreClient.createPrayerSlot(req); }
}
