package com.project.backend.Repo;

import com.project.backend.User.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * RepoService — business logic layer for repository management.
 *
 * All "for user" methods enforce ownership by filtering on userId,
 * so one user can never read or mutate another user's repositories.
 *
 * Note: userId is currently typed as Long in queries but the User entity
 * uses UUID. If you see type-mismatch errors, ensure the DB column type
 * and the JPQL parameter type align with the User#id field definition.
 */
@Service
public class RepoService {

    private final RepoRepository repoRepository;

    public RepoService(RepoRepository repoRepository) {
        this.repoRepository = repoRepository;
    }

    public Page<Repo> getReposForUser(UUID userId, String search, String language, Pageable pageable) {
        return repoRepository.searchFilterUserRepos(userId, search, language, pageable);
    }

    public Page<Repo> getPublicRepos(String search, String language, Pageable pageable) {
        return repoRepository.searchFilterPublicRepos(search, language, pageable);
    }

    public RepoStatsDto getStatsForUser(UUID userId) {
        List<Repo> repos = repoRepository.findByUserId(userId);
        
        long total = repos.size();
        long publicCount = repos.stream().filter(r -> "public".equalsIgnoreCase(r.getVisibility())).count();
        long privateCount = repos.stream().filter(r -> "private".equalsIgnoreCase(r.getVisibility())).count();
        
        Map<String, Long> languages = repos.stream()
                .filter(r -> r.getLanguage() != null && !r.getLanguage().trim().isEmpty())
                .collect(Collectors.groupingBy(Repo::getLanguage, Collectors.counting()));

        return RepoStatsDto.builder()
                .totalRepositories(total)
                .publicCount(publicCount)
                .privateCount(privateCount)
                .languagesUsed(languages)
                .build();
    }

    public Optional<Repo> getRepoByIdAndUser(UUID id, UUID userId) {
        return repoRepository.findById(id)
                .filter(repo -> repo.getUser() != null && repo.getUser().getId().equals(userId));
    }

    public Repo postrepo(Repo body) {
        return repoRepository.save(body);
    }

    public String deleteByIdAndUser(UUID id, UUID userId) {
        Repo repo = repoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Repository not found"));
        
        if (repo.getUser() == null || !repo.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Unauthorized to delete this repository");
        }
        
        repoRepository.delete(repo);
        return "Repository Deleted Successfully";
    }
}
