package com.app.base.notification.server.route.processor.sms;

import com.app.base.notification.server.dto.GenericSmsDto;
import com.app.base.notification.server.service.sms.provider.DeliverSmsBySmsLive247StrategyImpl;
import org.apache.camel.Body;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.inject.Inject;

/**
 * @author .: Clement Nosariemen Ojo
 * @email ..: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @created : Jun 30, 2015 11:58 AM
 */
@Component
public class SmsProcessor {

	private static final Logger LOGGER = LoggerFactory.getLogger(SmsProcessor.class);

	@Inject
	private DeliverSmsBySmsLive247StrategyImpl deliverSmsBySmsLive247Strategy;

//    @Autowired
//    private DeliverSmsByTwilioStrategyImpl deliverSmsByTwilioStrategy;

	/*@Inject
	private AppCountryService countryService;
*/

	/**
	 * This is used inside the sms route builder
	 *
	 * @param genericSmsDto
	 */
	public void processSms(@Body GenericSmsDto genericSmsDto) {
		//use the countryId to get the email sender

//        Map<String, DeliverSmsStrategy> strategyContext = new HashMap<String, DeliverSmsStrategy>();


//		final Optional<AppCountry> appCountry = countryService.findByID(AppConstant.CountryConstant.NIGERIA);

//        if(country == null){
//            LOGGER.info(" DEFAULT -- about sending sms using twilio as country == null");
//            genericSmsDto.sendMessage(deliverSmsByTwilioStrategy);
//            LOGGER.info("finished sending sms using twilio as country == null");
//            return;
//        }

		/**
		 * When introducing a new sms provider for a country,
		 * just add another case block
		 */
		/*switch (appCountry.get().getSmsProvider()) {

			case MessagingConstant.SmsProviders.SMSLIVE247_SMS_PROVIDER:
				LOGGER.info("about sending sms using sms - live");
				genericSmsDto.sendMessage(deliverSmsBySmsLive247Strategy);
				LOGGER.info("finished sending sms using sms - live");
				break;
			case MessagingConstant.SmsProviders.KUDI_SMS_PROVIDER:
				LOGGER.info("about sending sms using kudi-sms");
				genericSmsDto.sendMessage(deliverSmsBySmsLive247Strategy);
				LOGGER.info("finished sending sms using kudi-sms");
				break;
//            case MessagingConstant.SmsProviders.TWILIO_SMS_PROVIDER:
//                LOGGER.info("about sending sms using twilio ");
//                genericSmsDto.sendMessage(deliverSmsByTwilioStrategy);
//                LOGGER.info("finished sending sms using twilio ");
//                break;
//            default:
//                LOGGER.info(" DEFAULT -- about sending sms using twilio ");
//                genericSmsDto.sendMessage(deliverSmsByTwilioStrategy);
//                LOGGER.info("finished sending sms using twilio ");
		}*/


				LOGGER.info("about sending sms using sms - live");
				genericSmsDto.sendMessage(deliverSmsBySmsLive247Strategy);
				LOGGER.info("finished sending sms using sms - live");


	}


}
