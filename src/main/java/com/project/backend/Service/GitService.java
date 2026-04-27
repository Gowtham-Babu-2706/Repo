package com.project.backend.Service;

import com.project.backend.Entity.GitDetails;
import com.project.backend.Entity.SaveGit;
import com.project.backend.ExceptionHandle.ResourceNotFoundException;
import com.project.backend.Repository.GitRepo;
import com.project.backend.Repository.SaveRepo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Service
public class GitService {
    private final GitRepo gitRepo;
    private final SaveRepo saveRepo;

    public GitService(GitRepo gitRepo, SaveRepo saveRepo) {
        this.gitRepo = gitRepo;
        this.saveRepo = saveRepo;
    }


    public Page<GitDetails> getGitDetails(Pageable pageble){
        return gitRepo.findAll( pageble);
    }

    public List<GitDetails> getGitDetailByName(String name){
        return gitRepo.findByName(name);
    }

    public GitDetails findById(Long id) {
        return gitRepo.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Id Not Found"));
    }

    public List<GitDetails> findByLanguage(String language) {
        return gitRepo.findByLanguage(language);
    }

    public SaveGit saveGitDetails(SaveGit body) {
        return saveRepo.save(body);
    }
}
