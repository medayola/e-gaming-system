package com.app.base.notification.server.dto;


import com.app.base.notification.server.service.sms.provider.DeliverSmsStrategy;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.Valid;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 20, 2016  1:55 AM
 * -------------------------------------------------------------
 */
@Data
@Builder
@AllArgsConstructor
public class GenericSmsDto implements Serializable {

	private static final long serialVersionUID = -1200152219607474061L;


	private String messageId; //this is the sender-id for the sms

	@Valid
	@NotEmpty(message = "notEmpty.genericSmsDto.messageRecipientNo")
	private List<String> messageRecipientNo;

	@NotEmpty
	@Size(min = 10, max = 160, message = "error.genericSmsDto.message.size")
	private String message;

	@NotEmpty
	private String countryId;


	@JsonIgnore
	private DeliverSmsStrategy deliverSmsStrategy;

	private Object extraObject;

	public GenericSmsDto() {
	}

	public boolean sendMessage(DeliverSmsStrategy smsStrategy) {
		this.deliverSmsStrategy = smsStrategy;
		return deliverSmsStrategy.sendSms(this);
	}
}
