package com.optum.ocep.oh.service;

import com.microsoft.azure.functions.ExecutionContext;
import com.microsoft.azure.functions.OutputBinding;
import com.optum.ocep.common.kafka.CustomKafkaProducer;
import com.optum.ocep.common.kafka.KafkaEntity;
import com.optum.ocep.common.ohdc.ofsdigitalsurvey.BankSourceData;
import com.optum.ocep.common.ohdc.ofsdigitalsurvey.DigitalSurveyData;
import com.optum.ocep.common.ohdc.ofsdigitalsurvey.MobileAppSourceData;
import com.optum.ocep.oh.dao.DataBricksService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TriggerServiceTest {

    @Mock
    DataBricksService dbService;

    @Mock
    SourceValidationService sourceValidationService;

    @Mock
    ExecutionContext context;

    @Mock
    OutputBinding<List<KafkaEntity>> digitalSurveyJson;

    @Mock
    CustomKafkaProducer recordProducer;

    @Mock
    Logger logger;

    @InjectMocks
    TriggerService triggerService;

    @BeforeEach
    void setUp() {
        when(context.getLogger()).thenReturn(logger);
        triggerService.dbService = dbService;
        triggerService.sourceValidationService = sourceValidationService;
    }

    @DisplayName("processRecords publishes valid bank source data to enrich topic")
    @Test
    void processRecords_PublishesValidBankSourceData() {
        DigitalSurveyData surveyData = mock(DigitalSurveyData.class);
        BankSourceData bankSourceData = mock(BankSourceData.class);
        when(dbService.sourceDigitalSurveyDataList(any())).thenReturn(List.of(surveyData));
        when(surveyData.getBankSourceData()).thenReturn(bankSourceData);
        when(surveyData.getMobileAppSourceData()).thenReturn(null);
        when(sourceValidationService.isValidSourceData(bankSourceData)).thenReturn(true);

        try (MockedConstruction<CustomKafkaProducer> ignored = mockConstruction(CustomKafkaProducer.class, (mock, context) -> {
            doNothing().when(mock).publishToTopic(anyString(), anyString(), anyString(), any(Logger.class));
        })) {
            triggerService.processRecords(context, digitalSurveyJson);
        }

        verify(logger, atLeastOnce()).info(contains("Scenario-1"));
        verify(logger, atLeastOnce()).info(contains("Digital survey record published to kafka topic with key"));
    }

    @DisplayName("processRecords publishes valid mobile app source data to enrich topic")
    @Test
    void processRecords_PublishesValidMobileAppSourceData() {
        DigitalSurveyData surveyData = mock(DigitalSurveyData.class);
        MobileAppSourceData mobileAppSourceData = mock(MobileAppSourceData.class);
        when(dbService.sourceDigitalSurveyDataList(any())).thenReturn(List.of(surveyData));
        when(surveyData.getBankSourceData()).thenReturn(null);
        when(surveyData.getMobileAppSourceData()).thenReturn(mobileAppSourceData);
        when(sourceValidationService.isValidSourceData(mobileAppSourceData)).thenReturn(true);

        try (MockedConstruction<CustomKafkaProducer> ignored = mockConstruction(CustomKafkaProducer.class, (mock, context) -> {
            doNothing().when(mock).publishToTopic(anyString(), anyString(), anyString(), any(Logger.class));
        })) {
            triggerService.processRecords(context, digitalSurveyJson);
        }

        verify(logger, atLeastOnce()).info(contains("Scenario-2"));
        verify(logger, atLeastOnce()).info(contains("Digital survey record published to kafka topic with key"));
    }

    @DisplayName("processRecords publishes error log for invalid bank source data")
    @Test
    void processRecords_PublishesErrorLogForInvalidBankSourceData() {
        DigitalSurveyData surveyData = mock(DigitalSurveyData.class);
        BankSourceData bankSourceData = mock(BankSourceData.class);
        when(dbService.sourceDigitalSurveyDataList(any())).thenReturn(List.of(surveyData));
        when(surveyData.getBankSourceData()).thenReturn(bankSourceData);
        when(surveyData.getMobileAppSourceData()).thenReturn(null);
        when(sourceValidationService.isValidSourceData(bankSourceData)).thenReturn(false);

        try (MockedConstruction<CustomKafkaProducer> ignored = mockConstruction(CustomKafkaProducer.class, (mock, context) -> {
            doNothing().when(mock).publishToTopic(anyString(), anyString(), anyString(), any(Logger.class));
        })) {
            triggerService.processRecords(context, digitalSurveyJson);
        }

        verify(logger, atLeastOnce()).severe(contains("Not a valid record key"));
    }

    @DisplayName("processRecords publishes error log for invalid mobile app source data")
    @Test
    void processRecords_PublishesErrorLogForInvalidMobileAppSourceData() {
        DigitalSurveyData surveyData = mock(DigitalSurveyData.class);
        MobileAppSourceData mobileAppSourceData = mock(MobileAppSourceData.class);
        when(dbService.sourceDigitalSurveyDataList(any())).thenReturn(List.of(surveyData));
        when(surveyData.getBankSourceData()).thenReturn(null);
        when(surveyData.getMobileAppSourceData()).thenReturn(mobileAppSourceData);
        when(sourceValidationService.isValidSourceData(mobileAppSourceData)).thenReturn(false);

        try (MockedConstruction<CustomKafkaProducer> ignored = mockConstruction(CustomKafkaProducer.class, (mock, context) -> {
            doNothing().when(mock).publishToTopic(anyString(), anyString(), anyString(), any(Logger.class));
        })) {
            triggerService.processRecords(context, digitalSurveyJson);
        }

        verify(logger, atLeastOnce()).severe(contains("Not a valid record key"));
    }

    @DisplayName("processRecords logs info when no records to process")
    @Test
    void processRecords_LogsInfoWhenNoRecordsToProcess() {
        DigitalSurveyData surveyData = mock(DigitalSurveyData.class);
        when(dbService.sourceDigitalSurveyDataList(any())).thenReturn(List.of(surveyData));
        when(surveyData.getBankSourceData()).thenReturn(null);
        when(surveyData.getMobileAppSourceData()).thenReturn(null);

        try (MockedConstruction<CustomKafkaProducer> ignored = mockConstruction(CustomKafkaProducer.class)) {
            triggerService.processRecords(context, digitalSurveyJson);
        }

        verify(logger, atLeastOnce()).info(contains("No records found to process"));
    }

    @DisplayName("processRecords logs severe on exception")
    @Test
    void processRecords_LogsSevereOnException() {
        when(dbService.sourceDigitalSurveyDataList(any())).thenThrow(new RuntimeException("DB error"));

        try (MockedConstruction<CustomKafkaProducer> ignored = mockConstruction(CustomKafkaProducer.class)) {
            triggerService.processRecords(context, digitalSurveyJson);
        }

        verify(logger, atLeastOnce()).severe(contains("Failed to process the digital survey data with exception"));
    }

    @DisplayName("processRecords handles both bank and mobile app source data present")
    @Test
    void processRecords_HandlesBothBankAndMobileAppSourceDataPresent() {
        DigitalSurveyData surveyData = mock(DigitalSurveyData.class);
        BankSourceData bankSourceData = mock(BankSourceData.class);
        MobileAppSourceData mobileAppSourceData = mock(MobileAppSourceData.class);
        when(dbService.sourceDigitalSurveyDataList(any())).thenReturn(List.of(surveyData));
        when(surveyData.getBankSourceData()).thenReturn(bankSourceData);
        when(surveyData.getMobileAppSourceData()).thenReturn(mobileAppSourceData);

        try (MockedConstruction<CustomKafkaProducer> ignored = mockConstruction(CustomKafkaProducer.class)) {
            triggerService.processRecords(context, digitalSurveyJson);
        }

        verify(logger, atLeastOnce()).info(contains("No records found to process"));
    }

    @DisplayName("processRecords handles null logger in context")
    @Test
    void processRecords_HandlesNullLoggerInContext() {
        when(context.getLogger()).thenReturn(null);

        try (MockedConstruction<CustomKafkaProducer> ignored = mockConstruction(CustomKafkaProducer.class)) {
            triggerService.processRecords(context, digitalSurveyJson);
        }

        // No exception should be thrown, and no logging should occur
        verifyNoInteractions(logger);
    }

}
