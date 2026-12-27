package org.cmfi.church.core.prayer;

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
public class PrayerResource {

    private static final UUID SYSTEM_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");

    @GET
    @Path("/prayer-requests")
    public List<PrayerRequestEntity> listPrayerRequests(@QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId,
                                                        @QueryParam("assemblyId") UUID assemblyId,
                                                        @QueryParam("country") String country) {
        List<UUID> assemblyIds = org.cmfi.church.core.organization.HouseAssemblyEntity.scopedIds(pastoralLeadershipId, assemblyId, country);
        if (assemblyIds == null) {
            return PrayerRequestEntity.listAll();
        }
        return assemblyIds.isEmpty() ? List.of() : PrayerRequestEntity.list("originAssemblyId in ?1", assemblyIds);
    }

    @POST
    @Path("/prayer-requests")
    @Transactional
    public Response createPrayerRequest(PrayerRequestEntity request) {
        PrayerRequestEntity entity = new PrayerRequestEntity();
        entity.id = UUID.randomUUID();
        entity.title = request.title;
        entity.description = request.description;
        entity.category = request.category != null ? request.category : "ASSEMBLY_LIFE";
        entity.confidentiality = request.confidentiality != null ? request.confidentiality : "COLLECTIVE";
        entity.status = "NEW";
        entity.formulatedAt = request.formulatedAt != null ? request.formulatedAt : LocalDate.now();
        entity.originAssemblyId = request.originAssemblyId;
        entity.concernedMemberId = request.concernedMemberId;
        entity.createdByUserId = request.createdByUserId != null ? request.createdByUserId : SYSTEM_USER_ID;
        entity.persist();
        return Response.status(Response.Status.CREATED).entity(entity).build();
    }

    @POST
    @Path("/prayer-requests/{id}/updates")
    @Transactional
    public Response addUpdate(@PathParam("id") UUID id, PrayerRequestUpdateEntity request) {
        PrayerRequestEntity prayer = PrayerRequestEntity.findById(id);
        if (prayer == null) throw new NotFoundException("Prayer request not found");

        PrayerRequestUpdateEntity update = new PrayerRequestUpdateEntity();
        update.id = UUID.randomUUID();
        update.prayerRequestId = id;
        update.updateNote = request.updateNote;
        update.newStatus = request.newStatus;
        update.updatedByUserId = request.updatedByUserId != null ? request.updatedByUserId : SYSTEM_USER_ID;
        update.persist();

        if (request.newStatus != null && !request.newStatus.isBlank()) {
            prayer.status = request.newStatus;
            if ("ANSWERED_ACCORDING_TO_TESTIMONY".equals(request.newStatus) && prayer.answeredAt == null) {
                prayer.answeredAt = LocalDate.now();
            }
        }
        return Response.status(Response.Status.CREATED).entity(update).build();
    }

    @GET
    @Path("/prayer-requests/{id}/updates")
    public List<PrayerRequestUpdateEntity> listUpdates(@PathParam("id") UUID id) {
        return PrayerRequestUpdateEntity.list("prayerRequestId", id);
    }

    @GET
    @Path("/testimonies")
    public List<TestimonyEntity> listTestimonies(@QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId,
                                                 @QueryParam("assemblyId") UUID assemblyId,
                                                 @QueryParam("country") String country) {
        List<UUID> assemblyIds = org.cmfi.church.core.organization.HouseAssemblyEntity.scopedIds(pastoralLeadershipId, assemblyId, country);
        if (assemblyIds == null) {
            return TestimonyEntity.listAll();
        }
        return assemblyIds.isEmpty() ? List.of() : TestimonyEntity.list("originAssemblyId in ?1", assemblyIds);
    }

