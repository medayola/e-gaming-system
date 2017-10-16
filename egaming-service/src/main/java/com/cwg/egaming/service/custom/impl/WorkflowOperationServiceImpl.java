package com.cwg.egaming.service.custom.impl;

import com.cwg.egaming.domain.WorkflowType;
import com.cwg.egaming.domain.dto.WorkflowTypeDto;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.custom.WorkflowOperationService;
import com.cwg.egaming.service.gen.DocumentCycleService;
import com.cwg.egaming.service.gen.PolicyTypeService;
import com.cwg.egaming.service.gen.WorkflowTypeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 5/26/17
 */
@Service
public class WorkflowOperationServiceImpl implements WorkflowOperationService {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(WorkflowOperationServiceImpl.class);

    @Autowired private PolicyTypeService policyTypeService;
    @Autowired private WorkflowTypeService workflowTypeService;
    @Autowired private DocumentCycleService documentCycleService;


    @Override
    public Optional<List<WorkflowTypeDto>> getAllWorkFlowType() {
        List<WorkflowType> workflowTypeList = workflowTypeService.findAll();

        if(workflowTypeList.isEmpty())
            return Optional.empty();

        // CONVERT ENTITIES To DTO
        List<WorkflowTypeDto> workflowTypes =
                (List<WorkflowTypeDto>) workflowTypeService.entities2DTOs(workflowTypeList);

        return Optional.of(workflowTypes);
    }

    @Override
    public Optional<List<WorkflowTypeDto>> getAllWorkFlowTypeById(String Id) {
        /*List<PolicyType> workflowTypeList = workflowTypeService.findByID(Id);

        return (!workflowTypeList.isEmpty())?Optional.of
                ((List<WorkflowTypeDto>) workflowTypeService.entities2DTOs(workflowTypeList)):Optional.empty();*/
        return Optional.empty();
    }

    @Override
    public Optional<WorkflowTypeDto> createWorkFlowType(Optional<WorkflowTypeDto> workflowTypeDto, CurrentAppUserDto currentAppUserDto) throws Exception {
        return null;
    }

    @Override
    public Optional<WorkflowTypeDto> editWorkFlowType(Optional<WorkflowTypeDto> workflowTypeDto, CurrentAppUserDto currentAppUserDto) throws Exception {
        return null;
    }

}
