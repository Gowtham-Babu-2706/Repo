package com.project.backend.Repository;
import com.project.backend.Entity.SaveGit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SaveRepo extends JpaRepository<SaveGit,Long> {
}
