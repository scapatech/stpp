package com.scapatech.http.remedy;

public class Constants 
{
    public static final String HTTP_REQUEST_REG_EXP = "^([^\\s]+)\\s+([^\\s]+)\\s+([^\\r]+)\\r\\n(.*\\r\\n\\r\\n)(.*)"; 
    
    public static final int REMEDY_MID_TIER_6_3 = 1;
    public static final int REMEDY_MID_TIER_7_0_0 = 2;
    public static final int REMEDY_MID_TIER_7_0_1 = 3;
    
    public static final String GET_ENTRY_LIST = "GetEntryList";
    public static final String SET_ENTRY_LIST = "SetEntryList";
    public static final String GET_ENTRY = "GetEntry";
    public static final String SET_ENTRY = "SetEntry";
    public static final String GET_SQL_ENTRY_LIST = "GetSQLEntryList";
    public static final String DELETE_ENTRY = "DeleteEntry";
    public static final String COMPILE_QUALIFICATION = "CompileQualification";
    public static final String COMPILE_EXTERNAL_QUALIFICATION = "CompileExternalQualification";
    public static final String SERVER_RUN_PROCESS = "ServerRunProcess";
    public static final String EXPAND_MENU = "ExpandMenu";
    public static final String GET_MENU_DEFINITION = "GetMenuDefinition";
    public static final String GET_ARUSER_PREFERENCE = "GetARUserPreference";
    public static final String SET_ARUSER_PREFERENCE = "SetARUserPreference";
    public static final String REFRESH_ARUSER_PREFERENCES = "RefreshARUserPreferences";
    public static final String GET_URL_FOR_FORM = "GetURLForForm";
    public static final String GET_TABLE_ENTRY_LIST = "GetTableEntryList";
    public static final String GET_QBE_TABLE_ENTRY_LIST = "GetQBETableEntryList";
    public static final String GET_GUIDE_SERVER_AND_FORM = "GetGuideServerAndForm";
    public static final String GET_CURRENCY_EXCHANGE_RATES = "GetCurrencyExchangeRates";
    public static final String GET_PUSH_FIELD_TYPES = "GetPushFieldTypes";
    public static final String GET_SERVER_TIMESTAMP = "GetServerTimestamp";
    public static final String MARK_ALERT = "MarkAlert";
    public static final String PARSE_AND_ENCODE_QUALIFIER = "ParseAndEncodeQualifier";
    public static final String PARSE_AND_EVALUATE_QUALIFIER = "ParseAndEvaluateQualifier";
    public static final String GET_FIELD_DEFAULTS = "GetFieldDefaults";
    public static final String SET_OVERRIDE = "SetOverride";
    public static final String SAVE_SEARCH = "SaveSearch";
    public static final String DELETE_SEARCH = "DeleteSearch";
    public static final String SAVE_TABLE_SETTINGS = "SaveTableSettings";
    public static final String EXECUTE_SERVICE = "ExecuteService";       
}