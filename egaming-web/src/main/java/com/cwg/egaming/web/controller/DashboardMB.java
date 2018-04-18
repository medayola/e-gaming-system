package com.cwg.egaming.web.controller;


import com.cwg.egaming.domain.AppGroup;
import com.cwg.egaming.domain.dto.*;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.domain.util.EncDec;
import com.cwg.egaming.service.custom.DashboardService;
import com.cwg.egaming.service.dto.CustomAgentDto;
import com.cwg.egaming.service.dto.CustomUserDto;
import com.cwg.egaming.service.gen.AppGroupService;
import com.cwg.egaming.web.util.BaseBackingBean;
import lombok.Getter;
import lombok.Setter;
import org.primefaces.model.DashboardColumn;
import org.primefaces.model.DashboardModel;
import org.primefaces.model.DefaultDashboardColumn;
import org.primefaces.model.DefaultDashboardModel;
import org.primefaces.model.chart.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.ZonedDateTime;
import java.time.temporal.WeekFields;
import java.util.*;


/**
 *	DashboardMB by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 *
 */
@Component
@Scope("view")
public class DashboardMB extends BaseBackingBean implements Serializable {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(DashboardMB.class);

    /*@Autowired private DashboardService dashboardService;
    @Getter@Setter private DashboardDto dashboardDto;*/
    @Getter@Setter private DashboardModel dashboardModel;
    @Getter@Setter private DonutChartModel donutChartModel;
    @Getter@Setter private String option = "total";

    @Autowired private AppGroupService appGroupService;
    @Autowired private DashboardService dashboardService;

    private BigDecimal largest;
    private String title = "EGMS Revenue";

    //===================PIE/BAR CHART======================//
    @Getter@Setter private BarChartModel barChartModel;
    /*@Getter@Setter private HorizontalBarChartModel horizontalBarChartModel;
    @Getter@Setter private PieChartModel pieChartModel;
    @Getter@Setter private PieChartModel appUserPieChartModel;
    @Getter@Setter private BarChartModel appUserBarChartModel;
    @Getter@Setter private BarChartModel appRoleBarChartModel;
    @Getter@Setter private BarChartModel appUserDetailsBarChartModel;
    @Getter@Setter private BarChartModel companyTypeBarChartModel;
    @Getter@Setter private BarChartModel appGroupBarChartModel;
    @Getter@Setter private CartesianChartModel cartChart;
*/
    //=====================AGENT DETAILS=====================//
    private Map<String, Integer> registrationCount;
    @Getter@Setter private List<CustomAgentDto> customAgentDtoList;
    @Getter@Setter private CustomAgentDto selectedCustomAgentDto;
    private List<CustomAgentDto> allCustomAgentDto;
    @Getter private String stakeholderTitle;

    /*@Getter@Setter private PreAgentRegDto preAgentRegDto;
    @Getter@Setter private PreAgentRegDto selectedPreAgentRegDto;
    @Getter@Setter private List<PreAgentRegDto> preAgentRegDtoList;

    @Getter@Setter private AgentRegStatusDto agentRegStatusDto;
    @Getter@Setter private AgentRegStatusDto selectedAgentRegStatusDto;
    @Getter@Setter private List<AgentRegStatusDto> agentRegStatusDtoList;

    @Getter@Setter private AppRoleDto appRoleDto;
    @Getter@Setter private  List<AppRoleDto> appRoleDtoList;
    @Getter@Setter private AppUserDto appUserDto;
    @Getter@Setter private  AppUserDto selectedAppUserDto;
    @Getter@Setter private  List<AppUserDto> appUserListDto;
    @Getter@Setter private AppUserTypeDto selectedAppUserTypeDto;
    @Getter @Setter private AppUserDetailDto appUserDetailDto;
    @Getter@Setter private  List<CustomUserDto> userDtoList;
    @Getter@Setter private  AppUserPermissionDto appUserPermissionDto;
    @Getter@Setter private  List<AppUserPermissionDto> appUserPermissionDtoList;
    @Getter@Setter private  AppUserLoginHistoryDto appUserLoginHistoryDto;
    @Getter@Setter private  List<AppUserLoginHistoryDto> appUserLoginHistoryDtoList;

    @Getter@Setter private AppUserTypeDto appUserType;
    @Getter@Setter private AppUserTypeDto selectedAppUserType;
    @Getter@Setter private List<AppUserTypeDto> appUserTypeList;

    @Getter@Setter private AppGroup appGroup;
    @Getter@Setter private List<AppGroup> appGroupList;

    @Getter@Setter private CompanyTypeDto companyType;
    @Getter@Setter private CompanyTypeDto selectedCompanyType;
    @Getter@Setter private List<CompanyTypeDto> companyTypeList;
*/


