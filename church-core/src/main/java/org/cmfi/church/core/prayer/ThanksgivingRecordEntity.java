package org.cmfi.church.core.prayer;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "thanksgiving_records")
public class ThanksgivingRecordEntity extends PanacheEntityBase {

    @Id
    public UUID id;

    @Column(nullable = false, length = 200)
    public String title;

    @Column(nullable = false)
    public String description;

    @Column(name = "prayer_request_id")
    public UUID prayerRequestId;

    @Column(name = "origin_assembly_id")
    public UUID originAssemblyId;

    @Column(name = "declarant_name", length = 150)
    public String declarantName;

    @Column(name = "event_date")
    public LocalDate eventDate;

    @Column(name = "communicated_at", nullable = false)
    public LocalDate communicatedAt = LocalDate.now();

    @Column(nullable = false, length = 30)
    public String confidentiality;
}
