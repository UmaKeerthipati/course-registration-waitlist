package com.assessment.registration.api;

import com.assessment.registration.model.OfferingSnapshot;
import com.assessment.registration.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/offerings/JAVA-101")
public class RegistrationController {
    private final RegistrationService service;
    public RegistrationController(RegistrationService service) { this.service = service; }

    @PostMapping("/enrollments")
    public ApiResult enroll(@Valid @RequestBody EnrollmentRequest request) {
        return service.enroll(request.learnerId(), request.prerequisiteSatisfied());
    }
    @DeleteMapping("/enrollments/{learnerId}")
    public ApiResult drop(@PathVariable String learnerId) { return service.drop(learnerId); }
    @GetMapping
    public OfferingSnapshot status() { return service.snapshot(); }
}
