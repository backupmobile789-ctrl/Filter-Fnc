package com.optum.ocep.oh.trigger;

import com.microsoft.azure.functions.BrokerAuthenticationMode;
import com.microsoft.azure.functions.BrokerProtocol;
import com.microsoft.azure.functions.ExecutionContext;
import com.microsoft.azure.functions.OutputBinding;
import com.microsoft.azure.functions.annotation.FunctionName;
import com.microsoft.azure.functions.annotation.KafkaOutput;
import com.microsoft.azure.functions.annotation.TimerTrigger;
import com.optum.ocep.common.kafka.KafkaEntity;
import com.optum.ocep.oh.service.TriggerService;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import static java.lang.String.format;

public class TriggerFunction {

    TriggerService triggerService = new TriggerService();

    /**
     * azure trigger function for processing digital survey data
     *
     * @param timerInfo         timer trigger info
     * @param digitalSurveyJson kafka output binding
     * @param context           function execution context
     */
    @FunctionName("fnDigitalSurveyDataProcessor")
    public void run(
            @TimerTrigger(name = "FlatToJsonTimerInfo", schedule = "%flatToJson_schedule_timer%")
            String timerInfo,
            @KafkaOutput(
                    name = "DigitalSurveyKafkaOutput",
                    topic = "%digitalsurvey_enrich_topic%",
                    brokerList = "%bootstrapServer%",
                    authenticationMode = BrokerAuthenticationMode.PLAIN,
                    protocol = BrokerProtocol.SSL,
                    sslCaLocation = "%OcepCertLocation%" + "{sslCa}",
                    sslCertificateLocation = "%OcepCertLocation%" + "{sslCertificate}",
                    sslKeyLocation = "%OcepCertLocation%" + "{sslKey}",
                    sslKeyPassword = "%sslKeyPassword%",
                    dataType = "string")
            OutputBinding<List<KafkaEntity>> digitalSurveyJson,
            final ExecutionContext context) {
        final Logger logger = context.getLogger();
        try {
            logger.info(format(
                    "%s: Digital Survey Data Processor trigger about to start",
                    context.getFunctionName()));

            triggerService.processRecords(context, digitalSurveyJson);

            logger.info(format(
                    "%s: Digital Survey Data Processor triggered, data processing completed.",
                    context.getFunctionName()));

        } catch (Exception e) {
            logger.severe(format(
                    "%s: Digital Survey Data Processing failed with exception: %s",
                    context.getFunctionName(), e.getMessage()));
        }
    }
}
