package com.optum.ocep.oh.dao;

import com.optum.ocep.common.ohdc.ofsdigitalsurvey.DigitalSurveyData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DataBricksServiceTest {

    @Mock
    DatabricksRepository databricksRepository;

    @Mock
    Logger logger;

    @InjectMocks
    DataBricksService dataBricksService;

    @DisplayName("sourceDigitalSurveyDataList returns merged records when both sources have data")
    @Test
    void sourceDigitalSurveyDataListReturnsMergedRecordsWhenBothSourcesHaveData() {
        List<DigitalSurveyData> bankRecords = List.of(new DigitalSurveyData(), new DigitalSurveyData());
        List<DigitalSurveyData> mobileAppRecords = List.of(new DigitalSurveyData());

        when(databricksRepository.getBankRecords(any(), eq(logger))).thenReturn(bankRecords);
        when(databricksRepository.getMobileAppRecords(any(), eq(logger))).thenReturn(mobileAppRecords);
        List<DigitalSurveyData> result = dataBricksService.sourceDigitalSurveyDataList(logger);

        assertEquals(3, result.size());
        assertTrue(result.containsAll(bankRecords));
        assertTrue(result.containsAll(mobileAppRecords));
    }

    @DisplayName("sourceDigitalSurveyDataList returns only bank records when mobile app records are empty")
    @Test
    void sourceDigitalSurveyDataListReturnsOnlyBankRecordsWhenMobileAppRecordsAreEmpty() {
        List<DigitalSurveyData> bankRecords = List.of(new DigitalSurveyData());
        when(databricksRepository.getBankRecords(any(), eq(logger))).thenReturn(bankRecords);
        when(databricksRepository.getMobileAppRecords(any(), eq(logger))).thenReturn(Collections.emptyList());

        List<DigitalSurveyData> result = dataBricksService.sourceDigitalSurveyDataList(logger);

        assertEquals(1, result.size());
        assertEquals(bankRecords.get(0), result.get(0));
    }

    @DisplayName("sourceDigitalSurveyDataList returns only mobile app records when bank records are empty")
    @Test
    void sourceDigitalSurveyDataListReturnsOnlyMobileAppRecordsWhenBankRecordsAreEmpty() {
        List<DigitalSurveyData> mobileAppRecords = List.of(new DigitalSurveyData());
        when(databricksRepository.getBankRecords(any(), eq(logger))).thenReturn(Collections.emptyList());
        when(databricksRepository.getMobileAppRecords(any(), eq(logger))).thenReturn(mobileAppRecords);

        List<DigitalSurveyData> result = dataBricksService.sourceDigitalSurveyDataList(logger);

        assertEquals(1, result.size());
        assertEquals(mobileAppRecords.get(0), result.get(0));
    }

    @DisplayName("sourceDigitalSurveyDataList returns empty list when both sources are empty")
    @Test
    void sourceDigitalSurveyDataListReturnsEmptyListWhenBothSourcesAreEmpty() {
        when(databricksRepository.getBankRecords(any(), eq(logger))).thenReturn(Collections.emptyList());
        when(databricksRepository.getMobileAppRecords(any(), eq(logger))).thenReturn(Collections.emptyList());

        List<DigitalSurveyData> result = dataBricksService.sourceDigitalSurveyDataList(logger);

        assertTrue(result.isEmpty());
    }

    @DisplayName("sourceDigitalSurveyDataList handles null bank records gracefully")
    @Test
    void sourceDigitalSurveyDataListHandlesNullBankRecordsGracefully() {
        when(databricksRepository.getBankRecords(any(), eq(logger))).thenReturn(null);
        List<DigitalSurveyData> mobileAppRecords = List.of(new DigitalSurveyData());
        when(databricksRepository.getMobileAppRecords(any(), eq(logger))).thenReturn(mobileAppRecords);

        List<DigitalSurveyData> result = dataBricksService.sourceDigitalSurveyDataList(logger);

        assertEquals(1, result.size());
        assertEquals(mobileAppRecords.get(0), result.get(0));
    }

    @DisplayName("sourceDigitalSurveyDataList handles null mobile app records gracefully")
    @Test
    void sourceDigitalSurveyDataListHandlesNullMobileAppRecordsGracefully() {
        List<DigitalSurveyData> bankRecords = List.of(new DigitalSurveyData());
        when(databricksRepository.getBankRecords(any(), eq(logger))).thenReturn(bankRecords);
        when(databricksRepository.getMobileAppRecords(any(), eq(logger))).thenReturn(null);

        List<DigitalSurveyData> result = dataBricksService.sourceDigitalSurveyDataList(logger);

        assertEquals(1, result.size());
        assertEquals(bankRecords.get(0), result.get(0));
    }

    @DisplayName("sourceDigitalSurveyDataList returns empty list when both sources are null")
    @Test
    void sourceDigitalSurveyDataListReturnsEmptyListWhenBothSourcesAreNull() {
        when(databricksRepository.getBankRecords(any(), eq(logger))).thenReturn(null);
        when(databricksRepository.getMobileAppRecords(any(), eq(logger))).thenReturn(null);

        List<DigitalSurveyData> result = dataBricksService.sourceDigitalSurveyDataList(logger);

        assertTrue(result.isEmpty());
    }

}
