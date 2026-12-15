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
    // save(), findById(), findAll(), existsById(), deleteById(), count() ...

    // ─── Derived Query Methods ────────────────────────────────────

    /** SELECT * FROM developers WHERE developer_email = ? */
    Optional<Developer> findByEmail(String email);

    /** Duplicate checks used on create. */
    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    /** Duplicate checks used on update: another developer (not this id) already uses the value. */
    boolean existsByEmailAndDeveloperIdNot(String email, Long developerId);

    boolean existsByPhoneNumberAndDeveloperIdNot(String phoneNumber, Long developerId);

    // ─── Custom JPQL ──────────────────────────────────────────────

    /**
     * Skill-based search. JPQL uses entity/field names (Developer.skills, Skill.name),
     * not table/column names. DISTINCT prevents the same developer appearing once per
     * matching join row.
     */
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s " +
            "WHERE LOWER(s.name) = LOWER(:skillName) ORDER BY d.developerId")
    List<Developer> getDeveloperBySkill(@Param("skillName") String skill);
}
