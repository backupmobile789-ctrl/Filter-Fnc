package com.optum.ocep.oh.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.microsoft.azure.functions.ExecutionContext;
import com.microsoft.azure.functions.OutputBinding;
import com.optum.ocep.common.kafka.CustomKafkaProducer;
import com.optum.ocep.common.kafka.KafkaEntity;
import com.optum.ocep.common.model.AccountKey;
import com.optum.ocep.common.model.ArchiveRecord;
import com.optum.ocep.common.model.ErrorMetadataRecord;
import com.optum.ocep.common.model.MetadataRecord;
import com.optum.ocep.common.model.dataErrorLogValidation.ErrorDataLogPayload;
import com.optum.ocep.common.ohdc.ofsdigitalsurvey.BankSourceData;
import com.optum.ocep.common.ohdc.ofsdigitalsurvey.DigitalSurveyData;
import com.optum.ocep.common.ohdc.ofsdigitalsurvey.MobileAppSourceData;
import com.optum.ocep.oh.dao.DataBricksService;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

import static java.lang.String.format;

/**
 * trigger service class for digital survey filter function
 */
public class TriggerService {

    private final Gson gson = new GsonBuilder().create();

    private Logger logger;
    private static final String INDIVIDUAL_ID = "INDIVIDUAL_ID";
    public static final String PROFILE = "PROFILE";
    public static final String DIGITAL_SURVEY = "DigitalSurvey";
    private static final String ENRICH_TOPIC = System.getenv("digitalsurvey_enrich_topic");
    private static final String ERRORLOG_TOPIC = System.getenv("errorlog_topic");

    DataBricksService dbService = new DataBricksService();
    SourceValidationService sourceValidationService = new SourceValidationService();

    /**
     * retrieves and processes digital survey records
     *
     * @param context           function execution context
     * @param digitalSurveyJson output binding to store digital survey records for posting to kafka
     */
    public void processRecords(
            ExecutionContext context, OutputBinding<List<KafkaEntity>> digitalSurveyJson) {
        try {
            CustomKafkaProducer recordProducer = new CustomKafkaProducer();
            logger = context.getLogger();

            // fetching digital survey records
            final List<DigitalSurveyData> digitalSurveyData = dbService.sourceDigitalSurveyDataList(logger);

            for (DigitalSurveyData sourceRecord : digitalSurveyData) {
                String masterIdentifier = UUID.randomUUID().toString();
                var bankSourceData = sourceRecord.getBankSourceData();
                var mobileAppSourceData = sourceRecord.getMobileAppSourceData();
                sourceRecord.setArchiveRecord(getArchiveRecord(masterIdentifier));
                var destinationData = gson.toJson(sourceRecord);

                // Scenario-1 :: band records => present && mobile app records => not present
                if (null != bankSourceData && null == mobileAppSourceData) {
                    if (sourceValidationService.isValidSourceData(bankSourceData)) {
                        logger.info("Scenario-1 :: band records => present && mobile app records => not present");
                        sourceRecord.setMetadataRecord(
                                getMetadataRecord(masterIdentifier, bankSourceData.getEntityId())
                        );

                        recordProducer.publishToTopic(masterIdentifier, destinationData, ENRICH_TOPIC, logger);
                        logger.info(format(
                                "Digital survey record published to kafka topic with key: %s", masterIdentifier));
                    } else {
                        publishErrorLogToTopic(context, sourceRecord, recordProducer, masterIdentifier);
                    }
                // Scenario-2 :: mobile app records => present && bank records => not present
                } else if (null != mobileAppSourceData && null == bankSourceData) {
                    if (sourceValidationService.isValidSourceData(mobileAppSourceData)) {
                        logger.info("Scenario-2 :: mobile app records => present && bank records => not present");
                        sourceRecord.setMetadataRecord(
                                getMetadataRecord(masterIdentifier, mobileAppSourceData.getEntityId())
                        );

                        recordProducer.publishToTopic(masterIdentifier, destinationData, ENRICH_TOPIC, logger);
                        logger.info(format(
                                "Digital survey record published to kafka topic with key: %s", masterIdentifier));
                    } else {
                        publishErrorLogToTopic(context, sourceRecord, recordProducer, masterIdentifier);
                    }

                } else {
                    logger.info("No records found to process for digital survey data.");
                }
            }
        } catch (Exception e) {
            logger.severe(format(
                    "Failed to process the digital survey data with exception: %s", e.getMessage()));
        }
    }

    private void publishErrorLogToTopic(ExecutionContext context, DigitalSurveyData sourceRecord, CustomKafkaProducer recordProducer, String masterIdentifier) {
        ErrorDataLogPayload errorModelPayload = new ErrorDataLogPayload();
        errorModelPayload.setSourcePayload(sourceRecord);
        errorModelPayload.setErrorMetaData(
                new ErrorMetadataRecord()
                        .setProgram(AccountKey.OHDC.name())
                        .setDataSource(DIGITAL_SURVEY)
                        .setErrorMessage("Invalid Individual Id")
                        .setTimestamp(ZonedDateTime.now(ZoneOffset.UTC).toString()));

        recordProducer.publishToTopic(
                masterIdentifier,
                gson.toJson(errorModelPayload),
                ERRORLOG_TOPIC,
                context.getLogger());

        logger.severe(format(
                "Not a valid record key, not publishing digital survey record with key: %s",
                masterIdentifier));
    }

    private ArchiveRecord getArchiveRecord(String key) {
        return ArchiveRecord.getArchiveRecord(key, DIGITAL_SURVEY, PROFILE);
    }

    private MetadataRecord getMetadataRecord(String key, String masterIdentifierValue) {
        return MetadataRecord.getMetadataRecord(key, DIGITAL_SURVEY, PROFILE, INDIVIDUAL_ID, masterIdentifierValue, AccountKey.OHDC);
    }

}
