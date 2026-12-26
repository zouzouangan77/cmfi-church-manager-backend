package org.cmfi.church.core.events;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "events")
public class EventEntity extends PanacheEntityBase {

    @Id
    public UUID id;

    @Column(nullable = false, length = 200)
    public String title;

    @Column(nullable = false, length = 20)
    public String level;

    @Column(name = "start_date", nullable = false)
    public LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    public LocalDate endDate;

    @Column(length = 255)
    public String location;

    @Column(name = "coordinator_user_id")
    public UUID coordinatorUserId;

    @Column(nullable = false, length = 30)
    public String status = "PLANNED";
}
