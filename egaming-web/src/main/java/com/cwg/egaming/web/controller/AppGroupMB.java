package com.cwg.egaming.web.controller;


import com.cwg.egaming.domain.AppGroup;
import com.cwg.egaming.domain.AppGroupRole;
import com.cwg.egaming.domain.AppRole;
import com.cwg.egaming.domain.util.EncDec;
import com.cwg.egaming.service.custom.UserOperationService;
import com.cwg.egaming.service.gen.AppGroupRoleService;
import com.cwg.egaming.service.gen.AppGroupService;
import com.cwg.egaming.service.gen.AppRoleService;
import com.cwg.egaming.web.util.BaseBackingBean;
import lombok.Getter;
import lombok.Setter;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.UnselectEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


/**
 * AppGroupController by JCodeGenTool v1.2
 *
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 */
@Component
@Scope("view")
public class AppGroupMB extends BaseBackingBean implements Serializable {

    private static final Logger LOGGER = LoggerFactory.getLogger(AppGroupMB.class);
    private static final String ENTITY_URL = "/app/account/group";

    @Autowired
    AppGroupService appGroupService;
    @Autowired
    AppRoleService appRoleService;
    @Autowired
    AppGroupRoleService appGroupRoleService;
    @Autowired
    UserOperationService userOperationService;

    @Getter@Setter private AppGroup appGroup;
    @Getter@Setter private AppGroup selectedAppGroup;
    @Getter@Setter private List<AppGroup> appGroupList;

    @Getter@Setter private List<AppRole> appRoleList;
    @Getter@Setter private List<AppRole> selectedAppRoleList;

    @Getter@Setter private String appGroupId;
    @Getter@Setter private boolean newAndEditBtn = true;
    @Getter@Setter private String searchEntry;

    /************************************************
     * Programmatic Page Flow Implementation
     *
     * @param pageType
     ************************************************/
    public void redirectToPage(final String pageType) {
        switch (pageType) {
            case "LIST":
                redirect(ENTITY_URL + "/list");
                break;
            case "NEW":
                redirect(ENTITY_URL + "/new");
                break;
            case "EDIT": {
                String entityId = (selectedAppGroup != null)
                        ? selectedAppGroup.getIde()
                        : "";
                redirect(ENTITY_URL + "/edit?id=" + entityId);
            }
            break;
        }
    }


    /****************************************************
     * Page Initialization Activity
     ***************************************************/
    public void initList() {
        if (appGroupService != null) {
            this.appGroupList = appGroupService.findAll();
        }
    }

    public void initNew() {
        if (appGroupService != null) {
            LOGGER.info("*** Created New Group Instance ***");
            this.appGroup = appGroupService.getNewWithDefaults();
        }
    }

    public void initEdit() {
        if (appGroupService != null) {
            this.appGroup = appGroupService.findByID(
                    EncDec.INSTANCE.decodeAndDecrypt(appGroupId));

            // Retrieve all the available roles
            appRoleList = appRoleService.findAll();

            // Retrieve all the previously selected roles
            selectedAppRoleList = appGroupRoleService.getRepository()
                    .findGroupAssignedRoles(this.appGroup.getId());

            if (selectedAppRoleList == null) selectedAppRoleList = new ArrayList<>();

            LOGGER.info("***** Total Roles {},\nTotal Assigned/Selected Roles {}",
                    this.appRoleList.size(), selectedAppRoleList.size());

        }
    }

    /********************************************
     * Page Action Implementations
     ********************************************/
    public void saveNewEntity() {
        if (appGroupService != null && this.appGroup != null) {
            try {
                // Save New AppGroup Record
                LOGGER.info("[{}]: Saving AppGroup ");
                AppGroup entity = appGroupService.saveNew(appGroup, getCurrentAppUserDto());
                if (entity != null) {
                    addInfoMessage("The New Group was Successfully Created!");
                    initNew();
                    this.appGroupList.add(entity);
                } else addErrorMessage("The New Group could not be added successfully!");
            } catch (Exception e) {
                e.printStackTrace();
                addErrorMessage("The Details could not be saved. Please contact your administrator!");
            }
        }
    }

