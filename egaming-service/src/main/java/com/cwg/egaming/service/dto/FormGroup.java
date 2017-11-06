package com.cwg.egaming.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.primefaces.extensions.model.dynaform.DynaFormModel;

import java.io.Serializable;
import java.util.List;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 7/4/17
 */
@Data
@Builder
@AllArgsConstructor
public class FormGroup implements Serializable {

    private static final long serialVersionUID = -1L;

    private String groupId;
    private String headerTitle;
    private List<FormControl> formControls;
    private transient DynaFormModel model;

    @Override
    public String toString() {
        return "FormGroup{" +
                "groupId='" + groupId + '\'' +
                ", headerTitle='" + headerTitle + '\'' +
                ", formControls=" + formControls +
                '}';
    }

    public FormGroup() {
    }

}
