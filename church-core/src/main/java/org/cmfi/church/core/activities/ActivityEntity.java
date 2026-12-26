package org.cmfi.church.core.activities;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "activities")
public class ActivityEntity extends PanacheEntityBase {

    @Id
    public UUID id;

    @Column(nullable = false, length = 200)
    public String title;

    @Column(name = "activity_type", nullable = false, length = 50)
    public String activityType;

    @Column(name = "organizing_assembly_id")
    public UUID organizingAssemblyId;

    @Column(name = "city_id", nullable = false)
    public UUID cityId;

    @Column(name = "event_id")
    public UUID eventId;

    @Column(name = "activity_date", nullable = false)
    public LocalDate activityDate;

    @Column(name = "start_time", nullable = false)
    public LocalTime startTime;

    @Column(name = "end_time")
    public LocalTime endTime;

    @Column(length = 255)
    public String location;

    @Column(name = "speaker_name", length = 150)
    public String speakerName;

    @Column(length = 200)
    public String theme;

    @Column(name = "bible_references", length = 255)
    public String bibleReferences;

    @Column(name = "teaching_summary")
    public String teachingSummary;

    @Column(name = "has_breaking_of_bread", nullable = false)
    public boolean hasBreakingOfBread = false;
}
