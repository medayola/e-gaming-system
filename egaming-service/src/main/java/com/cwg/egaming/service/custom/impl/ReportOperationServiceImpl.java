package com.cwg.egaming.service.custom.impl;

import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.custom.AgentOperationService;
import com.cwg.egaming.service.custom.DocumentOperationService;
import com.cwg.egaming.service.custom.ReportOperationService;
import com.cwg.egaming.service.dto.CustomAgentDto;
import com.cwg.egaming.service.dto.CustomApplicationDto;
import com.cwg.egaming.service.gen.DocumentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;
import java.util.*;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Date: 4/1/18
 */
@Slf4j
@Service
public class ReportOperationServiceImpl implements ReportOperationService {

    private DocumentService documentService;
    private DocumentOperationService documentOperationService;
    private AgentOperationService agentOperationService;

    @Autowired
    public ReportOperationServiceImpl(DocumentService documentService,
                                      DocumentOperationService documentOperationService,
                                      AgentOperationService agentOperationService) {
        this.documentService = documentService;
        this.documentOperationService = documentOperationService;
        this.agentOperationService = agentOperationService;
    }

    @Override
    public Map<String, Integer> getStakeholderRegistrationCount() {
        Optional<List<CustomAgentDto>> customAgentDtos = agentOperationService.retrieveAllCustomAgentRegistration();

        if(!customAgentDtos.isPresent()) return new HashMap<>();

        Map<String, Integer> stakeholderCount = new HashMap<>();
        int fixedStakeholderSize = 2, counter = 0;

        // Proprietor at index 1 and Agent at index 2
        while (++counter <= fixedStakeholderSize) {
            stakeholderCount.put(AppConstant.StakeholderType.STAKEHOLDER_NAME[counter],
                    getAgentCount(customAgentDtos.get(), AppConstant.StakeholderType.STAKEHOLDER_NAME[counter]));
        }

        return stakeholderCount;
    }

    @Override
    public Map<String, Integer> getIssuedLicenseCount() {

        long totalIssuedDocument = documentService.countLong();
        long expiredDocumentCount =
                documentService.getRepository()
                        .findDocumentByExpiryDateIsBefore(ZonedDateTime.now())
                        .size();
        long validDocumentCount = totalIssuedDocument - expiredDocumentCount;

        Map<String, Integer> documentCount = new HashMap<>();

        documentCount.put("All_Document", (int)totalIssuedDocument);
        documentCount.put("valid_Document", ((int)validDocumentCount));
        documentCount.put("expired_Document", ((int)expiredDocumentCount));

        return documentCount;
    }


    @Override
    public Map<String, Integer> getApplicationsCount() {

        Map<String, Integer> applicationsCount = initializeMap("all_application",
                "paid_application",
                "unpaid_application");

        // Retrieve all applications
        Optional<List<CustomApplicationDto>> applicationDtoList
                = documentOperationService.getAllCustomApplicationForms();

        if(!applicationDtoList.isPresent()) return applicationsCount;

        int totalApplicationCount = applicationDtoList.get().size();
        int totalPaidApplicationCount = 0;
        int totalUnpaidApplicationCount = 0;

        // get the paid applications count
        for(CustomApplicationDto cad : applicationDtoList.get())
            if(cad.isPaymentStatus()) totalPaidApplicationCount++;

        totalUnpaidApplicationCount = totalApplicationCount - totalPaidApplicationCount;

        applicationsCount.put("all_application", totalApplicationCount);
        applicationsCount.put("paid_application", totalPaidApplicationCount);
        applicationsCount.put("unpaid_application", totalUnpaidApplicationCount);

        return applicationsCount;
    }

    @Override
    public Optional<List<CustomAgentDto>> getAllAgents() {

        Optional<List<CustomAgentDto>> customAgentDtos = agentOperationService.retrieveAllCustomAgentRegistration();

        return (customAgentDtos.isPresent())? customAgentDtos : Optional.empty();
    }

