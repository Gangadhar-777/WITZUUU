package com.wits.project.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import com.wits.project.web.dto.GenResponseDTO;
import com.wits.project.web.dto.ResumeGenRequest;
import com.wits.project.web.dto.TrainingCenterRequest;

import io.swagger.v3.oas.annotations.parameters.RequestBody;

@FeignClient(name = "gen-feign", url = "http://localhost:8000")
public interface GenFeign {

    @PostMapping(value = "/api/generative/jdUrl/")
    GenResponseDTO resumeGen(@RequestParam("urlPath") String urlPath,
            @RequestBody ResumeGenRequest request);

    @PostMapping(value = "/api/generative/trainingCenterUrl/")
    GenResponseDTO skillGen(@RequestParam("urlPath") String urlPath, @RequestBody TrainingCenterRequest request);
}