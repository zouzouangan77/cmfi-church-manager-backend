package org.cmfi.church.core.organization;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.cmfi.church.core.contract.model.CreatePastoralLeadershipRequest;
import org.cmfi.church.core.contract.model.PastoralLeadershipDto;

import java.util.List;
import java.util.UUID;

@Path("/api/v1/pastoral-leaderships")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PastoralLeadershipResource {

    @GET
    public List<PastoralLeadershipDto> listPastoralLeaderships() {
        return PastoralLeadershipEntity.<PastoralLeadershipEntity>listAll().stream().map(this::toDto).toList();
    }

    @GET
    @Path("/{id}")
    public PastoralLeadershipDto getPastoralLeadership(@PathParam("id") UUID id) {
        PastoralLeadershipEntity entity = PastoralLeadershipEntity.findById(id);
        if (entity == null) {
            throw new NotFoundException("Pastoral leadership not found");
        }
        return toDto(entity);
    }

    @POST
    @Transactional
    public Response createPastoralLeadership(CreatePastoralLeadershipRequest request) {
        PastoralLeadershipEntity entity = new PastoralLeadershipEntity();
        entity.id = UUID.randomUUID();
        entity.cityId = request.getCityId();
        entity.userId = request.getUserId() != null ? request.getUserId() : UUID.randomUUID();
        entity.roleLabel = (request.getRoleLabel() != null && !request.getRoleLabel().isBlank())
                ? request.getRoleLabel()
                : "Dirigeant de localité";
        entity.startDate = request.getStartDate() != null ? request.getStartDate() : java.time.LocalDate.now();
        entity.endDate = request.getEndDate();
        entity.persist();
        return Response.status(Response.Status.CREATED).entity(toDto(entity)).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public PastoralLeadershipDto updatePastoralLeadership(@PathParam("id") UUID id, CreatePastoralLeadershipRequest request) {
        PastoralLeadershipEntity entity = PastoralLeadershipEntity.findById(id);
        if (entity == null) {
            throw new NotFoundException("Pastoral leadership not found");
        }
        entity.cityId = request.getCityId();
        entity.userId = request.getUserId() != null ? request.getUserId() : UUID.randomUUID();
        entity.roleLabel = (request.getRoleLabel() != null && !request.getRoleLabel().isBlank())
                ? request.getRoleLabel()
                : "Dirigeant de localité";
        entity.startDate = request.getStartDate() != null ? request.getStartDate() : java.time.LocalDate.now();
        entity.endDate = request.getEndDate();
        return toDto(entity);
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public void deletePastoralLeadership(@PathParam("id") UUID id) {
        if (!PastoralLeadershipEntity.deleteById(id)) {
            throw new NotFoundException("Pastoral leadership not found");
        }
    }

    private PastoralLeadershipDto toDto(PastoralLeadershipEntity entity) {
        PastoralLeadershipDto dto = new PastoralLeadershipDto();
        dto.setId(entity.id);
        dto.setCityId(entity.cityId);
        dto.setUserId(entity.userId);
        dto.setRoleLabel(entity.roleLabel);
        dto.setStartDate(entity.startDate);
        dto.setEndDate(entity.endDate);
        return dto;
    }
}
