package org.cmfi.church.core.evangelism;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "evangelism_contacts")
public class EvangelismContactEntity extends PanacheEntityBase {

    @Id
    public UUID id;

    @Column(name = "action_id")
    public UUID actionId;

    @Column(name = "first_name", nullable = false, length = 100)
    public String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    public String lastName;

    @Column(length = 40)
    public String phone;

    @Column(name = "consent_recorded", nullable = false)
    public boolean consentRecorded = true;

    @Column(nullable = false, length = 30)
    public String status = "TO_CONTACT";

    public String notes;

    @Column(name = "created_at", nullable = false)
    public OffsetDateTime createdAt = OffsetDateTime.now();
}
