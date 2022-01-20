package com.scapatech.controller.mediator;

import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ParameterFinderConfig{
	private Displayer displayer = null;
	private boolean verbose = false;
	private String requestPattern = null;
	private String responsePattern = null;
	private int minimumParameterLength = -1;
	private boolean ignoreReqHeader = false;
	private boolean ignoreReqBody = false;
	private boolean ignoreRespHeader = false;
	private boolean ignoreRespBody = false;
	private boolean parameterizeAll = false;
	private boolean removeUnused = true;
	private boolean findMultipleOccurrences = true;
	private int parameterScope = CALL_SCOPE;
	private boolean reuseParameter = true;
	private boolean printValue = false;
	private String parameterName = null;
	private ArrayList <String> includeResponses = new ArrayList <String>();
	private ArrayList <String> includeRequests = new ArrayList <String>();
	private ArrayList <String> includeContentType = new ArrayList <String>();
	private ArrayList <String> ignoreDataDescriptions = new ArrayList <String>();
	private String includeResponseList = ""; 
	private String includeRequestList = includeResponseList;
	private String includeContentTypeList = "";
	private String includeResponseListDefault = "webGET,webPOST"; //TODO web specific set defaults to make sense
	private String includeRequestListDefault = includeResponseList;//set defaults to make sense
	//private String includeContentTypeListDefault = ""; //no defaults - do not enforce unless specified explicitly; could be e.g "text/plain,text/html"
	private String includeContentTypeListJSONDefault = "application/json,text/json,text/x-json";
	private String ignoreDataDescriptionList = "Description,Host,Port,Version";
	private int parseMode = 0;
	private int ruleMode = 0;
	
	public static final String DIV = "__SCAPA_DIV__";
	
	public static final int PARAMETER_MIN_LENGTH = 256;

	public static final int CALL_SCOPE = 1;
	public static final int TASK_SCOPE = 2;
	public static final int RULES_SCOPE = 3;
	
	public static final int START_END_PARSE = 1;
	public static final int REGEX_PARSE = 2;
	public static final int JSON_PARSE = 3;
	
	public static final int REQUEST_MODE = 1;
	public static final int RESPONSE_MODE = 2;
	public static final int DUAL_MODE = 3;
	
	public static final int ERROR_MESSAGE = 0;
	public static final int WARNING_MESSAGE = 1;
	public static final int INFO_MESSAGE = 2;
	public static final int VERBOSE_MESSAGE = 3;
	public static final int DEBUG_MESSAGE = 4;
	
	private enum options {
		VERBOSE,
		REQUEST_PATTERN,
		RESPONSE_PATTERN,
		REQUEST_PATTERN_JSON,
		RESPONSE_PATTERN_JSON,
		RESPONSE_PATTERN_REGEX,
		MINIMUM_PARAMETER_LENGTH,
		PARAMETERIZE_ALL,
		IGNORE_REQ_HEADER,
		IGNORE_REQ_BODY,
		IGNORE_RESP_HEADER,
		IGNORE_RESP_BODY,
		IGNORE_REQ_DATA,
		REMOVE_UNUSED,
		FIND_MULTIPLE_OCCURRENCES,
		PARAMETER_SCOPE,
		REUSE_PARAMETER,
		PRINT_VALUE,
		PARAMETER_NAME,
		INCLUDE_CALLS,
		INCLUDE_RESPONSES,
		INCLUDE_REQUESTS,
		INCLUDE_CONTENT_TYPES;
		 public static boolean contains(String s)
		  {
		      for(options option:values())
		           if (option.name().equals(s)) 
		              return true;
		      return false;
		  } 
	};

	protected ParameterFinderConfig(String s,Displayer dis){//, boolean getVerbose, boolean DEBUG){
		displayer = dis;
			
		String regExpVerbose = "VERBOSE=(.*?)"+DIV;	//get verbose only
		Pattern pVerbose = Pattern.compile(regExpVerbose, Pattern.DOTALL);
		Matcher mVerbose = pVerbose.matcher(s);
		if(mVerbose.find())
			verbose = Boolean.parseBoolean(mVerbose.group(1));
		
		String regExp = "(\\w+)=(.*?)"+DIV;	//get all
		Pattern p = Pattern.compile(regExp, Pattern.DOTALL);
		Matcher m = p.matcher(s);
		if(!m.find()) {
			echo("Found no configruation options!");
			return;
		}
		
		do{
			if ( !options.contains(m.group(1)) ){
					echo("Unknown configuration option: '"+m.group(1)+"' with a value of '"+m.group(2)+"'");
					break;
			}
			
			String value = m.group(2);
			if(verbose) echo("Read configuration option: '"+m.group(1)+"' with a value of '"+value+"'");
			
			switch(options.valueOf(m.group(1))){
				case VERBOSE:
					verbose = Boolean.parseBoolean(value);
			        break;
			    case REQUEST_PATTERN:
			    	ruleMode = REQUEST_MODE;
					parseMode = START_END_PARSE;
					requestPattern = value;
			        break;
			    case RESPONSE_PATTERN:
			    	ruleMode = RESPONSE_MODE;
					parseMode = START_END_PARSE;
					responsePattern = value;
			        break;
			    case REQUEST_PATTERN_JSON:
					ruleMode = REQUEST_MODE;
					parseMode = JSON_PARSE;
					requestPattern = value;
			        break;  
			    case RESPONSE_PATTERN_JSON:
					ignoreRespHeader = true;
					ruleMode = RESPONSE_MODE;
					parseMode = JSON_PARSE;
					responsePattern = value;
			        break;
			    case RESPONSE_PATTERN_REGEX:
					ruleMode = RESPONSE_MODE;
					parseMode = REGEX_PARSE;
					responsePattern = value;
			        break;
			    case MINIMUM_PARAMETER_LENGTH:
			    	minimumParameterLength = Integer.parseInt(value);
			        break;
			    case PARAMETERIZE_ALL:
					parameterizeAll = Boolean.parseBoolean(value);
			        break;
			    case IGNORE_REQ_HEADER:
			    	ignoreReqHeader = Boolean.parseBoolean(value);
			        break;
			    case IGNORE_REQ_BODY:
			    	ignoreReqBody = Boolean.parseBoolean(value);
			        break;
			    case IGNORE_RESP_HEADER:
			    	ignoreRespHeader = Boolean.parseBoolean(value);
			        break;
			    case IGNORE_RESP_BODY:
			    	ignoreRespBody = Boolean.parseBoolean(value);
			        break;
			    case IGNORE_REQ_DATA:
			    	ignoreDataDescriptionList = value;
			        break;
			    case REMOVE_UNUSED:
			    	removeUnused = Boolean.parseBoolean(value);
			        break;
			    case FIND_MULTIPLE_OCCURRENCES:
			    	findMultipleOccurrences = Boolean.parseBoolean(value);
			        break;
			    case PARAMETER_SCOPE:
			    	if(value.equals("CALL")){parameterScope = CALL_SCOPE;}
			    	else if(value.equals("TASK")){parameterScope = TASK_SCOPE;}
			    	else if(value.equals("RULES")){parameterScope = RULES_SCOPE;}
			        break;
			    case REUSE_PARAMETER:
			    	reuseParameter = Boolean.parseBoolean(value);
			        break;
			    case PRINT_VALUE:
			    	printValue = Boolean.parseBoolean(value);
			        break;
			    case PARAMETER_NAME:
			    	parameterName = value;
			        break;
			    case INCLUDE_CALLS:
			    	if(includeResponseList.length()==0) includeResponseList = value;
					if(includeRequestList.length()==0)  includeRequestList =  value;
			        break;
			    case INCLUDE_RESPONSES:
			    	includeResponseList = value;
			        break;
			    case INCLUDE_REQUESTS:
			    	includeRequestList = value;
			        break;
			    case INCLUDE_CONTENT_TYPES:
			    	includeContentTypeList = value.toLowerCase();
			        break;
			    default:
			    	echo("Unknown configuration option: '"+m.group(1)+"' with a value of '"+m.group(2)+"'");
			}
		}while(m.find());
		
		if(requestPattern != null && responsePattern != null)
			echo("Read configuration warning: Multiple patterns found.");
		
		if (ruleMode == 0) {
			ruleMode = DUAL_MODE;
			parseMode = START_END_PARSE;
		}
		
		// set to defaults if no lists were supplied
		if(includeResponseList.length()==0) includeResponseList = includeResponseListDefault;
		if(includeRequestList.length()==0)  includeRequestList =  includeRequestListDefault;
		
		//we are enforcing content type only for JSON responses
		if( (parseMode==JSON_PARSE) && (includeContentTypeList.length()==0) ) {	includeContentTypeList = includeContentTypeListJSONDefault.toLowerCase(); }
		
		splitString(includeResponses, includeResponseList);
		splitString(includeRequests, includeRequestList);
		splitString(ignoreDataDescriptions, ignoreDataDescriptionList);
		splitString(includeContentType, includeContentTypeList);
		
		if(verbose) echo("Check content type: '"+checkContentType()+"'");
		
		if (ignoreReqHeader) ignoreDataDescriptions.add("headers");
		if (ignoreReqBody) ignoreDataDescriptions.add("body");
		
	}//invokerConfig
	
	private void splitString(ArrayList <String> list, String value){
		if (value.length() >0){
			String[] items = value.split(",");
			for(int x=0; x<items.length; x++) {	list.add(items[x].toLowerCase());}
		}
	}
	
	public boolean useResponse(String call){return includeResponses.contains(call.toLowerCase());}
	
	public boolean useRequest(String call){return includeRequests.contains(call.toLowerCase());}
	
	public boolean ignoreDataDescription(String dataDescription){return ignoreDataDescriptions.contains(dataDescription.toLowerCase());}
	
	public boolean useContentType(String contentType){return includeContentType.contains(contentType.toLowerCase());}
	
	public boolean checkContentType() {	return (includeContentType.size() > 0); }
	
	public String getParameterName(){return parameterName;}
	
	public boolean getReuseParameter(){return reuseParameter;}
	
	public boolean getPrintValue(){return printValue;}
	
	public int getParameterScope(){return parameterScope;}
	
	public boolean getRemoveUnused(){return removeUnused;}
	
	public boolean getFindMultipleOccurrences(){return findMultipleOccurrences;}
	
	public boolean getParameterizeAll(){return parameterizeAll;}
	
	public boolean getVerbose(){return verbose;}
	
	public boolean getIgnoreReqHeader() {return ignoreReqHeader;}
	
	public boolean getIgnoreReqBody() {return ignoreReqBody;}
	
	public boolean getIgnoreRespHeader() {return ignoreRespHeader;}
	
	public boolean getIgnoreRespBody() {return ignoreRespBody;}
	
	public int getParseMode(){return parseMode;}
	
	public int getRuleMode(){return ruleMode;}
	
	public String getRequestPattern(){return requestPattern;}
	
	public String getResponsePattern(){return responsePattern;}

	public int getMinimumParameterLength(){return minimumParameterLength;}
	
	public void echo(String s){displayer.setStatus(s);}
}