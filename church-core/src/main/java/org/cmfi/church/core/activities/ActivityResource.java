package org.cmfi.church.core.activities;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.cmfi.church.core.contract.model.ActivityDto;
import org.cmfi.church.core.contract.model.CreateActivityRequest;

import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Path("/api/v1/activities")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ActivityResource {

    private static final UUID SYSTEM_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");

    @GET
    public List<ActivityDto> listActivities(@QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId,
                                            @QueryParam("assemblyId") UUID assemblyId,
                                            @QueryParam("country") String country) {
        List<UUID> assemblyIds = org.cmfi.church.core.organization.HouseAssemblyEntity.scopedIds(pastoralLeadershipId, assemblyId, country);
        List<ActivityEntity> list;
        if (assemblyIds == null) {
            list = ActivityEntity.listAll();
        } else {
            list = assemblyIds.isEmpty() ? List.of() : ActivityEntity.list("organizingAssemblyId in ?1", assemblyIds);
        }
        return list.stream().map(this::toDto).toList();
    }

    @POST
    @Transactional
    public Response createActivity(CreateActivityRequest request) {
        ActivityEntity entity = new ActivityEntity();
        entity.id = UUID.randomUUID();
        entity.title = request.getTitle();
        entity.activityType = request.getActivityType();
        entity.organizingAssemblyId = request.getOrganizingAssemblyId();
        entity.cityId = request.getCityId();
        entity.activityDate = request.getActivityDate();
        entity.startTime = LocalTime.parse(request.getStartTime());
        entity.location = request.getLocation();
        entity.speakerName = request.getSpeakerName();
        entity.theme = request.getTheme();
        entity.hasBreakingOfBread = Boolean.TRUE.equals(request.getHasBreakingOfBread());
        entity.persist();

        ActivityReportEntity report = new ActivityReportEntity();
        report.id = UUID.randomUUID();
        report.activityId = entity.id;
        report.authorUserId = SYSTEM_USER_ID;
        report.status = "DRAFT";
        report.persist();

        return Response.status(Response.Status.CREATED).entity(toDto(entity)).build();
    }

    @POST
    @Path("/{id}/report/submit")
    @Transactional
    public ActivityDto submitReport(@PathParam("id") UUID id) {
        ActivityEntity entity = ActivityEntity.findById(id);
        if (entity == null) throw new NotFoundException("Activity not found");
        ActivityReportEntity report = ActivityReportEntity.find("activityId", id).firstResult();
        if (report == null) throw new NotFoundException("Report not found");
        report.status = "SUBMITTED";
        return toDto(entity);
    }

    @POST
    @Path("/{id}/report/validate")
    @Transactional
    public ActivityDto validateReport(@PathParam("id") UUID id) {
        ActivityEntity entity = ActivityEntity.findById(id);
        if (entity == null) throw new NotFoundException("Activity not found");
        ActivityReportEntity report = ActivityReportEntity.find("activityId", id).firstResult();
        if (report == null) throw new NotFoundException("Report not found");
        report.status = "VALIDATED";
        report.validatedAt = OffsetDateTime.now();
        return toDto(entity);
    }

    private ActivityDto toDto(ActivityEntity entity) {
        ActivityDto dto = new ActivityDto();
        dto.setId(entity.id);
        dto.setTitle(entity.title);
        dto.setActivityType(entity.activityType);
        dto.setOrganizingAssemblyId(entity.organizingAssemblyId);
        dto.setCityId(entity.cityId);
        dto.setActivityDate(entity.activityDate);
        dto.setStartTime(entity.startTime != null ? entity.startTime.toString() : null);
        dto.setLocation(entity.location);
        dto.setSpeakerName(entity.speakerName);
        dto.setTheme(entity.theme);
        dto.setHasBreakingOfBread(entity.hasBreakingOfBread);
        ActivityReportEntity report = ActivityReportEntity.find("activityId", entity.id).firstResult();
        dto.setReportStatus(report != null ? report.status : "DRAFT");
        return dto;
    }
}
