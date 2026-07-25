package com.project.backend.GitHub;

import com.project.backend.User.User;
import com.project.backend.User.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v3/github")
public class GitHubController {

    private final GitHubService gitHubService;
    private final UserService userService;

    public GitHubController(GitHubService gitHubService, UserService userService) {
        this.gitHubService = gitHubService;
        this.userService = userService;
    }

    private User getAuthenticatedUser() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new IllegalArgumentException("Unauthorized: Not authenticated");
        }
        return userService.findByUsername(auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + auth.getName()));
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        User user = getAuthenticatedUser();
        return ResponseEntity.ok(gitHubService.getGitHubStatus(user));
    }

    @PostMapping("/connect")
    public ResponseEntity<Map<String, Object>> connectGitHub(@RequestBody(required = false) Map<String, String> body) {
        User user = getAuthenticatedUser();
        String githubUsername = body != null ? body.get("githubUsername") : null;
        String token = body != null ? body.get("token") : null;

        if (githubUsername == null || githubUsername.trim().isEmpty()) {
            githubUsername = user.getGithubUsername();
        }

        Map<String, Object> result = gitHubService.connectGitHub(user, githubUsername, token);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/sync")
    public ResponseEntity<List<GitHubRepoDto>> syncGitHubRepos() {
        User user = getAuthenticatedUser();
        List<GitHubRepoDto> result = gitHubService.syncUserRepos(user);
        return ResponseEntity.ok(result);
    }
}
