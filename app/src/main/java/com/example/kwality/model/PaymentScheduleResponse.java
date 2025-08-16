package com.example.kwality.model;

import java.io.Serializable;
import java.math.BigDecimal;

public class PaymentScheduleResponse implements Serializable {
    private BigDecimal repaymentAmount;
    private String createdDate;
    private String lastAttempt;
    private String paymentStatus;
    private String policyNumber;
    private String repaymentMonth;
    private int repaymentYear;
    private Boolean normalPayment;

    public BigDecimal getRepaymentAmount() {
        return repaymentAmount;
    }

    public void setRepaymentAmount(BigDecimal repaymentAmount) {
        this.repaymentAmount = repaymentAmount;
    }

    public String getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(String createdDate) {
        this.createdDate = createdDate;
    }

    public String getLastAttempt() {
        return lastAttempt;
    }

    public void setLastAttempt(String lastAttempt) {
        this.lastAttempt = lastAttempt;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getPolicyNumber() {
        return policyNumber;
    }

    public void setPolicyNumber(String policyNumber) {
        this.policyNumber = policyNumber;
    }

    public String getRepaymentMonth() {
        return repaymentMonth;
    }

    public void setRepaymentMonth(String repaymentMonth) {
        this.repaymentMonth = repaymentMonth;
    }

    public int getRepaymentYear() {
        return repaymentYear;
    }

    public void setRepaymentYear(int repaymentYear) {
        this.repaymentYear = repaymentYear;
    }

    public Boolean getNormalPayment() {
        return normalPayment;
    }

    public void setNormalPayment(Boolean normalPayment) {
        this.normalPayment = normalPayment;
    }

    @Override
    public String toString() {
        return "PaymentScheduleResponse{" +
                "repaymentAmount=" + repaymentAmount +
                ", createdDate='" + createdDate + '\'' +
                ", lastAttempt='" + lastAttempt + '\'' +
                ", paymentStatus='" + paymentStatus + '\'' +
                ", policyNumber='" + policyNumber + '\'' +
                ", repaymentMonth='" + repaymentMonth + '\'' +
                ", repaymentYear=" + repaymentYear +
                ", normalPayment=" + normalPayment +
                '}';
    }
}
