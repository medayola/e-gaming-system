package com.cwg.egaming.service.dto.retrofit.client;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 11/24/17
 */

public interface InterswitchClient {

    String GET_TRAN_STATUS = "{url}/api/v1/gettransaction.json";

    @GET(GET_TRAN_STATUS)
    Call<InterSwitchGetTranStatusResponse> getTransactionStatus(@Path("url") String getTransactionStatusUrl,
                                                                       @Query("productid") String productId,
                                                                       @Query("transactionreference") String transactionReference,
                                                                       @Query("amount") String amount,
                                                                       @Header("hash") String hash);

}
