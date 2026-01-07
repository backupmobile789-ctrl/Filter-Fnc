package com.optum.ocep.oh.service;

import com.optum.ocep.common.ohdc.ofsdigitalsurvey.BankSourceData;
import com.optum.ocep.common.ohdc.ofsdigitalsurvey.MobileAppSourceData;

import static com.optum.ocep.common.filter.ValidationService.isRequiredField;

public class SourceValidationService {

    public boolean isValidSourceData(BankSourceData sourceData)
            throws NullPointerException {
        return isRequiredField(sourceData.getEntityId());
    }

    public boolean isValidSourceData(MobileAppSourceData sourceData)
            throws NullPointerException {
        return isRequiredField(sourceData.getEntityId());
    }

}
