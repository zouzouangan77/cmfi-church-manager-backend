package org.cmfi.church.bff.api;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.cmfi.church.bff.client.ChurchCoreClient;
import org.cmfi.church.core.contract.model.CreateMemberAssignmentRequest;
import org.cmfi.church.core.contract.model.CreateMinistryRequest;
import org.cmfi.church.core.contract.model.MemberAssignmentDto;
import org.cmfi.church.core.contract.model.MinistryDto;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.List;
import java.util.UUID;

import static org.cmfi.church.bff.api.Roles.*;

@Path("/api/v1")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({ADMIN, MISSIONARY, PASTOR, SECRETARY, ASSEMBLY, MINISTRY})
public class BffMinistryResource {

    @Inject
    @RestClient
    ChurchCoreClient coreClient;

    @Inject
    JwtScopeHelper scopeHelper;

    @GET @Path("/ministries")
    public List<MinistryDto> listMinistries() { return coreClient.listMinistries(); }

    @GET @Path("/ministries/{id}")
    public MinistryDto getMinistry(@PathParam("id") UUID id) { return coreClient.getMinistry(id); }

    @POST @Path("/ministries") @RolesAllowed({PASTOR, SECRETARY})
    public MinistryDto createMinistry(CreateMinistryRequest req) { return coreClient.createMinistry(req); }

    @PUT @Path("/ministries/{id}") @RolesAllowed({PASTOR, SECRETARY, MINISTRY})
    public MinistryDto updateMinistry(@PathParam("id") UUID id, CreateMinistryRequest req) { return coreClient.updateMinistry(id, req); }

    @DELETE @Path("/ministries/{id}") @RolesAllowed({PASTOR, SECRETARY})
    public void deleteMinistry(@PathParam("id") UUID id) { coreClient.deleteMinistry(id); }

    @GET @Path("/assignments")
    public List<MemberAssignmentDto> listAssignments() {
        JwtScopeHelper.Scope scope = scopeHelper.resolve(null);
        if (scope.denied()) {
            return List.of();
        }
        return coreClient.listAssignments(scope.ministryId());
    }

    @POST @Path("/assignments") @RolesAllowed({PASTOR, SECRETARY, MINISTRY})
    public MemberAssignmentDto createAssignment(CreateMemberAssignmentRequest req) { return coreClient.createAssignment(req); }

    @POST @Path("/assignments/{id}/approve") @RolesAllowed({PASTOR, SECRETARY})
    public MemberAssignmentDto approveAssignment(@PathParam("id") UUID id) { return coreClient.approveAssignment(id); }

    @DELETE @Path("/assignments/{id}") @RolesAllowed({PASTOR, SECRETARY, MINISTRY})
    public void deleteAssignment(@PathParam("id") UUID id) { coreClient.deleteAssignment(id); }
}
