package com.cwg.egaming.service.util;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * @author    : Clement Nosariemen Ojo 
 * @email     : clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @created on: May 21, 2015 1:53:47 PM
 */
@Data
@Builder
@AllArgsConstructor
public class WebServiceResponse implements Serializable{


    private static final long serialVersionUID = -903526010971615580L;

    private int responseCode = -1;
    private String responseMessage;
    private Map<Object, Object> extraAttributesMap;


}
