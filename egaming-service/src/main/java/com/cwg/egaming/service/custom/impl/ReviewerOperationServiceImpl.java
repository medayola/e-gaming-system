package com.cwg.egaming.service.custom.impl;

import com.cwg.egaming.domain.*;
import com.cwg.egaming.domain.dto.*;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.domain.util.EncDec;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.custom.*;
import com.cwg.egaming.service.dto.CustomUserDto;
import com.cwg.egaming.service.dto.model.TaskResult;
import com.cwg.egaming.service.dto.service.GenericMailDto;
import com.cwg.egaming.service.exception.ModelAlreadyExistException;
import com.cwg.egaming.service.gen.*;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.time.ZonedDateTime;
import java.util.*;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 6/6/17
 */
@Service
public class ReviewerOperationServiceImpl implements ReviewerOperationService {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(ReviewerOperationServiceImpl.class);

    @Autowired private PreAgentRegService preAgentRegService;
    @Autowired private AgentRegStatusService agentRegStatusService;
    @Autowired private ApplicationFormService applicationFormService;
    @Autowired private ApplicationFormSelectedAgentService formSelectedAgentService;
    @Autowired private CommentService commentService;
    @Autowired private UserOperationService userOperationService;
    @Autowired private DocumentOperationService documentOperationService;
    @Autowired private NotificationService notificationService;
    @Autowired private WorkflowOperationService workflowOperationService;

    @Value("${scheme.name}")
    private String schemeName;

    @Value("${evaluating.office}")
    private String evaluatingOffice;

    @Override
    public Optional<PreAgentRegDto> saveAgentRegistrationReview(PreAgentRegDto preAgentRegDto, int reviewCode,
                                                                String reviewerComment, String filePath,
                                                                CurrentAppUserDto currentAppUserDto) throws Exception {

        if(preAgentRegDto == null || reviewerComment == null)
            return Optional.empty();

        // Obtain the registration status
        Optional<AgentRegStatus> agentRegStatus = getNewAgentRegStatus(preAgentRegDto, reviewCode);

        // Update the Agent registration status
        Optional<PreAgentReg> preAgentReg = updateAgentRegistrationStatus(preAgentRegDto,
                agentRegStatus,
                currentAppUserDto);

        if(preAgentReg.isPresent()) {
            // Build and save the Comment Object
            Optional<Comment> comment = buildAndSaveReviewComment(reviewerComment, preAgentReg.get(), currentAppUserDto);
            if(!comment.isPresent()) return Optional.empty();

            Optional<CustomUserDto> customUserDto = createNewUserAccountForAgent(preAgentReg.get(),
                    comment.get(),
                    agentRegStatus.get().getStatusCode(),
                    currentAppUserDto);

            if(customUserDto.isPresent()){
                List<ApplicationFormSelectedAgent> applicationFormSelectedAgent
                        = formSelectedAgentService.getRepository().findByPreAgentReg(preAgentReg.get());

                ApplicationForm applicationForm = (!applicationFormSelectedAgent.isEmpty())?
                        applicationFormSelectedAgent.get(0).getApplicationForm():
                        null;

                boolean wasUpdated = updateApplicationFormUser(applicationForm, customUserDto, currentAppUserDto);
                LOGGER.info("Was Application Updated with Holder Details {}", wasUpdated);
            }

            deleteUserTemFolder(filePath);
//            if(!customUserDto.isPresent())
//                throw new Exception("The New User Account could not be Created!");

            return Optional.of(preAgentRegService.entity2DTO(preAgentReg.get()));
        }

        return Optional.empty();
    }

