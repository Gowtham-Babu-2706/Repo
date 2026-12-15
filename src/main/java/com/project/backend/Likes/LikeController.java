package com.project.backend.Likes;

import com.project.backend.Repo.Repo;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v3/likes")
public class LikeController {
    private final LikeService likeService;

    public LikeController(LikeService likeService) {
        this.likeService = likeService;
    }

    @GetMapping("/getRepoLikes/{id}")
    public ResponseEntity<Long> likesCount(@PathVariable UUID id) {
        return ResponseEntity.ok(likeService.likesCount(id));
    }

    @GetMapping("/status/{id}")
    public ResponseEntity<LikeStatusResponse> getRepoLikeStatus(@PathVariable UUID id, Authentication authentication) {
        return ResponseEntity.ok(likeService.getRepoLikeStatus(id, authentication));
    }

    @PostMapping("/getRepoLikes/{id}")
    public ResponseEntity<LikeEntity> addLikes(@PathVariable UUID id, Authentication authentication) {
        return ResponseEntity.ok(likeService.addLikes(id, authentication));
    }

    @DeleteMapping("/getRepoLikes/{id}")
    public ResponseEntity<Void> deleteLike(@PathVariable UUID id, Authentication authentication) {
        likeService.deleteLike(id, authentication);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/me")
    public ResponseEntity<List<Repo>> getAllUserLikedRepo(Authentication authentication) {
        return ResponseEntity.ok(likeService.getAllUserLikedRepo(authentication));
    }
}
