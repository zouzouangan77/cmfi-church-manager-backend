package org.cmfi.church.core.prayer;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "prayer_request_updates")
public class PrayerRequestUpdateEntity extends PanacheEntityBase {

    @Id
    public UUID id;

    @Column(name = "prayer_request_id", nullable = false)
    public UUID prayerRequestId;

    @Column(name = "update_note", nullable = false)
    public String updateNote;

    @Column(name = "new_status", length = 40)
    public String newStatus;

    @Column(name = "updated_by_user_id", nullable = false)
    public UUID updatedByUserId;

    @Column(name = "created_at", nullable = false)
    public OffsetDateTime createdAt = OffsetDateTime.now();
}
