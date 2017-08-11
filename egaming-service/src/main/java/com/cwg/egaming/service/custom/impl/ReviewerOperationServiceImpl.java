package com.cwg.egaming.service.custom.impl;

import com.cwg.egaming.domain.AgentRegStatus;
import com.cwg.egaming.domain.AppUser;
import com.cwg.egaming.domain.Comment;
import com.cwg.egaming.domain.PreAgentReg;
import com.cwg.egaming.domain.dto.*;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.custom.NotificationService;
import com.cwg.egaming.service.custom.ReviewerOperationService;
import com.cwg.egaming.service.custom.UserOperationService;
import com.cwg.egaming.service.dto.CustomUserDto;
import com.cwg.egaming.service.dto.service.GenericMailDto;
import com.cwg.egaming.service.exception.ModelAlreadyExistException;
import com.cwg.egaming.service.gen.AgentRegStatusService;
import com.cwg.egaming.service.gen.CommentService;
import com.cwg.egaming.service.gen.PreAgentRegService;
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

    @Autowired
    private PreAgentRegService preAgentRegService;
    @Autowired
    private AgentRegStatusService agentRegStatusService;
    @Autowired
    private CommentService commentService;
    @Autowired
    private UserOperationService userOperationService;
    @Autowired
    private NotificationService notificationService;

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

            deleteUserTemFolder(filePath);
            if(!createNewUserAccountForAgent(preAgentReg.get(), comment.get(),
                    agentRegStatus.get().getStatusCode(), currentAppUserDto))
                throw new Exception("The New User Account could not be Created!");

            return Optional.of(preAgentRegService.entity2DTO(preAgentReg.get()));
        }

        return Optional.empty();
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

    private boolean createNewUserAccountForAgent(PreAgentReg updatedPreAgentReg, Comment comment, int regStatus,
                                                 CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException {
        if(regStatus == AppConstant.RegistrationStatus.APPROVE) {
            // Build the UserDto Objects
            AppUserDto appUserDto = AppUserDto.builder()
                    .email(updatedPreAgentReg.getEmail())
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

            userOperationService.createNewUser(CustomUserDto.builder()
                    .appUser(appUserDto)
                    .appUserDetail(appUserDetailDto)
                    .selectedAppGroupList(appGroupDtoList)
                    .selectedAppUserType(appUserTypeDto.get())
                    .build(), currentAppUserDto);
        }else if(regStatus == AppConstant.RegistrationStatus.DECLINE) {
            // Send Notification
            sendRegistrationDeclinedNotice(AppConstant.NotificationTemplateType
                            .STAKEHOLDER_REGISTRATION.name().replace("_"," "),
                    comment.getComment(), updatedPreAgentReg,
                    AppConstant.NotificationTemplateType.STAKEHOLDER_REGISTRATION);
        }

        return true;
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
}
