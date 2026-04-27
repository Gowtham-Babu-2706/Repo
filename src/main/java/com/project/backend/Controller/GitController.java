package com.project.backend.Controller;

import com.project.backend.Entity.GitDetails;
import com.project.backend.Entity.SaveGit;
import com.project.backend.Service.GitService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;


@RestController
@CrossOrigin(origins = "https://repo-spec.vercel.app/")
@RequestMapping("/api/v1")
public class GitController {

    private final GitService gitService;

    public GitController(GitService gitService) {
        this.gitService = gitService;
    }
    @GetMapping("/git")
    public Page<GitDetails> getGitDetails(Pageable pageable){
        return gitService.getGitDetails(pageable);
    }

    @GetMapping("/git/search")
    public List<GitDetails> getGitDetailByName(@RequestParam String name){
        System.out.println(name);
        return gitService.getGitDetailByName(name);
    }

    @GetMapping("/git/search/{id}")
    public GitDetails getGitDetailsById(@PathVariable Long id){
        return gitService.findById(id);
    }

    @GetMapping("/git/language")
    public List<GitDetails> getGitDetailsByLanguage(@RequestParam String language){
        return gitService.findByLanguage(language);
    }

    @PostMapping("/git")
    public SaveGit saveGitDetails(@RequestBody SaveGit body)
    {
        return gitService.saveGitDetails(body);
    }
    @GetMapping("/")
    public String home() {
        return "Backend Running";
    }
}
