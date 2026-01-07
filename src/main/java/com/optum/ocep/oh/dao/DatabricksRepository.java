package com.optum.ocep.oh.dao;

import com.optum.ocep.common.ohdc.ofsdigitalsurvey.BankSourceData;
import com.optum.ocep.common.ohdc.ofsdigitalsurvey.DigitalSurveyData;
import com.optum.ocep.common.ohdc.ofsdigitalsurvey.MobileAppSourceData;
import com.optum.ocep.oh.util.Constants;
import com.optum.ocep.oh.util.DigitalSurveyType;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class DatabricksRepository {
    private static final StringWriter sw = new StringWriter();
    private static final PrintWriter pw = new PrintWriter(sw);
    private String dateTimePattern = System.getenv("dateTimePattern");
    DBConnection dbConnection = new DBConnection();

    public List<DigitalSurveyData> getBankRecords(String bankDbQuery, Logger logger) {
        var bankRecords = fetchDBRecords(
                bankDbQuery,
                logger,
                DigitalSurveyType.BANK_DIGITAL_SURVEY);
        logger.info("Retrieved bank records.");
        return bankRecords;
    }

    public List<DigitalSurveyData> getMobileAppRecords(String mobileAppDbQuery, Logger logger) {
        var mobileAppRecords = fetchDBRecords(
                mobileAppDbQuery,
                logger,
                DigitalSurveyType.MOBILE_APP_DIGITAL_SURVEY);
        logger.info("Retrieved mobile app records.");
        return mobileAppRecords;
    }

    private List<DigitalSurveyData> fetchDBRecords(String dbQuery, Logger logger, DigitalSurveyType digitalSurveyType) {
        final List<DigitalSurveyData> sourceDSList = new ArrayList<>();
        try (Connection connection = dbConnection.connectDataBricksSql(logger);
             PreparedStatement pStmt = connection.prepareStatement(dbQuery)) {

            ResultSet rs = pStmt.executeQuery();
            if (digitalSurveyType.equals(DigitalSurveyType.BANK_DIGITAL_SURVEY)) {
                return getBankSourceData(rs, logger);
            } else if (digitalSurveyType.equals(DigitalSurveyType.MOBILE_APP_DIGITAL_SURVEY)) {
                return getBankMobileAppSourceData(rs, logger);
            }
        } catch (Exception e) {
            e.printStackTrace(pw);
            logger.severe(String.format("DatabricksRepository: Exception in getRecords %s", sw));
        }
        return sourceDSList;
    }

    private List<DigitalSurveyData> getBankSourceData(ResultSet rs, Logger logger) throws SQLException {
        List<BankSourceData> bankSourceRecords = new ArrayList<>();
        while (null != rs && !rs.isClosed() && rs.next()) {
            final BankSourceData bankSourceData = new BankSourceData();
            bankSourceData.setEntityId(rs.getString(Constants.ENTITY_ID));
            bankSourceData.setEndDate(
                    getStringDateTime(rs.getObject(Constants.END_DATE, LocalDateTime.class))
            );
            bankSourceData.setDeviceType(rs.getString(Constants.DEVICE_TYPE));
            bankSourceData.setCurrentPageUrl(rs.getString(Constants.CURRENT_PAGE_URL));
            bankSourceData.setSatisfaction(rs.getString(Constants.SATISFACTION));
            bankSourceData.setTNps(rs.getString(Constants.T_NPS));
            bankSourceData.setTaskCompletion(rs.getString(Constants.TASK_COMPLETION));
            bankSourceData.setFailedTaskCompletion(rs.getString(Constants.FAILED_TASK_COMPLETION));
            bankSourceData.setEaseOfEffort(rs.getString(Constants.EASE_OF_EFFORT));
            bankSourceData.setPurposeOfVisit(rs.getString(Constants.PURPOSE_OF_VISIT));
            bankSourceData.setPromptedComm(rs.getString(Constants.PROMPTED_COMM));
            bankSourceData.setCommType(rs.getString(Constants.COMM_TYPE));
            bankSourceData.setCallIntent(rs.getString(Constants.CALL_INTENT));
            bankSourceData.setCallIntentReason(rs.getString(Constants.CALL_INTENT_REASON));
            bankSourceData.setLoginStruggle(rs.getString(Constants.LOGIN_STRUGGLE));
            bankSourceData.setLoginIssue(rs.getString(Constants.LOGIN_ISSUE));
            bankSourceData.setSurveyName(rs.getString(Constants.SURVEY_NAME));

            // Add records to final list
            bankSourceRecords.add(bankSourceData);
        }

        if (!bankSourceRecords.isEmpty()) {
            logger.info("Digital survey bank source data fetched.");
        }
        return bankSourceRecords
                .parallelStream()
                .map(
                        bankSourceData -> {
                            var digitalSurveyData = new DigitalSurveyData();
                            digitalSurveyData.setMobileAppSourceData(null);
                            digitalSurveyData.setBankSourceData(bankSourceData);
                            return digitalSurveyData;
                        })
                .collect(Collectors.toList());
    }

    private List<DigitalSurveyData> getBankMobileAppSourceData(ResultSet rs, Logger logger) throws SQLException {
        List<MobileAppSourceData> mobileAppSourceRecords = new ArrayList<>();
        while (null != rs && !rs.isClosed() && rs.next()) {
            final MobileAppSourceData mobileAppSourceData = new MobileAppSourceData();
            mobileAppSourceData.setEntityId(rs.getString(Constants.ENTITY_ID));
            mobileAppSourceData.setEndDate(
                    getStringDateTime(rs.getObject(Constants.END_DATE, LocalDateTime.class))
            );
            mobileAppSourceData.setSatisfaction(rs.getString(Constants.SATISFACTION));
            mobileAppSourceData.setTNps(rs.getString(Constants.T_NPS));
            mobileAppSourceData.setTaskCompletion(rs.getString(Constants.TASK_COMPLETION));
            mobileAppSourceData.setFailedTaskCompletion(rs.getString(Constants.FAILED_TASK_COMPLETION));
            mobileAppSourceData.setEaseOfEffort(rs.getString(Constants.EASE_OF_EFFORT));
            mobileAppSourceData.setPurposeOfVisit(rs.getString(Constants.PURPOSE_OF_VISIT));
            mobileAppSourceData.setPromptedComm(rs.getString(Constants.PROMPTED_COMM));
            mobileAppSourceData.setSurveyName(rs.getString(Constants.SURVEY_NAME));

            // Add records to final list
            mobileAppSourceRecords.add(mobileAppSourceData);
        }

        if (!mobileAppSourceRecords.isEmpty()) {
            logger.info("Digital survey bank (mobile) app source data fetched.");
        }

        return mobileAppSourceRecords
                .parallelStream()
                .map(
                        mobileAppSourceData -> {
                            var digitalSurveyData = new DigitalSurveyData();
                            digitalSurveyData.setMobileAppSourceData(mobileAppSourceData);
                            digitalSurveyData.setBankSourceData(null);
                            return digitalSurveyData;
                        })
                .collect(Collectors.toList());
    }

    String getStringDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }

        if (dateTimePattern == null || dateTimePattern.isEmpty()) {
            dateTimePattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"; // Default pattern if not set
        }

        // Logic to change ET to CT Timezone
        ZoneId newYorkZone = ZoneId.of("America/New_York");
        ZoneId centralZone = ZoneId.of("America/Chicago");
        ZonedDateTime centralTime = dateTime.atZone(newYorkZone).withZoneSameInstant(centralZone);
        return centralTime.format(DateTimeFormatter.ofPattern(dateTimePattern));
    }

}
