package com.example.kwality.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

public class PolicyDetailsResponse implements Serializable {
    private String policyNumber;
    private String startDate;
    private String endDate;
    private String startPaymentDate;
    private String endPaymentDate;
    private String subProductName;
    private BigDecimal amount;
    private String policyStatus;
    private String currency;
    private String message;
    private String status;
    private String frequencyName;
    private InsuredPerson insuredPerson;
    private List<Beneficiaries> beneficiaries;

    // Getters
    public String getPolicyNumber() {
        return policyNumber;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getPolicyStatus() {
        return policyStatus;
    }

    public String getCurrency() {
        return currency;
    }

    public InsuredPerson getInsuredPerson() {
        return insuredPerson;
    }

    public void setPolicyNumber(String policyNumber) {
        this.policyNumber = policyNumber;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setPolicyStatus(String policyStatus) {
        this.policyStatus = policyStatus;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setInsuredPerson(InsuredPerson insuredPerson) {
        this.insuredPerson = insuredPerson;
    }

    public String getStartPaymentDate() {
        return startPaymentDate;
    }

    public void setStartPaymentDate(String startPaymentDate) {
        this.startPaymentDate = startPaymentDate;
    }

    public String getEndPaymentDate() {
        return endPaymentDate;
    }

    public void setEndPaymentDate(String endPaymentDate) {
        this.endPaymentDate = endPaymentDate;
    }

    public String getSubProductName() {
        return subProductName;
    }

    public void setSubProductName(String subProductName) {
        this.subProductName = subProductName;
    }

    public String getFrequencyName() {
        return frequencyName;
    }

    public void setFrequencyName(String frequencyName) {
        this.frequencyName = frequencyName;
    }

    public List<Beneficiaries> getBeneficiaries() {
        return beneficiaries;
    }

    public void setBeneficiaries(List<Beneficiaries> beneficiaries) {
        this.beneficiaries = beneficiaries;
    }

    @Override
    public String toString() {
        return "PolicyDetailsResponse{" +
                "policyNumber='" + policyNumber + '\'' +
                ", startDate='" + startDate + '\'' +
                ", endDate='" + endDate + '\'' +
                ", startPaymentDate='" + startPaymentDate + '\'' +
                ", endPaymentDate='" + endPaymentDate + '\'' +
                ", subProductName='" + subProductName + '\'' +
                ", amount=" + amount +
                ", policyStatus='" + policyStatus + '\'' +
                ", currency='" + currency + '\'' +
                ", message='" + message + '\'' +
                ", status='" + status + '\'' +
                ", frequencyName='" + frequencyName + '\'' +
                ", insuredPerson=" + insuredPerson +
                ", beneficiaries=" + beneficiaries +
                '}';
    }
}

