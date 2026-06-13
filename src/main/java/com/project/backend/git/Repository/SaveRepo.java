package com.project.backend.git.Repository;
import com.project.backend.git.Entity.SaveGit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SaveRepo extends JpaRepository<SaveGit,Long> {
}
