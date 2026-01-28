package com.rollingstone.spdir.api;



import com.rollingstone.spdir.api.dto.UserUpsertRequest;
import com.rollingstone.spdir.api.dto.UserUpsertResponse;
import com.rollingstone.spdir.service.UserProvisioningService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserProvisioningController {

    private final UserProvisioningService service;

    public UserProvisioningController(UserProvisioningService service) {
        this.service = service;
    }

    /**
     * Idempotent upsert based on externalId.
     */
    @PostMapping("/upsert")
    public ResponseEntity<UserUpsertResponse> upsert(@Valid @RequestBody UserUpsertRequest req) {
        return ResponseEntity.ok(service.upsert(req));
    }
}

