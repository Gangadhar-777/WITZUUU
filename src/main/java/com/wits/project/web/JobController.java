package com.wits.project.web;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.wits.project.model.JobPosting;
import com.wits.project.model.JobSeeker;
import com.wits.project.model.ProgramDocument;
import com.wits.project.model.User;
import com.wits.project.feign.ModelFeign;
import com.wits.project.model.Employer;
import com.wits.project.model.JobApplication;
import com.wits.project.model.enums.Enums.JobStatus;
import com.wits.project.model.enums.Enums.JobType;
import com.wits.project.model.enums.Enums.ProgramType;
import com.wits.project.repository.JobPostingRepository;
import com.wits.project.repository.JobSeekerRepository;
import com.wits.project.repository.ProgramDocumentRepository;
import com.wits.project.repository.UserRepository;
import com.wits.project.repository.EmployerRepository;
import com.wits.project.repository.JobApplicationRepository;
import com.wits.project.security.SecurityUtil;
import com.wits.project.service.ApplicationService;
import com.wits.project.service.ApplicationService.ApplicationWithDetails;
import com.wits.project.web.dto.CandidatesResponseDTO;
import com.wits.project.web.dto.JdIngestion;
import com.wits.project.web.dto.JobPostingToResumeResultDTO;
import com.wits.project.web.dto.PostingToResumeDTO;

import java.util.Optional;
import java.util.stream.Collectors;

