package com.project.backend.Comment;

import com.project.backend.Repo.Repo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * CommentRepository — Spring Data JPA repository for {@link CommentEntity}.
 *
 * Spring automatically generates the SQL from the method name convention.
 * No manual @Query annotations are needed for simple derived queries.
 */
@Repository
public interface CommentRepository extends JpaRepository<CommentEntity, UUID> {

    /**
     * Returns all comments for the given repository, sorted newest → oldest.
     * Generated JPQL: SELECT c FROM CommentEntity c WHERE c.repo.id = ?1 ORDER BY c.createdAt DESC
     *
     * @param repoId UUID of the repository.
     * @return List of {@link CommentEntity}, never null (empty list if none exist).
     */
    List<CommentEntity> findByRepoIdOrderByCreatedAtDesc(UUID repoId);

    /**
     * Unused stub — kept for potential future use (e.g. count comments per repo object).
     * Currently not called anywhere; can be removed or promoted to a proper query.
     */
    List<CommentEntity> repo(Repo repo);
}

