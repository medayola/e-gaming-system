package com.cwg.egaming.web.util;

import javax.faces.context.FacesContext;
import javax.faces.event.PhaseEvent;
import javax.faces.event.PhaseId;
import javax.faces.event.PhaseListener;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: July 7/26/2016 1:10 AM
 */
public class MultiPageMessagesSupport implements PhaseListener {

    private static final long serialVersionUID = 1250469273857785274L;
    private final FacesMessagesUtils messagesUtils = new FacesMessagesUtils();

    /*
	 * Save messages into the session after every phase.
	 */
    @Override
    public void afterPhase(PhaseEvent event) {
        if (!PhaseId.RENDER_RESPONSE.equals(event.getPhaseId())) {
            FacesContext facesContext = event.getFacesContext();
            messagesUtils.saveMessages(facesContext, facesContext
                    .getExternalContext().getSessionMap());
        }
    }

    @Override
    public void beforePhase(PhaseEvent event) {
        FacesContext facesContext = event.getFacesContext();
        messagesUtils.saveMessages(facesContext, facesContext
                .getExternalContext().getSessionMap());

        if (PhaseId.RENDER_RESPONSE.equals(event.getPhaseId())) {
			/*
			 * Check to see if we are "naturally" in the RENDER_RESPONSE phase.
			 * If we have arrived here and the response is already complete,
			 * then the page is not going to show up: don't display messages
			 * yet.
			 */
            if (!facesContext.getResponseComplete()) {
                messagesUtils.restoreMessages(facesContext, facesContext
                        .getExternalContext().getSessionMap());
            }
        }
    }

    @Override
    public PhaseId getPhaseId() {
        return PhaseId.ANY_PHASE;
    }
}
