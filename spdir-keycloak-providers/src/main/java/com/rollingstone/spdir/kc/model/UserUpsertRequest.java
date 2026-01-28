package com.rollingstone.spdir.kc.model;

import java.util.Set;

public class UserUpsertRequest {
    public String externalId;
    public String username;
    public String email;
    public String firstName;
    public String lastName;
    public String phone;

    public String dateOfBirth; // "YYYY-MM-DD" to keep mapping simple
    public String ssn;         // optional; strongly recommend NOT sending unless required

    public Set<AddressDto> addresses;
    public Set<String> roles;
    public Set<String> groups;
    public String reconcileMode = "OVERWRITE";
}
