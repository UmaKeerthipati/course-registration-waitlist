package com.assessment.registration.api;
import jakarta.validation.constraints.NotBlank;
public record EnrollmentRequest(@NotBlank String learnerId, boolean prerequisiteSatisfied) {}
