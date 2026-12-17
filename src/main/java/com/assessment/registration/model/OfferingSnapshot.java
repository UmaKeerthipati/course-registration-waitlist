package com.assessment.registration.model;
import java.util.List;
public record OfferingSnapshot(String offeringId, int capacity, List<String> enrolled, List<String> waitlisted) {}
