package org.cmfi.church.core.organization;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.cmfi.church.core.contract.model.CreateHouseAssemblyRequest;
import org.cmfi.church.core.contract.model.HouseAssemblyDto;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Path("/api/v1/assemblies")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class HouseAssemblyResource {

    @GET
    public List<HouseAssemblyDto> listAssemblies(@jakarta.ws.rs.QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId) {
        List<HouseAssemblyEntity> list = pastoralLeadershipId != null
                ? HouseAssemblyEntity.list("pastoralLeadershipId", pastoralLeadershipId)
                : HouseAssemblyEntity.listAll();
        return list.stream().map(this::toDto).toList();
    }

    @POST
    @Transactional
    public Response createAssembly(CreateHouseAssemblyRequest request) {
        HouseAssemblyEntity entity = new HouseAssemblyEntity();
        entity.id = UUID.randomUUID();
        entity.cityId = request.getCityId();
        entity.name = request.getName();
        entity.neighborhood = request.getNeighborhood();
        entity.meetingPlace = request.getMeetingPlace();
        entity.usualDay = request.getUsualDay();
        if (request.getUsualTime() != null && !request.getUsualTime().isBlank()) {
            entity.usualTime = LocalTime.parse(request.getUsualTime());
        }
        entity.persist();
        return Response.status(Response.Status.CREATED).entity(toDto(entity)).build();
    }

    private HouseAssemblyDto toDto(HouseAssemblyEntity entity) {
        HouseAssemblyDto dto = new HouseAssemblyDto();
        dto.setId(entity.id);
        dto.setCityId(entity.cityId);
        dto.setName(entity.name);
        dto.setNeighborhood(entity.neighborhood);
        dto.setMeetingPlace(entity.meetingPlace);
        dto.setUsualDay(entity.usualDay);
        dto.setUsualTime(entity.usualTime != null ? entity.usualTime.toString() : null);
        dto.setStatus(entity.status);
        return dto;
    }
}
