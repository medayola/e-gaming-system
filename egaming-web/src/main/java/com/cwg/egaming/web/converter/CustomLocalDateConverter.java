package com.cwg.egaming.web.converter;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 7/19/17
 */
/*
@Converter(autoApply = true)
public class CustomLocalDateConverter implements AttributeConverter<LocalDate, Date>{

    @Override
    public Date convertToDatabaseColumn(LocalDate entityDateValue) {
        Instant instant = LocalTime.now()
                .atDate(entityDateValue)
                .atZone(ZoneId.systemDefault())
                .toInstant();
        return Date.from(instant);
    }

    @Override
    public LocalDate convertToEntityAttribute(Date dbData) {
        Instant instant = Instant.ofEpochMilli(dbData.getTime());
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault()).toLocalDate();
    }
}
*/
