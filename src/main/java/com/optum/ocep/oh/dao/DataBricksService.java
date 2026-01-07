package com.optum.ocep.oh.dao;

import com.optum.ocep.common.ohdc.ofsdigitalsurvey.DigitalSurveyData;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

import static java.lang.String.format;

// service class for retrieving digital survey data from databricks
public class DataBricksService {
    private static final String BANK_DB_QUERY = System.getenv("BANK_DB_QUERY");
    private static final String MOBILE_APP_DB_QUERY = System.getenv("MOBILE_APP_DB_QUERY");
    DatabricksRepository dbRepo = new DatabricksRepository();

    /**
     * gets list of records from databricks
     *
     * @param logger to log errors/info
     * @return list of DigitalSurveyData since yesterday or date specified in config
     */
    public List<DigitalSurveyData> sourceDigitalSurveyDataList(Logger logger) {
        logger.info("DataBricksService : Getting Records from DB");
        final List<DigitalSurveyData> bankSourceList = dbRepo.getBankRecords(BANK_DB_QUERY, logger);
        final List<DigitalSurveyData> mobileAppSourceList = dbRepo.getMobileAppRecords(MOBILE_APP_DB_QUERY, logger);
        return mergeRecords(bankSourceList, mobileAppSourceList, logger);
    }

    private List<DigitalSurveyData> mergeRecords(List<DigitalSurveyData> bankSourceList, List<DigitalSurveyData> mobileAppSourceList, Logger logger) {
        final List<DigitalSurveyData> digitalSurveyDataList = new ArrayList<>();
        if (Objects.nonNull(bankSourceList) && !bankSourceList.isEmpty()) {
            logger.info(format("Bank source count: %s", bankSourceList.size()));
            digitalSurveyDataList.addAll(bankSourceList);
        }

        if (Objects.nonNull(mobileAppSourceList) && !mobileAppSourceList.isEmpty()) {
            logger.info(format("Mobile App source count: %s", mobileAppSourceList.size()));
            digitalSurveyDataList.addAll(mobileAppSourceList);
        }

        logger.info("Merged both bank and mobile app records");
        logger.info(format("Final records count: %s", digitalSurveyDataList.size()));
        return digitalSurveyDataList;
    }

}
