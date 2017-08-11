package com.cwg.egaming.web.config.provider;

import com.cwg.egaming.domain.util.AppConstant;
import org.ocpsoft.rewrite.annotation.RewriteConfiguration;
import org.ocpsoft.rewrite.config.Configuration;
import org.ocpsoft.rewrite.config.ConfigurationBuilder;
import org.ocpsoft.rewrite.config.Direction;
import org.ocpsoft.rewrite.config.Invoke;
import org.ocpsoft.rewrite.el.El;
import org.ocpsoft.rewrite.servlet.config.*;
import org.ocpsoft.rewrite.servlet.config.rule.Join;

import javax.servlet.ServletContext;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: July 7/27/2016 12:38 PM
 */

@RewriteConfiguration
public class FacesContextRewriteConfigurationProvider extends HttpConfigurationProvider {

    @Override
    public Configuration getConfiguration(ServletContext context) {
        System.err.println("================ FacesContextRewriteConfigurationProvider Started ===========");
        return ConfigurationBuilder.begin()
                .addRule()
                .when(Response.isCommitted().and(Direction.isInbound()))
                .perform(Lifecycle.abort())
                .addRule(Join.path("/").to(AppConstant.APP_INDEX_PAGE))
                .addRule(Join.path("/{path}").to(AppConstant.APP_SINGLE_PATH_PAGE))
                .addRule(Join.path("/account/{path}").to(AppConstant.PUBLIC_SINGLE_PATH_PAGE))
                .addRule(Join.path("/ss/{path}").to(AppConstant.PUBLIC_SINGLE_PATH_PAGE))
                .addRule(Join.path("/pay/{path}").to(AppConstant.PUBLIC_SINGLE_PATH_PAGE))
                .addRule(Join.path("/app/{entity}/{page}").to(AppConstant.APP_ENTITY_PARAM_PAGE))
                .addRule(Join.path("/app/{entity}/{path}/{page}").to(AppConstant.APP_MULTIPLE_ENTITY_PARAM_PAGE))
                .addRule(Join.path("/app/{entity}/{page}/{id}").to(AppConstant.APP_ENTITY_PARAM_PAGE))
                .addRule(Join.path("/app/{entity}/{path}/{page}/{id}").to(AppConstant.APP_MULTIPLE_ENTITY_PARAM_PAGE))
                // Create a dynamic logout URL via EL
                .addRule()
                .when(Direction.isInbound().and(Path.matches("/logout")))
                .perform(Invoke.binding(El.retrievalMethod("#{session.invalidate}"))
                        .and(Redirect.temporary(context.getContextPath() + "/")));
    }

    @Override
    public int priority() {
        return 10;
    }
}
