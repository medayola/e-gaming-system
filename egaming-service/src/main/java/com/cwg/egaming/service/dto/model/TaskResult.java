package com.cwg.egaming.service.dto.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 2/3/18
 */

@Data
@Builder
@AllArgsConstructor
public class TaskResult implements Serializable {

    private String taskName;
    private boolean nextUserFormRequired;

    public TaskResult() {
    }

    @Override
    public String toString() {
        return "TaskResult{" +
                "taskName='" + taskName + '\'' +
                ", nextUserFormRequired=" + nextUserFormRequired +
                '}';
    }
}
