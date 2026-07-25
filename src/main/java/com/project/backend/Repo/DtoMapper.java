package com.project.backend.Repo;

public class DtoMapper {
    public static ResponseDto toDto(Repo repo) {
        if (repo == null) {
            return null;
        }
        ResponseDto responseDto = new ResponseDto();
        responseDto.setId(repo.getId());
        responseDto.setGithubId(repo.getGithubId());
        responseDto.setName(repo.getName());
        responseDto.setFullLink(repo.getFullLink());
        responseDto.setRepoName(repo.getRepoName());
        responseDto.setTechStack(repo.getTechStack());
        responseDto.setReadMe(repo.getReadMe());
        responseDto.setDescription(repo.getDescription());
        responseDto.setLanguage(repo.getLanguage());
        responseDto.setStars(repo.getStars());
        responseDto.setForksCount(repo.getForksCount());
        responseDto.setVisibility(repo.getVisibility());
        responseDto.setDefaultBranch(repo.getDefaultBranch());
        responseDto.setRepositoryUrl(repo.getRepositoryUrl());
        responseDto.setOwner(repo.getOwner());
        responseDto.setCreatedAt(repo.getCreatedAt());
        responseDto.setUpdatedAt(repo.getUpdatedAt());
        responseDto.setLastPushDate(repo.getLastPushDate());
        return responseDto;
    }
}