import lombok.Getter;
import lombok.Setter;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {
    private final JobPostingRepository jobs;
    private final EmployerRepository employerRepository;
    private final ApplicationService applicationService;
    private final ModelFeign modelFeign;
    private final ProgramDocumentRepository programDocumentRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final UserRepository userRepository;
    private final JobSeekerRepository jobSeekerRepository;

    @PostMapping
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<JobPosting> create(@RequestBody CreateJobRequest req) {
        JobPosting j = new JobPosting();
        String currentUserId = SecurityUtil.getCurrentUserId();
        System.out.println("DEBUG: Creating job for employer ID: " + currentUserId);

        j.setEmployerId(currentUserId);
        j.setTitle(req.title);

        // Set company name - if not provided, try to get from employer profile
        String companyName = req.companyName;
        if (companyName == null || companyName.trim().isEmpty()) {
            System.out.println("DEBUG: Company name not provided, fetching from employer profile");
            try {
                // Try to find employer profile and get company name
                Optional<Employer> employerOpt = employerRepository.findByUserId(currentUserId);
                if (employerOpt.isPresent()) {
                    companyName = employerOpt.get().getCompanyName();
                    System.out.println("DEBUG: Found company name from employer profile: " + companyName);
                } else {
                    System.out.println("DEBUG: No employer profile found for user: " + currentUserId);
                }
            } catch (Exception e) {
                System.out.println("DEBUG: Error fetching employer profile: " + e.getMessage());
            }
        }
        j.setCompanyName(companyName);

        j.setDescription(req.description);
        j.setJobType(req.jobType == null ? JobType.FULL_TIME : req.jobType);
        j.setLocation(req.location);
        j.setStatus(req.status == null ? JobStatus.ACTIVE : req.status);
        j.setMinSalary(req.minSalary);
        j.setMaxSalary(req.maxSalary);
        j.setRequiredSkills(req.requiredSkills);
        j.setPostedDate(Instant.now());

        // min salary and max salary is null, please fix!
        System.out.println(req.minSalary + " " + req.maxSalary);

        JobPosting savedJob = jobs.save(j);

        JdIngestion ingestion = JdIngestion
                .builder()
                .employee_id(currentUserId)
                .job_title(req.getTitle())
                .company_name(companyName)
                .description(req.description)
                .job_type(req.jobType == null ? JobType.FULL_TIME.name() : req.jobType.name())
                .location(req.location)
                .min_salary(req.minSalary)
                .max_salary(req.maxSalary)
                .required_skills(req.requiredSkills.stream().collect(Collectors.joining(",")))
                .posted_date(LocalDate.now())
                .anonymous_posting(false)
                .is_active(true)
                .created_at(LocalDateTime.now())
                .updated_at(LocalDateTime.now())
                .qualifications("") // Later convert it into comma separated values
                .job_id(savedJob.getId())
                .build();

        // Hardhik missed company field to pass to model! But yeah i'm passing
        modelFeign.ingestJD(ingestion);

        return ResponseEntity.ok(jobs.save(j));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<JobPosting> update(@PathVariable String id, @RequestBody UpdateJobRequest req) {
        JobPosting job = jobs.findById(id).orElseThrow(() -> new IllegalArgumentException("Job not found"));

        // Verify the job belongs to the current employer
        if (!job.getEmployerId().equals(SecurityUtil.getCurrentUserId())) {
            throw new IllegalArgumentException("You can only edit your own job postings");
        }

        if (req.title != null)
            job.setTitle(req.title);
        if (req.companyName != null)
            job.setCompanyName(req.companyName);
        if (req.description != null)
            job.setDescription(req.description);
        if (req.jobType != null)
            job.setJobType(req.jobType);
        if (req.location != null)
            job.setLocation(req.location);
        if (req.status != null)
            job.setStatus(req.status);
        if (req.minSalary != null)
            job.setMinSalary(req.minSalary);
        if (req.maxSalary != null)
            job.setMaxSalary(req.maxSalary);
        if (req.requiredSkills != null)
            job.setRequiredSkills(req.requiredSkills);

        return ResponseEntity.ok(jobs.save(job));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<JobPosting> updateStatus(@PathVariable String id, @RequestBody UpdateStatusRequest req) {
        JobPosting job = jobs.findById(id).orElseThrow(() -> new IllegalArgumentException("Job not found"));

        // Verify the job belongs to the current employer
        if (!job.getEmployerId().equals(SecurityUtil.getCurrentUserId())) {
            throw new IllegalArgumentException("You can only update your own job postings");
        }

        job.setStatus(req.status);
        return ResponseEntity.ok(jobs.save(job));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<?> delete(@PathVariable String id) {
        JobPosting job = jobs.findById(id).orElseThrow(() -> new IllegalArgumentException("Job not found"));

        // Verify the job belongs to the current employer
        if (!job.getEmployerId().equals(SecurityUtil.getCurrentUserId())) {
            throw new IllegalArgumentException("You can only delete your own job postings");
        }

        jobs.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/employer")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<List<JobPosting>> getEmployerJobs() {
        String currentUserId = SecurityUtil.getCurrentUserId();
        List<JobPosting> employerJobs = jobs.findByEmployerId(currentUserId);
        return ResponseEntity.ok(employerJobs);
    }

    @GetMapping("/{id}/applications")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<?> getJobApplications(@PathVariable String id) {
        JobPosting job = jobs.findById(id).orElseThrow(() -> new IllegalArgumentException("Job not found"));

        // Verify the job belongs to the current employer
        if (!job.getEmployerId().equals(SecurityUtil.getCurrentUserId())) {
            throw new IllegalArgumentException("You can only view applications for your own job postings");
        }

        return ResponseEntity.ok(applicationService.getApplicationsWithDetails(id));
    }

    // Debug endpoint to see all jobs
    @GetMapping("/debug/all")
    public ResponseEntity<List<JobPosting>> debugAllJobs() {
        List<JobPosting> allJobs = jobs.findAll();
        System.out.println("DEBUG: Total jobs in database: " + allJobs.size());
        allJobs.forEach(job -> {
            System.out.println("DEBUG: Job - ID: " + job.getId() + ", Title: " + job.getTitle() + ", Company: "
                    + job.getCompanyName() + ", EmployerId: " + job.getEmployerId());
        });
        return ResponseEntity.ok(allJobs);
    }

    // Debug endpoint to check current user ID
    @GetMapping("/debug/current-user")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<Map<String, Object>> debugCurrentUser() {
        String currentUserId = SecurityUtil.getCurrentUserId();
        Map<String, Object> response = new HashMap<>();
        response.put("currentUserId", currentUserId);
        response.put("timestamp", Instant.now());
        System.out.println("DEBUG: Current user ID: " + currentUserId);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<?> search(@RequestParam(required = false) String q) {
        if (q == null || q.isBlank()) {
            return ResponseEntity.ok(jobs.findAll());
        }
        return ResponseEntity.ok(jobs.findByTitleContainingIgnoreCase(q));
    }

    @GetMapping("/testJobs")
    public ResponseEntity<?> searchAI(@RequestParam(required = false) String q) {
        // if (q == null || q.isBlank()) {
        // return ResponseEntity.ok(jobs.findAll());
        // }
        // return ResponseEntity.ok(jobs.findByTitleContainingIgnoreCase(q));
        String currentUserId = SecurityUtil.getCurrentUserId();
        var documentsForUser = programDocumentRepository.findByUserIdAndProgramTypeOrderByCreatedAtDesc(currentUserId,
                ProgramType.RESUME);

        if (documentsForUser.size() == 0) {
            return ResponseEntity.ok("No resume uploaded");
        }
        var resume = documentsForUser.get(0);
        var result = modelFeign.resumeToJobPosting(resume.getFileId(), currentUserId);
        var jobListDTO = result.getData();

        List<JobPosting> jobPostings = new ArrayList<>();

        jobListDTO.forEach(jobDTO -> {
            String jobId = jobDTO.getJob_id_external();
            System.out.println("JOB POSTING ID : " + jobId);
            JobPosting posting = jobs.findById(jobId).orElse(null);
            System.out.println("Posting : " + posting);
            if (posting != null) {
                jobPostings.add(posting);
            }
        });

        System.out.println("DEBUG: Result: " + result);
        System.out.println(jobPostings);
        return ResponseEntity.ok(jobPostings);
        // return modelFeign.resumeToJobPosting(resume.getFileId());
    }

    @GetMapping("/candidates/{jobPostingId}")
    public ResponseEntity<?> getCandidatesAI(@PathVariable String jobPostingId) {
        JobPosting posting = jobs.findById(jobPostingId)
                .orElseThrow(() -> new RuntimeException("Invalid job posting id!"));

        List<JobApplication> applications = jobApplicationRepository.findByJobPostingId(posting.getId());

        JdIngestion ingestion = JdIngestion
                .builder()
                .employee_id(posting.getEmployerId())
                .job_title(posting.getTitle())
                .company_name(posting.getCompanyName())
                .description(posting.getDescription())
                .job_type(posting.getJobType() == null ? JobType.FULL_TIME.name() : posting.getJobType().name())
                .location(posting.getLocation())
                .min_salary(posting.getMinSalary())
                .max_salary(posting.getMaxSalary())
                .required_skills(posting.getRequiredSkills().stream().collect(Collectors.joining(",")))
                .posted_date(LocalDate.now())
                .anonymous_posting(false)
                .is_active(true)
                .created_at(LocalDateTime.now())
                .updated_at(LocalDateTime.now())
                .qualifications("") // Later convert it into comma separated values
                .job_id(posting.getId())
                .build();

        PostingToResumeDTO res = modelFeign.getApplicants(ingestion);
        System.out.println(res);
        List<JobPostingToResumeResultDTO> matchedCandidates = res.getResults();
        List<ApplicationWithDetails> appDetails = new ArrayList<>();

        List<JobPostingToResumeResultDTO> matchedCandidatesRes = new ArrayList<>();

        matchedCandidates.forEach(cand -> {
            String userId = cand.getUser_id();

            if (userId == null || userId.trim().isEmpty()) {
                matchedCandidatesRes.add(cand);
            } else {
                User user = userRepository.findById(userId).orElse(null);
                if (user == null) {
                    matchedCandidatesRes.add(cand);
                } else {
                    for (JobApplication application : applications) {
                        if (application.getUserId().equals(userId)) {
                            ApplicationWithDetails details = new ApplicationWithDetails();
                            details.setApplication(application);
                            details.setApplicantName(null);
                            details.setEmail(user.getEmail());
                            details.setPhoneNumber(user.getPhoneNumber());
                            details.setLocation(null);
                            details.setEducation(user.getEducation());
                            details.setSkills(user.getSkills());
                            details.setCertifications(user.getCertifications());
                            details.setVeteran(user.getVeteran());
                            details.setSpouse(user.getSpouse());
                            details.setProfileCompletionPercent(user.getProfileCompletionPercent());

                            details.setJobTitle(posting.getTitle());
                            details.setCompanyName(posting.getCompanyName());
                            details.setLocation(posting.getLocation());
                            details.setJobType(posting.getJobType());
                            details.setJobDescription(posting.getDescription());
                            details.setMinSalary(posting.getMinSalary());
                            details.setMaxSalary(posting.getMaxSalary());
                            details.setRequiredSkills(posting.getRequiredSkills());
                            details.setPostedDate(posting.getPostedDate());
                            details.setMatchPercentage(cand.getMatch_pct());
                            appDetails.add(details);
                            break;
                        }
                    }
                }
            }

            // ApplicationWithDetails details = new ApplicationWithDetails();
            // details.setApplication(application);
            // details.setApplicantName(null);
            // details.setEmail(user.getEmail());
            // details.setPhoneNumber(user.getPhoneNumber());
            // details.setLocation(null);
            // details.setEducation(user.getEducation());
            // details.setSkills(user.getSkills());
            // details.setCertifications(user.getCertifications());
            // details.setVeteran(user.getVeteran());
            // details.setSpouse(user.getSpouse());
            // details.setProfileCompletionPercent(user.getProfileCompletionPercent());

            // details.setJobTitle(posting.getTitle());
            // details.setCompanyName(posting.getCompanyName());
            // details.setLocation(posting.getLocation());
            // details.setJobType(posting.getJobType());
            // details.setJobDescription(posting.getDescription());
            // details.setMinSalary(posting.getMinSalary());
            // details.setMaxSalary(posting.getMaxSalary());
            // details.setRequiredSkills(posting.getRequiredSkills());
            // details.setPostedDate(posting.getPostedDate());

            // appDetails.add(details);

        });

        CandidatesResponseDTO dto = CandidatesResponseDTO
                .builder()
                .appliedCandidates(appDetails)
                .matchedCandidates(matchedCandidatesRes)
                .build();

        return ResponseEntity.ok(dto);
    }

    @Getter
    @Setter
    public static class CreateJobRequest {
        public String title;
        public String companyName;
        public String description;
        public JobType jobType;
        public String location;
        public JobStatus status;
        public Double minSalary;
        public Double maxSalary;
        public java.util.List<String> requiredSkills;
    }

    @Getter
    @Setter
    public static class UpdateJobRequest {
        public String title;
        public String companyName;
        public String description;
        public JobType jobType;
        public String location;
        public JobStatus status;
        public Double minSalary;
        public Double maxSalary;
        public java.util.List<String> requiredSkills;
    }

    @Getter
    @Setter
    public static class UpdateStatusRequest {
        public JobStatus status;
    }
}
