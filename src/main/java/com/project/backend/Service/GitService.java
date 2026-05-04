package com.project.backend.Service;

import com.project.backend.Entity.GitDetails;
import com.project.backend.Entity.SaveGit;
import com.project.backend.ExceptionHandle.ResourceNotFoundException;
import com.project.backend.Repository.GitRepo;
import com.project.backend.Repository.SaveRepo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;


@Service
public class GitService {
    private final GitRepo gitRepo;
    public final SaveRepo saveRepo;

    public GitService(GitRepo gitRepo, SaveRepo saveRepo) {
        this.gitRepo = gitRepo;
        this.saveRepo = saveRepo;
    }


    public Page<GitDetails> getAllRepo(Pageable pageable) {
        return gitRepo.findAll(pageable);
    }


    public List<GitDetails> getRandomRepo() {
        return gitRepo.findRandomGit();
    }


    public Optional<GitDetails> getRepoById(Long id) {
        return gitRepo.findById(id);
    }

    public SaveGit saveRepo(SaveGit body) {
        return saveRepo.save(body);
    }


    public Page<GitDetails> searchRepos(String name, String language, Integer minStars, String createdAfter, Pageable pageable) {

        Specification<GitDetails> spec= Specification.where(null);

        if(name !=null && !name.isBlank()){
            spec=spec.and((root, query, cb)-> cb.like(cb.lower(root.get("name")),"%"+name.toLowerCase()+"%"));
        }

        if(language !=null && !language.isBlank()){
            spec=spec.and((root, query, cb)->cb.equal(cb.lower(root.get("language")), language.toLowerCase()));
        }

        if(minStars != null){
            spec=spec.and((root ,query ,cb)->cb.greaterThanOrEqualTo(root.get("stars"),minStars));
        }

        if(createdAfter != null && !createdAfter.isBlank()){
            spec=spec.and((root, query, cb)->cb.greaterThanOrEqualTo(root.get("createdAt"), createdAfter));
        }

        return gitRepo.findAll(spec, pageable);
    }
}
