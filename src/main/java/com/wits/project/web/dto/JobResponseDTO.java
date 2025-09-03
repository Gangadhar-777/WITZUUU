package com.wits.project.web.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JobResponseDTO {
    private String title;
    private String company;
    private String location;
    private String job_id;
    private Integer chunks;
    private String source_ext;
    private String short_hash;
    private String sha256;
}
