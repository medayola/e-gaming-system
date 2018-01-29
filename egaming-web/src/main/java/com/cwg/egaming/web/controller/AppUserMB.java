package com.cwg.egaming.web.controller;


import com.cwg.egaming.domain.dto.AppGroupDto;
import com.cwg.egaming.domain.dto.AppUserDetailDto;
import com.cwg.egaming.domain.dto.AppUserDto;
import com.cwg.egaming.domain.dto.AppUserTypeDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.domain.util.EncDec;
import com.cwg.egaming.service.custom.FileUploadManagerService;
import com.cwg.egaming.service.custom.UserOperationService;
import com.cwg.egaming.service.dto.CustomUserDto;
import com.cwg.egaming.service.exception.ModelAlreadyExistException;
import com.cwg.egaming.web.util.BaseBackingBean;
import lombok.Getter;
import lombok.Setter;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.UnselectEvent;
import org.primefaces.model.UploadedFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.*;

/**
 * AppUserController by JCodeGenTool v1.2
 *
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 */

@Component
@Scope("view")
public class AppUserMB extends BaseBackingBean implements Serializable {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(AppUserMB.class);
    private  static final String ENTITY_URL = "/app/account/user";

    //formatter: on
    @Autowired
    UserOperationService userOperationService;
    @Autowired
    FileUploadManagerService fileUploadManagerService;
    //formatter: off

    @Getter@Setter private CustomUserDto userDto;
    @Getter@Setter private CustomUserDto selectedUserDto;
    @Getter@Setter private List<CustomUserDto> userDtoList;
    @Getter@Setter private List<CustomUserDto> selectedUserDtoList;

    @Getter@Setter private AppUserDto appUserDto;
    @Getter@Setter private AppUserDto selectedAppUserDto;
    @Getter@Setter private List<AppUserDto> appUserListDto;
    @Getter@Setter private AppUserTypeDto selectedAppUserTypeDto;
    @Getter @Setter private AppUserDetailDto appUserDetailDto;

    @Getter@Setter private String  appUserId;
    @Getter@Setter private Map<String,Object> appUserTypeMap;
    @Getter@Setter private String  appUserTypeId;
    @Getter@Setter private String  appUserProfilePicture;

    @Getter@Setter private boolean  readOnlyFlag = true; // Start with more restrictive
    @Getter@Setter private boolean  requiredFlag = true; // Start with more restrictive
    @Getter@Setter private boolean newAndEditBtn = true;
    @Getter@Setter private String searchEntry;

    @Value("${application.user.permission.url}")
    private String userPermissionUrl;

    @Value("${file.upload.temp.path}")
    private String fileUploadTempPath;

    /***********************************************
    * Programmatic Page Flow Implementation
    * @param pageType
    ***********************************************/

    public void redirectToPage( final String pageType ){
        switch (pageType){
            case "LIST": redirect(ENTITY_URL + "/list");
            break;
            case "NEW": redirect(ENTITY_URL + "/new");
            break;
            case "EDIT": {
                /*String entityId = (selectedAppUser != null)
                ?selectedAppUser.getIde()
                :"";
                redirect(ENTITY_URL + "/edit?usrid" + entityId);*/
            }
            break;
        }
    }


    /***************************************************
    * Page Initialization Activity
    **************************************************/

    public void initList(){
        /*if(appUserService != null) {
            this.appUserList = appUserService.findAll();
        }*/
    }

    public void initNew(){
        if (userOperationService != null){
            LOGGER.info("Created New AppUser Object ");
            this.appUserDto = AppUserDto.builder().build();
            this.appUserDetailDto = AppUserDetailDto.builder().build();
            buildDropDown();
        }
    }

    public void initEdit(){
        if (userOperationService != null){
           /* this.appUser = appUserService.findByID(
                    EncDec.INSTANCE.decodeAndDecrypt(appUserId));*/
        }
    }

    public void initManagedUsersList(){

        if(userOperationService != null) {
            Optional<List<CustomUserDto>> customUserDtos =
                    userOperationService.retrieveAppUserById(getCurrentAppUserDto()
                            .getCurrentUserId());

            if(customUserDtos.isPresent())
                this.userDtoList= customUserDtos.get();
            else
                this.userDtoList = new ArrayList<>();
        }
    }

