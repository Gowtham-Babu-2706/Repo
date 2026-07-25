package com.project.backend.Repo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * RepoRepository — Spring Data JPA repository for {@link Repo}.
 *
 * All queries that filter by the owning user use {@code UUID} for userId,
 * which matches the {@link com.project.backend.User.User#id} field type.
 *
 * Note: githubId is the numeric GitHub ID (Long) — this is separate from
 * the internal user UUID and is provided by the GitHub API response.
 */
public interface RepoRepository extends JpaRepository<Repo, UUID> {

    /**
     * Finds a repository by its GitHub numeric ID AND the owning user's UUID.
     * Used during GitHub sync to detect whether a repo already exists in the DB.
     *
     * @param githubId numeric repository ID from GitHub API (Long).
     * @param userId   internal UUID of the owning {@link com.project.backend.User.User}.
     */
    Optional<Repo> findByGithubIdAndUserId(Long githubId, UUID userId);

    /**
     * Returns all repositories belonging to a specific user.
     * Used by {@link RepoService#getStatsForUser(UUID)} to compute aggregate stats.
     *
     * @param userId internal UUID of the owning user.
     */
    List<Repo> findByUserId(UUID userId);

    /**
     * Paginated search across a user's repositories with optional keyword and language filters.
     *
     * Generated JPQL searches repoName and name fields (case-insensitive LIKE),
     * and optionally filters by exact language match (case-insensitive).
     *
     * @param userId   UUID of the owning user (required — never returns other users' repos).
     * @param search   keyword to match against repoName/name; pass null or "" to skip.
     * @param language language to filter by; pass null or "" to skip.
     * @param pageable Spring Pageable (page number, size, sort).
     * @return Page of matching {@link Repo} entities.
     */
    @Query("SELECT r FROM Repo r WHERE r.user.id = :userId AND " +
           "(:search IS NULL OR :search = '' OR LOWER(r.repoName) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(r.name) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
           "(:language IS NULL OR :language = '' OR LOWER(r.language) = LOWER(:language))")
    Page<Repo> searchFilterUserRepos(
            @Param("userId") UUID userId,
            @Param("search") String search,
            @Param("language") String language,
            Pageable pageable
    );

    /**
     * Paginated search across all public repositories for unauthenticated / public discovery feed.
     */
    @Query("SELECT r FROM Repo r WHERE (r.visibility IS NULL OR LOWER(r.visibility) = 'public') AND " +
           "(:search IS NULL OR :search = '' OR LOWER(r.repoName) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(r.name) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
           "(:language IS NULL OR :language = '' OR LOWER(r.language) = LOWER(:language))")
    Page<Repo> searchFilterPublicRepos(
            @Param("search") String search,
            @Param("language") String language,
            Pageable pageable
    );
}

