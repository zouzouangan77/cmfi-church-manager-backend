package org.cmfi.church.core.evangelism;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "evangelism_actions")
public class EvangelismActionEntity extends PanacheEntityBase {

    @Id
    public UUID id;

    @Column(name = "organizing_assembly_id")
    public UUID organizingAssemblyId;

    @Column(name = "leader_member_id")
    public UUID leaderMemberId;

    @Column(name = "action_date", nullable = false)
    public LocalDate actionDate = LocalDate.now();

    @Column(length = 255)
    public String location;

    @Column(name = "action_type", nullable = false, length = 60)
    public String actionType = "EBL";

    @Column(name = "people_met_count", nullable = false)
    public int peopleMetCount = 0;

    @Column(name = "new_contacts_count", nullable = false)
    public int newContactsCount = 0;

    public String summary;
}
