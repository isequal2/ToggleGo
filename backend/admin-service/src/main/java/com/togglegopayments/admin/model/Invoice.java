package com.togglegopayments.admin.model;

import com.togglegopayments.common.model.TenantAware;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "invoices", indexes = {
    @Index(name = "idx_tenant_period", columnList = "tenant_id,invoice_month,invoice_year"),
    @Index(name = "idx_tenant_status", columnList = "tenant_id,status")
})
public class Invoice extends TenantAware {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "invoice_number", nullable = false, unique = true)
    private String invoiceNumber;
    
    @Column(name = "invoice_month", nullable = false)
    private Integer invoiceMonth; // 1-12
    
    @Column(name = "invoice_year", nullable = false)
    private Integer invoiceYear;
    
    @Column(name = "subtotal", nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;
    
    @Column(name = "tax", precision = 10, scale = 2)
    private BigDecimal tax;
    
    @Column(name = "total", nullable = false, precision = 10, scale = 2)
    private BigDecimal total;
    
    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private InvoiceStatus status = InvoiceStatus.PENDING;
    
    @Column(name = "due_date", nullable = false)
    private java.time.LocalDate dueDate;
    
    @Column(name = "paid_date")
    private java.time.LocalDate paidDate;
    
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public String getInvoiceNumber() {
        return invoiceNumber;
    }
    
    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }
    
    public Integer getInvoiceMonth() {
        return invoiceMonth;
    }
    
    public void setInvoiceMonth(Integer invoiceMonth) {
        this.invoiceMonth = invoiceMonth;
    }
    
    public Integer getInvoiceYear() {
        return invoiceYear;
    }
    
    public void setInvoiceYear(Integer invoiceYear) {
        this.invoiceYear = invoiceYear;
    }
    
    public BigDecimal getSubtotal() {
        return subtotal;
    }
    
    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
    
    public BigDecimal getTax() {
        return tax;
    }
    
    public void setTax(BigDecimal tax) {
        this.tax = tax;
    }
    
    public BigDecimal getTotal() {
        return total;
    }
    
    public void setTotal(BigDecimal total) {
        this.total = total;
    }
    
    public InvoiceStatus getStatus() {
        return status;
    }
    
    public void setStatus(InvoiceStatus status) {
        this.status = status;
    }
    
    public java.time.LocalDate getDueDate() {
        return dueDate;
    }
    
    public void setDueDate(java.time.LocalDate dueDate) {
        this.dueDate = dueDate;
    }
    
    public java.time.LocalDate getPaidDate() {
        return paidDate;
    }
    
    public void setPaidDate(java.time.LocalDate paidDate) {
        this.paidDate = paidDate;
    }
    
    public enum InvoiceStatus {
        PENDING,
        PAID,
        OVERDUE,
        CANCELLED
    }
}

