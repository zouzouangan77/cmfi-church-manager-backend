package org.cmfi.church.finance;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "financial_transactions")
public class FinancialTransactionEntity extends PanacheEntityBase {

    @Id
    public UUID id;

    @Column(name = "scope_type", nullable = false, length = 30)
    public String scopeType;

    @Column(name = "scope_id", nullable = false)
    public UUID scopeId;

    @Column(name = "category_id", nullable = false)
    public UUID categoryId;

    @Column(name = "transaction_type", nullable = false, length = 20)
    public String transactionType;

    @Column(nullable = false, precision = 12, scale = 2)
    public BigDecimal amount;

    @Column(nullable = false, length = 10)
    public String currency = "EUR";

    @Column(name = "transaction_date", nullable = false)
    public LocalDate transactionDate = LocalDate.now();

    @Column(name = "receipt_url", length = 500)
    public String receiptUrl;

    public String description;

    @Column(name = "recorded_by_user_id", nullable = false)
    public UUID recordedByUserId;

    @Column(name = "created_at", nullable = false)
    public OffsetDateTime createdAt = OffsetDateTime.now();
}
