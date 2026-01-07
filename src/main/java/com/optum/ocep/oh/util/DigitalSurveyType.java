package com.optum.ocep.oh.util;

import lombok.Getter;

@Getter
public enum DigitalSurveyType {

    BANK_DIGITAL_SURVEY("Bank Digital Survey"),
    MOBILE_APP_DIGITAL_SURVEY("Mobile App Digital Survey");

    private final String value;

    DigitalSurveyType(String value) {
        this.value = value;
    }
}