    public void initUserProfile(){
        if(userOperationService != null) {
            // Fetch the currently logged in user
            Optional<CustomUserDto> customUserDtoOptional = userOperationService.retrieveOneAppUser(
                    CustomUserDto.builder()
                            .id(getCurrentAppUserDto().getCurrentUserId())
                            .build());

            if(!customUserDtoOptional.isPresent()) {
                addErrorMessage(" This service is not available as at this time!");
                redirect("/welcome");
                return;
            }

            userDto = customUserDtoOptional.get();
            appUserProfilePicture = userDto.getAppUserDetail().getProfilePicture();
            selectedAppUserTypeDto = userDto.getSelectedAppUserType();

            LOGGER.info("User Profile Dob {}", userDto.getAppUserDetail().getDateOfBirth());
        }
    }



    /*******************************************
     *  Page Action Implementations
     *******************************************/
    public void createNewUserAccount(){
        if(userOperationService != null && this.appUserDto != null){
            try {
                // Save New AppUser Record
                LOGGER.info("**** About Saving New User Account!*****");
                String password=this.appUserDto.getPassword();
                LOGGER.info("Password ................{} ", password);

                if(this.appUserDetailDto == null ) {
                    addErrorMessage("Please Enter the user profile details!");
                    return;
                }

                if(selectedAppUserTypeDto == null) {
                    addErrorMessage("Please select a User Type!");
                    return;
                }

                List<AppGroupDto> appGroupList = userOperationService
                        .getDefaultAppGroup(AppConstant.RoleConstant.DEFAULT_APP_GROUP);

                Optional<CustomUserDto> entity = userOperationService.createNewUser(CustomUserDto.builder()
                                .appUser(appUserDto)
                                .appUserDetail(this.appUserDetailDto)
                                .selectedAppUserType(this.selectedAppUserTypeDto)
                                .selectedAppGroupList(appGroupList)
                                .build(),
                                getCurrentAppUserDto());

                if(entity != null){
                    addInfoMessage("The New User Account was Successfully Created!");
                    addInfoMessage("An Activation Email has been sent to the User supplied email!");
                    redirectToPage("LIST");
                }
            } catch (ModelAlreadyExistException e) {
                LOGGER.error("Error: {}", e.getArgumentSupplied());
                addErrorMessage(e.getArgumentSupplied());
            } catch (Exception e) {
                e.printStackTrace();
                addErrorMessage("The New Account Creation Service is TEMPORARY DOWN! Please try again in a few moment");
            }
        }
    }

    public void updateUserAccount(int actionType){
        if(userOperationService != null && this.userDto != null ){
            try {
                // Save New AppUser Record
                LOGGER.info("********** About Saving Updated User Account! **** {} ",
                        userDto.getAppUser().getEmail());

                if(userDto.getAppUserDetail() == null ) {
                    addErrorMessage("Please Enter the user profile details!");
                    return;
                }

                this.userDto.setSelectedAppUserType(selectedAppUserTypeDto);

                LOGGER.info("*** Requesting for User Update from User Service ****{} ",
                        this.userDto.getAppUserDetail().getFirstName());
                Optional<CustomUserDto> entity = userOperationService.modifyUser(
                        this.userDto,
                        getCurrentAppUserDto());
                LOGGER.info("*** Completed the User Update from the User Service ****");

                if(entity.isPresent()){
                    addInfoMessage("The User Account for "
                            + entity.get().getAppUserDetail().getFirstName()
                            + " "
                            + entity.get().getAppUserDetail().getLastName()
                            + " was Successfully Updated!");
                    if(actionType == 1) redirectToPage("LIST");
                    else initUserProfile();
                }
            } catch (Exception e) {
                e.printStackTrace();
                addErrorMessage("The New Account Creation Service is TEMPORARY DOWN! Please try again in a few moment");
            }
        }
    }

    public void saveNewUserdetails() {
        if(userOperationService != null && this.appUserDto != null){
            try {
                // Save New AppUser Record
                LOGGER.info("**** About Saving New User Account!*****");

                if(this.appUserDetailDto == null ) {
                    addErrorMessage("Please Enter the user profile details!");
                    return;
                }

                Optional<AppUserTypeDto> appUserTypeDto = userOperationService.retrieveOneAppUserType(AppConstant.UserType.DEFAULT_USER);
//                if(selectedAppUserTypeDto == null) {
//                    addErrorMessage("Please select a User Type!");
//                    return;
//                }

                if(!appUserTypeDto.isPresent()){
                    LOGGER.debug("app user type is empty {} ", appUserTypeDto.get().getName());
                    addErrorMessage(" Sign up creation not available at the moment ");
                }

                LOGGER.debug("App User Selected {} ", appUserTypeDto);

                List<AppGroupDto> appGroupList = userOperationService
                        .getDefaultAppGroup(AppConstant.RoleConstant.DEFAULT_APP_GROUP);

                Optional<CustomUserDto> entity = userOperationService.createNewUser(CustomUserDto.builder()
                                .appUser(appUserDto)
                                .appUserDetail(this.appUserDetailDto)
                                .selectedAppUserType(appUserTypeDto.get())
                                .selectedAppGroupList(appGroupList)
                                .build(),
                        null);

                if(entity != null){
                    addInfoMessage("The New User Account was Successfully Created!");
                    addInfoMessage("An Activation Email has been sent to the User supplied email!");
                    redirectToPage("LIST");
                }
            } catch (ModelAlreadyExistException e) {
                LOGGER.error("Error: {}", e.getArgumentSupplied());
                addErrorMessage(e.getArgumentSupplied());
            } catch (Exception e) {
                e.printStackTrace();
                addErrorMessage("The New Account Creation Service is TEMPORARY DOWN! Please try again in a few moment");
            }
        }
    }

