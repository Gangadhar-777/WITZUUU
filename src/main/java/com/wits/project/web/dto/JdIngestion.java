package com.wits.project.web.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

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
public class JdIngestion {
    private String employee_id;
    private String job_id;
    private String job_title;
    private String company_name;
    private String description;
    private String location;
    private String job_type;
    private Double min_salary;
    private Double max_salary;
    private String required_skills;
    private LocalDate posted_date;
    private Boolean anonymous_posting;
    private Boolean is_active;
    private LocalDateTime created_at;
    private LocalDateTime updated_at;
    private String qualifications;
}
