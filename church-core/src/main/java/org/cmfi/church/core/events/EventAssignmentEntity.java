package org.cmfi.church.core.events;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "event_assignments")
public class EventAssignmentEntity extends PanacheEntityBase {

    @Id
    public UUID id;

    @Column(name = "team_id", nullable = false)
    public UUID teamId;

    @Column(name = "member_id", nullable = false)
    public UUID memberId;

    @Column(name = "assignment_mode", nullable = false, length = 30)
    public String assignmentMode = "DIRECT";

    @Column(nullable = false, length = 20)
    public String status = "PENDING";

    @Column(name = "mission_description")
    public String missionDescription;
}
