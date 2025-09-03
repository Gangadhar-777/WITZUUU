package com.wits.project.web.dto;

import java.time.Instant;
import java.util.List;

import org.springframework.data.mongodb.core.index.Indexed;

import com.wits.project.model.enums.Enums.JobStatus;
import com.wits.project.model.enums.Enums.JobType;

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
public class JobPostingDTO {
     private String employerId; // references User or Employer profile
    private String title;
    private String jobId;

    private String companyName;
    private String description;
    private String location;
    private JobType jobType;
    private JobStatus status = JobStatus.ACTIVE; // Default to ACTIVE
    private Double minSalary;
    private Double maxSalary;
    private List<String> requiredSkills;
    private List<String> preferredSkills;
    private Instant postedDate;
    private Boolean anonymousPosting = false;
    private Double match_pct;
}
