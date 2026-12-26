package org.cmfi.church.core.organization;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "pastoral_leaderships")
public class PastoralLeadershipEntity extends PanacheEntityBase {

    @Id
    public UUID id;

    @Column(name = "city_id", nullable = false)
    public UUID cityId;

    @Column(name = "user_id", nullable = false)
    public UUID userId;

    @Column(name = "role_label", nullable = false, length = 80)
    public String roleLabel;

    @Column(name = "start_date", nullable = false)
    public LocalDate startDate;

    @Column(name = "end_date")
    public LocalDate endDate;
}
