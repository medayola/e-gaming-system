package com.cwg.egaming.service.custom.rs;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 11/2/17
 */

public abstract class ApiBase {

    protected static final String BASE_PATH = "/api/v1/egms";

    protected static final String UPDATE_PAYMENT_REFERENCE = "/payment/update";
    protected static final String PEFORM_OUTSTANDING_SETTLEMENT = "/payment/settlement";

    protected static final String EMPTY_MESSAGE_CODE = "1000";
    protected static final String EMPTY_MESSAGE = "The supplied %s is empty";

}
