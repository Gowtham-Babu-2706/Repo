package com.project.backend.git.Repository;
import com.project.backend.git.Entity.GitDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface GitRepo extends JpaRepository<GitDetails, Long>, JpaSpecificationExecutor<GitDetails> {

    @Query(value = "SELECT * FROM git_details ORDER BY RANDOM() LIMIT 9", nativeQuery = true)
    List<GitDetails> findRandomGit();

}


