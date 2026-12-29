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

    public record PastoralLeadershipPageResult(List<PastoralLeadershipDto> items, long total, int page, int size) {
    }

    @GET
    @Path("/search")
    public PastoralLeadershipPageResult searchPastoralLeaderships(
            @QueryParam("country") String country,
            @QueryParam("q") String q,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("10") int size) {
        int safeSize = Math.max(1, Math.min(size, 100));
        int safePage = Math.max(0, page);
        StringBuilder query = new StringBuilder("1 = 1");
        java.util.Map<String, Object> params = new java.util.HashMap<>();
        if (country != null && !country.isBlank()) {
            query.append(" and cityId in (select c.id from CityEntity c where lower(c.country) = lower(:country))");
            params.put("country", country.trim());
        }
        if (q != null && !q.isBlank()) {
            query.append(" and (lower(roleLabel) like :q or cityId in (select c.id from CityEntity c where lower(c.name) like :q or lower(c.country) like :q))");
            params.put("q", "%" + q.trim().toLowerCase() + "%");
        }
        io.quarkus.hibernate.orm.panache.PanacheQuery<PastoralLeadershipEntity> pq =
                PastoralLeadershipEntity.find(query + " order by startDate desc, roleLabel asc", params);
        long total = pq.count();
        List<PastoralLeadershipDto> items = pq.page(io.quarkus.panache.common.Page.of(safePage, safeSize))
                .list().stream().map(this::toDto).toList();
        return new PastoralLeadershipPageResult(items, total, safePage, safeSize);
    }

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
