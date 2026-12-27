package org.cmfi.church.core.organization;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "house_assemblies")
public class HouseAssemblyEntity extends PanacheEntityBase {

    @Id
    public UUID id;

    @Column(name = "city_id", nullable = false)
    public UUID cityId;

    @Column(name = "pastoral_leadership_id")
    public UUID pastoralLeadershipId;

    @Column(nullable = false, length = 150)
    public String name;

    @Column(length = 150)
    public String neighborhood;

    @Column(name = "meeting_place", length = 255)
    public String meetingPlace;

    @Column(name = "usual_day", length = 20)
    public String usualDay;

    @Column(name = "usual_time")
    public java.time.LocalTime usualTime;

    @Column(nullable = false, length = 30)
    public String status = "ACTIVE";

    @Column(name = "created_at", nullable = false)
    public OffsetDateTime createdAt = OffsetDateTime.now();

    /**
     * Returns the IDs of the assemblies visible within the given scope,
     * or {@code null} when no filter applies (global scope).
     * Filters are cumulative: an assembly must match every provided criterion.
     */
    public static java.util.List<UUID> scopedIds(UUID pastoralLeadershipId, UUID assemblyId, String country) {
        if (pastoralLeadershipId == null && assemblyId == null && (country == null || country.isBlank())) {
            return null;
        }
        StringBuilder query = new StringBuilder("1 = 1");
        java.util.Map<String, Object> params = new java.util.HashMap<>();
        if (pastoralLeadershipId != null) {
            query.append(" and pastoralLeadershipId = :leadership");
            params.put("leadership", pastoralLeadershipId);
        }
        if (assemblyId != null) {
            query.append(" and id = :assembly");
            params.put("assembly", assemblyId);
        }
        if (country != null && !country.isBlank()) {
            query.append(" and cityId in (select c.id from CityEntity c where lower(c.country) = lower(:country))");
            params.put("country", country.trim());
        }
        return HouseAssemblyEntity.<HouseAssemblyEntity>list(query.toString(), params)
                .stream().map(a -> a.id).toList();
    }
}
