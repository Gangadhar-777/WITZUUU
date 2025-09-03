package com.wits.project.web.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class JobPostingToResumeResultDTO {
    private Double match_pct;
    private String candidate_name;
    private String email;
    private String phone;
    private String resumeId;
    private Double sim;
    private String preview;
    private String user_id;
}
