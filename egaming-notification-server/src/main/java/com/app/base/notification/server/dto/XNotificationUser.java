package com.app.base.notification.server.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 20, 2016  1:55 AM
 * -------------------------------------------------------------
 */
@Data
@Builder
@AllArgsConstructor
 public class XNotificationUser{

	private String email;
	private String langKey;
	private String login;
	private String activationKey;


}