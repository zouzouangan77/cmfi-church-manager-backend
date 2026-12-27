package org.cmfi.church.core.ministries;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.cmfi.church.core.contract.model.CreateMemberAssignmentRequest;
import org.cmfi.church.core.contract.model.MemberAssignmentDto;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Path("/api/v1/assignments")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MemberAssignmentResource {

    @GET
    public List<MemberAssignmentDto> listAssignments(@QueryParam("ministryId") UUID ministryId) {
        List<MemberAssignmentEntity> list = ministryId != null
                ? MemberAssignmentEntity.list("ministryId", ministryId)
                : MemberAssignmentEntity.listAll();
        return list.stream().map(this::toDto).toList();
    }

    @POST
    @Transactional
    public Response createAssignment(CreateMemberAssignmentRequest request) {
        MemberAssignmentEntity entity = new MemberAssignmentEntity();
        entity.id = UUID.randomUUID();
        entity.memberId = request.getMemberId();
        entity.ministryId = request.getMinistryId();
        entity.functionCategory = request.getFunctionCategory();
        entity.functionName = request.getFunctionName();
        entity.scopeType = request.getScopeType();
        entity.scopeId = request.getScopeId();
        entity.startDate = request.getStartDate();
        entity.endDate = request.getEndDate();
        entity.status = "PENDING";
        entity.persist();
        return Response.status(Response.Status.CREATED).entity(toDto(entity)).build();
    }

    @POST
    @Path("/{id}/approve")
    @Transactional
    public MemberAssignmentDto approveAssignment(@PathParam("id") UUID id) {
        MemberAssignmentEntity entity = MemberAssignmentEntity.findById(id);
        if (entity == null) {
            throw new NotFoundException("Assignment not found");
        }
        entity.status = "APPROVED";
        entity.approvedAt = OffsetDateTime.now();
        return toDto(entity);
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public void deleteAssignment(@PathParam("id") UUID id) {
        if (!MemberAssignmentEntity.deleteById(id)) {
            throw new NotFoundException("Assignment not found");
        }
    }

    private MemberAssignmentDto toDto(MemberAssignmentEntity entity) {
        MemberAssignmentDto dto = new MemberAssignmentDto();
        dto.setId(entity.id);
        dto.setMemberId(entity.memberId);
        dto.setMinistryId(entity.ministryId);
        dto.setFunctionCategory(entity.functionCategory);
        dto.setFunctionName(entity.functionName);
        dto.setScopeType(entity.scopeType);
        dto.setScopeId(entity.scopeId);
        dto.setStartDate(entity.startDate);
        dto.setEndDate(entity.endDate);
        dto.setStatus(entity.status);
        return dto;
    }
}
