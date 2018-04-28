package com.cwg.egaming.domain.util;

import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: July 7/23/2016 2:47 AM
 */
public interface AppConstant {
    String[] BASE_PACKAGES_ARRAY = new String[]{"com.app.base", "com.cwg.egaming"};
    Character NEW_ENTITY = 'N';
    Character DELETE_ENTITY = 'D';
    Character SEEN_ENTITY = 'U';
    String BASE_PACKAGE = "com.cwg.egaming";
    String API_BASE_PACKAGE = "com.app.base";
    String FAILED_REQUEST = "Failed";
    String SUCCESSFUL_REQUEST = "Success";
    String REWRITE_BASE_PATH = "/WEB-INF/faces-views";
    String REWRITE_APP_BASE = REWRITE_BASE_PATH + "/app";
    String REWRITE_PUBLIC_BASE = REWRITE_BASE_PATH + "/public";
    //String APP_INDEX_PAGE = REWRITE_APP_BASE + "/index.jsf";
    String APP_INDEX_PAGE = REWRITE_PUBLIC_BASE + "/index.jsf";
    String PUBLIC_ENTITY_PATH_PAGE = REWRITE_PUBLIC_BASE + "/{path}/{page}.jsf";
    String APP_SINGLE_PATH_PAGE = REWRITE_APP_BASE + "/{path}.jsf";
    String PUBLIC_SINGLE_PATH_PAGE = REWRITE_PUBLIC_BASE + "/{path}.jsf";
    String APP_ENTITY_PARAM_PAGE = REWRITE_APP_BASE + "/{entity}/{page}.jsf";
    String APP_MULTIPLE_ENTITY_PARAM_PAGE = REWRITE_APP_BASE + "/{entity}/{path}/{page}.jsf";

    String SERVER_ERROR_VIEW_PAGE = REWRITE_APP_BASE + "/error";

    String GET_REQUEST = "GET";
    String POST_REQUEST = "POST";

    DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("MMM d yyyy  HH:mm a");
    DateTimeFormatter dateFormatNoDate = DateTimeFormatter.ofPattern("MMM d, yyyy");
    DateTimeFormatter dateFormatNoDate2 = DateTimeFormatter.ofPattern("yyyy-MM-d");
    DateTimeFormatter dateFormatYearOnly = DateTimeFormatter.ofPattern("yyyy");
    DateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");

    DecimalFormat decimalFormat = new DecimalFormat("#,###.00");

    enum Gender {
        Male,
        Female
    }

    interface RoleConstant {
        String API_CLIENT = "API_CLIENT";
        String SELF_SERVICE_CLIENT = "SELF_SERVICE_CLIENT";
        String DEFAULT_APP_GROUP = "B3B9A2A042664A3588409ECD5A5AB1E4";
    }

    interface AuthoritiesConstants {
        String AUTH_SERVICE_READ = "AUTH_SERVICE_READ";
        String AUTH_SERVICE_WRITE = "AUTH_SERVICE_WRITE";
        String API_CLIENT = "API_CLIENT";
        String ADMIN = "ROLE_ADMIN";
        String USER = "ROLE_USER";
        String ANONYMOUS = "ROLE_ANONYMOUS";

    }

    interface UserType {
        String SYSTEM_USER = "5CBCB39FE1CB4F169C5C11D44AD0BAB0";
        String DEFAULT_USER = "F117C2AB74F24D45992BA409F52CCC8F";
    }

    interface Group {
        String AGENT = "5C2F6DB28C6C4B13AD1346B7EFCF64C9";
        String DEFAULT = "B3B9A2A042664A3588409ECD5A5AB1E4"; // This represents the default group assigned to a user
    }

    interface PaymentType {
        String CASH = "3E977CCC646E4A688BAC108D98757C42";
        String BANK_TELLER = "3C9BFF9A3B044A05A9154B38F6D0F7DA";
        String ONLINE = "90CVFF9A3B044A05A9154B38F6D0Y09H";
        String WALLET = "2317AB314ADA4643AC3846E73EC5D77F";
    }