    /************************************************
    * Event Handlers
    * @param event
    *************************************************/

    public void onRowSelect(SelectEvent event) {
        AppUserDto object = (AppUserDto) event.getObject();
        selectedAppUserDto = object;
        redirectToPage("EDIT");
    }


    public void onRowUnselect(UnselectEvent event) {
        selectedAppUserDto = null;
    }

    private void buildDropDown (){
        appUserTypeMap = new HashMap<>();

        // retrieve the linked services
        Optional<List<AppUserTypeDto>> listOptional = userOperationService.retrieveAllAppUserType();
        List<AppUserTypeDto> appUserTypeList = (listOptional.isPresent())?listOptional.get():new ArrayList<>();

        for (AppUserTypeDto s: appUserTypeList)
            appUserTypeMap.put(s.getName(),s.getId());// label,value

    }

    public void onUserTypeSelected (){
        Optional<AppUserTypeDto> oneAppUserType = userOperationService.retrieveOneAppUserType(appUserTypeId);
        selectedAppUserTypeDto =(oneAppUserType.isPresent())?oneAppUserType.get():null;
    }

    public void onUserNameSelected(CustomUserDto entity) {
        if(entity != null) {
            redirect(userPermissionUrl + EncDec.INSTANCE.encryptAndEncode(entity.getId()));
        }
    }

    public void onCustomUserDtoSelected (CustomUserDto entity){
        if(entity == null)
            return;

        this.userDto = entity;

        LOGGER.info("*** User Selected item {} ");

        // Call the buildDrop Down
        buildDropDown();

        // Do a validation using a UtilService to verify that the Dto content is not null
        // Set the User Type to the previously selected type (entity.getAppUser().getAppUserDetail())
        appUserTypeId = this.userDto.getSelectedAppUserType().getId();

        // Set the Value for the UserType
        onUserTypeSelected();

        // Reset the flag to true
        readOnlyFlag = true;
    }

    public void onDeleteCustomUserDtoSelected(CustomUserDto entity) {

    }

    public void enableFields() { readOnlyFlag = false;}

    public void filterList() {

        if(searchEntry == null || searchEntry.isEmpty()) {
            initManagedUsersList();
            return;
        }

        Optional<List<CustomUserDto>> customUserDtos =
                userOperationService.retrieveCustomUserDtoByFilter(searchEntry, getCurrentAppUserDto().getCurrentUserId());

        this.userDtoList = (customUserDtos.isPresent())?customUserDtos.get():new ArrayList<>();
    }

    /******************************************************************************************
     *
     ******************************************************************************************/

    public void handleFileUpload(FileUploadEvent event) {
        LOGGER.info("*****************************************************************************************");
        UploadedFile file = event.getFile();

        String path = getWebAppFilePath(fileUploadTempPath);

        if(file != null) {
            LOGGER.info("Start Uploading...");
            int index =  file.getFileName().indexOf('.');

            try {

                Optional<String> fileName = fileUploadManagerService.saveSelectedFile(file.getInputstream(),
                        path, userDto.getAppUser().getEmail(), file.getFileName().substring(index));

                if(fileName.isPresent()) {
                    addInfoMessage("The File " + file.getFileName() + " was successfully uploaded.");
                    this.userDto.getAppUserDetail().setProfilePicture(fileName.get());
                    appUserProfilePicture = fileName.get();

                    Optional<CustomUserDto> cud = userOperationService.saveUserProfilePicture(
                            this.userDto, getCurrentAppUserDto());
                    LOGGER.info("The Profile picture {}", (cud.isPresent())?"Was successfully saved"
                            :"Could not be saved");
                }else
                    addInfoMessage("The File " + file.getFileName() + "could not be uploaded.");

            }catch(Exception ioe) {
                ioe.printStackTrace();
            }
            LOGGER.info("Finished Uploading...");
        }
    }




}

