package com.wits.project.web.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TrainingCenterRequest {
    private String centerName;
    private int capacity;
    private String address;
    private String phone;
    private String email;
    private String courseDuration;
    private String certification;
    private String courses;
    private String description;
}
