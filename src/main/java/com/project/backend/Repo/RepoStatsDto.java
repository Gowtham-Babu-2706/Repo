package com.project.backend.Repo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepoStatsDto {
    private long totalRepositories;
    private long publicCount;
    private long privateCount;
    private Map<String, Long> languagesUsed;
}