    public void initDashboardContent() {
        /*if(dashboardService != null) {
            LOGGER.info("Start building the dashboard content...");
            dashboardDto = dashboardService.createDashboard();
            LOGGER.info("Finished building the dashboard content... {}", dashboardDto.toString());
        }*/
        createWidgetReport();
        createBarChartModel();
    }

    private void createWidgetReport() {
        registrationCount = dashboardService.retrieveStakeholderRegistrationCount();

        LOGGER.info("No of Registration Count {}", registrationCount.size());

    }

    public void initStakeholderDetails(String category) {
        Optional<List<CustomAgentDto>> customAgentDtos = dashboardService.retrieveAllStakeholder();

        allCustomAgentDto = (customAgentDtos.isPresent())? customAgentDtos.get() : new ArrayList<>();

        filterAgentListByCategory(category, initCustomAgentDto());
    }

    public Integer getRegistrationCount(String contentType) {
        return registrationCount.get(contentType);
    }

    public void filterAgentListByCategory(String category, CustomAgentDto customAgentDto) {

        stakeholderTitle = category;
        selectedCustomAgentDto = customAgentDto;

        customAgentDtoList = dashboardService.retrieveStakeholderByCategory(
                allCustomAgentDto,
                category,
                selectedCustomAgentDto.getPreAgentRegDto().getProfileName());

    }

    public void redirectToTransactionPage(CustomAgentDto entity, String url) {
        redirect(url + encryptAndEncodeItem(entity.getPreAgentRegDto().getId()));
    }


    public Object getReportItem(String key) {
        return registrationCount.get(key);
    }




    private void createBarChartModel() {
        barChartModel = initBarModel();
        barChartModel.setTitle(title);
        barChartModel.setAnimate(true);
        barChartModel.setLegendPosition("ne");
        barChartModel.setShadow(true);
        barChartModel.setShowPointLabels(true);
        barChartModel.setShowDatatip(true);
        BigDecimal maxValue = roundUpLargest(largest);
        Axis yAxis = barChartModel.getAxis(AxisType.Y);
        yAxis.setMin(0);
        yAxis.setTickInterval(""+(maxValue.doubleValue() / 5));
        yAxis.setTickFormat("%'.0f");
        yAxis.setMax(maxValue);
//        barChartModel.getAxis(AxisType.X).setTickAngle(-60);
    }

    private BarChartModel initBarModel() {
        BarChartModel model = new BarChartModel();
        Map<String, List<Object[]>> revenue = fetchChartData();

        largest = new BigDecimal(0.0);

        revenue.forEach((name, data) -> {
            ChartSeries revenueSeries = new ChartSeries();

            String label = name;
            label = (label.length() <= 10)?label:label.substring(0, 10);

            revenueSeries.setLabel(label);
            data.forEach(rev -> {

                revenueSeries.set(name.equals(rev[0])?" ":rev[0], new BigDecimal(rev[1].toString()));
                largest = getLargest(new BigDecimal(rev[1].toString()));

            });

            model.addSeries(revenueSeries);

        });

        return model;
    }

