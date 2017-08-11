package com.app.base.notification.server.dto;


import com.cwg.egaming.domain.util.AppConstant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.Valid;
import java.io.Serializable;
import java.util.List;

/**
 * @author .: Clement Nosariemen Ojo
 * @email ..: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @created : Jul 08, 2015 3:48 PM
 */
@Data
@Builder
@AllArgsConstructor
public class GenericMailDto implements Serializable {


	private static final long serialVersionUID = 376351040587375728L;

	//    @JsonProperty(value = "MessageId")
	private String messageId;

	@Valid
	@NotEmpty(message = "notEmpty.genericMailDto.emailRecipient")
	private List<String> emailRecipients;

	@NotEmpty
	private String emailBody;

	@NotEmpty
	private String emailSubject;

	private String countryId;

	private Object extraObject;

	private AppConstant.NotificationTemplateType notificationTemplateType;

}
