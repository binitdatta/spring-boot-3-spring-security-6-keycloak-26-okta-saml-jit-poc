package com.rollingstone.spdir.domain;


import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "sp_user")
public class SpUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "external_id", nullable = false, length = 128, unique = true)
    private String externalId;

    @Column(nullable = false)
    private String username;

    @Column(nullable = false)
    private String email;

    private String firstName;
    private String lastName;

    private LocalDate dateOfBirth;

    // store tokenized/encrypted representation, not raw SSN
    private String ssnToken;

    private String phone;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<SpAddress> addresses = new HashSet<>();

    @ManyToMany
    @JoinTable(
            name = "sp_user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<SpRole> roles = new HashSet<>();

    @ManyToMany
    @JoinTable(
            name = "sp_user_groups",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "group_id")
    )
    private Set<SpGroup> groups = new HashSet<>();

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(nullable = false)
    private Instant updatedAt = Instant.now();

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = Instant.now();
    }

    // helpers
    public void addAddress(SpAddress a) {
        a.setUser(this);
        addresses.add(a);
    }

    public void clearAddresses() {
        addresses.forEach(a -> a.setUser(null));
        addresses.clear();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public String getSsnToken() {
        return ssnToken;
    }

    public void setSsnToken(String ssnToken) {
        this.ssnToken = ssnToken;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Set<SpAddress> getAddresses() {
        return addresses;
    }

    public void setAddresses(Set<SpAddress> addresses) {
        this.addresses = addresses;
    }

    public Set<SpRole> getRoles() {
        return roles;
    }

    public void setRoles(Set<SpRole> roles) {
        this.roles = roles;
    }

    public Set<SpGroup> getGroups() {
        return groups;
    }

    public void setGroups(Set<SpGroup> groups) {
        this.groups = groups;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
