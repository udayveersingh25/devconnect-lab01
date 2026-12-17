package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // ─── Derived Query Methods (duplicate rule: one title per owner) ───

    /** Create: does this owner already have a project with this title? */
    boolean existsByProjectTitleIgnoreCaseAndOwner_DeveloperId(String projectTitle, Long ownerId);

    /** Update: same check, ignoring the project being updated. */
    boolean existsByProjectTitleIgnoreCaseAndOwner_DeveloperIdAndProjectIdNot(
            String projectTitle, Long ownerId, Long projectId);


    // ─── Custom JPQL ────────────────────────────────────────────────

    /**
     * Projects whose tech stack contains the skill (case insensitive).
     * DISTINCT avoids duplicate rows produced by the collection join.
     */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s " +
            "WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Project> findBySkillName(@Param("skillName") String skillName);

    /**
     * Projects a developer is connected to through the model's relationships:
     * projects they OWN (Project.owner) or are a MEMBER of (ProjectMember.developer).
     * LEFT JOIN keeps owned projects that have no members; DISTINCT removes duplicates.
     */
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m " +
            "WHERE p.owner.developerId = :developerId OR m.developer.developerId = :developerId")
    List<Project> findByDeveloperId(@Param("developerId") Long developerId);
}
