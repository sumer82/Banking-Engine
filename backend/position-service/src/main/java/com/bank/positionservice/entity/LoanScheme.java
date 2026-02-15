package com.bank.positionservice.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "loan_scheme")
public class LoanScheme {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "interest_rate", nullable = false, length = 50)
    private String interestRate;

    @Column(nullable = false, length = 50)
    private String tenure;

    @Column(name = "kyc_required", nullable = false)
    private Boolean kycRequired;

    @Column(name = "bg_color", length = 20)
    private String bgColor;

    @Column(length = 100)
    private String icon;
    
    private String createdBy;
    private LocalDateTime createdAt;
    private String updatedBy;
    private LocalDateTime updatedAt;

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(String interestRate) {
        this.interestRate = interestRate;
    }

    public String getTenure() {
        return tenure;
    }

    public void setTenure(String tenure) {
        this.tenure = tenure;
    }

    public Boolean getKycRequired() {
        return kycRequired;
    }

    public void setKycRequired(Boolean kycRequired) {
        this.kycRequired = kycRequired;
    }

    public String getBgColor() {
        return bgColor;
    }

    public void setBgColor(String bgColor) {
        this.bgColor = bgColor;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }
}

