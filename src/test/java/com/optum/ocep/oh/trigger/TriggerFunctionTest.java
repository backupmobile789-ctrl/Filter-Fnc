package com.optum.ocep.oh.trigger;

import com.microsoft.azure.functions.ExecutionContext;
import com.microsoft.azure.functions.OutputBinding;
import com.optum.ocep.common.kafka.KafkaEntity;
import com.optum.ocep.oh.service.TriggerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.logging.Logger;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TriggerFunctionTest {

    @InjectMocks
    TriggerFunction triggerFunction;

    @Mock
    ExecutionContext context;

    @Mock
    TriggerService triggerService;

    @Mock
    OutputBinding<List<KafkaEntity>> digitalSurveyJson;

    @Mock
    Logger logger;

    @BeforeEach
    void setUp() {
        when(context.getLogger()).thenReturn(logger);
    }

    @ParameterizedTest
    @ValueSource(strings = {"TimerInfo", "", " ", "null"})
    void run() {
        triggerFunction.run("TimerInfo", digitalSurveyJson, context);
        verify(triggerService, times(1)).processRecords(any(ExecutionContext.class), any());
    }

    @Test
    void runExceptionFlow() {
        doThrow(new RuntimeException("Mocked exception"))
                .when(triggerService)
                .processRecords(any(ExecutionContext.class), any());
        triggerFunction.run("TimerInfo", digitalSurveyJson, context);
        verify(triggerService, times(1)).processRecords(any(ExecutionContext.class), any());
    }

    @Test
    void runWithNullTimerInfo() {
        triggerFunction.run(null, digitalSurveyJson, context);
        verify(triggerService, times(1)).processRecords(any(ExecutionContext.class), any());
    }

    @Test
    void runWithNullOutputBinding() {
        triggerFunction.run("TimerInfo", null, context);
        verify(triggerService, times(1)).processRecords(any(ExecutionContext.class), isNull());
    }

}
