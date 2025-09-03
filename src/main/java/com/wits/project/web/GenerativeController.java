package com.wits.project.web;

import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wits.project.feign.GenFeign;
import com.wits.project.model.JobPosting;
import com.wits.project.model.enums.Enums.ProgramType;
import com.wits.project.repository.ProgramDocumentRepository;
import com.wits.project.security.SecurityUtil;
import com.wits.project.web.dto.GenResponseDTO;
import com.wits.project.web.dto.ResumeGenRequest;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/genAI")
@RequiredArgsConstructor
public class GenerativeController {
    private final com.wits.project.repository.JobPostingRepository jobPostingRepository;
    private final ProgramDocumentRepository programDocumentRepository;
    private final GenFeign genFeign;

    @PostMapping("/jdResume/{jobId}")
    public ResponseEntity<GenResponseDTO> generativeJobResume(@PathVariable String jobId) {
        JobPosting posting = jobPostingRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Invalid job posting"));
        ResumeGenRequest request = ResumeGenRequest.builder()
                .job_id(jobId)
                .employer_id(posting.getEmployerId())
                .title(posting.getTitle())
                .company_name(posting.getCompanyName())
                .description(posting.getDescription())
                .location(posting.getLocation())
                .job_type(posting.getJobType().name())
                .status(posting.getStatus().name())
                .required_skills(posting.getRequiredSkills().stream().collect(Collectors.joining(",")))
                .posted_date(posting.getPostedDate())
                .anonymous_posting(posting.getAnonymousPosting())
                .is_active(posting.getIsActive())
                .created_at(posting.getCreatedAt())
                .updated_at(posting.getUpdatedAt())
                .build();

        String currentUserId = SecurityUtil.getCurrentUserId();

        var documentsForUser = programDocumentRepository.findByUserIdAndProgramTypeOrderByCreatedAtDesc(currentUserId,
                ProgramType.RESUME);

        if (documentsForUser.size() == 0) {
            throw new RuntimeException("No resume document");
        }
        var resume = documentsForUser.get(0);

        return ResponseEntity.ok(genFeign.resumeGen(resume.getFileId(), request));
    }

    // @PostMapping("/trainingCenter/{jobId}")
    // public ResponseEntity<?> generativeTrainingCenterResume(@PathVariable String
    // jobId){

    // }
}
