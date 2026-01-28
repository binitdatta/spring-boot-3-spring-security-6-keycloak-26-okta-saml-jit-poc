package com.rollingstone.spdir.repository;

import com.rollingstone.spdir.domain.SpGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SpGroupRepository extends JpaRepository<SpGroup, Long> {
    Optional<SpGroup> findByName(String name);
}