    interface ActivityType {
        String PAYMENT = "533BCA523F6E4C7AA409E60AC7CD8474";
        String REVIEW = "692BB853C3A74E42B22B1905C9806A46";
        String APPROVE = "6EEC17803CEA493AB4A057EAB71EF362";
        String ISSUANCE = "DF3E26533C6E4281B81784FAA6606F74";
    }

    interface PaymentMethod {
        String REMITA = "14EB22783A8A4820925CB047F39ABA6E";
    }

    interface PaymentCategory {
        String API_LEVEL = "API";
        String WEB_LEVEL = "WEB";
    }

    interface AttachmentType {
        String SYSTEM = "0C53F6226D224D879A6ED70669B2F2CA";
    }

    interface PaymentStatus {
        String PAID = "2DB901E5533A40CD90153E3CE93CAD1F";
        String NOT_PAID = "5399CB301B4E476BB0768150A470F552";
        String PARTIAL_PAYMENT= "58E87B5B45524E78A1A39CD0C79FCB0A";
        String PAID_OFFLINE = "FF3CAD37673A4539B2C041EC442CBFBD";
    }

    interface AppSettings {
        String WALLET_MINIMUM_BALANCE = "0019F790485748F88CEAA04C56DF61EC";
        String WALLET_MAXIMUM_BALANCE = "0024CB4B8EED4CD39546ADBAE3523D85";
    }

    interface SettlementStrategy {
        String PERCENTAGE = "8A56A299EE194E18BE49B0C2F05AC3B1";
        String FLAT_RATE = "CC01BCF7959A48AEBE8768091D8EE299";
    }

    interface BeneficiaryType {
        String PRIMARY = "C8168C8C5D3C42C1AB37AACCE420CB66";
        String OTHERS = "11";
    }

    interface BeneficiaryStatus {
        String ACTIVATED = "016BD24C29BE4D25B5E46418B33301BE";
        String DEACTIVATED = "07CB2E1F83A749C89710D4AB226EC554";
    }

    interface SettlementStatus {
        String SETTLED = "203E1E46081B470EA013D8FFC6C7BF4C";
        String OPEN = "8537483CCDBA4740B913C42C7AA23F87";
    }

    interface StakeholderType {
        String UNDERWRITER = "8BA8785B_848D";
        String BROKER = "8F794BCC_339F";
        String AGENT = "7446050B_A984";
        String STAKEHOLDER_ID[] = {"---", "E3E8DFD4E9C143019398E457A3167982",
                "F65C3DC6D233450794443A18EE173FDB", "8E9666632B8A4B609CE65263E1909528"};
        String STAKEHOLDER_NAME[] = {"---", "Proprietor", "Agent", "Bidder"};
        String DEFAULT_BANK = "0AE6F479EDE640F0A01AB91ACBA53200";
        String DEFAULT_COMPANY_TYPE = "8E9666632B8A4B609CE65263E1909528";
    }

    interface DocumentTypeAccess {
        boolean PUBLIC_ACCESS_VIEW = true;
        boolean PRIVATE_ACCESS_VIEW = false;
    }

    interface DocumentType {
        String DEMAND_NOTICE = "Demand Notice";
        String TENDER_RFP = "RFP";
    }

    interface RegexType {
        // The R represent what is to be replaced
        String FILE_UPLOAD_ALLOW_TYPES = "/(\\.|\\/)(R)$/";
    }

    enum EvaluationType {
        AGENT_REGISTRATION,
        POLICY_PURCHASE
    }

    interface RegistrationStatus {
        int PENDING = 1;
        int REVIEW = 2;
        int APPROVE = 3;
        int DECLINE = 4;
        int ALL = 5;
    }


    interface CountryConstant {
        String NIGERIA = "575ecf9fd8f29";
    }

