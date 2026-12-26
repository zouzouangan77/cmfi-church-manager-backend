package org.cmfi.church.core.members;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "member_assembly_history")
public class MemberAssemblyHistoryEntity extends PanacheEntityBase {

    @Id
    public UUID id;

    @Column(name = "member_id", nullable = false)
    public UUID memberId;

    @Column(name = "from_assembly_id")
    public UUID fromAssemblyId;

    @Column(name = "to_assembly_id", nullable = false)
    public UUID toAssemblyId;

    @Column(name = "transfer_date", nullable = false)
    public LocalDate transferDate = LocalDate.now();

    public String reason;

    @Column(name = "recorded_by")
    public UUID recordedBy;
}
