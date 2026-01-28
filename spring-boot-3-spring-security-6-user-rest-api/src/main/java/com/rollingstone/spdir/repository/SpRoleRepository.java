package com.rollingstone.spdir.repository;

import com.rollingstone.spdir.domain.SpRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SpRoleRepository extends JpaRepository<SpRole, Long> {
    Optional<SpRole> findByName(String name);
}