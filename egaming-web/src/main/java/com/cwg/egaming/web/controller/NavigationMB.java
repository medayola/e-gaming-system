package com.cwg.egaming.web.controller;


import com.cwg.egaming.web.util.BaseBackingBean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.io.Serializable;


/**
 *	BillController by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
@Component
@Scope("view")
public class NavigationMB extends BaseBackingBean implements Serializable {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(NavigationMB.class);


    /************************************************
    * Programmatic Page Flow Implementation
    * @param pageType
    ************************************************/
    public void redirectToPage( final String pageType ){
        redirect(APP_BASE + pageType);
    }
    public void redirectToHome( final String pageType ){
        redirect(pageType);
    }





}