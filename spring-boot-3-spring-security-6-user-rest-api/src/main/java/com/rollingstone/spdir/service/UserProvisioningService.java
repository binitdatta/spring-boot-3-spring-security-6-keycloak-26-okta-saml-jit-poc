package com.rollingstone.spdir.service;



import com.rollingstone.spdir.api.dto.UserUpsertRequest;
import com.rollingstone.spdir.api.dto.UserUpsertResponse;
import com.rollingstone.spdir.domain.SpAddress;
import com.rollingstone.spdir.domain.SpGroup;
import com.rollingstone.spdir.domain.SpRole;
import com.rollingstone.spdir.domain.SpUser;
import com.rollingstone.spdir.repository.SpGroupRepository;
import com.rollingstone.spdir.repository.SpRoleRepository;
import com.rollingstone.spdir.repository.SpUserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserProvisioningService {

    private final SpUserRepository userRepo;
    private final SpRoleRepository roleRepo;
    private final SpGroupRepository groupRepo;
    private final SsnProtector ssnProtector;

    public UserProvisioningService(
            SpUserRepository userRepo,
            SpRoleRepository roleRepo,
            SpGroupRepository groupRepo,
            SsnProtector ssnProtector
    ) {
        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
        this.groupRepo = groupRepo;
        this.ssnProtector = ssnProtector;
    }

    /**
     * Called by Keycloak extension (service account token).
     * Requires provisioning role AND (optionally) a group authority check.
     */
//    @PreAuthorize("hasRole('spdir.user.upsert') and hasAnyAuthority('GROUP_iam-system','GROUP_platform')")
    @PreAuthorize("hasRole('spdir.user.upsert')")
    @Transactional
    public UserUpsertResponse upsert(UserUpsertRequest req) {

        SpUser user = userRepo.findByExternalId(req.externalId)
                .orElseGet(SpUser::new);

        boolean isNew = (user.getId() == null);

        user.setExternalId(req.externalId);
        user.setUsername(req.username);
        user.setEmail(req.email);
        user.setFirstName(req.firstName);
        user.setLastName(req.lastName);
        user.setDateOfBirth(req.dateOfBirth);
        user.setPhone(req.phone);

        if (req.ssn != null && !req.ssn.isBlank()) {
            user.setSsnToken(ssnProtector.protect(req.ssn));
        }

        // addresses: overwrite for JIT sync (common)
        user.clearAddresses();
        if (req.addresses != null) {
            req.addresses.forEach(a -> {
                SpAddress addr = new SpAddress();
                addr.setLine1(a.line1);
                addr.setLine2(a.line2);
                addr.setCity(a.city);
                addr.setState(a.state);
                addr.setPostalCode(a.postalCode);
                addr.setCountry(a.country);
                user.addAddress(addr);
            });
        }

        // roles/groups reconciliation
        reconcileRolesAndGroups(user, req);

        SpUser saved = userRepo.save(user);

        UserUpsertResponse resp = new UserUpsertResponse();
        resp.userId = saved.getId();
        resp.externalId = saved.getExternalId();
        resp.username = saved.getUsername();
        resp.email = saved.getEmail();
        resp.roles = saved.getRoles().stream().map(SpRole::getName).collect(Collectors.toSet());
        resp.groups = saved.getGroups().stream().map(SpGroup::getName).collect(Collectors.toSet());
        resp.updatedAt = saved.getUpdatedAt();
        return resp;
    }

    private void reconcileRolesAndGroups(SpUser user, UserUpsertRequest req) {
        Set<String> reqRoles = (req.roles == null) ? Set.of() : req.roles;
        Set<String> reqGroups = (req.groups == null) ? Set.of() : req.groups;

        if (req.reconcileMode == UserUpsertRequest.ReconcileMode.OVERWRITE) {
            user.getRoles().clear();
            user.getGroups().clear();
        }

        // roles
        for (String roleName : reqRoles) {
            if (roleName == null || roleName.isBlank()) continue;
            SpRole role = roleRepo.findByName(roleName).orElseGet(() -> roleRepo.save(new SpRole(roleName)));
            user.getRoles().add(role);
        }

        // groups
        for (String groupName : reqGroups) {
            if (groupName == null || groupName.isBlank()) continue;
            SpGroup group = groupRepo.findByName(groupName).orElseGet(() -> groupRepo.save(new SpGroup(groupName)));
            user.getGroups().add(group);
        }
    }
}

