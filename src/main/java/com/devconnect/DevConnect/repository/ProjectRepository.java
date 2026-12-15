package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // ─── Derived Query Methods ────────────────────────────────────

    /** Duplicate rule: one owner cannot have two projects with the same title (case-insensitive). */
    boolean existsByOwnerDeveloperIdAndProjectTitleIgnoreCase(Long ownerId, String projectTitle);

    boolean existsByOwnerDeveloperIdAndProjectTitleIgnoreCaseAndProjectIdNot(
            Long ownerId, String projectTitle, Long projectId);

    // ─── Custom JPQL ──────────────────────────────────────────────

    /** Projects whose tech stack contains the given skill (case-insensitive). */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s " +
            "WHERE LOWER(s.name) = LOWER(:skillName) ORDER BY p.projectId")
    List<Project> findByTechStackSkillName(@Param("skillName") String skillName);

    /**
     * Projects a developer is involved in: projects they own (Project.owner) plus
     * projects they are a member of (ProjectMember.developer). LEFT JOIN keeps owned
     * projects that have no members; DISTINCT removes duplicates from the join.
     */
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m " +
            "WHERE p.owner.developerId = :developerId OR m.developer.developerId = :developerId " +
            "ORDER BY p.projectId")
    List<Project> findAllByDeveloperId(@Param("developerId") Long developerId);
}
