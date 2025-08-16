package com.example.kwality.model;

import java.io.Serializable;
import java.math.BigDecimal;

public class Beneficiaries implements Serializable {
    public BigDecimal totalCharge;
    public String createdDate;
    public String dateOfBirth;
    public String relationshipName;
    public String name;

    public BigDecimal getTotalCharge() {
        return totalCharge;
    }

    public void setTotalCharge(BigDecimal totalCharge) {
        this.totalCharge = totalCharge;
    }

    public String getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(String createdDate) {
        this.createdDate = createdDate;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getRelationshipName() {
        return relationshipName;
    }

    public void setRelationshipName(String relationshipName) {
        this.relationshipName = relationshipName;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "Beneficiaries{" +
                "totalCharge=" + totalCharge +
                ", createdDate='" + createdDate + '\'' +
                ", dateOfBirth='" + dateOfBirth + '\'' +
                ", relationshipName='" + relationshipName + '\'' +
                ", name='" + name + '\'' +
                '}';
    }
}
