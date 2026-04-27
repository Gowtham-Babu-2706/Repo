package com.project.backend.Repository;
import com.project.backend.Entity.GitDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GitRepo extends JpaRepository<GitDetails, Long> {
    List<GitDetails> findByName(String name);
    List<GitDetails> findByLanguage(String language);
}