    public void saveUpdatedEntity() {
        if (appGroupService != null && this.appGroup != null) {
            try {
                LOGGER.info("*** About Updating AppGroup ***");
                AppGroup entity = appGroupService.saveUpdate(appGroup, getCurrentAppUserDto());
                LOGGER.info("*** Finished Updating the AppGroup {} ***", entity);

                if (entity != null) {
                    addInfoMessage("The Group Details was Successfully Updated!");
                    //Save the New AppGroupRole
                    Optional<AppGroupRole> agr = userOperationService.saveGroupAssignedPermission(entity, selectedAppRoleList,
                            getCurrentAppUserDto());
                    if(agr.isPresent()) {
                        addInfoMessage("The Permission(s) were successfully added to the Group, "+entity.getName());
                    }
                    redirectToPage("LIST");
                }

            } catch (Exception e) {
                e.printStackTrace();
                addErrorMessage("The Group Details could not be updated!");
            }
        }
    }

    public void saveUpdatedEntityWithoutRoles() {
        if (appGroupService != null && this.appGroup != null) {
            try {

                LOGGER.info("*** About Updating AppGroup ***");
                AppGroup entity = appGroupService.saveUpdate(appGroup, getCurrentAppUserDto());
                LOGGER.info("*** Finished Updating the AppGroup {} ***", entity);
                if (entity != null) {
                    addInfoMessage("The Group Details was Successfully Updated!");
                    // Re-Initialize the AppRole Object
                    initNew();
                    newAndEditBtn = true;
                }

            } catch (Exception e) {
                e.printStackTrace();
                addErrorMessage("The Group Details could not be updated!");
            }
        }
    }

    public void onSelectedAppGroup(AppGroup aGroup) {
        this.selectedAppGroup = aGroup;
        LOGGER.info("*** Selected Group: {}", this.selectedAppGroup.getName());
        redirectToPage("EDIT");
    }

    public void onEditAppGroupSelected(AppGroup aGroup) {
        LOGGER.info("Editing User Group with name {}", aGroup.getName());
        this.appGroup = aGroup;
        newAndEditBtn = false;
    }

    public void onDeleteAppGroupSelected(AppGroup aGroup) {
        LOGGER.info("About Deleting the Role with name {}", aGroup.getName());
        try {
            AppGroup ar = appGroupService.delete(aGroup);
            if (ar == null) {
                // Remove the selected Object from the list
                this.appGroupList.remove(aGroup);
                addInfoMessage("The Role was successfully removed! " + aGroup.getName());
            } else addErrorMessage("Failed deleting the SELECTED GROUP");
        } catch (Exception ex) {
            ex.printStackTrace();
            addErrorMessage("The server cannot process your request at this time!");
        }
    }

    /*************************************************
     * Event Handlers
     *
     * @param event
     **************************************************/
    public void onRowSelect(SelectEvent event) {
        AppGroup object = (AppGroup) event.getObject();
        selectedAppGroup = object;
        redirectToPage("EDIT");
    }

    public void onRowUnselect(UnselectEvent event) {
        selectedAppGroup = null;
    }

    public void filterList() {

        if(searchEntry == null || searchEntry.isEmpty()) {
            initList();
            return;
        }

        this.appGroupList = appGroupService.getRepository().searchForEntityList(searchEntry);
    }

    public void filterRoleList() {

        if(searchEntry == null || searchEntry.isEmpty()) {
            // Retrieve all the available roles
            appRoleList = appRoleService.findAll();
            return;
        }

        // Retrieve all the available roles
        this.appRoleList = appRoleService.getRepository().searchForEntityList(searchEntry);
    }


}