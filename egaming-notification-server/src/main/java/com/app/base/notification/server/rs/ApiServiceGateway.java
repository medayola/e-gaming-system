package com.app.base.notification.server.rs;

import com.app.base.notification.server.dto.GenericSmsDto;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 20, 2016  1:55 AM
 * -------------------------------------------------------------
 */
public interface ApiServiceGateway {

	@RequestMapping(method = RequestMethod.POST, value = ApiBaseController.SEND_GENERIC_SMS_ENDPOINT)
	@ResponseStatus(HttpStatus.OK)
	boolean sendGenericSmsAlert(final GenericSmsDto genericSmsDto) throws InterruptedException;
}
