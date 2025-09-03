package com.wits.project.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import com.wits.project.web.dto.JdIngestion;
import com.wits.project.web.dto.PostingToResumeDTO;
import com.wits.project.web.dto.ResumeToPostingDTO;

import io.swagger.v3.oas.annotations.parameters.RequestBody;

@FeignClient(name = "aiModel", url = "http://localhost:8000")
public interface ModelFeign {

    @PostMapping(value = "/api/ptr/", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<PostingToResumeDTO> postToResume(@RequestPart("file") MultipartFile file, @RequestParam String userId);

    @PostMapping(value = "/api/rtp/")
    ResumeToPostingDTO resumeToJobPosting(@RequestParam("urlPath") String urlPath, @RequestParam String userId);

    @PostMapping(value = "/api/rtp/")
    ResponseEntity<ResumeToPostingDTO> resumeToJobPostingFile(@RequestParam("file") MultipartFile file, @RequestParam String userId);

    // Ingestion URLS
    @PostMapping(value = "/api/rtp/ingestJd/")
    void ingestJD(@RequestBody JdIngestion ingestion);

    @PostMapping(value = "/api/ptr/ingest/file/", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    void ingestResumeFile(@RequestPart("file") MultipartFile file, @RequestParam String userId);

    @PostMapping("/api/ptr/candidates/")
    public PostingToResumeDTO getApplicants(@RequestBody JdIngestion ingestion);
}
