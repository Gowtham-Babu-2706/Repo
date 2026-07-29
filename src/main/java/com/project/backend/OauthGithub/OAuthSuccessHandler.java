package com.project.backend.OauthGithub;

import com.project.backend.User.User;
import com.project.backend.User.UserRepository;
import com.project.backend.security.JwtService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;


import com.project.backend.GitHub.GitHubService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;


@Component
public class OAuthSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final OAuth2AuthorizedClientService authorizedClientService;
    private final GitHubService gitHubService;

    public OAuthSuccessHandler(JwtService jwtService,
                               UserRepository userRepository,
                               OAuth2AuthorizedClientService authorizedClientService,
                               GitHubService gitHubService) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.authorizedClientService = authorizedClientService;
        this.gitHubService = gitHubService;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();

        // GitHub always provides "login" (username) — email can be null for private accounts
        String githubLogin = oAuth2User.getAttribute("login");

        // Retrieve the OAuth2 access token so we can later call GitHub API for repo contents / READMEs
        String githubAccessToken = null;
        if (authentication instanceof OAuth2AuthenticationToken oauthToken) {
            OAuth2AuthorizedClient client = authorizedClientService.loadAuthorizedClient(
                    oauthToken.getAuthorizedClientRegistrationId(),
                    oauthToken.getName()
            );
            if (client != null && client.getAccessToken() != null) {
                githubAccessToken = client.getAccessToken().getTokenValue();
            }
        }

        // Find existing user by githubUsername, or create a new one
        final String finalGithubAccessToken = githubAccessToken;
        User user = userRepository.findByGithubUsername(githubLogin).orElseGet(() -> {
            // Resolve username conflicts: if a local user already has the same username, append a suffix
            String candidateUsername = githubLogin;
            if (userRepository.findByUsername(candidateUsername).isPresent()) {
                candidateUsername = githubLogin + "_gh";
            }
            User newUser = new User();
            newUser.setUsername(candidateUsername);
            newUser.setGithubUsername(githubLogin);
            newUser.setPassword(""); // no password — OAuth-only account
            newUser.setGithubToken(finalGithubAccessToken);
            return userRepository.save(newUser);
        });

        // Keep the stored GitHub token up-to-date (token rotates on each login)
        if (githubAccessToken != null && !githubAccessToken.equals(user.getGithubToken())) {
            user.setGithubToken(githubAccessToken);
            userRepository.save(user);
        }

        // Trigger automatic GitHub repo sync for the user
        try {
            gitHubService.syncUserRepos(user);
        } catch (Exception e) {
            System.err.println("OAuth auto-sync failed: " + e.getMessage());
        }

        // Generate JWT using the internal username (same subject the rest of the app uses)
        String jwt = jwtService.generateToken(user.getUsername());

        // Redirect to frontend with token + user info so AuthContext can hydrate without an extra /me call
        String redirectUrl = "https://repospec.netlify.app/login-success"
                + "?token=" + URLEncoder.encode(jwt, StandardCharsets.UTF_8)
                + "&id=" + user.getId()
                + "&username=" + URLEncoder.encode(user.getUsername(), StandardCharsets.UTF_8)
                + "&githubUsername=" + URLEncoder.encode(githubLogin, StandardCharsets.UTF_8);

        response.sendRedirect(redirectUrl);
    }
}
