package org.cmfi.church.core.activities;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "activity_attendance")
public class ActivityAttendanceEntity extends PanacheEntityBase {

    @Id
    public UUID id;

    @Column(name = "activity_id", nullable = false)
    public UUID activityId;

    @Column(name = "member_id", nullable = false)
    public UUID memberId;

    @Column(nullable = false, length = 30)
    public String status;

    @Column(name = "participated_breaking_of_bread", nullable = false)
    public boolean participatedBreakingOfBread = false;
}
