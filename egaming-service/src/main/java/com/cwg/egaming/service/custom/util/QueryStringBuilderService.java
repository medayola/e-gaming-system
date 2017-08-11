package com.cwg.egaming.service.custom.util;

import java.util.Map;

/**
* @author : Josiah Adetayo
* @email : josiah.adetayo@cwg-plc.com, j.adetayo@bcs.org.uk
* @created : May 3, 2016 9:32:09 AM
*
*/
public interface QueryStringBuilderService {
    /**
     * Returns formed query string
     *
     * @param params
     * @return
     */
    String buildQueryString(final Map<String, Object> params);
}
