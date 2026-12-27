package com.nexus.iam.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

@Data
@Component
@PropertySource("classpath:application-urls.properties")
public class PmsWebConstants {

    @Value("${pms.mock-payments.url}")
    private String pmsMockPayments;

    @Value("${pms.mock-payments.initiate.url}")
    private String pmsMockPaymentsInitiate;

    @Value("${pms.mock-payments.by-id.url}")
    private String pmsMockPaymentsById;

    @Value("${pms.mock-payments.by-id.receipt.url}")
    private String pmsMockPaymentsByIdReceipt;

    @Value("${pms.suite-payments.url}")
    private String pmsSuitePayments;

    @Value("${pms.suite-payments.intents.url}")
    private String pmsSuitePaymentsIntents;

    @Value("${pms.suite-payments.intents.by-ref.url}")
    private String pmsSuitePaymentsIntentsByRef;

    @Value("${pms.suite-payments.intents.pay-by-ref.url}")
    private String pmsSuitePaymentsIntentsPayByRef;

    @Value("${pms.suite-payments.intents.by-ref.cancel.url}")
    private String pmsSuitePaymentsIntentsByRefCancel;
}
