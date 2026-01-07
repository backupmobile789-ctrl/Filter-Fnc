package com.optum.ocep.oh.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class DigitalSurveyTypeTest {

    @Test
    @DisplayName("Returns correct value for BANK_DIGITAL_SURVEY")
    void returnsCorrectValueForBankDigitalSurvey() {
        assertEquals("Bank Digital Survey", DigitalSurveyType.BANK_DIGITAL_SURVEY.getValue());
    }

    @Test
    @DisplayName("Returns correct value for MOBILE_APP_DIGITAL_SURVEY")
    void returnsCorrectValueForMobileAppDigitalSurvey() {
        assertEquals("Mobile App Digital Survey", DigitalSurveyType.MOBILE_APP_DIGITAL_SURVEY.getValue());
    }

    @Test
    @DisplayName("Enum values are not null")
    void enumValuesAreNotNull() {
        for (DigitalSurveyType type : DigitalSurveyType.values()) {
            assertNotNull(type.getValue());
        }
    }
}
