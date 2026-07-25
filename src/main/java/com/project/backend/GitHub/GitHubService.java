package com.project.backend.GitHub;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.backend.Repo.Repo;
import com.project.backend.Repo.RepoRepository;
import com.project.backend.User.User;
import com.project.backend.User.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class GitHubService {

    private final RepoRepository repoRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public GitHubService(RepoRepository repoRepository, UserRepository userRepository, ObjectMapper objectMapper) {
        this.repoRepository = repoRepository;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public Map<String, Object> getGitHubStatus(User user) {
        Map<String, Object> status = new HashMap<>();
        boolean connected = user.getGithubUsername() != null && !user.getGithubUsername().trim().isEmpty();
        status.put("connected", connected);
        status.put("githubUsername", user.getGithubUsername() != null ? user.getGithubUsername() : "");
        return status;
    }

    @Transactional
    public Map<String, Object> connectGitHub(User user, String githubUsername, String token) {
        if (githubUsername != null && !githubUsername.trim().isEmpty()) {
            user.setGithubUsername(githubUsername.trim());
        }
        if (token != null && !token.trim().isEmpty()) {
            user.setGithubToken(token.trim());
        }
        userRepository.save(user);

        List<GitHubRepoDto> syncedCount = syncUserRepos(user);
        Map<String, Object> res = new HashMap<>();
        res.put("message", "GitHub account connected and repositories synced successfully");
        res.put("githubUsername", user.getGithubUsername());
        res.put("syncedCount", syncedCount.size());
        return res;
    }

    @Transactional
    public List<GitHubRepoDto> syncUserRepos(User user) {
        String token = user.getGithubToken();
        String githubUsername = user.getGithubUsername();

        if ((token == null || token.trim().isEmpty()) && (githubUsername == null || githubUsername.trim().isEmpty())) {
            return Collections.emptyList();
        }

        String url;
        boolean hasToken = token != null && !token.trim().isEmpty();
        if (hasToken) {
            url = "https://api.github.com/user/repos?per_page=100&type=all";
        } else {
            url = "https://api.github.com/users/" + githubUsername + "/repos?per_page=100";
        }

        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Accept", "application/vnd.github.v3+json")
                    .header("User-Agent", "RepoSpec-App")
                    .GET();

            if (hasToken) {
                builder.header("Authorization", "Bearer " + token.trim());
            }

            HttpRequest request = builder.build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                System.err.println("GitHub API error status: " + response.statusCode() + " response: " + response.body());
                return Collections.emptyList();
            }

            JsonNode reposArray = objectMapper.readTree(response.body());
            if (!reposArray.isArray()) {
                return Collections.emptyList();
            }

            int count = 0;
            List<GitHubRepoDto> repos =  new ArrayList<>();
            for (JsonNode node : reposArray) {
                Long githubId = node.has("id") ? node.get("id").asLong() : null;
                if (githubId == null) continue;

                String repoName = node.has("name") ? node.get("name").asText("") : "";
                String fullName = node.has("full_name") ? node.get("full_name").asText("") : repoName;
                String htmlUrl = node.has("html_url") ? node.get("html_url").asText("") : "";
                String description = node.has("description") && !node.get("description").isNull() ? node.get("description").asText("") : "";
                String language = node.has("language") && !node.get("language").isNull() ? node.get("language").asText("") : "";
                int stars = node.has("stargazers_count") ? node.get("stargazers_count").asInt(0) : 0;
                int forks = node.has("forks_count") ? node.get("forks_count").asInt(0) : 0;
                boolean isPrivate = node.has("private") && node.get("private").asBoolean(false);
                String visibility = isPrivate ? "private" : "public";
                String defaultBranch = node.has("default_branch") ? node.get("default_branch").asText("main") : "main";
                String repoUrl = node.has("clone_url") ? node.get("clone_url").asText(htmlUrl) : htmlUrl;

                String ownerName = "";
                if (node.has("owner") && node.get("owner").has("login")) {
                    ownerName = node.get("owner").get("login").asText();
                } else if (githubUsername != null) {
                    ownerName = githubUsername;
                }
                GitHubRepoDto dto = new GitHubRepoDto();

                dto.setGithubId(githubId);
                dto.setRepoName(repoName);
                dto.setFullName(fullName);
                dto.setDescription(description);
                dto.setLanguage(language);
                dto.setStars(stars);
                dto.setForks(forks);
                dto.setHtmlUrl(htmlUrl);
                dto.setCloneUrl(repoUrl);
                dto.setOwner(ownerName);
                dto.setPrivate(isPrivate);

                repos.add(dto);
            }
            System.out.println(repos);
            return repos;
        } catch (Exception e) {
            System.err.println("Failed to sync repos from GitHub: " + e.getMessage());
            return Collections.emptyList();
        }
    }

}
