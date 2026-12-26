package org.cmfi.church.core.organization;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.cmfi.church.core.contract.model.CityDto;
import org.cmfi.church.core.contract.model.CreateCityRequest;

import java.util.List;
import java.util.UUID;

@Path("/api/v1/cities")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CityResource {

    @GET
    public List<CityDto> listCities() {
        return CityEntity.<CityEntity>listAll().stream().map(this::toDto).toList();
    }

    @GET
    @Path("/{id}")
    public CityDto getCity(@PathParam("id") UUID id) {
        CityEntity entity = CityEntity.findById(id);
        if (entity == null) {
            throw new NotFoundException("City not found");
        }
        return toDto(entity);
    }

    @POST
    @Transactional
    public Response createCity(CreateCityRequest request) {
        CityEntity entity = new CityEntity();
        entity.id = UUID.randomUUID();
        entity.organizationId = request.getOrganizationId();
        entity.name = request.getName();
        entity.country = request.getCountry();
        entity.isPilot = Boolean.TRUE.equals(request.getIsPilot());
        entity.persist();
        return Response.status(Response.Status.CREATED).entity(toDto(entity)).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public CityDto updateCity(@PathParam("id") UUID id, CreateCityRequest request) {
        CityEntity entity = CityEntity.findById(id);
        if (entity == null) {
            throw new NotFoundException("City not found");
        }
        entity.organizationId = request.getOrganizationId();
        entity.name = request.getName();
        entity.country = request.getCountry();
        entity.isPilot = Boolean.TRUE.equals(request.getIsPilot());
        return toDto(entity);
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public void deleteCity(@PathParam("id") UUID id) {
        if (!CityEntity.deleteById(id)) {
            throw new NotFoundException("City not found");
        }
    }

    private CityDto toDto(CityEntity entity) {
        CityDto dto = new CityDto();
        dto.setId(entity.id);
        dto.setOrganizationId(entity.organizationId);
        dto.setName(entity.name);
        dto.setCountry(entity.country);
        dto.setIsPilot(entity.isPilot);
        return dto;
    }
}