    public Map<String, List<Object[]>> fetchChartData() {

       Map<String, List<Object[]>> resultSet;
        ZonedDateTime zonedDateTime = ZonedDateTime.now();

        switch (option) {
            case "month": {
                resultSet = dashboardService.retrieveRevenueByMonthRange(
                        zonedDateTime.toLocalDate(), zonedDateTime.toLocalDate());

                title = zonedDateTime.getMonth().name() + " " +zonedDateTime.getYear();
            }
                break;
            case "week": {
                resultSet = dashboardService.retrieveRevenueByWeekRange(
                        ZonedDateTime.now().toLocalDate(), ZonedDateTime.now().toLocalDate());

                title = "(Weekly)" + zonedDateTime.getMonth().name() + " " +zonedDateTime.getYear();
            }
                break;
            case "day": {
                resultSet = dashboardService.retrieveRevenueByDailyRange(
                        ZonedDateTime.now().toLocalDate(), ZonedDateTime.now().toLocalDate());

                title = "WEEK " + zonedDateTime.get(WeekFields.ISO.weekOfMonth()) + " of " +
                        zonedDateTime.getMonth().name() + " " +zonedDateTime.getYear();
            }
                break;
            default: resultSet = dashboardService.retrieveTotalRevenue();
        }

        return resultSet;

    }

    private BigDecimal getLargest(BigDecimal bigDecimal) {
        return (largest.compareTo(bigDecimal) <= 0)? bigDecimal : largest;
    }

    private BigDecimal roundUpLargest(BigDecimal bigDecimal) {
        BigDecimal rounded = bigDecimal.round(new MathContext(1));

        String newValue = "1" + rounded.toPlainString().substring(1);
        return rounded.add(new BigDecimal(newValue));
    }

    public void initChartValueEvent() {
        LOGGER.info("Selected Option is {}", option);
        createBarChartModel();
    }

    private CustomAgentDto initCustomAgentDto() {
        return CustomAgentDto.builder()
                .preAgentRegDto(PreAgentRegDto.builder().build())
                .agentTypeDto(AgentTypeDto.builder().build())
                .companyTypeDto(CompanyTypeDto.builder().build())
                .build();
    }

