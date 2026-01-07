package com.optum.ocep.oh.service;

import com.optum.ocep.common.ohdc.ofsdigitalsurvey.BankSourceData;
import com.optum.ocep.common.ohdc.ofsdigitalsurvey.MobileAppSourceData;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SourceValidationServiceTest {

    private SourceValidationService service;

    @BeforeEach
    void setUp() {
        service = new SourceValidationService();
    }

    @Test
    @DisplayName("isValidSourceData returns true when BankSourceData entityId is valid")
    void isValidSourceDataReturnsTrueForValidBankSourceData() {
        BankSourceData sourceData = mock(BankSourceData.class);
        when(sourceData.getEntityId()).thenReturn("valid-entity-id");
        Assertions.assertTrue(service.isValidSourceData(sourceData));
    }

    @Test
    @DisplayName("isValidSourceData returns false when BankSourceData entityId is null")
    void isValidSourceDataReturnsFalseForNullBankSourceDataEntityId() {
        BankSourceData sourceData = mock(BankSourceData.class);
        when(sourceData.getEntityId()).thenReturn(null);
        Assertions.assertFalse(service.isValidSourceData(sourceData));
    }

    @Test
    @DisplayName("isValidSourceData throws NullPointerException when BankSourceData is null")
    void isValidSourceDataThrowsExceptionForNullBankSourceData() {
        Assertions.assertThrows(NullPointerException.class, () -> service.isValidSourceData(null));
    }

    @Test
    @DisplayName("isValidSourceData returns true when MobileAppSourceData entityId is valid")
    void isValidSourceDataReturnsTrueForValidMobileAppSourceData() {
        MobileAppSourceData sourceData = mock(MobileAppSourceData.class);
        when(sourceData.getEntityId()).thenReturn("valid-entity-id");
        Assertions.assertTrue(service.isValidSourceData(sourceData));
    }

    @Test
    @DisplayName("isValidSourceData returns false when MobileAppSourceData entityId is empty")
    void isValidSourceDataReturnsFalseForEmptyMobileAppSourceDataEntityId() {
        MobileAppSourceData sourceData = mock(MobileAppSourceData.class);
        when(sourceData.getEntityId()).thenReturn("");
        Assertions.assertFalse(service.isValidSourceData(sourceData));
    }

    @Test
    @DisplayName("isValidSourceData throws NullPointerException when MobileAppSourceData is null")
    void isValidSourceDataThrowsExceptionForNullMobileAppSourceData() {
        Assertions.assertThrows(NullPointerException.class, () -> service.isValidSourceData((MobileAppSourceData) null));
    }

    @Test
    @DisplayName("isValidSourceData returns false when BankSourceData entityId contains only whitespace")
    void isValidSourceDataReturnsFalseForWhitespaceBankSourceDataEntityId() {
        BankSourceData sourceData = mock(BankSourceData.class);
        when(sourceData.getEntityId()).thenReturn("   ");
        Assertions.assertFalse(service.isValidSourceData(sourceData));
    }

    @Test
    @DisplayName("isValidSourceData returns false when MobileAppSourceData entityId contains only whitespace")
    void isValidSourceDataReturnsFalseForWhitespaceMobileAppSourceDataEntityId() {
        MobileAppSourceData sourceData = mock(MobileAppSourceData.class);
        when(sourceData.getEntityId()).thenReturn("   ");
        Assertions.assertFalse(service.isValidSourceData(sourceData));
    }

}
