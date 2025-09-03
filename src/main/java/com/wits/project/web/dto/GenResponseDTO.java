package com.wits.project.web.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GenResponseDTO {
    private String status;
    private String message;
    private String analysis_markdown;
}
