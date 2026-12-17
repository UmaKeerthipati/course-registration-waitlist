package com.assessment.registration.service;

import com.assessment.registration.api.ApiResult;
import com.assessment.registration.model.*;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class RegistrationService {
    private final String offeringId = "JAVA-101";
    private final int capacity = 3;
    // One monitor protects enrollment, waitlist, capacity checks, drops, and promotions as a single atomic operation.
    private final Set<String> enrolled = new LinkedHashSet<>();
    private final LinkedHashMap<String, Boolean> waitlisted = new LinkedHashMap<>();

    public synchronized ApiResult enroll(String learnerId, boolean prerequisiteSatisfied) {
        if (learnerId == null || learnerId.isBlank())
            return new ApiResult("INVALID_REQUEST", "learnerId is required.", learnerId, null);
        if (enrolled.contains(learnerId))
            return new ApiResult("ALREADY_ENROLLED", "Learner is already enrolled.", learnerId, "ENROLLED");
        if (waitlisted.containsKey(learnerId))
            return new ApiResult("ALREADY_WAITLISTED", "Learner is already on the waitlist.", learnerId, "WAITLISTED");
        if (!prerequisiteSatisfied)
            return new ApiResult("PREREQUISITE_FAILED", "Prerequisite is not satisfied; learner was not added.", learnerId, null);
        if (enrolled.size() < capacity) {
            enrolled.add(learnerId);
            return new ApiResult("ENROLLED", "Enrollment successful.", learnerId, "ENROLLED");
        }
        waitlisted.put(learnerId, true);
        return new ApiResult("WAITLISTED", "Course is full; learner added to waitlist.", learnerId, "WAITLISTED");
    }

    public synchronized ApiResult drop(String learnerId) {
        if (learnerId == null || learnerId.isBlank())
            return new ApiResult("INVALID_REQUEST", "learnerId is required.", learnerId, null);
        if (!enrolled.remove(learnerId))
            return new ApiResult("NOT_ENROLLED", "Learner is not currently enrolled; nothing was changed.", learnerId, null);
        promoteNextEligible();
        return new ApiResult("DROPPED", "Enrollment dropped; earliest eligible waitlisted learner promoted if available.", learnerId, null);
    }

    // Policy: prerequisite eligibility is captured at waitlist entry. Ineligible learners are rejected before queueing.
    // Defensive re-check: if eligibility later becomes false, skip and remove that entry, then inspect the next FIFO entry.
    private void promoteNextEligible() {
        Iterator<Map.Entry<String, Boolean>> it = waitlisted.entrySet().iterator();
        while (it.hasNext() && enrolled.size() < capacity) {
            Map.Entry<String, Boolean> entry = it.next();
            it.remove();
            if (Boolean.TRUE.equals(entry.getValue())) {
                enrolled.add(entry.getKey());
                return;
            }
        }
    }

    public synchronized OfferingSnapshot snapshot() {
        return new OfferingSnapshot(offeringId, capacity, List.copyOf(enrolled), List.copyOf(waitlisted.keySet()));
    }
}
