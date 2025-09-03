package com.wits.project.web.dto;

import java.util.List;

import com.wits.project.service.ApplicationService.ApplicationWithDetails;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidatesResponseDTO {
    private List<ApplicationWithDetails> appliedCandidates;
    private List<JobPostingToResumeResultDTO> matchedCandidates;
}