    @Override
    public List<CustomAgentDto> getAllAgentsByCategory(List<CustomAgentDto> agentDtoList,
                                                       String category,
                                                       String agentName) {

        List<CustomAgentDto> foundAgentDtoList = new ArrayList<>();

        for(CustomAgentDto cad : agentDtoList) {
            if(cad.getAgentTypeDto().getName().equalsIgnoreCase(category)) foundAgentDtoList.add(cad);
        }

        // Perform Agent sub categorization
        if(AppConstant.StakeholderType.STAKEHOLDER_NAME[1].equalsIgnoreCase(category))
            foundAgentDtoList = performAgentSubCategorization(foundAgentDtoList, agentDtoList);
        else if(AppConstant.StakeholderType.STAKEHOLDER_NAME[2].equalsIgnoreCase(category))
            foundAgentDtoList = performAgentSubCategorization(agentName, agentDtoList);

        return foundAgentDtoList;
    }

    @Override
    public List<CustomAgentDto> getAllAgentsByCategory(List<CustomAgentDto> agentDtoList, String category) {
        return getAllAgentsByCategory(agentDtoList, category, "");
    }

    @Override
    public Optional<List<CustomApplicationDto>> getAllApplicationWithPaymentStatus(String status) {
        return documentOperationService.getCustomApplicationFormsWithPaymentStatus(status);
    }

    @Override
    public Optional<List<CustomApplicationDto>> getAllApplicationByAgent(String agentId) {
        // Retrieve the appropriate agent
        Optional<CustomAgentDto> foundCustomAgentDto = agentOperationService.fetchAgentLinkedAppUser(agentId);

        log.debug("Found Custom Agent {}", foundCustomAgentDto.isPresent());
        if(!foundCustomAgentDto.isPresent()) return Optional.empty();

        log.debug("Finding Agent Transactions ");

        Optional<List<CustomApplicationDto>> foundCustomApplicationDtos =
                documentOperationService.getCustomApplicationFormsByApplicantId(
                        foundCustomAgentDto.get().getAppUserDto().getId() );

        log.debug("Found Agent Transaction? {}", foundCustomAgentDto.isPresent());

        return foundCustomApplicationDtos;

    }

    private List<CustomAgentDto> performAgentSubCategorization(List<CustomAgentDto> foundAgentDtoList,
                                                               List<CustomAgentDto> agentDtoList) {

        log.info("\n********************** STARTED PROPRIETOR SUB-CATEGORIZATION *************************");

        for(CustomAgentDto cad : foundAgentDtoList) {

            int noOfAgentLinked = 0;

            // Loop through the entire list
            for(CustomAgentDto cad1 : agentDtoList) {

                // Count the number of Agents registered under the proprietor
                if(cad.getPreAgentRegDto().getProfileName().equalsIgnoreCase(
                        cad1.getPreAgentRegDto().getCompanyTypeName())) noOfAgentLinked++;
            }

            cad.getPreAgentRegDto().setStaffStrength(""+noOfAgentLinked);
        }

        log.info("\n********************** FINISHED PROPRIETOR SUB-CATEGORIZATION *************************");

        return foundAgentDtoList;
    }

    private List<CustomAgentDto> performAgentSubCategorization(String proprietor,
                                                               List<CustomAgentDto> agentDtoList) {

        log.info("\n********************** STARTED AGENT CATEGORIZATION *************************");

        List<CustomAgentDto> foundAgentDtoList = new ArrayList<>();

        // Loop through the entire list
        for(CustomAgentDto cad1 : agentDtoList) {

            // Count the number of Agents registered under the proprietor
            if(cad1.getPreAgentRegDto().getCompanyTypeName().equalsIgnoreCase(proprietor)) foundAgentDtoList.add(cad1);

        }

        log.info("\n********************** FINISHED PROPRIETOR CATEGORIZATION *************************");

        return foundAgentDtoList;
    }



    private Integer getAgentCount(List<CustomAgentDto> customAgentDtoList, String agentType) {

        int agentCount = 0;

        for(CustomAgentDto cad : customAgentDtoList) {
            if(cad.getAgentTypeDto().getName().equalsIgnoreCase(agentType)) agentCount++;
        }

        return agentCount;
    }

    private Map<String, Integer> initializeMap(String... keys) {
        Map<String, Integer> map = new HashMap<>();

        for(String key : keys) map.put(key, 0);

        return map;
    }
}
