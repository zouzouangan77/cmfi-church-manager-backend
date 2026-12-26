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
}
