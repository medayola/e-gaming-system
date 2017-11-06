package com.cwg.egaming.service.custom.impl.util;

import com.cwg.egaming.service.custom.util.QueryStringBuilderService;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;

/**
* @author : Josiah Adetayo
* @email : josiah.adetayo@cwg-plc.com, j.adetayo@bcs.org.uk
* @created : May 3, 2016 9:32:09 AM
*/

@Service
public class QueryStringBuilderImpl implements QueryStringBuilderService {

	@Override
	public String buildQueryString(Map<String, Object> params) {
		StringBuilder paramString = new StringBuilder("?");
		
        Set<String> keys = params.keySet();
        int totalKeys = keys.size();
        
        for(String key : keys) {
            // Build the name=value pair
            paramString.append(key)
                    .append("=")
                    .append(params.get(key));
            // Decrement total keys by one
            --totalKeys;
            // Add the & if not the last name=value pair
            paramString.append((totalKeys != 0)?"&":"");
            
        }
        
		return paramString.toString();
	}

}
