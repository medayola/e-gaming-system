package com.app.base.notification.server.service.util;/*
package com.app.base.notification.server.service.util;

import com.cwg.billsnpay.dto.service.BillerConsumerUserAccountDto;
import com.cwg.billsnpay.service.main.XBillerService;
import com.cwg.billsnpay.service.main.XUserService;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.apache.camel.Body;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.inject.Inject;
import java.util.ArrayList;

*/
/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 12 15,2016 12:54 PM
 *//*


@Service
public class UtilityBilerCreator {

    private static final Logger LOGGER = LoggerFactory.getLogger(UtilityBilerCreator.class);

    @Inject
    private XBillerService xBillerService;
    @Inject
    private XUserService xUserService;

    @Inject
    private Gson gson;

    public void createNewBiller(@Body String fileContents){

        LOGGER.debug("this is the contents of the file : {} ",  fileContents);

        try{

            ArrayList<BillerConsumerUserAccountDto> billersTobeCreated
                    = gson.fromJson(fileContents,
                    new TypeToken<ArrayList<BillerConsumerUserAccountDto>>(){}.getType());

            for(BillerConsumerUserAccountDto billerConsumerUserAccountDto : billersTobeCreated){

                xBillerService.createBiller(billerConsumerUserAccountDto,
                                 xUserService.getSystemAsCurrentLoggedInUser() );
            }

        }catch (Exception e){

            LOGGER.error("invalid gson");
            LOGGER.error(e.getMessage());
        }

    }



}
*/
