package com.cwg.egaming.service.custom.impl;

import com.cwg.egaming.domain.Workflow;
import com.cwg.egaming.domain.WorkflowActions;
import com.cwg.egaming.domain.WorkflowType;
import com.cwg.egaming.domain.dto.WorkflowDto;
import com.cwg.egaming.domain.dto.WorkflowTypeDto;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.custom.WorkflowOperationService;
import com.cwg.egaming.service.gen.PolicyTypeService;
import com.cwg.egaming.service.gen.WorkflowActionsService;
import com.cwg.egaming.service.gen.WorkflowService;
import com.cwg.egaming.service.gen.WorkflowTypeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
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
    @Autowired private WorkflowService workflowService;
    @Autowired private WorkflowActionsService workflowActionsService;

    private int stepValue;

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
    public Optional<List<WorkflowTypeDto>> getWorkFlowTypeByDocumentTypeId(String policyId) {
        if(!Optional.ofNullable(policyId).isPresent()) return Optional.empty();

        List<WorkflowActions> activities
                = workflowActionsService.getRepository().findByWorkflow_PolicyType_IdOrderByStepValue(policyId);

        if(activities.isEmpty()) return Optional.empty();

        //Build the WorkflowType from the Activities
        List<WorkflowType> workflowTypeList = new ArrayList<>();
        activities.forEach(activity -> workflowTypeList.add(activity.getWorkflowType()) );
        return (!workflowTypeList.isEmpty())?
            Optional.of((List<WorkflowTypeDto>)workflowTypeService.entities2DTOs(workflowTypeList)):Optional.empty();
    }

    @Override
    public Optional<WorkflowTypeDto> createWorkFlowType(Optional<WorkflowTypeDto> workflowTypeDto, CurrentAppUserDto currentAppUserDto) throws Exception {
        return null;
    }

    @Override
    public Optional<WorkflowTypeDto> editWorkFlowType(Optional<WorkflowTypeDto> workflowTypeDto,
                                                      CurrentAppUserDto currentAppUserDto) throws Exception {
        return null;
    }

    @Override
    public Optional<WorkflowDto> getWorkFlowByDocumentTypeId(String policyId) {
        if(!Optional.ofNullable(policyId).isPresent()) return Optional.empty();

        Workflow workflow = workflowService.getRepository().findByPolicyType_Id(policyId);

        return (Optional.ofNullable(workflow).isPresent())?
                Optional.of(workflowService.entity2DTO(workflow)):Optional.empty();
    }

    @Override
    public Optional<WorkflowDto> createWorkFlow(Optional<WorkflowDto> workflowDto,
                                                Optional<List<WorkflowTypeDto>> workflowTypeDtos,
                                                CurrentAppUserDto currentAppUserDto) throws Exception {
        if(!workflowDto.isPresent() || !workflowTypeDtos.isPresent() || workflowTypeDtos.get().isEmpty())
            return Optional.empty();

        Workflow workflow = Workflow.builder()
                .name(workflowDto.get().getName())
                .policyType(policyTypeService.findByID(workflowDto.get().getPolicyTypeId()))
                .build();

        try {
            LOGGER.info("*** About Saving New Workflow Details ***");
            workflow = workflowService.saveNew(workflow, currentAppUserDto);
            LOGGER.info("*** Finished Saving New Workflow Details ***");

            Optional<WorkflowActions> workflowActions
                    = createWorkflowActions(Optional.ofNullable(workflow), workflowTypeDtos, currentAppUserDto);

            return Optional.of(workflowService.entity2DTO(workflow));

        } catch (Exception e) {
            e.printStackTrace();
            return Optional.empty();
        }
        //return null;
    }

    @Override
    public Optional<WorkflowDto> modifyWorkFlow(Optional<WorkflowDto> workflowDto,
                                                Optional<List<WorkflowTypeDto>> workflowTypeDtos,
                                                CurrentAppUserDto currentAppUserDto) throws Exception {
        if(!workflowDto.isPresent() || !workflowTypeDtos.isPresent() || workflowTypeDtos.get().isEmpty())
            return Optional.empty();

        Workflow updatedWorkflow = workflowService.dto2Entity(workflowDto.get());
        updatedWorkflow.setName(workflowDto.get().getName());

        try {
            LOGGER.info("*** About Updating Workflow Details ***");
            updatedWorkflow = workflowService.saveUpdate(updatedWorkflow, currentAppUserDto);
            LOGGER.info("*** Finished Updating Workflow Details ***");

            Optional<WorkflowActions> workflowActions
                    = updateWorkflowActions(Optional.ofNullable(updatedWorkflow), workflowTypeDtos, currentAppUserDto);

            return Optional.of(workflowService.entity2DTO(updatedWorkflow));

        } catch (Exception e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    private Optional<WorkflowActions> createWorkflowActions(Optional<Workflow> workflow,
                                                            Optional<List<WorkflowTypeDto>> workflowTypeDtos,
                                                            CurrentAppUserDto currentAppUserDto) {
        if(!workflow.isPresent()) return Optional.empty();

        // Reset step value
        stepValue = 0;
        List<WorkflowActions> workflowActionsList = new ArrayList<>();

        workflowTypeDtos.get().forEach(wrkType -> {
            LOGGER.info("{}. {}", ++stepValue, wrkType.getName());
            workflowActionsList.add(WorkflowActions.builder()
                    .label(wrkType.getLabel())
                    .stepValue((long)stepValue)
                    .workflow(workflow.get())
                    .workflowType(workflowTypeService.dto2Entity(wrkType))
                    .build());
        });

        try {
            LOGGER.info("**** Saving a total of {} Workflow Actions ****", workflowActionsList.size());
            List<WorkflowActions> workflowActions = workflowActionsService.saveNew(workflowActionsList, currentAppUserDto);
            LOGGER.info("**** Finished Saving Workflow Actions ****");
            if(workflowActions != null && !workflowActions.isEmpty()) return Optional.of(workflowActions.get(0));
            return Optional.empty();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return Optional.empty();
    }

    private Optional<WorkflowActions> updateWorkflowActions(Optional<Workflow> updatedWorkflow,
                                                            Optional<List<WorkflowTypeDto>> workflowTypeDtos,
                                                            CurrentAppUserDto currentAppUserDto) {
        if(!updatedWorkflow.isPresent()) return Optional.empty();

        // Fetch the existing workflow actions
        List<WorkflowActions> toBeDeletedWorkflowActions
                = workflowActionsService.getRepository().findByWorkflow_Id(updatedWorkflow.get().getId());

        // Delete existing Workflow Actions
        workflowActionsService.delete(toBeDeletedWorkflowActions);

        // Reset step value
        stepValue = 0;
        List<WorkflowActions> workflowActionsList = new ArrayList<>();

        workflowTypeDtos.get().forEach(wrkType -> {
            workflowActionsList.add(WorkflowActions.builder()
                    .label(wrkType.getLabel())
                    .stepValue((long)++stepValue)
                    .workflow(updatedWorkflow.get())
                    .workflowType(workflowTypeService.dto2Entity(wrkType))
                    .build());
        });

        try {
            LOGGER.info("**** Updating Workflow Activity with a Total of {} ****", workflowActionsList.size());
            List<WorkflowActions> workflowActions = workflowActionsService.saveNew(workflowActionsList, currentAppUserDto);
            LOGGER.info("**** Finished Updating Workflow Actions ****");
            if(workflowActions != null && !workflowActions.isEmpty()) return Optional.of(workflowActions.get(0));
            return Optional.empty();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return Optional.empty();
    }

}
