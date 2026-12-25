package com.certed.trainerbackend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Column;
import com.certed.trainerbackend.entity.AccountStatus;

@Entity
@Table(
    name = "partners",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_partner_gst",
            columnNames = "gst"
        ),
        @UniqueConstraint(
            name = "uk_partner_pan",
            columnNames = "pan"
        ),
        @UniqueConstraint(
            name = "uk_partner_email",
            columnNames = "email"
        )
    }
)
public class Partner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    // =====================================================
    // COMPANY DETAILS
    // =====================================================

    @Column(name = "company_name")
    private String companyName;

    @Column(name = "company_type")
    private String companyType;

    @Column(name = "website")
    private String website;


    // GST - UNIQUE
    @Column(
        name = "gst",
        unique = true,
        length = 255
    )
    private String gst;


    // PAN - UNIQUE
    @Column(
        name = "pan",
        unique = true,
        length = 255
    )
    private String pan;


    // =====================================================
    // CONTACT PERSON
    // =====================================================

    @Column(name = "name")
    private String name;

    @Column(name = "designation")
    private String designation;

    @Column(name = "mobile")
    private String mobile;


    // EMAIL - UNIQUE
    @Column(
        name = "email",
        unique = true,
        nullable = false,
        length = 255
    )
    private String email;


    // =====================================================
    // ADDRESS
    // =====================================================

    @Column(name = "state")
    private String state;

    @Column(name = "city")
    private String city;

    @Column(name = "address")
    private String address;

    @Column(name = "pincode")
    private String pincode;


    // =====================================================
    // REMARK
    // =====================================================

    @Column(name = "remark")
    private String remark;


@Enumerated(EnumType.STRING)
@Column(name = "account_status", nullable = false)
private AccountStatus accountStatus = AccountStatus.INACTIVE;

    // =====================================================
    // STATUS
    // =====================================================

    @Enumerated(EnumType.STRING)
    @Column(
        name = "status",
        nullable = false
    )
    private PartnerStatus status = PartnerStatus.PENDING;


    // =====================================================
    // COMPANY DETAILS RELATION
    // =====================================================

    @OneToOne(
    mappedBy = "partner",
    cascade = CascadeType.ALL,
    orphanRemoval = true,
    fetch = FetchType.LAZY
)
@JsonIgnore
private CompanyDetails companyDetails;

    // =====================================================
    // DEFAULT CONSTRUCTOR
    // =====================================================

    public Partner() {
        this.status = PartnerStatus.PENDING;
    }


    // =====================================================
    // GET ID
    // =====================================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }



public AccountStatus getAccountStatus() {
    return accountStatus;
}

public void setAccountStatus(AccountStatus accountStatus) {
    this.accountStatus = accountStatus;
}


    // =====================================================
    // COMPANY DETAILS
    // =====================================================

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }


    public String getCompanyType() {
        return companyType;
    }

    public void setCompanyType(String companyType) {
        this.companyType = companyType;
    }


    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }


    // =====================================================
    // GST
    // =====================================================

    public String getGst() {
        return gst;
    }

    public void setGst(String gst) {
        this.gst = gst;
    }


    // =====================================================
    // PAN
    // =====================================================

    public String getPan() {
        return pan;
    }

    public void setPan(String pan) {
        this.pan = pan;
    }


    // =====================================================
    // CONTACT PERSON
    // =====================================================

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }


    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }


    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }


    // =====================================================
    // EMAIL
    // =====================================================

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }


    // =====================================================
    // ADDRESS
    // =====================================================

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }


    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }


    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }


    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }


    // =====================================================
    // REMARK
    // =====================================================

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }


    // =====================================================
    // STATUS
    // =====================================================

    public PartnerStatus getStatus() {
        return status;
    }

    public void setStatus(PartnerStatus status) {
        this.status = status;
    }


    // =====================================================
    // COMPANY DETAILS GETTER / SETTER
    // =====================================================

    public CompanyDetails getCompanyDetails() {
        return companyDetails;
    }

    public void setCompanyDetails(
            CompanyDetails companyDetails) {

        this.companyDetails = companyDetails;

        if (companyDetails != null &&
            companyDetails.getPartner() != this) {

            companyDetails.setPartner(this);
        }
    }
}