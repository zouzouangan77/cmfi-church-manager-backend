package org.cmfi.church.reporting;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Path("/api/v1/reports")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReportingResource {

    private static final UUID SYSTEM_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");

    @GET
    public List<GeneratedReportEntity> listReports() {
        return GeneratedReportEntity.listAll();
    }

    @POST
    @Transactional
    public Response createReport(GeneratedReportEntity request) {
        GeneratedReportEntity entity = new GeneratedReportEntity();
        entity.id = UUID.randomUUID();
        entity.reportType = request.reportType != null ? request.reportType : "MONTHLY";
        entity.scopeType = request.scopeType != null ? request.scopeType : "CITY";
        entity.scopeId = request.scopeId != null ? request.scopeId : SYSTEM_USER_ID;
        entity.periodStart = request.periodStart != null ? request.periodStart : LocalDate.now().withDayOfMonth(1);
        entity.periodEnd = request.periodEnd != null ? request.periodEnd : LocalDate.now();
        entity.generatedByUserId = request.generatedByUserId != null ? request.generatedByUserId : SYSTEM_USER_ID;
        entity.exportFormat = request.exportFormat != null ? request.exportFormat : "PDF";
        entity.persist();
        return Response.status(Response.Status.CREATED).entity(entity).build();
    }
}
