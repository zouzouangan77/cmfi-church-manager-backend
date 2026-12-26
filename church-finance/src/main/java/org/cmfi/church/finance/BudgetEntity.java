package org.cmfi.church.finance;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "budgets")
public class BudgetEntity extends PanacheEntityBase {

    @Id
    public UUID id;

    @Column(name = "scope_type", nullable = false, length = 30)
    public String scopeType;

    @Column(name = "scope_id", nullable = false)
    public UUID scopeId;

    @Column(name = "period_label", nullable = false, length = 50)
    public String periodLabel;

    @Column(name = "planned_amount", nullable = false, precision = 12, scale = 2)
    public BigDecimal plannedAmount;
}