    @POST
    @Path("/testimonies")
    @Transactional
    public Response createTestimony(TestimonyEntity request) {
        TestimonyEntity entity = new TestimonyEntity();
        entity.id = UUID.randomUUID();
        entity.title = request.title;
        entity.description = request.description;
        entity.prayerRequestId = request.prayerRequestId;
        entity.originAssemblyId = request.originAssemblyId;
        entity.declarantName = request.declarantName;
        entity.eventDate = request.eventDate;
        entity.communicatedAt = request.communicatedAt != null ? request.communicatedAt : LocalDate.now();
        entity.confidentiality = request.confidentiality != null ? request.confidentiality : "COLLECTIVE";
        entity.persist();
        return Response.status(Response.Status.CREATED).entity(entity).build();
    }

    @GET
    @Path("/thanksgivings")
    public List<ThanksgivingRecordEntity> listThanksgivings(@QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId,
                                                             @QueryParam("assemblyId") UUID assemblyId,
                                                             @QueryParam("country") String country) {
        List<UUID> assemblyIds = org.cmfi.church.core.organization.HouseAssemblyEntity.scopedIds(pastoralLeadershipId, assemblyId, country);
        if (assemblyIds == null) {
            return ThanksgivingRecordEntity.listAll();
        }
        return assemblyIds.isEmpty() ? List.of() : ThanksgivingRecordEntity.list("originAssemblyId in ?1", assemblyIds);
    }

    @POST
    @Path("/thanksgivings")
    @Transactional
    public Response createThanksgiving(ThanksgivingRecordEntity request) {
        ThanksgivingRecordEntity entity = new ThanksgivingRecordEntity();
        entity.id = UUID.randomUUID();
        entity.title = request.title;
        entity.description = request.description;
        entity.prayerRequestId = request.prayerRequestId;
        entity.originAssemblyId = request.originAssemblyId;
        entity.declarantName = request.declarantName;
        entity.eventDate = request.eventDate;
        entity.communicatedAt = request.communicatedAt != null ? request.communicatedAt : LocalDate.now();
        entity.confidentiality = request.confidentiality != null ? request.confidentiality : "COLLECTIVE";
        entity.persist();
        return Response.status(Response.Status.CREATED).entity(entity).build();
    }

    @GET
    @Path("/prayer-slots")
    public List<PrayerSlotLogEntity> listPrayerSlots(@QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId,
                                                     @QueryParam("assemblyId") UUID assemblyId,
                                                     @QueryParam("country") String country) {
        List<UUID> assemblyIds = org.cmfi.church.core.organization.HouseAssemblyEntity.scopedIds(pastoralLeadershipId, assemblyId, country);
        if (assemblyIds == null) {
            return PrayerSlotLogEntity.listAll();
        }
        if (assemblyIds.isEmpty()) {
            return List.of();
        }
        List<UUID> memberIds = org.cmfi.church.core.members.MemberEntity
                .<org.cmfi.church.core.members.MemberEntity>list("currentAssemblyId in ?1", assemblyIds)
                .stream().map(m -> m.id).toList();
        return memberIds.isEmpty() ? List.of() : PrayerSlotLogEntity.list("memberId in ?1", memberIds);
    }

    @POST
    @Path("/prayer-slots")
    @Transactional
    public Response createPrayerSlot(PrayerSlotLogEntity request) {
        if (request.startTime == null || request.endTime == null || !request.endTime.isAfter(request.startTime)) {
            throw new BadRequestException("L'heure de fin doit être après l'heure de début");
        }
        PrayerSlotLogEntity entity = new PrayerSlotLogEntity();
        entity.id = UUID.randomUUID();
        entity.memberId = request.memberId;
        entity.prayerDate = request.prayerDate != null ? request.prayerDate : LocalDate.now();
        entity.slotName = request.slotName;
        entity.startTime = request.startTime;
        entity.endTime = request.endTime;
        entity.durationMinutes = (int) java.time.Duration.between(request.startTime, request.endTime).toMinutes();
        entity.persist();
        return Response.status(Response.Status.CREATED).entity(entity).build();
    }
}
