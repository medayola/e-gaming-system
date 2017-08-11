package com.cwg.egaming.web.controller;


import com.cwg.egaming.domain.dto.FormElementDefinitionDto;
import com.cwg.egaming.domain.dto.FormFieldTypeDto;
import com.cwg.egaming.domain.dto.PolicyTypeDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.domain.util.EncDec;
import com.cwg.egaming.service.custom.TemplateOperationService;
import com.cwg.egaming.service.custom.UtilOperationService;
import com.cwg.egaming.service.dto.CustomFormDto;
import com.cwg.egaming.service.dto.FormControl;
import com.cwg.egaming.service.dto.FormGroup;
import com.cwg.egaming.web.util.BaseBackingBean;
import lombok.Getter;
import lombok.Setter;
import org.primefaces.context.RequestContext;
import org.primefaces.extensions.model.dynaform.DynaFormModel;
import org.primefaces.extensions.model.dynaform.DynaFormRow;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import javax.faces.model.SelectItem;
import java.io.Serializable;
import java.util.*;


/**
 *	FormElementTemplateController by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
@Component
@Scope("view")
public class FormElementTemplateMB extends BaseBackingBean implements Serializable {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(FormElementTemplateMB.class);
    private  static final String ENTITY_URL = "/app/setting/policy";

    @Autowired
    TemplateOperationService templateOperationService;
    @Autowired
    UtilOperationService utilOperationService;

    @Getter@Setter private PolicyTypeDto policyTypeDto;
    @Getter@Setter private CustomFormDto customFormDto;
    @Getter@Setter private CustomFormDto selectedCustomFormDto;
    @Getter@Setter private List<CustomFormDto> customFormDtoList;
    @Getter@Setter private String policyId;
    /***********************************************************/
    private DynaFormRow row;
    private String optionType;
    @Getter@Setter private String panelTitle;
    @Getter@Setter private String selectedFieldType;
    @Getter private List<SelectItem> selectItems;
    @Getter@Setter private List<FormGroup> formGroups;
    @Getter@Setter private FormGroup selectedFormGroup;
    @Getter@Setter private FormControl selectedFormControl;
    @Getter@Setter private Map<Object, Object> fieldTypes;
    @Getter@Setter private boolean newAndEditBtn = true;
    @Getter@Setter private boolean showListItem;
    @Getter@Setter private boolean editFieldDisplayed;

    /****************************************************
    * Page Initialization Activity
    ***************************************************/
     public void initNew(){
        try {
                LOGGER.info("*** Decrypting Id Associated with the Form Type ***");
                Optional<CustomFormDto> customFormDtoOptional = templateOperationService.getFormElementDefinition(
                        EncDec.INSTANCE.decodeAndDecrypt(policyId));

                if(!customFormDtoOptional.isPresent()) {
                    addErrorMessage("No Form Definition Found!");
                    return;
                }

                customFormDto = customFormDtoOptional.get();
                buildFormComponent(customFormDto);

                // Initialize Field Types
                initFieldTypes();

        }catch (Exception ex) {
            LOGGER.error("Form Designer Page Error {}", ex.getMessage());
            redirect("/welcome");
        }

    }

    /********************************************
    *  Page Action Implementations
    ********************************************/
    public void saveNewEntity(){
        if(templateOperationService != null && this.formGroups != null){
            try {
                // Save New FormElementTemplate Record
                LOGGER.info("*** Saving User Defined Form Template ***");
                Optional<CustomFormDto> entity = templateOperationService.saveFormDetail(buildCustomDto(),
                        AppConstant.FormOperationType.SAVE_FORM_DEFINITION, getCurrentAppUserDto());
                LOGGER.info("*** Finished Save Operation for User Defined Form Template ***");
                if(entity.isPresent()){
                    addInfoMessage("Your New Form Template Details has been Successfully Created!");
                    redirectToPage();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void saveUpdatedEntity(){
        if(templateOperationService != null && this.formGroups != null){
            try {
                // Save Updated FormElementTemplate Record
                LOGGER.info("*** Saving Modified User Defined Form Template ***");
                Optional<CustomFormDto> entity = templateOperationService.saveFormDetail(buildCustomDto(),
                        AppConstant.FormOperationType.SAVE_UPDATED_FORM_DEFINITION, getCurrentAppUserDto());
                LOGGER.info("*** Finished Update Operation for User Defined Form Template ***");
                if(entity.isPresent()){
                    addInfoMessage("Your Updated Form Template has been Successfully Saved!");
                    redirectToPage();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /*************************************************
    * Event Handlers
     **************************************************/

    public void addNewPanel() {
        formGroups.add(FormGroup.builder()
                .groupId(UUID.randomUUID().toString())
                .headerTitle(panelTitle)
                .formControls(new ArrayList<>())
                .model(new DynaFormModel())
                .build());
        panelTitle = "";
        editFieldDisplayed = false;
    }

    public void removePanel(FormGroup formGroup) {
        formGroups.remove(formGroup);
        editFieldDisplayed = false;
    }

    public void updatePanelTitle() {
        if(this.selectedFormGroup != null)this.selectedFormGroup.setHeaderTitle(panelTitle);
        panelTitle = ""; // Reset the panel Title
        newAndEditBtn = !newAndEditBtn;
        editFieldDisplayed = false;
    }

    public void onSelectFormGroup(FormGroup panel) {
        this.selectedFormGroup = panel;
        panelTitle = selectedFormGroup.getHeaderTitle();
        newAndEditBtn = false;
        editFieldDisplayed = false;
    }

    public void addNewFormComponent(FormGroup fg) {
        this.selectedFormGroup = fg;

        selectedFormControl = FormControl.builder()
                .label("Label")
                .fieldType("input") // Input is set as default component type
                .strItemList(new ArrayList<>())
//                .selectItemList(new ArrayList<>())
//                .radioSelectItemList(new ArrayList<>())
                .build();

        addNewRow();
        addRowLabel(""); // Leave blank to allow dynamic setting on the page
        addRowField(selectedFormControl, selectedFormControl.getFieldType());

        this.selectedFormGroup.getFormControls().add(selectedFormControl);
        editFieldDisplayed = true;
    }

    public void onEditSelectedFormControl() {
        checkAndBuildItemList();
        clearAllRows();
        rebuildFormControl();

    }

    private void checkAndBuildItemList() {
         if(selectedFormControl == null) return;

        // Get the field type
        String fieldType = selectedFormControl.getFieldType();
        String dialogId = (fieldType.equalsIgnoreCase("select") ||
                (fieldType.equalsIgnoreCase("radiobtn"))?
                "listItemId":null);

        if(dialogId == null) return;
        optionType = fieldType;
        RequestContext.getCurrentInstance().execute("PF('"+dialogId+"').show('#{component.clientId}');");
    }

    public void onSelectFormControl(FormGroup formGroup, FormControl formControl, int ACTION_TYPE) {
        this.selectedFormControl = formControl;
        this.selectedFormGroup = formGroup;
        if(ACTION_TYPE == 0) { // Zero means delete the component
            this.selectedFormGroup.getFormControls().remove(selectedFormControl);
            selectedFormGroup.setModel(new DynaFormModel()); // Reset the model to solve row caching bug
            rebuildFormControl();
            editFieldDisplayed = false;
            return;
        }
        editFieldDisplayed = true;
    }

    public void addListItems() {
        if(selectedFormControl.getStrItemList() == null) return;

        switch (optionType) {
            case AppConstant.ListOptionType.DROP_DOWN: {
                selectItems = selectedFormControl.getSelectItemList();
                if(selectItems == null) selectItems = new ArrayList<>();
                selectItems.clear();

                for(String item : selectedFormControl.getStrItemList()) {
                    selectItems.add(new SelectItem(item.replace(" ", "_"), removeBracket(item)));
                }

                selectedFormControl.setSelectItemList(selectItems);
            }
            break;
            case AppConstant.ListOptionType.RADIO_BUTTON:
                selectItems = selectedFormControl.getSelectItemList();
                if(selectItems == null) selectItems = new ArrayList<>();
                selectItems.clear();

                for(String item : selectedFormControl.getStrItemList()) {
                    selectItems.add(new SelectItem(item.replace(" ", "_"), removeBracket(item)));
                }

                selectedFormControl.setRadioSelectItemList(selectItems);
        }


    }

    private String removeBracket(String item) {
        return item.replace("[","").replace("]","");
    }

    /*********************************************************************/
    /**                     Supporting Method(s)                        **/
    /*********************************************************************/
    private void initFieldTypes() {
        fieldTypes = new HashMap<>();
        Optional<List<FormFieldTypeDto>> fieldTypeList = templateOperationService.getFormFieldTypes();
        // Build the FieldType Map
        fieldTypeList.get().stream().forEach(ft -> fieldTypes.put(ft.getDisplayName(), ft.getComponentName()));
    }

    private void buildFormComponent(CustomFormDto customFormDto) {
        LOGGER.info("*** Building Dynamic Form for {}", customFormDto.getPolicyTypeDto().getName());
        selectItems = new ArrayList<>();
        formGroups = (utilOperationService.generateFormGroupObjectFromJson(
                customFormDto.getFormElementDefinitionDto().getTemplateDefinition()));
        buildForm();
    }

    private void buildForm() {
        for(FormGroup fg : formGroups) {
            fg.setModel(new DynaFormModel());

            for (FormControl frm : fg.getFormControls()) {
                frm.setStrItemList(new ArrayList<>());
                row = fg.getModel().createRegularRow();
                row.addLabel(""); // Leave blank to allow dynamic setting on the page
                row.addControl(frm, frm.getFieldType());
            }
        }
    }

    private void rebuildFormControl() {
        for (FormControl frm : selectedFormGroup.getFormControls()) {
            addNewRow();
            addRowLabel(""); // Leave blank to allow dynamic setting on the page
            addRowField(frm, frm.getFieldType());
        }
    }

    private void addNewRow() {
        row = selectedFormGroup.getModel().createRegularRow();
    }

    private void addRowLabel(final String label) {
        row.addLabel(label);
    }

    private void addRowField(final FormControl form, final String fieldType) {
        row.addControl(form, fieldType);
    }

    private void clearAllRows() {
        this.selectedFormGroup.getModel().getRegularRows().clear();
    }

    private CustomFormDto buildCustomDto() {
        LOGGER.info("*** Building the Form and Section JSON details for saving ***");
        CustomFormDto customFormDto = CustomFormDto.builder()
                .policyTypeDto(this.customFormDto.getPolicyTypeDto())
                .formElementDefinitionDto(
                        FormElementDefinitionDto.builder()
                                .id(this.customFormDto.getFormElementDefinitionDto().getId())
                                .policyTypeId(this.customFormDto.getPolicyTypeDto().getId())
                                .templateDefinition(
                                        utilOperationService.generateJsonObjectFromFormGroup(this.formGroups))
                                .build())
                .build();
        LOGGER.info("*** Successfully built Form/Section JSON Template ***");

        return customFormDto;
    }

    private void redirectToPage() {
        redirect(ENTITY_URL + "/type?id="+EncDec.INSTANCE.encryptAndEncode(customFormDto.getPolicyTypeDto().getId()));
    }

}