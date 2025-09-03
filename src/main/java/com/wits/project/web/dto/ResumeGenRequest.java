package com.wits.project.web.dto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ResumeGenRequest {

    private String job_id;                 // "_id.$oid"
    private String employer_id;
    private String title;                  // job title
    private String company_name;
    private String description;
    private String location;
    private String job_type;
    private String status;
    private String required_skills;
    private Instant posted_date;
    private boolean anonymous_posting;
    private boolean is_active;
    private Instant created_at;
    private Instant updated_at;
}