   /* public static void main(String[] args) {
        System.out.println("Id" + EncDec.INSTANCE.encryptAndEncode("88413EA86B0F4B53A7492899019FACA5"));
    }*/
    /*public void initDashboardModel(){
        // Initialize the dashboard model
        createDonutModels();
        this.dashboardModel = new DefaultDashboardModel();
        // Initialize the dashboard column #1
        DashboardColumn column1 = new DefaultDashboardColumn();
        // Initialize the dashboard column #2
        DashboardColumn column2 = new DefaultDashboardColumn();
        // Initialize the dashboard column #3

        column1.addWidget("User");

        column2.addWidget("Agents");

        // Add columns into your model
        this.dashboardModel.addColumn(column1);
        this.dashboardModel.addColumn(column2);
    }



    private void createDonutModels() {
        donutChartModel = initDonutModel();
        donutChartModel.setTitle("Total Agents");
        donutChartModel.setLegendPosition("w");

    }

    private DonutChartModel initDonutModel() {
        DonutChartModel model = new DonutChartModel();

        Optional<List<PreAgentRegDto>> preAgentRegDtoListOptional;
        preAgentRegDtoListOptional = dashboardService
                .retrieveAllAgentRegistration();
        Map<String, Number> circle = new LinkedHashMap<String, Number>();
        circle.put("Total Agent", preAgentRegDtoListOptional.get().size());

        model.addCircle(circle);

        return model;
    }

    private PieChartModel createPieModel(){
        pieChartModel = new PieChartModel();

        Optional<List<PreAgentRegDto>> preAgentRegDtoListOptional;
        preAgentRegDtoListOptional = dashboardService
                .retrieveAllAgentRegistrationByStatus (AppConstant.RegistrationStatus.PENDING);;
        pieChartModel.set("Pending",preAgentRegDtoListOptional.get().size());
        preAgentRegDtoListOptional = dashboardService
                .retrieveAllAgentRegistrationByStatus (AppConstant.RegistrationStatus.APPROVE);;
        pieChartModel.set("Approved",preAgentRegDtoListOptional.get().size());
        preAgentRegDtoListOptional = dashboardService
                .retrieveAllAgentRegistrationByStatus (AppConstant.RegistrationStatus.DECLINE);;
        pieChartModel.set("Declined",preAgentRegDtoListOptional.get().size());

        pieChartModel.setTitle("Agent Registration Status");
        pieChartModel.setLegendPosition("w");

        return pieChartModel;
    }

    private PieChartModel createAppUserPieModel(){
        appUserPieChartModel = new PieChartModel();

        appUserPieChartModel.set("Login History",20);
        appUserPieChartModel.set("Permission",60);
        appUserPieChartModel.set("User Group",8);

        appUserPieChartModel.setTitle("App User");
        appUserPieChartModel.setLegendPosition("w");

        return appUserPieChartModel;
    }

    private BarChartModel initBarChart(){
        BarChartModel model = new BarChartModel();

        ChartSeries approved = new ChartSeries();
        approved.setLabel("Approved");
        approved.set("AG", 120);



        ChartSeries pending = new ChartSeries();
        pending.setLabel("Pending");
        pending.set("AG", 72);


        ChartSeries declined = new ChartSeries();
        declined.setLabel("Declined");
        declined.set("AG",45);

        model.addSeries(approved);
        model.addSeries(declined);
        model.addSeries(pending);

        return model;
    }

    private BarChartModel initAppUserBarChart(){
        BarChartModel model = new BarChartModel();

        ChartSeries loginHistory = new ChartSeries();
        loginHistory.setLabel("Login History");
        loginHistory.set("L", 220);


        ChartSeries permission = new ChartSeries();
        permission.setLabel("Permission");
        permission.set("P", 10);


        ChartSeries groupUser = new ChartSeries();
        groupUser.setLabel("User Group");
        groupUser.set("G",15);

        model.addSeries(loginHistory);
        model.addSeries(permission);
        model.addSeries(groupUser);

        return model;
    }

    private BarChartModel initAppGroupRoleBarChart(){
        BarChartModel model = new BarChartModel();

        if (appGroupService != null) {
            appGroupList = appGroupService.findAll();
        }

        ChartSeries group = new ChartSeries();

        Map<Object, Number> appGroupMap = new HashMap<>();
        for (AppGroup appGroup : appGroupList) {
            Optional<List<AppGroupRoleDto>> appGroupRoles = dashboardService.getAppGroupRoleByAppGroup(appGroup.getName());
            //String last3Characters = role.getId().substring(role.getId().length()-3);
            appGroupMap.put(appGroup.getName().substring(0,3), appGroupRoles.get().size());
            group.setData(appGroupMap);
            model.addSeries(group);
        }
        model.addSeries(group);
        return model;
    }

    public BarChartModel initUserTypeBarModel(){
        ChartSeries roles = new ChartSeries();
        BarChartModel model = new BarChartModel();

        Optional<List<AppUserTypeDto>> appUserTypeDtoOptional = dashboardService.retrieveAllAppUserType();
        List<AppUserTypeDto> appUserTypeDtoList = appUserTypeDtoOptional.get();
        Map<Object, Number> roleMap = new HashMap<>();
        for (AppUserTypeDto userType : appUserTypeDtoList) {
            Optional<List<AppUserDetailDto>> appUserDetailDtoList = dashboardService.retrieveAppUserDetailByUserType(userType);
            //String last3Characters = role.getId().substring(role.getId().length()-3);
            roleMap.put(userType.getName().substring(0,3), appUserDetailDtoList.get().size());
            roles.setData(roleMap);
            model.addSeries(roles);
        }
        model.addSeries(roles);

        return model;
    }

    public BarChartModel initCompanyTypeBarModel(){
        ChartSeries agentsSeries = new ChartSeries();
        BarChartModel model = new BarChartModel();

        Optional<List<CompanyTypeDto>> companyTypeDtosOptional = dashboardService.retrieveAllCompanyType();
        List<CompanyTypeDto> companyTypeDtoList = companyTypeDtosOptional.get();
        Map<Object, Number> agentMap = new HashMap<>();
        for (CompanyTypeDto companyType : companyTypeDtoList) {
            Optional<List<PreAgentRegDto>> appUserDetailDtoList = dashboardService.retrieveAgentByCompanyType(companyType.getId());
            //String last3Characters = role.getId().substring(role.getId().length()-3);
            agentMap.put(companyType.getName().substring(0,3), appUserDetailDtoList.get().size());
            agentsSeries.setData(agentMap);
            model.addSeries(agentsSeries);
        }
        model.addSeries(agentsSeries);

        return model;
    }

    public BarChartModel initAppUserLoginDetailsBarModel(){

        BarChartModel model = new BarChartModel();
        Optional<List<AppUserLoginHistoryDto>> appUserLoginHistoryDtoList;
        ChartSeries group = new ChartSeries();
        group.setLabel("Login Details");
        appUserLoginHistoryDtoList = dashboardService.retrieveLoginDetailsByFailedLogin(getCurrentAppUserDto().getAppUser());
        group.set("Failed", appUserLoginHistoryDtoList.get().size());
        appUserLoginHistoryDtoList = dashboardService.retrieveLoginDetailsBySuccessfulLogin(getCurrentAppUserDto().getAppUser());
        group.set("Successful", appUserLoginHistoryDtoList.get().size());

        model.addSeries(group);

        return model;

    }

    private void createBarModel() {
        barChartModel = initBarChart();

        barChartModel.setTitle("Agent Status");
        barChartModel.setShowDatatip(true);

        // barChartModel.setLegendPosition("se");

        Axis xAxis = barChartModel.getAxis(AxisType.X);
        xAxis.setLabel("Agents");

        Axis yAxis = barChartModel.getAxis(AxisType.Y);
        yAxis.setLabel("Count");


        yAxis.setMin(0);
        yAxis.setMax(500);
    }

    private void createAppGroupBarModel() {
        appGroupBarChartModel = initAppGroupRoleBarChart();

        appGroupBarChartModel.setTitle("App Group");
        // barChartModel.setLegendPosition("se");

        Axis xAxis = appGroupBarChartModel.getAxis(AxisType.X);
        xAxis.setLabel("Group");

        Axis yAxis = appGroupBarChartModel.getAxis(AxisType.Y);
        yAxis.setLabel("Role");


        yAxis.setMin(0);
        yAxis.setMax(30);
    }

    private void createAppUserBarModel() {
        appUserBarChartModel = initAppUserBarChart();

        appUserBarChartModel.setTitle("App User");
        // barChartModel.setLegendPosition("se");

        Axis xAxis = appUserBarChartModel.getAxis(AxisType.X);
        xAxis.setLabel("AppUser");

        Axis yAxis = appUserBarChartModel.getAxis(AxisType.Y);
        yAxis.setLabel("Number");


        yAxis.setMin(0);
        yAxis.setMax(500);
    }

    private void createLoginDetailsBarModel() {

        appRoleBarChartModel = initAppUserLoginDetailsBarModel();

        appRoleBarChartModel.setTitle("Login Summary");
        // barChartModel.setLegendPosition("se");

        Axis xAxis = appRoleBarChartModel.getAxis(AxisType.X);
        xAxis.setLabel("Role");

        Axis yAxis = appRoleBarChartModel.getAxis(AxisType.Y);
        yAxis.setLabel("Number Of Permission");


        yAxis.setMin(0);
        yAxis.setMax(500);
    }

    private void createAppUserDetailsBarModel() {

        appUserDetailsBarChartModel = initUserTypeBarModel();

        appUserDetailsBarChartModel.setTitle("AppUser Details");

        Axis xAxis = appUserDetailsBarChartModel.getAxis(AxisType.X);
        xAxis.setLabel("User Type");

        Axis yAxis = appUserDetailsBarChartModel.getAxis(AxisType.Y);
        yAxis.setLabel("Number Of User");


        yAxis.setMin(0);
        yAxis.setMax(10);
    }

    private void createCompanyTypeBarModel() {

        companyTypeBarChartModel = initCompanyTypeBarModel();

        companyTypeBarChartModel.setTitle("Company Type");

        Axis xAxis = companyTypeBarChartModel.getAxis(AxisType.X);
        xAxis.setLabel("Company Type");

        Axis yAxis = companyTypeBarChartModel.getAxis(AxisType.Y);
        yAxis.setLabel("Number Of Agent");


        yAxis.setMin(0);
        yAxis.setMax(10);
    }


    public void initUsersList(){

        if(dashboardService != null) {
            Optional<List<CustomUserDto>> customUserDtosList =
                    dashboardService.retrieveAllAppUser();


            if(customUserDtosList.isPresent())
                userDtoList= customUserDtosList.get();
            else
                userDtoList = new ArrayList<>();
        }
    }

    public void initAgentList(){
        if(dashboardService!=null){
            Optional<List<PreAgentRegDto>> preAgentRegDtoListOptional;
            preAgentRegDtoListOptional = dashboardService
                    .retrieveAllAgentRegistration();

            this.preAgentRegDtoList = (preAgentRegDtoListOptional.isPresent())?
                    preAgentRegDtoListOptional.get():new ArrayList<>();
        }
    }

    public void initPieModel(){

        initUsersList();
        initAgentList();
        createPieModel();
        createBarModel();
        createAppUserBarModel();
        createAppUserPieModel();
        createAppGroupBarModel();
        createLoginDetailsBarModel();
        createAppUserDetailsBarModel();
        createCompanyTypeBarModel();

    }*/

