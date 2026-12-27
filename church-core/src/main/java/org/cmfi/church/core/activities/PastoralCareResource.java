package org.cmfi.church.core.activities;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Path("/api/v1")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PastoralCareResource {

    private static final UUID SYSTEM_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");

    @GET
    @Path("/absence-alerts")
    public List<AbsenceAlertEntity> listAbsenceAlerts(@QueryParam("memberId") UUID memberId,
                                                      @QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId,
                                                      @QueryParam("assemblyId") UUID assemblyId,
                                                      @QueryParam("country") String country) {
        if (memberId != null) {
            return AbsenceAlertEntity.list("memberId", memberId);
        }
        List<UUID> assemblyIds = org.cmfi.church.core.organization.HouseAssemblyEntity.scopedIds(pastoralLeadershipId, assemblyId, country);
        if (assemblyIds == null) {
            return AbsenceAlertEntity.listAll();
        }
        if (assemblyIds.isEmpty()) {
            return List.of();
        }
        List<UUID> memberIds = org.cmfi.church.core.members.MemberEntity
                .<org.cmfi.church.core.members.MemberEntity>list("currentAssemblyId in ?1", assemblyIds)
                .stream().map(m -> m.id).toList();
        return memberIds.isEmpty() ? List.of() : AbsenceAlertEntity.list("memberId in ?1", memberIds);
    }

    @POST
    @Path("/absence-alerts/{id}/resolve")
    @Transactional
    public AbsenceAlertEntity resolveAlert(@PathParam("id") UUID id) {
        AbsenceAlertEntity alert = AbsenceAlertEntity.findById(id);
        if (alert == null) throw new NotFoundException("Alert not found");
        alert.status = "RESOLVED";
        return alert;
    }

    @GET
    @Path("/pastoral-visits")
    public List<PastoralVisitEntity> listVisits(@QueryParam("memberId") UUID memberId,
                                                @QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId,
                                                @QueryParam("assemblyId") UUID assemblyId,
                                                @QueryParam("country") String country) {
        if (memberId != null) {
            return PastoralVisitEntity.list("memberId", memberId);
        }
        List<UUID> assemblyIds = org.cmfi.church.core.organization.HouseAssemblyEntity.scopedIds(pastoralLeadershipId, assemblyId, country);
        if (assemblyIds == null) {
            return PastoralVisitEntity.listAll();
        }
        if (assemblyIds.isEmpty()) {
            return List.of();
        }
        List<UUID> memberIds = org.cmfi.church.core.members.MemberEntity
                .<org.cmfi.church.core.members.MemberEntity>list("currentAssemblyId in ?1", assemblyIds)
                .stream().map(m -> m.id).toList();
        return memberIds.isEmpty() ? List.of() : PastoralVisitEntity.list("memberId in ?1", memberIds);
    }

    @POST
    @Path("/pastoral-visits")
    @Transactional
    public Response createVisit(PastoralVisitEntity request) {
        PastoralVisitEntity visit = new PastoralVisitEntity();
        visit.id = UUID.randomUUID();
        visit.memberId = request.memberId;
        visit.alertId = request.alertId;
        visit.visitedByUserId = request.visitedByUserId != null ? request.visitedByUserId : SYSTEM_USER_ID;
        visit.visitDate = request.visitDate != null ? request.visitDate : LocalDate.now();
        visit.visitType = request.visitType != null ? request.visitType : "HOME_VISIT";
        visit.confidentiality = request.confidentiality != null ? request.confidentiality : "RESTRICTED";
        visit.notes = request.notes;
        visit.persist();
        return Response.status(Response.Status.CREATED).entity(visit).build();
    }
}