    interface NotificationType {
        String EMAIL = "4433DA8F6DB947A6BE6D55411C3C4R65";
        String SMS = "7833DA8F6DB947A6BE6D55411C3C1Y66";
        String SYSTEM_NEW_USER = "9933DA8F6DB947A6BE6D55411C3C1Y66";
        String SYSTEM_NEW_PURCHASE = "1233DA8F6DB947A6BE6D55411C3C1Y66";
    }

    interface NotificationRoute {
        String IMMEDIATE = "notification.send.now";
    }

    interface ListOptionType {
        String DROP_DOWN = "select";
        String RADIO_BUTTON = "radiobtn";
        String CHECK_BOX = "onemenu";
    }

    enum SettlementOptions {
        SPLIT_AND_SETTLE,
        SPLIT_ONLY;
    }

    enum ReportType
    {
        ALL_DOCUMENT("All_Document"),
        EXPIRED_DOCUMENT("expired_Document"),
        VALID_DOCUMENT("valid_Document"),
        PAID_APPLICATION("paid_application"),
        UNPAID_APPLICATION("ubpaid_application"),
        PROPRIETOR("Proprietor"),
        AGENT("Agent");

        private String report_type;

        ReportType(String report_type) {
            this.report_type = report_type;
        }

        public String getReport_type() {
            return this.report_type;
        }
    }

    enum NotificationTemplateType {
        CONTACT_US,
        INVOICE,
        PAYMENT_RECEIPT,
        SETTLEMENT_RECEIPT,
        PASSWORD_RESET,
        ACCOUNT_ACTIVATION,
        SYSTEM_SETTLEMENT_REPORT,
        SYSTEM_EMPTY_SETTLEMENT_REPORT,
        USER_CREATION,
        STAKEHOLDER_REGISTRATION,
        TRANSACTION_ALERT,
        NEW_POLICY,
        POLICY_NOTIFICATION_BEFORE_EXPIRY,
        POLICY_NOTIFICATION_AFTER_EXPIRY,
        APPROVED_POLICY_PAYMENT,
        EMAIL_CONFIRMATION_CODE,
        TENDER_DOCUMENT

    }

    enum UserAccountNotificationType {
        FIRST_TIME_LOGIN,
        PASSWORD_CHANGE
    }

    enum UserAccountManagementNotificationType {
        FIRST_TIME_LOGIN("New Account Creation"),
        PASSWORD_CHANGE("User Account Password Change"),
        ACCOUNT_ACTIVATION("User Account Activation");

        private String userAccountType;

        UserAccountManagementNotificationType(String userAccountType) {
            this.userAccountType = userAccountType;
        }

        public String getUserAccountType() {
            return this.userAccountType;
        }
    }

    enum EntityType {
        USER_EMAIL,
        USER_EMAIL_OR_PHONE,
        USER_PHONE,
        AGENT,
        POLICY
    }

    enum FeeStrategy {
        PERCENTAGE,
        FLAT,
        PER;
    }

    enum FormOperationType {
        SAVE_FORM_DEFINITION,
        SAVE_UPDATED_FORM_DEFINITION,
        SAVE_FORM_ENTRY,
        SAVE_UPDATED_FORM_ENTRY;
    }

    enum FormFieldType {
        NUMERIC("numeric"),
        CURRENCY("currency"),
        SELECT("select"),
        CALENDAR("calendar");

        private String formFieldType;

        FormFieldType(String formFieldType) {
            this.formFieldType = formFieldType;
        }

        public String getFormFieldType() {
            return this.formFieldType;
        }
    }

    enum RelationalOperator {
        EQUALS("=="),
        GREATERTHANOREQUAL(">="),
        LESSTHANOREQUAL("<="),
        GREATERTHAN(">"),
        LESSTHAN("<"),
        NOTEQUALS("!=");


        private String operatorType;

        RelationalOperator(String value) { operatorType = value; }

        public String getOperatorType() {
           return operatorType;
        }
    }
}
