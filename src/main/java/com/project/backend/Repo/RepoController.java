package com.project.backend.Repo;

import com.project.backend.User.User;
import com.project.backend.User.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

/**
 * RepoController — REST API for managing a user's saved repositories.
 *
 * Base URL : /api/v3/repo
 * Auth     : Every endpoint requires a valid JWT (via JwtAuthenticationFilter).
 * CORS     : Allows requests from the Vite dev server at http://localhost:5173.
 *
 * Endpoints:
 *   GET    /api/v3/repo           — paginated list with optional search/language filters
 *   GET    /api/v3/repo/stats     — aggregate stats (total, public, private, languages)
 *   GET    /api/v3/repo/{id}      — single repository by UUID
 *   POST   /api/v3/repo           — create / import a repository record
 *   DELETE /api/v3/repo/{id}      — remove a repository (owner only)
 */
@RestController
@RequestMapping("/api/v3/repo")
public class RepoController {

    private final RepoService repoService;
    private final UserService userService;

    public RepoController(RepoService repoService, UserService userService) {
        this.repoService = repoService;
        this.userService = userService;
    }

    /**
     * Resolves the currently authenticated user from the Spring Security context.
     * The subject stored in the JWT is the user's username, which is what
     * SecurityContextHolder#getAuthentication()#getName() returns.
     *
     * @return the authenticated {@link User} entity.
     * @throws IllegalArgumentException if the authentication is missing or the user does not exist.
     */
    private User getAuthenticatedUser() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new IllegalArgumentException("Unauthorized: Not authenticated");
        }
        return userService.findByUsername(auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + auth.getName()));
    }

    /**
     * GET /api/v3/repo
     * Returns a paginated list of the authenticated user's repositories.
     *
     * Query params (all optional):
     *   search   — partial match against repoName or name (case-insensitive)
     *   language — exact language filter (case-insensitive)
     *   page     — 0-based page number (Spring Pageable default)
     *   size     — page size
     *   sort     — sort field,direction (e.g. stars,desc)
     *
     * @param search   optional keyword filter.
     * @param language optional language filter.
     * @param pageable injected by Spring from query params.
     * @return Page of {@link ResponseDto}.
     */
    @GetMapping
    public ResponseEntity<Page<ResponseDto>> getAllRepo(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String language,
            Pageable pageable) {
        User user = getAuthenticatedUser();
        Page<Repo> repos = repoService.getReposForUser(user.getId(), search, language, pageable);
        return ResponseEntity.ok(repos.map(DtoMapper::toDto));
    }

    /**
     * GET /api/v3/repo/public
     * Returns a paginated list of all public repositories across the platform.
     * Accessible without authentication.
     */


    @GetMapping("/public")
    public ResponseEntity<Page<ResponseDto>> getPublicRepos(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String language,
            Pageable pageable) {
        Page<Repo> repos = repoService.getPublicRepos(search, language, pageable);
        return ResponseEntity.ok(repos.map(DtoMapper::toDto));
    }

    /**
     * GET /api/v3/repo/stats
     * Returns aggregate statistics for the authenticated user's repositories.
     *
     * @return {@link RepoStatsDto} — total, public count, private count, language breakdown.
     */
    @GetMapping("/stats")
    public ResponseEntity<RepoStatsDto> getStats() {
        User user = getAuthenticatedUser();
        return ResponseEntity.ok(repoService.getStatsForUser(user.getId()));
    }

    /**
     * GET /api/v3/repo/{id}
     * Retrieves a single repository by its UUID, only if it belongs to the authenticated user.
     *
     * @param id UUID of the repository (path variable).
     * @return 200 with {@link ResponseDto}, or 404 if not found / not owned by this user.
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getRepoById(@PathVariable UUID id) {
        User user = getAuthenticatedUser();
        Optional<Repo> repo = repoService.getRepoByIdAndUser(id, user.getId());
        if (repo.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Repository Not Found");
        }
        return ResponseEntity.ok(DtoMapper.toDto(repo.get()));
    }


    /**
     * POST /api/v3/repo
     * Creates a new repository record for the authenticated user.
     * The user is automatically set from the JWT — the client should NOT send user info in the body.
     *
     * @param body {@link Repo} entity fields from the request JSON.
     * @return 200 with the saved {@link ResponseDto}.
     */
    @PostMapping
    public ResponseEntity<ResponseDto> postRepo(@RequestBody Repo body) {
        User user = getAuthenticatedUser();
        body.setUser(user); // always set ownership from JWT, not from client body
        return ResponseEntity.ok(DtoMapper.toDto(repoService.postrepo(body)));
    }

    /**
     * DELETE /api/v3/repo/{id}
     * Deletes a repository only if it belongs to the authenticated user.
     *
     * @param id UUID of the repository to delete.
     * @return 200 with a success message, or 400 if repo not found / not owned.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteById(@PathVariable UUID id) {
        User user = getAuthenticatedUser();
        return ResponseEntity.ok(repoService.deleteByIdAndUser(id, user.getId()));
    }
}

