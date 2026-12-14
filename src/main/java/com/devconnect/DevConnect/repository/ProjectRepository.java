package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    boolean existsByNameIgnoreCaseAndOwner_Id(String name, Long ownerId);

    boolean existsByNameIgnoreCaseAndOwner_IdAndIdNot(String name, Long ownerId, Long id);

    boolean existsByNameIgnoreCaseAndOwnerIsNull(String name);

    boolean existsByNameIgnoreCaseAndOwnerIsNullAndIdNot(String name, Long id);

    List<Project> findByStatusIgnoreCase(String status);

    List<Project> findByOwner_Id(Long ownerId);

    List<Project> findByNameContainingIgnoreCase(String name);

    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s WHERE LOWER(s.name) = LOWER(:skill)")
    List<Project> findBySkill(@Param("skill") String skill);

    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m WHERE p.owner.id = :developerId OR m.developer.id = :developerId")
    List<Project> findProjectsByDeveloperId(@Param("developerId") Long developerId);
}
