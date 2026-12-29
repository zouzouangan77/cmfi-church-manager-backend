package org.cmfi.church.bff.api;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.cmfi.church.bff.client.ChurchCoreClient;
import org.cmfi.church.core.contract.model.CreateMemberRequest;
import org.cmfi.church.core.contract.model.DiscipleshipHandoverRequest;
import org.cmfi.church.core.contract.model.MemberDto;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.List;
import java.util.UUID;

import static org.cmfi.church.bff.api.Roles.*;

@Path("/api/v1/members")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BffMemberResource {

    @Inject
    @RestClient
    ChurchCoreClient coreClient;

    @Inject
    JwtScopeHelper scopeHelper;

    @GET
    @Path("/search")
    @RolesAllowed({MISSIONARY, PASTOR, SECRETARY, ASSEMBLY, REPORTER, MINISTRY, MEMBER})
    public ChurchCoreClient.MemberPageResult searchMembers(
            @QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId,
            @QueryParam("assemblyId") UUID assemblyId,
            @QueryParam("cityId") UUID cityId,
            @QueryParam("country") String country,
            @QueryParam("q") String q,
            @QueryParam("status") String status,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("10") int size) {
        JwtScopeHelper.Scope scope = scopeHelper.resolve(pastoralLeadershipId);
        if (scope.denied()) {
            return new ChurchCoreClient.MemberPageResult(List.of(), 0, page, size);
        }
        UUID effectiveAssembly = scope.assemblyId() != null ? scope.assemblyId() : assemblyId;
        return coreClient.searchMembers(
                scope.pastoralLeadershipId(),
                effectiveAssembly,
                cityId,
                scope.country(),
                scope.ministryId(),
                scope.memberId(),
                q,
                status,
                page,
                size);
    }

    @GET @RolesAllowed({MISSIONARY, PASTOR, SECRETARY, ASSEMBLY, REPORTER, MINISTRY, MEMBER})
    public List<MemberDto> listMembers(@QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId) {
        JwtScopeHelper.Scope scope = scopeHelper.resolve(pastoralLeadershipId);
        if (scope.denied()) {
            return List.of();
        }
        return coreClient.listMembers(scope.pastoralLeadershipId(), scope.assemblyId(), scope.country(), scope.ministryId(), scope.memberId());
    }

    @POST @RolesAllowed({PASTOR, SECRETARY, ASSEMBLY})
    public MemberDto createMember(CreateMemberRequest req) { return coreClient.createMember(req); }

    @PUT @Path("/{id}") @RolesAllowed({PASTOR, SECRETARY, ASSEMBLY})
    public MemberDto updateMember(@PathParam("id") UUID id, CreateMemberRequest req) { return coreClient.updateMember(id, req); }

    @DELETE @Path("/{id}") @RolesAllowed({PASTOR, SECRETARY, ASSEMBLY})
    public void deleteMember(@PathParam("id") UUID id) { coreClient.deleteMember(id); }

    @POST
    @Path("/{memberId}/discipleship/handover")
    @RolesAllowed({PASTOR, SECRETARY, ASSEMBLY})
    public void handoverDisciple(@PathParam("memberId") UUID memberId, DiscipleshipHandoverRequest req) {
        coreClient.handoverDisciple(memberId, req);
    }
}
