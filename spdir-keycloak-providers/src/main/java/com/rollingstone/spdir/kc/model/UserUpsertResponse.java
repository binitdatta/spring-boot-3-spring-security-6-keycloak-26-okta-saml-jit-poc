package com.rollingstone.spdir.kc.model;

import java.util.Set;

public class UserUpsertResponse {
    public Long userId;
    public String externalId;
    public String username;
    public String email;
    public Set<String> roles;
    public Set<String> groups;
    public String updatedAt;
}