    @Override
    public Optional<ApplicationFormDto> saveApplicationFormReview(ApplicationFormDto applicationFormDto,
                                                                  int reviewCode, String reviewerComment,
                                                                  String filePath,
                                                                  CurrentAppUserDto currentAppUserDto) throws Exception {
        if(applicationFormDto == null || reviewerComment == null) return Optional.empty();

        // Obtain the application status
        Optional<AgentRegStatus> agentRegStatus = getApplicantionStatus(applicationFormDto, reviewCode);

        // Invoke the workflow
        Optional<TaskResult> taskResultOptional
                = workflowOperationService.runWorkflow(Optional.of(applicationFormDto), currentAppUserDto);

        if(!taskResultOptional.isPresent()) throw new Exception("The Workflow could not be completed");

        // Update the application status
        Optional<ApplicationForm> applicationForm = updateApplicationStatus(applicationFormDto, agentRegStatus,
                currentAppUserDto);

        if(applicationForm.isPresent()) {
            // Build and save the Comment Object
            Optional<Comment> comment = buildAndSaveReviewComment(reviewerComment, applicationForm.get(), currentAppUserDto);
            deleteUserTemFolder(filePath);
            LOGGER.info("*** New Agent Status {} == Approved Status {}", agentRegStatus.get().getStatusCode(),
                    AppConstant.RegistrationStatus.APPROVE );

            if(applicationForm.get().getApplicationStateId().equals(AppConstant.ActivityType.APPROVE)) {
                sendApplicationApprovedNotice(AppConstant.NotificationTemplateType
                                .APPROVED_POLICY_PAYMENT.name().replace("_"," "),
                        EncDec.INSTANCE.encryptAndEncode(applicationForm.get().getId()),
                        applicationForm.get(),
                        agentRegStatus.get(),
                        AppConstant.NotificationTemplateType.APPROVED_POLICY_PAYMENT);
            }

            return (comment.isPresent())? Optional.of(applicationFormService.entity2DTO(applicationForm.get()))
                    :Optional.empty();
        }

        return Optional.empty();
    }

    @Override
    public Optional<PreAgentRegDto> autoCreateAgent(PreAgentRegDto preAgentRegDto,
                                                    int reviewCode,
                                                    String reviewerComment,
                                                    String filePath,
                                                    CurrentAppUserDto currentAppUserDto) throws Exception {
        if(!Optional.ofNullable(preAgentRegDto).isPresent() || !Optional.ofNullable(reviewerComment).isPresent())
            return Optional.empty();

        // Obtain the registration status
        Optional<AgentRegStatus> agentRegStatus = getNewAgentRegStatus(preAgentRegDto, reviewCode);

        // Update the Agent registration status
        Optional<PreAgentReg> preAgentReg = updateAgentRegistrationStatus(preAgentRegDto,
                agentRegStatus,
                currentAppUserDto);

        if(preAgentReg.isPresent()) {

            Optional<CustomUserDto> customUserDto = createNewUserAccountForAgent(preAgentReg.get(),
                    Comment.builder().comment(reviewerComment).build(),
                    agentRegStatus.get().getStatusCode(),
                    currentAppUserDto);

            deleteUserTemFolder(filePath);
            if(!customUserDto.isPresent())
                throw new Exception("The New User Account has been Created but Notification could not be sent!");

            return Optional.of(preAgentRegService.entity2DTO(preAgentReg.get()));
        }

        return Optional.empty();
    }

