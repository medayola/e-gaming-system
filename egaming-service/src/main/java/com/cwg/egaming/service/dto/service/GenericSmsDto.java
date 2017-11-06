package com.cwg.egaming.service.dto.service;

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
 * @date ::: December 03, 2016  8:58 PM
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

	private Object extraObject;

	public GenericSmsDto() {
	}

}
