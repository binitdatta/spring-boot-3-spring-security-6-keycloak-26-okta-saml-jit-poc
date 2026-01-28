package com.rollingstone.spdir.api.dto;


import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.Set;

public class UserUpsertRequest {

    @NotBlank public String externalId;      // immutable from Okta (recommended) or broker subject
    @NotBlank public String username;
    @NotBlank @Email public String email;

    public String firstName;
    public String lastName;

    public LocalDate dateOfBirth;

    // Strongly avoid raw SSN in transit unless required; if required, do not persist raw.
    public String ssn; // accepted but must be tokenized/encrypted in service layer

    public String phone;

    @Valid
    public Set<AddressDto> addresses;

    // Okta-driven groups/roles on login
    public Set<String> roles;
    public Set<String> groups;

    // optional: reconciliation strategy, default OVERWRITE
    @NotNull public ReconcileMode reconcileMode = ReconcileMode.OVERWRITE;

    public enum ReconcileMode { OVERWRITE, MERGE }

    public String getExternalId() {
        return externalId;
    }

    public void setExternalId(String externalId) {
        this.externalId = externalId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getSsn() {
        return ssn;
    }

    public void setSsn(String ssn) {
        this.ssn = ssn;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Set<AddressDto> getAddresses() {
        return addresses;
    }

    public void setAddresses(Set<AddressDto> addresses) {
        this.addresses = addresses;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public void setRoles(Set<String> roles) {
        this.roles = roles;
    }

    public Set<String> getGroups() {
        return groups;
    }

    public void setGroups(Set<String> groups) {
        this.groups = groups;
    }

    public ReconcileMode getReconcileMode() {
        return reconcileMode;
    }

    public void setReconcileMode(ReconcileMode reconcileMode) {
        this.reconcileMode = reconcileMode;
    }
}

