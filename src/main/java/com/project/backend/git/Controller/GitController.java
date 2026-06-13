package com.project.backend.git.Controller;

import com.project.backend.git.Entity.GitDetails;
import com.project.backend.git.Entity.SaveGit;
import com.project.backend.git.Service.GitService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;


@RestController
//@CrossOrigin(origins = {"https://repo-spec.vercel.app/" ,"http://localhost:5173/"})

@RequestMapping("/api/v1/repos")
public class GitController {

    private final GitService gitService;

    public GitController(GitService gitService)
    {
        this.gitService = gitService;
    }

    //1.Get All Repo In DataBase With pagination
    @GetMapping
    public Page<GitDetails> getAllRepo(Pageable pageable)
    {
        return gitService.getAllRepo(pageable);
    }


    //2.Random Git Repos
    @GetMapping("/random")
    public List<GitDetails> getRandomRepo(){
        return gitService.getRandomRepo();
    }

    //3.Get repo By Id
    @GetMapping("/{id}")
    public Optional<GitDetails> getRepoById(@PathVariable Long id)
    {
        return gitService.getRepoById(id);
    }

    //4.Unified Search Api
    @GetMapping("/search")
    public Page<GitDetails> searchRepos(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) Integer minStars,
            @RequestParam(required = false) String createdAfter,
            Pageable pageable
    )
    {
        return gitService.searchRepos(name,language,minStars,createdAfter,pageable);
    }

    //5.Saving reposs
    @PostMapping("/save")
    public SaveGit saveRepo(@RequestBody SaveGit body)
    {
        return gitService.saveRepo(body);
    }

    //6.Backend Health Checkk
    @GetMapping("/health")
    public String healthCheck()
    {
        return "Backend Server Is Running Fine";
    }
}
