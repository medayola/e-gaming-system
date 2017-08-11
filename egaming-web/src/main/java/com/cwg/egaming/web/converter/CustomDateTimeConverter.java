package com.cwg.egaming.web.converter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.DateTimeConverter;
import java.sql.Date;
import java.time.*;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 7/19/17
 */

@Component
public class CustomDateTimeConverter extends DateTimeConverter {

    private static final Logger LOGGER = LoggerFactory.getLogger(CustomDateTimeConverter.class);

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        return super.getAsObject(context, component, value);
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        // Get the value as LocalDate
        return super.getAsString(context, component,
                Date.from(LocalTime.now()
                        .atDate(convertToLocalDate(value))
                        .atZone(ZoneId.systemDefault())
                        .toInstant()));
    }

    /**
     * Provide support for JAVA 8 DateTime API
     * @supported: LocalDate, LocalDateTime, ZonedDateTime, returns current date if unsupported
     * @param value
     * @return
     */
    private LocalDate convertToLocalDate(Object value) {
        if(value == null) return ZonedDateTime.now().toLocalDate();
        else if(value instanceof LocalDate) return (LocalDate) value;
        else if(value instanceof ZonedDateTime) return ((ZonedDateTime)value).toLocalDate();
        else if(value instanceof LocalDateTime) return ((LocalDateTime)value).toLocalDate();
        else return ZonedDateTime.now().toLocalDate();

    }

}
