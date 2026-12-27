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

@Path("/api/v1/evangelism")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({ADMIN, MISSIONARY, PASTOR, SECRETARY, ASSEMBLY, REPORTER, MINISTRY})
public class BffEvangelismResource {

    @Inject
    @RestClient
    ChurchCoreClient coreClient;

    @Inject
    JwtScopeHelper scopeHelper;

    @GET @Path("/actions")
    public List<Object> listActions() {
        JwtScopeHelper.Scope scope = scopeHelper.resolve(null);
        if (scope.denied()) return List.of();
        return coreClient.listEvangelismActions(scope.pastoralLeadershipId(), scope.assemblyId(), scope.country());
    }

    @POST @Path("/actions") @RolesAllowed({PASTOR, SECRETARY, ASSEMBLY, REPORTER, MINISTRY})
    public Object createAction(Object req) { return coreClient.createEvangelismAction(req); }

    @GET @Path("/contacts")
    public List<Object> listContacts() {
        JwtScopeHelper.Scope scope = scopeHelper.resolve(null);
        if (scope.denied()) return List.of();
        return coreClient.listEvangelismContacts(scope.pastoralLeadershipId(), scope.assemblyId(), scope.country());
    }

    @POST @Path("/contacts") @RolesAllowed({PASTOR, SECRETARY, ASSEMBLY, REPORTER, MINISTRY})
    public Object createContact(Object req) { return coreClient.createEvangelismContact(req); }

    @POST @Path("/contacts/{id}/status") @RolesAllowed({PASTOR, SECRETARY, ASSEMBLY, REPORTER, MINISTRY})
    public Object updateStatus(@PathParam("id") UUID id, Object body) { return coreClient.updateEvangelismStatus(id, body); }
}
