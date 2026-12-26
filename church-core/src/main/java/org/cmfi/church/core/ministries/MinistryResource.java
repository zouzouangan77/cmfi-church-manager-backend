package org.cmfi.church.core.ministries;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.cmfi.church.core.contract.model.CreateMinistryRequest;
import org.cmfi.church.core.contract.model.MinistryDto;

import java.util.List;
import java.util.UUID;

@Path("/api/v1/ministries")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MinistryResource {

    @GET
    public List<MinistryDto> listMinistries() {
        return MinistryEntity.<MinistryEntity>listAll().stream().map(this::toDto).toList();
    }

    @GET
    @Path("/{id}")
    public MinistryDto getMinistry(@PathParam("id") UUID id) {
        MinistryEntity entity = MinistryEntity.findById(id);
        if (entity == null) {
            throw new NotFoundException("Ministry not found");
        }
        return toDto(entity);
    }

    @POST
    @Transactional
    public Response createMinistry(CreateMinistryRequest request) {
        MinistryEntity entity = new MinistryEntity();
        entity.id = UUID.randomUUID();
        entity.organizationId = request.getOrganizationId();
        entity.name = request.getName();
        entity.description = request.getDescription();
        entity.persist();
        return Response.status(Response.Status.CREATED).entity(toDto(entity)).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public MinistryDto updateMinistry(@PathParam("id") UUID id, CreateMinistryRequest request) {
        MinistryEntity entity = MinistryEntity.findById(id);
        if (entity == null) {
            throw new NotFoundException("Ministry not found");
        }
        entity.organizationId = request.getOrganizationId();
        entity.name = request.getName();
        entity.description = request.getDescription();
        return toDto(entity);
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public void deleteMinistry(@PathParam("id") UUID id) {
        if (!MinistryEntity.deleteById(id)) {
            throw new NotFoundException("Ministry not found");
        }
    }

    private MinistryDto toDto(MinistryEntity entity) {
        MinistryDto dto = new MinistryDto();
        dto.setId(entity.id);
        dto.setOrganizationId(entity.organizationId);
        dto.setName(entity.name);
        dto.setDescription(entity.description);
        return dto;
    }
}
