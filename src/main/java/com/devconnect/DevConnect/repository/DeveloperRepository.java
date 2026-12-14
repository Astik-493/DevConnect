package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {


    // ─── Methods Inherited from JpaRepository ────────────────────
    // These are automatically available — no implementation needed:
    //
    // Developer save(Developer developer)        → INSERT or UPDATE
    // Optional<Developer> findById(Long id)      → SELECT WHERE id = ?
    // List<Developer> findAll()                  → SELECT * FROM developers
    // Page<Developer> findAll(Pageable pageable) → paginated SELECT
    // void deleteById(Long id)                   → DELETE WHERE id = ?
    // boolean existsById(Long id)                → SELECT COUNT WHERE id = ?
    // long count()                               → SELECT COUNT(*)
    // void deleteAll()                           → DELETE all rows

    // ─── Derived Query Methods ────────────────────────────────────
    // Spring reads the method NAME and generates SQL automatically.
    // This is called "Query Method Derivation".

    /**
     * Derived query : SELECT * FROM developers WHERE email = ?
     * Spring parses: findBy → WHERE, Email → email column
     * @param email -> Email used to search for a developer
     * @return matching developer if found
     */
    Optional<Developer> findByEmail(String email);

    /**
     * Derived query : SELECT * FROM developers WHERE LOWER(email) = LOWER(?)
     * @param email -> Case-insensitive email used to search for a developer
     * @return matching developer if found
     */
    Optional<Developer> findByEmailIgnoreCase(String email);

    /**
     * Derived query : SELECT * FROM developers WHERE phone_number = ?
     * @param phoneNumber -> Phone number used to search for a developer
     * @return matching developer if found
     */
    Optional<Developer> findByPhoneNumber(String phoneNumber);

    /**
     * Derived query : checks if a developer exists with the given email (case-insensitive)
     * @param email -> Email to check
     * @return true if a developer with this email exists
     */
    boolean existsByEmailIgnoreCase(String email);

    /**
     * Derived query : checks if another developer exists with the given email (case-insensitive)
     * @param email -> Email to check
     * @param id -> Developer ID to exclude
     * @return true if another developer with this email exists
     */
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    /**
     * Derived query : checks if a developer exists with the given phone number
     * @param phoneNumber -> Phone number to check
     * @return true if a developer with this phone number exists
     */
    boolean existsByPhoneNumber(String phoneNumber);

    /**
     * Derived query : checks if another developer exists with the given phone number
     * @param phoneNumber -> Phone number to check
     * @param id -> Developer ID to exclude
     * @return true if another developer with this phone number exists
     */
    boolean existsByPhoneNumberAndIdNot(String phoneNumber, Long id);

    /**
     * Derived query : SELECT * FROM developers WHERE LOWER(city) = LOWER(?)
     * @param city -> City to filter by (case-insensitive)
     * @return list of developers in that city
     */
    List<Developer> findByCityIgnoreCase(String city);

    /**
     * Derived query : SELECT * FROM developers WHERE LOWER(name) LIKE LOWER('%' || ? || '%')
     * @param name -> Partial name to search for (case-insensitive)
     * @return list of matching developers
     */
    List<Developer> findByNameContainingIgnoreCase(String name);

    /**
     * JPQL query : searches developers who have the specified skill (case-sensitive)
     * @param skill -> Skill name to match in skills table
     * @return list of developers having the skill
     */
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE s.name = :skill")
    List<Developer> findBySkill(@Param("skill") String skill);

}