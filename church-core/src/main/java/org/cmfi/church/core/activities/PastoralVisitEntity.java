package org.cmfi.church.core.activities;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "pastoral_visits")
public class PastoralVisitEntity extends PanacheEntityBase {

    @Id
    public UUID id;

    @Column(name = "member_id", nullable = false)
    public UUID memberId;

    @Column(name = "alert_id")
    public UUID alertId;

    @Column(name = "visited_by_user_id", nullable = false)
    public UUID visitedByUserId;

    @Column(name = "visit_date", nullable = false)
    public LocalDate visitDate;

    @Column(name = "visit_type", nullable = false, length = 30)
    public String visitType;

    @Column(nullable = false, length = 30)
    public String confidentiality = "RESTRICTED";

    public String notes;
}