    private boolean updateApplicationFormUser(ApplicationForm applicationForm, Optional<CustomUserDto> customUserDto,
                                              CurrentAppUserDto currentAppUserDto) {
        LOGGER.info("*** About Retrieving Associated Application Form Holder ***");
        Optional<DocumentHolder> documentHolder
                = documentOperationService.createOrRetrieveDocumentHolder(customUserDto, currentAppUserDto);
        applicationForm.setDocumentHolder(documentHolder.isPresent()?documentHolder.get():null);

        try {
            LOGGER.info("*** Saving updated application document holder for {} ***", applicationForm.getDocumentTypeName());
            ApplicationForm updatedApplicationForm = applicationFormService.saveUpdate(applicationForm, currentAppUserDto);
            LOGGER.info("*** Finished updating application document holder  for {} ***", applicationForm.getDocumentTypeName());
            return (updatedApplicationForm != null);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }


    private void deleteUserTemFolder(String filePath) {
        if(filePath == null)
            return;

        try {
            FileUtils.deleteDirectory(new File(filePath));
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    /****************************************************************************************************/
    /******************************************* SUPPORTING METHODS *************************************/
    /****************************************************************************************************/

    private Optional<PreAgentReg> updateAgentRegistrationStatus(PreAgentRegDto preAgentRegDto,
                                                                Optional<AgentRegStatus> agentRegStatus,
                                                                CurrentAppUserDto currentAppUserDto) {

        PreAgentReg preAgentReg = preAgentRegService.dto2Entity(preAgentRegDto);
        preAgentReg.setAgentRegStatus(agentRegStatus.get());

        try {
            LOGGER.info("*** Saving updated registration status for {} ***", preAgentReg.getProfileName());
            PreAgentReg updatedPreAgentReg = preAgentRegService.saveUpdate(preAgentReg, currentAppUserDto);
            LOGGER.info("*** Finished updating registration status for {} ***", preAgentReg.getProfileName());
            return (updatedPreAgentReg != null)?Optional.of(updatedPreAgentReg):Optional.empty();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return Optional.empty();
    }

    private Optional<AgentRegStatus> getNewAgentRegStatus(PreAgentRegDto preAgentRegDto, int reviewCode) {

        PreAgentReg preAgentReg = preAgentRegService.dto2Entity(preAgentRegDto);
        AgentRegStatus agentRegStatus = preAgentReg.getAgentRegStatus();

        LOGGER.info("*** Retrieved previous registration status {} ***", agentRegStatus.getName());
        // Compute and get the next Agent Registration Status
        int newReviewStatusCode = agentRegStatus.getStatusCode() + reviewCode;
        Optional<AgentRegStatus> agentRegStatusOptional = agentRegStatusService
                .getRepository().findAgentRegStatusByStatusCodeEquals(newReviewStatusCode);
        LOGGER.info("*** Retrieved new registration status {} ***", agentRegStatusOptional.get());

        return (agentRegStatusOptional.isPresent())?agentRegStatusOptional : Optional.of(agentRegStatus);
    }

    private Optional<AgentRegStatus> getApplicantionStatus(ApplicationFormDto applicationFormDto, int reviewCode) {

        AgentRegStatus agentRegStatus = agentRegStatusService.findByID(applicationFormDto.getApplicationStatusId());

        LOGGER.info("*** Retrieved previous application status {} ***", agentRegStatus.getName());
        // Compute and get the next Agent Application Status
        int newReviewStatusCode = agentRegStatus.getStatusCode() + reviewCode;
        Optional<AgentRegStatus> agentRegStatusOptional = agentRegStatusService
                .getRepository().findAgentRegStatusByStatusCodeEquals(newReviewStatusCode);
        LOGGER.info("*** Retrieved new application status {} ***", agentRegStatusOptional.isPresent());

        return (agentRegStatusOptional.isPresent())?agentRegStatusOptional : Optional.of(agentRegStatus);
    }

    private Optional<ApplicationForm> updateApplicationStatus(ApplicationFormDto applicationFormDto,
                                                              Optional<AgentRegStatus> agentRegStatus,
                                                              CurrentAppUserDto currentAppUserDto) {

        ApplicationForm applicationForm = applicationFormService.dto2Entity(applicationFormDto);
        applicationForm.setApplicationStatusId(agentRegStatus.get().getId());

        try {
            LOGGER.info("*** Saving updated application status for {} ***", applicationFormDto.getDocumentTypeName());
            ApplicationForm updatedApplicationForm = applicationFormService.saveUpdate(applicationForm, currentAppUserDto);
            LOGGER.info("*** Finished updating application status for {} ***", applicationForm.getDocumentTypeName());
            return (updatedApplicationForm != null)?Optional.of(updatedApplicationForm):Optional.empty();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    private Optional<Comment> buildAndSaveReviewComment(String reviewerComment, PreAgentReg preAgentReg, CurrentAppUserDto currentAppUserDto) {

        AppUser appUser = currentAppUserDto.getAppUser();

        // Build the comment
        Comment comment = Comment.builder()
                .comment(reviewerComment)
                .reviewerId(appUser.getId())
                .preAgentReg(preAgentReg)
                .reviewerName(appUser.getAppUserDetail().getFirstName()+" "+appUser.getAppUserDetail().getLastName())
                .reviewFor(AppConstant.EvaluationType.AGENT_REGISTRATION.name())
                .reviewDate(ZonedDateTime.now())
                .status(AppConstant.NEW_ENTITY)
                .build();

        try {
            LOGGER.info("*** Saving the Reviewer's Comment {} ***", comment.getReviewerName());
            Comment savedComment = commentService.saveNew(comment, currentAppUserDto);
            LOGGER.info("*** Finished Saving the Reviewer's Comment for {} ***", comment.getReviewerName());
            return (savedComment != null)?Optional.of(savedComment):Optional.empty();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return Optional.empty();
    }
    private Optional<Comment> buildAndSaveReviewComment(String reviewerComment, ApplicationForm applicationForm,
                                                        CurrentAppUserDto currentAppUserDto) {

        AppUser appUser = currentAppUserDto.getAppUser();

        // Build the comment
        Comment comment = Comment.builder()
                .comment(reviewerComment)
                .reviewerId(appUser.getId())
                .reviewerName(appUser.getAppUserDetail().getFirstName()+" "+appUser.getAppUserDetail().getLastName())
                .reviewFor(AppConstant.EvaluationType.AGENT_REGISTRATION.name())
                .reviewDate(ZonedDateTime.now())
                .status(AppConstant.NEW_ENTITY)
                .build();

        try {
            LOGGER.info("*** Saving the Reviewer's Application Comment {} ***", comment.getReviewerName());
            Comment savedComment = commentService.saveNew(comment, currentAppUserDto);
            LOGGER.info("*** Finished Saving the Reviewer's Application  Comment for {} ***", comment.getReviewerName());
            return (savedComment != null)?Optional.of(savedComment):Optional.empty();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return Optional.empty();
    }

    private Optional<CustomUserDto> createNewUserAccountForAgent(PreAgentReg updatedPreAgentReg, Comment comment, int regStatus,
                                                 CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException {
        Optional<CustomUserDto> customUserDto = null;
        if(regStatus == AppConstant.RegistrationStatus.APPROVE) {
            // Build the UserDto Objects
            AppUserDto appUserDto = AppUserDto.builder()
                    .email((updatedPreAgentReg.getEmail() != null)?updatedPreAgentReg.getEmail()
                            :updatedPreAgentReg.getPhoneNumber()+"@"+"mail.com")
                    .build();

            AppUserDetailDto appUserDetailDto = AppUserDetailDto.builder()
                    .alternativeEmail(updatedPreAgentReg.getEmail())
                    .firstName(updatedPreAgentReg.getProfileName())
                    .phoneNumber(updatedPreAgentReg.getPhoneNumber())
                    .profilePicture(updatedPreAgentReg.getCompanyLogo())
                    .build();

            List<AppGroupDto> appGroupDtoList = userOperationService.getDefaultAppGroup(AppConstant.RoleConstant.DEFAULT_APP_GROUP);
            Optional<AppUserTypeDto> appUserTypeDto = userOperationService.retrieveOneAppUserType(AppConstant.UserType.DEFAULT_USER);

            if(appGroupDtoList.isEmpty() || !appUserTypeDto.isPresent())
                throw new ModelAlreadyExistException("Could not Create a New User","NEW USER CREATION");

            customUserDto = userOperationService.createNewUser(CustomUserDto.builder()
                    .appUser(appUserDto)
                    .appUserDetail(appUserDetailDto)
                    .selectedAppGroupList(appGroupDtoList)
                    .selectedAppUserType(appUserTypeDto.get())
                    .build(), currentAppUserDto);

            return customUserDto;

        }else if(regStatus == AppConstant.RegistrationStatus.DECLINE) {
            // Send Notification
            sendRegistrationDeclinedNotice(AppConstant.NotificationTemplateType
                            .STAKEHOLDER_REGISTRATION.name().replace("_"," "),
                    comment.getComment(), updatedPreAgentReg,
                    AppConstant.NotificationTemplateType.STAKEHOLDER_REGISTRATION);

            customUserDto = Optional.of(CustomUserDto.builder().build());
            return customUserDto;
        }

        return Optional.empty();
    }

    private void sendRegistrationDeclinedNotice(String subject, String body, PreAgentReg updatedPreAgentReg,
                                                AppConstant.NotificationTemplateType notificationTemplateType) {
        List<String> recipientList = new ArrayList<>();
        recipientList.add(updatedPreAgentReg.getEmail());

        Map<String, String> optionalData = new HashMap<>();

        optionalData.put("firstName", updatedPreAgentReg.getProfileName());
        optionalData.put("schemeName", schemeName); // Externalize
        optionalData.put("regStatus", updatedPreAgentReg.getAgentRegStatus().getDescription());
        optionalData.put("reason", body);
        optionalData.put("evaluationOffice", evaluatingOffice); // Externalize

        GenericMailDto genericMailDto = GenericMailDto.builder()
                .countryId(AppConstant.CountryConstant.NIGERIA)
                .emailBody(body)
                .emailRecipients(recipientList)
                .emailSubject(subject)
                .extraObject(optionalData)
                .messageId(UUID.randomUUID().toString())
                .notificationTemplateType(notificationTemplateType)
                .build();

        try {
            notificationService.sendMail(genericMailDto);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private void sendApplicationApprovedNotice(String subject, String body,
                                               ApplicationForm updatedApplicationForm,
                                               AgentRegStatus agentRegStatus,
                                               AppConstant.NotificationTemplateType notificationTemplateType) {
        List<String> recipientList = new ArrayList<>();
        recipientList.add(updatedApplicationForm.getDocumentHolder().getAppUser().getEmail());

        Map<String, String> optionalData = new HashMap<>();
        AppUserDetail appUserDetail = updatedApplicationForm.getDocumentHolder().getAppUser().getAppUserDetail();
        Optional<ApplicationFormSelectedAgent> formSelectedAgent = formSelectedAgentService.getRepository()
                .findByApplicationForm(updatedApplicationForm);
        String agentName = formSelectedAgent.isPresent()?formSelectedAgent.get().getPreAgentReg().getProfileName():"N/A";

        optionalData.put("firstName", appUserDetail.getFirstName() + " "+ appUserDetail.getLastName());
        optionalData.put("schemeName", updatedApplicationForm.getDocumentTypeName()); // Externalize
        optionalData.put("regStatus", agentRegStatus.getDescription());
        optionalData.put("amount", ""+updatedApplicationForm.getAmount().doubleValue());
        optionalData.put("status", ""+agentRegStatus.getStatusCode());
        optionalData.put("formRef", updatedApplicationForm.getReferenceCode().toUpperCase());
        optionalData.put("appRef", body);
        optionalData.put("evaluationOffice", agentName); // Externalize

        GenericMailDto genericMailDto = GenericMailDto.builder()
                .countryId(AppConstant.CountryConstant.NIGERIA)
                .emailBody(body)
                .emailRecipients(recipientList)
                .emailSubject(subject)
                .extraObject(optionalData)
                .messageId(UUID.randomUUID().toString())
                .notificationTemplateType(notificationTemplateType)
                .build();

        try {
            notificationService.sendMail(genericMailDto);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }


}
