package org.cmfi.church.core.organization;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.cmfi.church.core.contract.model.CreateOrganizationRequest;
import org.cmfi.church.core.contract.model.OrganizationDto;

import java.util.List;
import java.util.UUID;

@Path("/api/v1/organizations")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class OrganizationResource {

    @GET
    public List<OrganizationDto> listOrganizations() {
        return OrganizationEntity.<OrganizationEntity>listAll().stream().map(this::toDto).toList();
    }

    @GET
    @Path("/{id}")
    public OrganizationDto getOrganization(@PathParam("id") UUID id) {
        OrganizationEntity entity = OrganizationEntity.findById(id);
        if (entity == null) {
            throw new NotFoundException("Organization not found");
        }
        return toDto(entity);
    }

    @POST
    @Transactional
    public Response createOrganization(CreateOrganizationRequest request) {
        OrganizationEntity entity = new OrganizationEntity();
        entity.id = UUID.randomUUID();
        entity.name = request.getName();
        entity.country = request.getCountry();
        entity.persist();
        return Response.status(Response.Status.CREATED).entity(toDto(entity)).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public OrganizationDto updateOrganization(@PathParam("id") UUID id, CreateOrganizationRequest request) {
        OrganizationEntity entity = OrganizationEntity.findById(id);
        if (entity == null) {
            throw new NotFoundException("Organization not found");
        }
        entity.name = request.getName();
        entity.country = request.getCountry();
        return toDto(entity);
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public void deleteOrganization(@PathParam("id") UUID id) {
        if (!OrganizationEntity.deleteById(id)) {
            throw new NotFoundException("Organization not found");
        }
    }

    private OrganizationDto toDto(OrganizationEntity entity) {
        OrganizationDto dto = new OrganizationDto();
        dto.setId(entity.id);
        dto.setName(entity.name);
        dto.setCountry(entity.country);
        return dto;
    }
}
