package com.cwg.egaming.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import javax.faces.model.SelectItem;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 6/27/17
 */
@Data
@Builder
@AllArgsConstructor
public class FormControl implements Serializable {

    private static final long serialVersionUID = -1L;

    private String label;
    private String hints;
    private String fieldType;
    private Object value;
    private Date dateValue;
    private boolean required;
    private long minLength;
    private long maxLength;
    private String itemList;
    private List<String> strItemList;
    private List<SelectItem> selectItemList;
    private List<SelectItem> radioSelectItemList;

    public FormControl() {
    }

    @Override
    public String toString() {
        return "FormControl{" +
                "label='" + label + '\'' +
                ", fieldType='" + fieldType + '\'' +
                ", value=" + value +
                ", required=" + required +
                ", selectItemList=" + selectItemList +
                '}';
    }
}
