package org.cmfi.church.bff.api;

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

@Path("/api/v1/members")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BffMemberResource {

    @Inject
    @RestClient
    ChurchCoreClient coreClient;

    @Inject
    JwtScopeHelper scopeHelper;

    @GET public List<MemberDto> listMembers(@QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId) { return coreClient.listMembers(scopeHelper.resolvePastoralLeadershipId(pastoralLeadershipId)); }
    @POST public MemberDto createMember(CreateMemberRequest req) { return coreClient.createMember(req); }
    @PUT @Path("/{id}") public MemberDto updateMember(@PathParam("id") UUID id, CreateMemberRequest req) { return coreClient.updateMember(id, req); }
    @DELETE @Path("/{id}") public void deleteMember(@PathParam("id") UUID id) { coreClient.deleteMember(id); }

    @POST
    @Path("/{memberId}/discipleship/handover")
    public void handoverDisciple(@PathParam("memberId") UUID memberId, DiscipleshipHandoverRequest req) {
        coreClient.handoverDisciple(memberId, req);
    }
}
