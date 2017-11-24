package com.cwg.egaming.service.dto.retrofit.service;

import com.cwg.egaming.service.dto.retrofit.client.InterSwitchGetTranStatusResponse;
import com.cwg.egaming.service.dto.retrofit.client.InterswitchClient;
import com.cwg.egaming.service.dto.retrofit.client.util.ClientGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import retrofit2.Call;
import retrofit2.Response;

import java.io.IOException;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 11/24/17
 */
@Component
public class InterswitchService {

    private static Logger LOGGER = LoggerFactory.getLogger(InterswitchService.class);

    public static String ERROR_NO_RESPONSE = "99999999999999999999999";

    @Value("${interswitch.get.transaction.status.base.url}")
    private String baseUrl;

    @Value("${interswitch.get.transaction.status.api.url}")
    private String getTransactionUrl;

    public InterSwitchGetTranStatusResponse getInterswitchTranStatus(String productId,
                                                                     String transactionReference,
                                                                     String amount, String hash){

        InterswitchClient client = ClientGenerator.createService(InterswitchClient.class, baseUrl);

        Call<InterSwitchGetTranStatusResponse> transactionStatusCall =
                client.getTransactionStatus(getTransactionUrl,productId, transactionReference, amount, hash);

        LOGGER.debug("finished transaction status api call");

        try{
            Response<InterSwitchGetTranStatusResponse> response = transactionStatusCall.execute();

            if(response != null){

                if(response.isSuccessful()){

                    LOGGER.debug("{} ", response.message());
                    LOGGER.debug("returned response {}" , response.body());

                    return response.body();
                }else{
                    LOGGER.error("response not sucesssful");
                    LOGGER.error("error message {} " , response.message());
                }
            }

        }catch (IOException e){

            LOGGER.error(e.getMessage());
        }

        InterSwitchGetTranStatusResponse response = new InterSwitchGetTranStatusResponse();

        response.setResponseCode(ERROR_NO_RESPONSE);
        response.setResponseDescription("No Response from Server.");
        return response;
    }
}