package com.cwg.egaming.service.custom.rs;

import com.cwg.egaming.service.dto.api.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import javax.ws.rs.Consumes;
import javax.ws.rs.Produces;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 11/2/17
 */

@RestController
@Produces(MediaType.APPLICATION_JSON_VALUE)
@Consumes(MediaType.APPLICATION_JSON_VALUE)
@RequestMapping(ApiBase.BASE_PATH)
public class PaymentCallbackAPI extends ApiBase {

    private static final Logger LOGGER = LoggerFactory.getLogger(PaymentCallbackAPI.class);

    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(value = ApiBase.UPDATE_PAYMENT_REFERENCE)
    public ResponseEntity<ApiResponse> processAndUpdatePaymentReference(@RequestBody String body) {
        LOGGER.error("Hurray We got here!!!");

        return new ResponseEntity<>(ApiResponse.builder().build(), HttpStatus.OK);
    }
}
