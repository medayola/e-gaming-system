package com.app.base.notification.server.service.sms.provider;


import com.app.base.notification.server.dto.GenericSmsDto;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 20, 2016  1:55 AM
 * -------------------------------------------------------------
 */
public interface DeliverSmsStrategy {

	/**
	 * Various Sms providers can override this method to the ways specific to them
	 *
	 * @param genericSmsDto
	 * @return
	 */
	boolean sendSms(GenericSmsDto genericSmsDto);
}
