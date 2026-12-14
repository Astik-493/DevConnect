package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.skills;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SkillsRepository extends JpaRepository<skills, Long> {

    Optional<skills> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);
}