    /*private void createBarChartModel() {
        barChartModel = initBarModel();
        barChartModel.setTitle("EGMS Revenue");
        barChartModel.setAnimate(true);
//        barChartModel.setLegendPosition("z");
        barChartModel.setShadow(true);
        barChartModel.setShowPointLabels(true);
        barChartModel.setShowDatatip(true);
        BigDecimal maxValue = roundUpLargest(largest);
        Axis yAxis = barChartModel.getAxis(AxisType.Y);
        yAxis.setMin(0);
        yAxis.setTickInterval(""+(maxValue.doubleValue() / 5));
        yAxis.setTickFormat("%'.0f");
        yAxis.setMax(maxValue);
//        barChartModel.getAxis(AxisType.X).setTickAngle(-60);
    }

    private BarChartModel initBarModel() {
        BarChartModel model = new BarChartModel();
        List<Object[]> revenue = fetchChartData();

        ChartSeries revenueSeries = new ChartSeries();
        largest = new BigDecimal(0.0);

        revenue.forEach(rev -> {
            String label = rev[0].toString();
            label = (label.length() <= 10)?label:label.substring(0, 10);
            revenueSeries.set(label, new BigDecimal(rev[1].toString()));

            largest = getLargest(new BigDecimal(rev[1].toString()));
        });

        String seriesColor = "4bb2c5,58BA27,FFCC33,F74A4A";

        model.setSeriesColors(seriesColor);
        model.setExtender("ext");
        model.addSeries(revenueSeries);

        return model;
    }*/

    /*public List<Object[]> fetchChartData() {

        Optional<List<Object[]>> resultSet = Optional.empty();

        switch (option) {
            case "month": resultSet = dashboardService.retrieveRevenueByMonthRange(
                    ZonedDateTime.now().toLocalDate(), ZonedDateTime.now().toLocalDate());
                break;
            case "week": resultSet = dashboardService.retrieveTotalRevenue();
                break;
            case "day": resultSet = dashboardService.retrieveTotalRevenue();
                break;
            default: resultSet = dashboardService.retrieveTotalRevenue();
        }

        return (resultSet.isPresent())?resultSet.get() : new ArrayList<>();

    }*/

}