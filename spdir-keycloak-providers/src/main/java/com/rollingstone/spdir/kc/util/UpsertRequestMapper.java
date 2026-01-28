package com.rollingstone.spdir.kc.util;

import com.rollingstone.spdir.kc.model.UserUpsertRequest;
import org.keycloak.models.GroupModel;
import org.keycloak.models.RoleModel;
import org.keycloak.models.UserModel;

import java.util.Set;
import java.util.stream.Collectors;

public class UpsertRequestMapper {

    public UserUpsertRequest fromUser(UserModel user, String externalId) {
        UserUpsertRequest r = new UserUpsertRequest();

        // Correlation identity (Okta GUID recommended; or brokered subject)
        r.externalId = externalId;

        r.username = user.getUsername();
        r.email = user.getEmail();
        r.firstName = user.getFirstName();
        r.lastName = user.getLastName();

        // Optional attributes you may have mapped from SAML to user attributes
        r.phone = firstAttr(user, "phone");
        r.dateOfBirth = firstAttr(user, "dateOfBirth"); // ensure "YYYY-MM-DD" if you use it
        // r.ssn = firstAttr(user, "ssn"); // strongly recommend not sending

        // Map Keycloak realm/user role assignments if you want to drive SP roles from KC
        // Often you map Okta groups -> KC groups -> SP groups. Choose your strategy.
        r.roles = roleNames(user);
        r.groups = groupNames(user);

        r.reconcileMode = "OVERWRITE";
        return r;
    }

    private static String firstAttr(UserModel user, String key) {
        var v = user.getFirstAttribute(key);
        return (v == null || v.isBlank()) ? null : v;
    }

    private static Set<String> roleNames(UserModel user) {
        return user.getRoleMappingsStream()
                .map(RoleModel::getName)
                .collect(Collectors.toSet());
    }

    private static Set<String> groupNames(UserModel user) {
        return user.getGroupsStream()
                .map(GroupModel::getName) // or getPath() if you need full path
                .collect(Collectors.toSet());
    }
}
