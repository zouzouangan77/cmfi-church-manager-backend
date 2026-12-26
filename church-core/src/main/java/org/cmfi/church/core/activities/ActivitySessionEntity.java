package org.cmfi.church.core.activities;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "activity_sessions")
public class ActivitySessionEntity extends PanacheEntityBase {

    @Id
    public UUID id;

    @Column(name = "activity_id", nullable = false)
    public UUID activityId;

    @Column(name = "sequence_order", nullable = false)
    public int sequenceOrder;

    @Column(name = "session_type", nullable = false, length = 50)
    public String sessionType;

    @Column(name = "start_time")
    public LocalTime startTime;

    @Column(name = "end_time")
    public LocalTime endTime;

    @Column(name = "leader_name", length = 150)
    public String leaderName;

    public String summary;
}
