package org.cmfi.church.core.prayer;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "prayer_requests")
public class PrayerRequestEntity extends PanacheEntityBase {

    @Id
    public UUID id;

    @Column(nullable = false, length = 200)
    public String title;

    @Column(nullable = false)
    public String description;

    @Column(nullable = false, length = 40)
    public String category;

    @Column(nullable = false, length = 30)
    public String confidentiality;

    @Column(nullable = false, length = 40)
    public String status = "NEW";

    @Column(name = "formulated_at", nullable = false)
    public LocalDate formulatedAt = LocalDate.now();

    @Column(name = "answered_at")
    public LocalDate answeredAt;

    @Column(name = "testimony_communicated_at")
    public LocalDate testimonyCommunicatedAt;

    @Column(name = "origin_assembly_id")
    public UUID originAssemblyId;

    @Column(name = "concerned_member_id")
    public UUID concernedMemberId;

    @Column(name = "created_by_user_id", nullable = false)
    public UUID createdByUserId;

    @Column(name = "assigned_to_user_id")
    public UUID assignedToUserId;
}
