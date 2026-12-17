package com.assessment.registration.service;

import com.assessment.registration.api.ApiResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RegistrationServiceTest {
    private RegistrationService service;
    @BeforeEach void setup() { service = new RegistrationService(); }

    @Test void enrollsWhenCapacityAvailable() {
        assertEquals("ENROLLED", service.enroll("A", true).code());
        assertEquals(1, service.snapshot().enrolled().size());
    }
    @Test void fullOfferingWaitlistsEligibleLearner() {
        service.enroll("A", true); service.enroll("B", true); service.enroll("C", true);
        assertEquals("WAITLISTED", service.enroll("D", true).code());
        assertEquals(3, service.snapshot().enrolled().size());
        assertEquals("D", service.snapshot().waitlisted().get(0));
    }
    @Test void duplicateEnrollmentDoesNotCreateDuplicate() {
        service.enroll("A", true);
        assertEquals("ALREADY_ENROLLED", service.enroll("A", true).code());
        service.enroll("B", true); service.enroll("C", true); service.enroll("D", true);
        assertEquals("ALREADY_WAITLISTED", service.enroll("D", true).code());
        assertEquals(1, service.snapshot().waitlisted().stream().filter("D"::equals).count());
    }
    @Test void promotesFifoLearnerOnDrop() {
        service.enroll("A", true); service.enroll("B", true); service.enroll("C", true);
        service.enroll("D", true); service.enroll("E", true);
        assertEquals("DROPPED", service.drop("B").code());
        assertTrue(service.snapshot().enrolled().contains("D"));
        assertEquals("E", service.snapshot().waitlisted().get(0));
    }
    @Test void prerequisiteFailureDoesNotEnrollOrQueue() {
        assertEquals("PREREQUISITE_FAILED", service.enroll("X", false).code());
        assertFalse(service.snapshot().enrolled().contains("X"));
        assertFalse(service.snapshot().waitlisted().contains("X"));
    }
    @Test void invalidAndRepeatedDropsDoNotChangeState() {
        service.enroll("A", true);
        assertEquals("INVALID_REQUEST", service.drop(" ").code());
        assertEquals("NOT_ENROLLED", service.drop("Z").code());
        assertEquals("DROPPED", service.drop("A").code());
        var afterFirst = service.snapshot();
        assertEquals("NOT_ENROLLED", service.drop("A").code());
        assertEquals(afterFirst, service.snapshot());
    }
    @Test void invalidLearnerIdRejected() {
        assertEquals("INVALID_REQUEST", service.enroll("", true).code());
        assertEquals(0, service.snapshot().enrolled().size());
    }
}
