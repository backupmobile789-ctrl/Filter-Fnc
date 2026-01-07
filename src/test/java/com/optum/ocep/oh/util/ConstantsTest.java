package com.optum.ocep.oh.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConstantsTest {

    @Test
    void ENTITY_ID_ShouldReturnExpectedValue() {
        assertEquals("ENTITY_ID", Constants.ENTITY_ID);
    }

    @Test
    void END_DATE_ShouldReturnExpectedValue() {
        assertEquals("END_DATE", Constants.END_DATE);
    }

    @Test
    void DEVICE_TYPE_ShouldReturnExpectedValue() {
        assertEquals("DEVICE_TYPE", Constants.DEVICE_TYPE);
    }

    @Test
    void CURRENT_PAGE_URL_ShouldReturnExpectedValue() {
        assertEquals("CURRENT_PAGE_URL", Constants.CURRENT_PAGE_URL);
    }

    @Test
    void SATISFACTION_ShouldReturnExpectedValue() {
        assertEquals("SATISFACTION", Constants.SATISFACTION);
    }

    @Test
    void T_NPS_ShouldReturnExpectedValue() {
        assertEquals("T_NPS", Constants.T_NPS);
    }

    @Test
    void TASK_COMPLETION_ShouldReturnExpectedValue() {
        assertEquals("TASK_COMPLETION", Constants.TASK_COMPLETION);
    }

    @Test
    void FAILED_TASK_COMPLETION_ShouldReturnExpectedValue() {
        assertEquals("FAILED_TASK_COMPLETION", Constants.FAILED_TASK_COMPLETION);
    }

    @Test
    void EASE_OF_EFFORT_ShouldReturnExpectedValue() {
        assertEquals("EASE_OF_EFFORT", Constants.EASE_OF_EFFORT);
    }

    @Test
    void PURPOSE_OF_VISIT_ShouldReturnExpectedValue() {
        assertEquals("PURPOSE_OF_VISIT", Constants.PURPOSE_OF_VISIT);
    }

    @Test
    void PROMPTED_COMM_ShouldReturnExpectedValue() {
        assertEquals("PROMPTED_COMM", Constants.PROMPTED_COMM);
    }

    @Test
    void COMM_TYPE_ShouldReturnExpectedValue() {
        assertEquals("COMM_TYPE", Constants.COMM_TYPE);
    }

    @Test
    void CALL_INTENT_ShouldReturnExpectedValue() {
        assertEquals("CALL_INTENT", Constants.CALL_INTENT);
    }

    @Test
    void CALL_INTENT_REASON_ShouldReturnExpectedValue() {
        assertEquals("CALL_INTENT_REASON", Constants.CALL_INTENT_REASON);
    }

    @Test
    void LOGIN_STRUGGLE_ShouldReturnExpectedValue() {
        assertEquals("LOGIN_STRUGGLE", Constants.LOGIN_STRUGGLE);
    }

    @Test
    void LOGIN_ISSUE_ShouldReturnExpectedValue() {
        assertEquals("LOGIN_ISSUE", Constants.LOGIN_ISSUE);
    }

    @Test
    void SURVEY_NAME_ShouldReturnExpectedValue() {
        assertEquals("SURVEY_NAME", Constants.SURVEY_NAME);
    }

    @Test
    void ConstantsClass_ShouldNotBeInstantiable() {
        var constructor = Constants.class.getDeclaredConstructors()[0];
        constructor.setAccessible(false);
        assertThrows(Exception.class, constructor::newInstance);
    }

}
