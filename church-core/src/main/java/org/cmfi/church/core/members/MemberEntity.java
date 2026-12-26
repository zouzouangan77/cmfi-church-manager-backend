package org.cmfi.church.core.members;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "members")
public class MemberEntity extends PanacheEntityBase {

    @Id
    public UUID id;

    @Column(name = "first_name", nullable = false, length = 100)
    public String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    public String lastName;

    @Column(name = "photo_url", length = 500)
    public String photoUrl;

    @Column(length = 40)
    public String phone;

    @Column(length = 255)
    public String address;

    @Column(name = "current_assembly_id", nullable = false)
    public UUID currentAssemblyId;

    @Column(name = "current_discipler_id")
    public UUID currentDisciplerId;

    @Column(name = "ecclesiastical_status", nullable = false, length = 40)
    public String ecclesiasticalStatus = "NEW_CONTACT";

    @Column(name = "baptism_status", nullable = false, length = 30)
    public String baptismStatus = "UNKNOWN";

    @Column(name = "baptism_date")
    public LocalDate baptismDate;

    @Column(name = "joined_at", nullable = false)
    public LocalDate joinedAt = LocalDate.now();

    @Column(name = "created_at", nullable = false)
    public OffsetDateTime createdAt = OffsetDateTime.now();
}
