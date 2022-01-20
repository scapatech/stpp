package com.scapatech.controller.mediator;

import java.io.File;
import java.io.FileInputStream;
import java.io.FilenameFilter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameterChild;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMSampled;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMVariant;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMIn;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMStringFragment;
import com.scapatech.utils.ScapaBoost;
import com.scapatech.utils.ScapaBoostException;
import com.scapatech.utils.application.Application;
import com.scapatech.utils.crypto.CryptoUtility;

public final class ParameterFinder extends TestComponentMediatorAdapter
{
	private boolean DEBUG = false;
	private boolean PROFILE = false;

	private TEMTestComponent mTC = null;
	private ArrayList<Object> validExeCalls; //subset of execute section that only includes calls with children different from "parse" responses to guarantee that index does not change when we insert parse calls
	private String mResponseDir;
	private Map<Integer, String> mResponseFilesList;
	private Map<Integer, Integer> mCallIndexList;
	private HashMap<String, TEMParameter> declaredParameters;
	
	// get what is stored behind "<--" and optionally if there is a response header and value behind "Body:"
	private static Pattern pResponseHeader = Pattern.compile("<-- (.*?)[\\r\\n]+(?:(HTTP.*)Body: (.*?)[\\r\\n]+)?", Pattern.DOTALL);
	// pattern to find sequences of non word characters \W+ for name cleaning
	private static Pattern pCleanNames  = Pattern.compile("\\W+", Pattern.DOTALL);
	
	private String getResponseDir(){
		try{
			return ((TEMSampled)mTC.getDeclare().getParameterByPartialName(MediatorAssistant.SCAPA_RESPONSE_DIR_PARAMETER_NAME).getVariants().get(0)).getValue();
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}
	
	private Integer getParameterValueLength(int sampleLenght){
		int minLength = ParameterFinderConfig.PARAMETER_MIN_LENGTH;
		int maxLength = ((sampleLenght + 1)/2 * 2) * 3 / 2 ;	//round up to even number and increment by 50%
		maxLength = ((maxLength < minLength)? minLength: (maxLength + 1023)/1024 * 1024); // 256 or roundup to nearest 1024 boundary
		return(maxLength);
	}
	
	
	public void echo(String s){
		displayer.setStatus(s);
	}
	
	protected void echoPotentials(ArrayList<ParameterFinder.Potential> potentialsFound){
		for(int xx=0; xx<potentialsFound.size(); xx++){
			Potential potential = (Potential)potentialsFound.get(xx);
				echo(xx+1 + " - " + potential.toString());
		}
	}
	
	public static boolean isWebCall(String methodName)
	{
		return 		methodName.equals("webGET")
				|| 	methodName.equals("webPOST")
				|| 	methodName.equals("webDELETE")
				|| 	methodName.equals("webPUT")
				||	methodName.equals("itsmBackChannelGET")
				||	methodName.equals("itsmBackChannelPOST")
				||	methodName.equals("itsmBackChannelGET_ExtraParams")
				||	methodName.equals("itsmBackChannelPOST_ExtraParams");	
	}
	
	public static boolean isWebParseCall(String methodName)
	{
		return 		methodName.equals("webGetResponse")
				|| 	methodName.equals("webParseResponse")
				|| 	methodName.equals("webParseResponseRegex")
				|| 	methodName.equals("webParseResponseJSON")
				||	methodName.equals("webValidateResponse");
	}
	
	public void transformTestComponent(TEMTestComponent tc) throws TEMInvalidTestException{
		echo("Analysing API sequence for input/output dependencies...");
		if (parameters.length > 0) {
			try{
				long startTime = System.currentTimeMillis();
				boolean failed = false;
				
				mTC = tc;
				validExeCalls = new ArrayList<Object>();
				mResponseDir = getResponseDir(); //store it
				mResponseFilesList = new HashMap<Integer, String>();
				mCallIndexList = new HashMap<Integer, Integer>();
				declaredParameters = new HashMap<String, TEMParameter>();
				getDeclaredParameters(tc); //to allow reuse
				
				if(mResponseDir == null ){
					echo("Error - Invalid Capture directory; Check the value of your parameter P_WEB__DEBUG_DIRECTORY.");
					throw new Exception(MediatorStrings.getString("NO_RESPONSE_DIR")); //TODO fix spelling error for string "NO_RESPONSE_DIR" - plugin.properties
				}
				else{
					echo("\n" + "Loading Response files list from directory:" + "\n" + "["+mResponseDir+"]");
					int count = setResponseFilesList();
					if (count < 0) {
						echo("Error - Invalid Capture directory; Check the value of your parameter P_WEB__DEBUG_DIRECTORY.");
						throw new Exception(MediatorStrings.getString("NO_RESPONSE_DIR"));
					}
					echo("Found "+count+" files.");
				}

				echo("Loading a list of calls from the Test Component...");
				// mCallIndexList and validExeCalls are populated by setCallIndexList(). A complete list of all requests (keys) to consider, with value -1 where there is no response index
				int count = setCallIndexList();
				int validCallsCount = validExeCalls.size();
				if (count < 0 || validCallsCount <0){
					echo("Error - No valid calls found in this Test Component.");
					throw new Exception("Empty Test Component");
				}
				else{
					echo("Found "+ validCallsCount+ " calls.");
				}

				HashMap<String, Integer> keyMap = new HashMap<String, Integer>(); //what we have found across rules
				String [] configRules = decryptParameters(parameters);
				
				for(int qq=0; qq<configRules.length; qq++){								
					echo("\n" + "Running rule " + (qq+1) + " of "+configRules.length+" : "); 
					//echo(configRules[qq]);
					applyRule(tc, configRules[qq], qq, keyMap, startTime);
				}
				
				if (failed) echo("Completed with errors.");
				else{
					long endTime = System.currentTimeMillis();
					echo("\n" + "Completed input/output dependency analysis in " + (endTime-startTime)/1000 + " seconds");
				}
			}catch(Exception e){
				e.printStackTrace();
				throw new TEMInvalidTestException(e.getMessage());
			}
		}
		else {
			echo("No configuration parameters found.");
		}
	}
	
	//web connector specific 
	class webResponse {
       private String header = null;
       private String body = null;

	   protected webResponse(String webHeader, String webBody) {
	      header = webHeader;
	      body = webBody;
	   }
	   
	   protected webResponse() {
		      header = "";
		      body = "";
		   }

       public String getHeader() { return header; }
       
       public String getBody() { return body; }
       
       public void setHeader(String webHeader) { header = webHeader; }
       
       public void setBody(String webBody) { body = webBody; }
	}
	
	class Potential{
		private int 	mCallIndex = -1;
		private String 	mStartDelimiter = null;
		private String 	mEndDelimiter = null;
		private int 	mOccurrence = -1;
		private String 	mPattern = null;
		private String 	mMatch = null;
		private String 	mName = null;
		private String 	mValue = null;
		private Pattern mValuePattern = null;
		private String 	mScopeKey = null;
		private String 	mKey = null;
		private int 	mParseMode = -1;
		
		// StartEnd potential
		protected Potential(int callIndex, int ruleIndex, Matcher responseCallMatcher, ParameterFinderConfig conf){
			mParseMode = conf.getParseMode();
			mCallIndex = callIndex;
			mMatch = responseCallMatcher.group(0);
			mPattern = (responseCallMatcher.pattern()).pattern();
			
			// added new group to store name so check if regex format  with 3  or 4 groups
			mStartDelimiter = responseCallMatcher.group(1);
			if( responseCallMatcher.groupCount() == 4){ 		//(start)(name)(value)(end)
				//name = responseCallMatcher.group(2);
				mValue = responseCallMatcher.group(3);
				mName = nameParameter(responseCallMatcher.group(2), conf.getParameterName(), mValue);
				mEndDelimiter = responseCallMatcher.group(4);
			}else{	
				mValue = responseCallMatcher.group(2);
				mName = nameParameter(conf.getParameterName(), mValue);//(start)(value)(end)
				mEndDelimiter = responseCallMatcher.group(3);
			}
			setKeys (conf.getParameterScope(), callIndex, ruleIndex, mName);	//mScopeKey and mKey 
			mOccurrence = 1; //set default
			mValuePattern = Pattern.compile("(.*?)\\Q"+mValue+"\\E(.*?)", Pattern.DOTALL);
		}
		
		//regex pattern
		protected Potential(int callIndex, int ruleIndex, Matcher responseCallMatcher, String value, ParameterFinderConfig conf){
			mParseMode = conf.getParseMode();
			mCallIndex = callIndex;
			mMatch = responseCallMatcher.group(0);
			mPattern = (responseCallMatcher.pattern()).pattern();
			mName = nameParameter(conf.getParameterName(), mPattern);
			mValue = value;
			setKeys (conf.getParameterScope(), callIndex, ruleIndex, "");	//mScopeKey and mKey 
			mOccurrence = 1; //set default
			mValuePattern = Pattern.compile("(.*?)\\Q"+mValue+"\\E(.*?)", Pattern.DOTALL);
		}
		
		//for JSON patterns
		protected Potential(int callIndex, int ruleIndex, String pattern, String value, ParameterFinderConfig conf){
			mParseMode = conf.getParseMode();
			mCallIndex = callIndex;
			mValue = value;
			mMatch = mValue;
			mName = nameParameter(conf.getParameterName(), pattern);
			mPattern = pattern;
			setKeys (conf.getParameterScope(), callIndex, ruleIndex, "");	//mScopeKey and mKey 
			mOccurrence = 1; //set default
			mValuePattern = Pattern.compile("(.*?)\\Q"+mValue+"\\E(.*?)", Pattern.DOTALL);
		}
		
		// called after we got search results
		protected boolean setKeys (int scope, int callIndex, int ruleIndex, String name){
			
			boolean setKeys = true;
			if (mKey == null)
				mKey = "";
			if (mScopeKey == null)
				mScopeKey = "";
			
			switch(scope){
				case(ParameterFinderConfig.CALL_SCOPE):
					mScopeKey+= "callIndex="+callIndex+";";
					break;
				case(ParameterFinderConfig.RULES_SCOPE):
					mScopeKey += "ruleIndex="+ruleIndex+";";
					break;
				case(ParameterFinderConfig.TASK_SCOPE):
				default:
					break;
			}
		
			int parseMode = this.getParseMode();
			switch(parseMode){
				case(ParameterFinderConfig.START_END_PARSE):
					//keep start/end key to get occurrence in the response; scopeKey for FindMultipleOccurrences; using name not nameP to work across rules
					mKey += "startDelim="+mStartDelimiter+";endDelim="+mEndDelimiter+";";
					mScopeKey +="startDelim="+mStartDelimiter+";endDelim="+mEndDelimiter+";name="+name+";value="+mValue+";";
					break;
				case(ParameterFinderConfig.REGEX_PARSE):
				case(ParameterFinderConfig.JSON_PARSE):
					mKey += "parseMode="+parseMode+";responsePattern="+mPattern+";";
					mScopeKey +="parseMode="+parseMode+";responsePattern="+mPattern+";value="+mValue+";";
					break;
				default:
					echo("SetKey error. Unknown parse mode.");
					setKeys = false;
					break;
			}
			return setKeys;
		}
		
		protected boolean useOccurrence(HashMap<String, Integer> occurrences, ParameterFinderConfig conf){
			
			//always only this call as scope
			if(!occurrences.containsKey(mKey))
				setOccurrence(1);
			else{
				boolean callScope = (conf.getParameterScope() == ParameterFinderConfig.CALL_SCOPE);
				boolean findMultipleOccurences = conf.getFindMultipleOccurrences();
				if (callScope && !(findMultipleOccurences)){
					if(DEBUG) echo("Not using occurrance. Call scope and FindMultipleOccurrences false.");
					return false;
				}
				else
					setOccurrence((occurrences.get(mKey).intValue() + 1));
			}
			
			occurrences.put(mKey, getOccurrence());
			if(DEBUG) echo("Using occurrance. Adding new key; occurance ("+getOccurrence()+")");
			return true;
		}
		
		public String toString(){
			switch(this.getParseMode()){
				case(ParameterFinderConfig.REGEX_PARSE):
				case(ParameterFinderConfig.JSON_PARSE):{
					return "Potential Pattern:\r\n"
							+"mCallIndex="+mCallIndex+"\r\n"
							+"mName="+mName+"\r\n"
							+"mPattern="+mPattern+"\r\n"
							+"mValue="+mValue+"\r\n";
				}
				case(ParameterFinderConfig.START_END_PARSE):
				default:{
					return "Potential StartEnd:\r\n"
							+"mCallIndex="+mCallIndex+"\r\n"
							+"mName="+mName+"\r\n"
							+"mStartDelimiter="+mStartDelimiter+"\r\n"
							+"mEndDelimiter="+mEndDelimiter+"\r\n"
							+"mOccurrence="+mOccurrence+"\r\n"
							+"mValue="+mValue+"\r\n";
				}
			}
		}
		
		protected boolean addKey(HashMap<String, Integer> keyMap, ArrayList<ParameterFinder.Potential> potentialsFound, ParameterFinderConfig conf){
			
			if(keyMap.containsKey(mScopeKey) && !conf.getFindMultipleOccurrences()){
				if(DEBUG) echo("add key found " + mScopeKey);
				if(DEBUG) echo("Ignoring key potentials. (Find multiple occurrences is false)");
				return false;
			}
			
			if( mValue.length() > 0 ){
				//if(DEBUG) echo("Adding key.");
				keyMap.put(mScopeKey, new Integer(mOccurrence));
				
				if(DEBUG)
					switch(this.getParseMode()){
						case(ParameterFinderConfig.START_END_PARSE):{
							echo("Storing potential for insertParseStartEnd(): "+mCallIndex+", "+mName+", "+mValue+", "+mStartDelimiter+ ", "+mEndDelimiter);
							break;
						}
						case(ParameterFinderConfig.JSON_PARSE):
						case(ParameterFinderConfig.REGEX_PARSE):{
							echo("Storing potential for insert Parse pattern: "+mCallIndex+", "+mName+", "+mValue+", "+mPattern);
							break;
						}
						default:{
							echo("Storing unknown potential type: "+mCallIndex+", "+mName+", "+mValue);
							break;
						}
					}
				potentialsFound.add(this);
				return true;
			}					
			else {
				if(DEBUG) echo("value zero length");
				return false;
			}
			
		}
		
		public Pattern getValuePattern(){ return mValuePattern;}
		
		public int getCallIndex(){return mCallIndex;}
		
		public String getName(){return mName;}
		
		public String getStartDelimeter(){return mStartDelimiter;}
		
		public String getEndDelimeter(){return mEndDelimiter;}
		
		public int getOccurrence(){return mOccurrence;}
		
		public String getPattern(){return mPattern;}
		
		public String getValue(){return mValue;}
		
		public String getMatch(){return mMatch;}
		
		public String getScopeKey(){return mScopeKey;}
		
		public String getKey(){return mKey;}
		
		public int getParseMode(){return mParseMode;}
		
		public void setOccurrence(int occurrence) {mOccurrence = occurrence;}

	}
	
	public static String[] decryptParameters(String [] parameters) throws Exception
	{
		String [] decrypted = parameters.clone();
		
		Pattern ruleRegExp = Pattern.compile("(^[\\w\\s]+):::__CRYPTO__(.+)$");
		
		for(int i=0; i<decrypted.length; i++)
		{
			Matcher ruleMatcher = ruleRegExp.matcher(decrypted[i]);
			
			if(ruleMatcher.find())
				decrypted[i] = ruleMatcher.group(1) + ":::" + CryptoUtility.d(ruleMatcher.group(2));
		}
		
		return decrypted;
	}
	
	public static String getRuleName(String rule) throws Exception
	{
		String name = rule;
		
		Pattern ruleNameRegExp = Pattern.compile("(^[\\w\\s]+):::(.+)$");
		
		Matcher ruleMatcher = ruleNameRegExp.matcher(rule);
			
		if(ruleMatcher.find())
			name = ruleMatcher.group(1);
		else
			throw new Exception("Unable to find rule name in [" + rule + "]");
		
		return name;
	}
	
	static String stripLeadingAndTrailingUnderscore(String str)
	  {
	      if (str.startsWith("_"))
	      {
	          str = str.substring(1, str.length());
	      }
	      if (str.endsWith("_"))
	      {
	          str = str.substring(0, str.length() - 1);
	      }
	      return str;
	  }
	
	//try name from parsing group (min length 1) first
	static String nameParameter(String matchName, String confName, String matchValue)
	  {
		String pName = "";
		pName = stripLeadingAndTrailingUnderscore(pCleanNames.matcher(matchName.toUpperCase()).replaceAll("_"));
		if (pName.length() < 1) 
			pName = nameParameter(confName, matchValue);
		return pName;
	  }
	
	//try name from rule config, or use value (underscore for non printable characters)
	static String nameParameter(String confName, String matchValue)
	  {
		String pName = "";
		if(confName!=null) pName = confName.toString(); //min parameter length
		if (pName.length()==0) pName=stripLeadingAndTrailingUnderscore(pCleanNames.matcher(matchValue.toUpperCase()).replaceAll("_"));
		if (pName.length()==0) pName="Parameter";
		return pName;
	  }
	
	public void getDeclaredParameters(TEMTestComponent tc)throws TEMInvalidTestException{
		// available if reuseParameter = true
		ArrayList<TEMParameter> existingParameters = tc.getDeclare().getAllParameters("string");
		for(int a=0; a<existingParameters.size(); a++)
		{
			TEMParameter existingParameter = (TEMParameter)existingParameters.get(a);
			ArrayList<TEMVariant> children = existingParameter.getVariants();
			String value = ((TEMParameterChild)(children.get((children.size())>1?1:0))).getValue();
			declaredParameters.put(value, existingParameter);
		}
	}
	
	// TODO Web specific 
	// Index all header files found in directory
	public Integer setResponseFilesList(){
		try{
			File ResponseDir = new File(mResponseDir);
			
			if (!ResponseDir.exists() || !ResponseDir.isDirectory()){
				return -1;
			}
			File[] files = ResponseDir.listFiles(new FilenameFilter() {
				public boolean accept(File f, String name) {
					try{
						String lowercaseName = name.toLowerCase();
						if (lowercaseName.endsWith("_http.txt")) {
							return true;
						} 
					}catch(Exception e){
					}
					return false;
				}
			});
			
			int fileIndex = 0;
			String sValue = "";
			for (File file : files) {
				if (file.isFile()) {
					sValue = file.getName().substring(0,5);
					if(sValue.matches("\\d+")) {
						fileIndex = Integer.parseInt(sValue);
						if (!mResponseFilesList.containsKey(fileIndex)) mResponseFilesList.put(fileIndex, file.getCanonicalPath());
						else{
							File fExisting = new File(mResponseFilesList.get(fileIndex).toString());
							echo("Warning - Found duplicate response file for call: ["+ fileIndex+ "].");
							echo("Warning - Skipping file: ["+ file.getName()+ "].");
							echo("Warning - Keeping file: ["+ fExisting.getName()+ "].");
						}
					}
					else echo("Warning - Invalid file found: [" + file.getName()+"]");
				} 
			}

			return mResponseFilesList.size();
			
		}catch(Exception e){
			e.printStackTrace();
		}
		return -1;
		}
	
	// TODO web specific. 
	// Zero based Request index (sequence) will exclude calls with no children and webParseResponse (so that it does not change when parse is added) 
	// will create a subset only containing valid calls - must be matched when inserting new parse calls. 
	//local insertParseAPI is using the same validExeCalls hash so no need to match the index
	public Integer setCallIndexList(){
		try{
			ArrayList<TEMExecuteSection> executeSection;
			executeSection = mTC.getExecute().getAllChildren();
			int executeSectionCount = executeSection.size();
			
			int requestIndex = 0;
			for(int a=0;a<executeSectionCount;a++){
				Object callObj = executeSection.get(a);			
				if(!(callObj instanceof TEMApiCall)) continue;
				TEMApiCall call = (TEMApiCall)callObj;
				//re-index; will need to match what is used in insertParseAPI
				if(!call.hasChildren() || isWebParseCall(call.getProcedure()))	continue; 
				mCallIndexList.put(requestIndex, getResponseIndex(call)); //add to our look up
				validExeCalls.add(callObj);
				requestIndex++;
			}
			return mCallIndexList.size();
			
			}catch(Exception e){
				e.printStackTrace();
			}
			return -1;
		}

	// TODO web specific moved 2 methods from WebMediatorAssistant
	//Response Index comes from description, if that fails from return code. returns responseIndex, -1 (unknown) or 0 (invalid)
	//exclude webSetCookie calls as they do not have responses but do have a good index
	public int getResponseIndex(TEMApiCall call){
		
		int responseIndex = -1;
		try{
			responseIndex = Integer.parseInt(((TEMData)call.getDatas().get(1)).getIn().getValue());
		}catch(Exception ex){
			// try to use return value but only if not webSetCookie
			if(!(call.getProcedure().matches("webSetCookie"))){
				if(call.getReturnValue().matches("\\d+")) {
					responseIndex = Integer.parseInt(call.getReturnValue());
				}
			}	
		}
		return responseIndex;	
	}

	/**
	 * Log file specific. 
	 * webResponse.header + webResponse.body.
	 * Not raising warning if response is "empty" or "not logged ('Debug Images' = false)"
	 * @param index
	 * @return webResponse
	 */
	protected webResponse getWebResponseAt(int index){
	webResponse response = new webResponse();
		try{
			String responseBody = "";
			String responseBodyFile = "";
			String headers="";
				
			if (mResponseFilesList.containsKey(index)) {
				headers= readFile(mResponseFilesList.get(index).toString());
				if(headers.length() > 0){
					// get only parts that we need
					Matcher responseHeaderMatcher = pResponseHeader.matcher(headers);
					if(responseHeaderMatcher.find()){
						if(responseHeaderMatcher.group(2) == null) echo("Warning - Response Header not found for call "+index+" ("+responseHeaderMatcher.group(1)+")");
						else{
							response.setHeader(responseHeaderMatcher.group(2).toString()); //response headers
							responseBodyFile = responseHeaderMatcher.group(3).toString(); //file name from Body:
							if (responseBodyFile.length() == 0) echo("Warning - response 'Body' file could not be found in "+mResponseFilesList.get(index).toString());
							else{
								//if ( (!((responseBodyFile.toLowerCase()).equals("empty")) && !((responseBodyFile.toLowerCase()).equals("not logged ('Debug Images' = false)")))) {
								if ( !((responseBodyFile.toLowerCase()).startsWith("empty") || (responseBodyFile.toLowerCase()).startsWith("not logged")) ) {
									responseBody=readFile(mResponseDir + "\\" + responseBodyFile);
									if (responseBody.length()==0) echo("Warning - 'Body' file not found for call "+index+" ("+responseBodyFile+")");
									else response.setBody(responseBody);
								}
							}
						}
						responseBody = null;
					}
					else echo("Warning - Invalid file format. Could not get header and Body info from ("+mResponseFilesList.get(index).toString()+")");
				}
				headers=null;
			}
			return response;
						
		}catch(Exception e){
			echo("Error - getting response body file.");
			e.printStackTrace();
		}
	return response;
	}
	
	/**
	 * check if we should parse response
	 * @param webResp
	 * @param contentTypeMatcher
	 * @param conf
	 * @return error string if any or empty string otherwise
	 */
	protected String validContentType(webResponse webResp, Matcher contentTypeMatcher, ParameterFinderConfig conf) {
		
		String error = "";
		if(webResp.body != null && webResp.body != ""){
			contentTypeMatcher.reset(webResp.header); // AA reuse matcher. This one to parse only correct response type
			 if (!contentTypeMatcher.find()){
				//if(DEBUG) echo((a+1)+" Ignoring call. Invalid response header. No Content-Type found "+call.getProcedure()+" ("+responseIndexStr+")");
				error = " Ignoring call. Invalid response header. No Content-Type found ";
			 }else{
				String contentType = contentTypeMatcher.group(1);
				if(!conf.useContentType(contentType)){
					//if(DEBUG) echo((a+1)+" Ignoring Content-Type "+contentType+" "+call.getProcedure()+" ("+responseIndexStr+")");
					error = " Ignoring Content-Type "+contentType+" ";
				}
			 }
			
		}else{
			//if(DEBUG) echo((a+1)+" Response is empty for call "+call.getProcedure()+" ("+responseIndexStr+")");
			error = " Response is empty for call ";
		}
		return error;
	}
	
	public final static String readFile(String fileName) throws IOException {
		File f = new File(fileName);
		if(f.isFile()){
			FileInputStream fstream = new FileInputStream(f);
			byte[] bytes = new byte[(int) f.length()];
			fstream.read(bytes);
			fstream.close();
			fstream = null;
			return new String(bytes);
		}
		return "";
	}
		
	// TODO web specific. 
	// moved from Web Mediator Assistant
	// simpler as there is no need to worry about the index. Inserting immediately after the call where match was found not after last parse response
	// extended to grab response body webGetResponse if start/end delimiters are empty (already checked that response body is only parameter value)
	// may need to extend to allow choice of parse calls to be used
	
	/**
	 * /declare potentials and add parse response
	 */
	public void insertPotentials(TEMTestComponent tc, ArrayList<ParameterFinder.Potential> potentialsFound, ArrayList<String> potentialsUsedKey, boolean reuseParameter, boolean printValue){
		
		int potentialsCount = potentialsFound.size();
		for(int y=0; y<potentialsCount; y++){
			Potential potential = (Potential)potentialsFound.get(y);
			String potKey = potential.getCallIndex()+"/"+potential.getOccurrence()+"/"+potential.getValue();
			if(!potentialsUsedKey.contains(potKey)){
				if(DEBUG) echo("Adding '"+potential.getName()+"' with a sample value '"+potential.getValue()+"' to Scapa Declare Section; "+(potential.getCallIndex()+1)+" call ("+(mCallIndexList.get(potential.getCallIndex()).toString())+"),reuse "+reuseParameter+")");
				try {
					insertParseResponse(tc,potential,reuseParameter,printValue);
				} catch (Exception e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
		}
	}
	
	public TEMParameter insertParseResponse(TEMTestComponent tc,Potential potential,boolean reuseParameter,boolean printValue)throws Exception{
		
		int index = potential.getCallIndex();
		String pName = potential.getName();
		String pattern = potential.getPattern();
		int occurence = potential.getOccurrence();
		String sampleValue = potential.getValue();
		
		TEMApiCall call = (TEMApiCall)validExeCalls.get(index);
		String returnValue = call.getReturnValue();
		TEMApiCall parseCall = null;
		
		TEMParameter p = insertParameter(tc,pName,sampleValue,reuseParameter);
		
		switch(potential.getParseMode()){
			case(ParameterFinderConfig.JSON_PARSE):
				parseCall = insertApiWebParseResponseJSON(tc, p, call, returnValue, pattern);	
				break;
			case(ParameterFinderConfig.REGEX_PARSE):
				TEMParameter pTemp = insertParameter(tc,"Temp","Full result placeholder",true); 
				pTemp.setLength(getParameterValueLength(potential.getMatch().length()));
				parseCall = insertApiWebParseResponseRegex(tc, p, pTemp, call, returnValue, pattern, occurence);
				if (printValue)	
					insertApiWebTLog(tc, p, call, returnValue, parseCall, ParameterFinderConfig.INFO_MESSAGE);
				break;
			case(ParameterFinderConfig.START_END_PARSE):
			default:
				String startDelim = potential.getStartDelimeter();
				String endDelim = potential.getEndDelimeter();
				if (startDelim.length() > 0 && endDelim.length() > 0)
					parseCall = insertApiWebParseResponse(tc, p, call, returnValue, startDelim, endDelim, occurence);
				else
					parseCall = insertApiWebGetResponse(tc, p, call, returnValue);
				break;
		}
		
		if (printValue)	insertApiWebTLog(tc, p, call, returnValue, parseCall, ParameterFinderConfig.INFO_MESSAGE);
		return p;
	}
	
	private TEMParameter insertParameter(TEMTestComponent tc,String pName,String sampleValue,boolean reuseParameter)throws Exception{
		Pattern patt  = Pattern.compile("\\W");
		String nameP = patt.matcher(pName.toUpperCase()).replaceAll("");
		
		TEMParameter p = null;
		//reuse only if both value and name are matched
		if(reuseParameter && declaredParameters.containsKey(sampleValue) && declaredParameters.get(sampleValue).getName().startsWith("P_"+nameP+"_")){
			if(DEBUG) echo("Re-using existing parameter: " + declaredParameters.get(sampleValue).getName());
			p = (TEMParameter)declaredParameters.get(sampleValue);
		}else{
			p = new TEMParameter(tc.getDeclare(), tc.getDeclare().getUniquelyIndexedParameterName("P_"+nameP+"_"), "string", sampleValue);
			p.setLength(getParameterValueLength(sampleValue.length()));
			tc.getDeclare().addParameter(p);
			declaredParameters.put(sampleValue, p);
			if(DEBUG) echo("Creating a new parameter (" + p.getName() + ") to store: " + sampleValue);
		}
		return p;
	}
	
	private TEMApiCall insertApiWebParseResponse(TEMTestComponent tc, TEMParameter p, TEMApiCall call, String returnValue, String startDelim,String endDelim,int occurence)throws Exception{
		
		TEMApiCall parseResponseCall = new TEMApiCall(tc.getExecute(), "webParseResponse");
		parseResponseCall.setReturnValue(returnValue);
		((TEMData)parseResponseCall.getDatas().get(0)).getIn().setValue(((TEMData)call.getDatas().get(0)).getIn().getUnfragmentedValue());
		((TEMData)parseResponseCall.getDatas().get(0)).setParameter(((TEMData)call.getDatas().get(0)).getParameter());
		((TEMData)parseResponseCall.getDatas().get(1)).getIn().setValue(startDelim);
		((TEMData)parseResponseCall.getDatas().get(2)).getIn().setValue(endDelim);
		((TEMData)parseResponseCall.getDatas().get(3)).getIn().setValue(""+occurence);
		((TEMData)parseResponseCall.getDatas().get(4)).setParameter(p);
		((TEMExecuteSection)call.getParent()).insertChildAfter(parseResponseCall, call);
		return parseResponseCall;
	}
	
	private TEMApiCall insertApiWebGetResponse(TEMTestComponent tc, TEMParameter p, TEMApiCall call, String returnValue)throws Exception{
		
		TEMApiCall parseResponseCall = new TEMApiCall(tc.getExecute(), "webGetResponse");
		parseResponseCall.setReturnValue(returnValue);
		((TEMData)parseResponseCall.getDatas().get(0)).getIn().setValue(((TEMData)call.getDatas().get(0)).getIn().getUnfragmentedValue());
		((TEMData)parseResponseCall.getDatas().get(0)).setParameter(((TEMData)call.getDatas().get(0)).getParameter());
		((TEMData)parseResponseCall.getDatas().get(1)).getIn().setValue("false");
		((TEMData)parseResponseCall.getDatas().get(2)).setParameter(p);
		((TEMExecuteSection)call.getParent()).insertChildAfter(parseResponseCall, call);
		return parseResponseCall;
	}
	
	private TEMApiCall insertApiWebParseResponseRegex(TEMTestComponent tc, TEMParameter p, TEMParameter pTemp, TEMApiCall call, String returnValue, String regexPattern,int occurence)throws Exception{
		
		TEMApiCall parseResponseCall = new TEMApiCall(tc.getExecute(), "webParseResponseRegex");
		parseResponseCall.setReturnValue(returnValue);
		((TEMData)parseResponseCall.getDatas().get(0)).getIn().setValue(((TEMData)call.getDatas().get(0)).getIn().getUnfragmentedValue());
		((TEMData)parseResponseCall.getDatas().get(0)).setParameter(((TEMData)call.getDatas().get(0)).getParameter());
		((TEMData)parseResponseCall.getDatas().get(1)).getIn().setValue(regexPattern);
		((TEMData)parseResponseCall.getDatas().get(2)).getIn().setValue(""+occurence);
		((TEMData)parseResponseCall.getDatas().get(3)).setParameter(pTemp);	//group 0
		TEMData newData = new TEMData((TEMTestComponentElement)parseResponseCall); 		//add extra Argument to extract first group
		((TEMApiCall)parseResponseCall).addData(newData);
		((TEMData)parseResponseCall.getDatas().get(4)).setParameter(p); //group 1
		((TEMExecuteSection)call.getParent()).insertChildAfter(parseResponseCall, call);
		return parseResponseCall;
	}
	
	private TEMApiCall insertApiWebParseResponseJSON(TEMTestComponent tc, TEMParameter p, TEMApiCall call, String returnValue, String jsonPattern)throws Exception{
		
		TEMApiCall parseResponseCall = new TEMApiCall(tc.getExecute(), "webParseResponseJSON");
		parseResponseCall.setReturnValue(returnValue);
		((TEMData)parseResponseCall.getDatas().get(0)).getIn().setValue(((TEMData)call.getDatas().get(0)).getIn().getUnfragmentedValue());
		((TEMData)parseResponseCall.getDatas().get(0)).setParameter(((TEMData)call.getDatas().get(0)).getParameter());
		((TEMData)parseResponseCall.getDatas().get(1)).getIn().setValue(jsonPattern);
		((TEMData)parseResponseCall.getDatas().get(2)).setParameter(p);
		((TEMExecuteSection)call.getParent()).insertChildAfter(parseResponseCall, call);
		return parseResponseCall;
	}
	
	private TEMApiCall insertApiWebTLog(TEMTestComponent tc, TEMParameter p, TEMApiCall call, String returnValue, TEMApiCall parseCall, int messageLevel)throws Exception{
		
		String messageLevelStr = String.valueOf(messageLevel);
		TEMApiCall webTLogCall = new TEMApiCall(tc.getExecute(), "webTLog");
		webTLogCall.setReturnValue(returnValue);
		((TEMData)webTLogCall.getDatas().get(0)).getIn().setValue(((TEMData)call.getDatas().get(0)).getIn().getUnfragmentedValue());
		((TEMData)webTLogCall.getDatas().get(0)).setParameter(((TEMData)call.getDatas().get(0)).getParameter());
		((TEMData)webTLogCall.getDatas().get(1)).getIn().setValue(messageLevelStr); 
		((TEMData)webTLogCall.getDatas().get(2)).fragment();
		((TEMData)webTLogCall.getDatas().get(2)).addNewFragment();
		((TEMData)webTLogCall.getDatas().get(2)).getIn().getStringFragment(0).setValue("{\"" + p.getName() + "\":\"" );
		((TEMData)webTLogCall.getDatas().get(2)).getIn().getStringFragment(1).setParameter(p);
		((TEMData)webTLogCall.getDatas().get(2)).getIn().getStringFragment(2).setValue("\"}");
		((TEMExecuteSection)call.getParent()).insertChildAfter(webTLogCall, parseCall);
		return webTLogCall;
	}
	
	private void parametriseAll(TEMTestComponent tc, int validCallsCount, int minIndex, ArrayList<ParameterFinder.Potential> potentialsFound, ParameterFinderConfig conf) throws TEMInvalidTestException{
		// now create parameters using potential values found in responses (if any)
		if(potentialsFound.size()>0){
			Application app = tc.getConnector();
			ArrayList<String> usedPotentialsKey = new ArrayList<String>();
			if(!conf.getParameterizeAll()){
				if(DEBUG) echo("\r\n" + "PARAMETERIZE_ALL is false. Adding all potential parameters found to Scapa Declare Section.");
				//declare potentials and add parse response
				insertPotentials(tc, potentialsFound, usedPotentialsKey, conf.getReuseParameter(), conf.getPrintValue());
			}else{
				int keepCount=0;
				if(DEBUG)echo("\r\n" + "PARAMETERIZE_ALL is true. Checking potential parameters against requests.");
				HashMap<ParameterFinder.Potential, TEMParameter> existingParameters = new HashMap<ParameterFinder.Potential, TEMParameter>();
				//ArrayList foundInTask = new ArrayList();
				for(int aa=0;aa<validCallsCount;aa++){
					TEMApiCall call = (TEMApiCall)validExeCalls.get(aa);
					String responseIndexStr = ((Integer)mCallIndexList.get(aa) > 0)? mCallIndexList.get(aa).toString():"";
					if( !conf.useRequest(call.getProcedure()) ){
						if(DEBUG) echo((aa+1)+" Ignoring call "+call.getProcedure()+" ("+responseIndexStr+")");
						continue;
					}
					if(minIndex >= aa){
						if(DEBUG) echo((aa+1)+" Skipping Call "+call.getProcedure()+ " (" + responseIndexStr+"), (minimum potential="+(minIndex+2)+")");		
						continue;
					}
					
					ArrayList<TEMData> datas = call.getDatas();

					if(DEBUG) echo((aa+1)+" Examining Call "+call.getProcedure()+ " (" + responseIndexStr+"), Data elements: ("+ datas.size() +")");
					
					for(int b=0; b<datas.size(); b++){
						
						Object dataObj = datas.get(b);
						
						if(!(dataObj instanceof TEMData)) continue;										
						
						TEMData data = (TEMData)dataObj;
						
						if(data.getIn() == null) continue;	
						
						//ignore data with a specific description (includes request ignore header and body settings)
						if (conf.ignoreDataDescription(data.getDescription())) continue;
						
						TEMIn in = data.getIn();
						
						if (!in.getType().equals("string") && !app.getComplexBaseType(in.getType()).equals("string")) continue;
						
						for(int xx=0; xx<potentialsFound.size(); xx++){		
							
							//if(DEBUG) echo("Potential "+(1+xx)+" of "+potentialsFoundInResponses.size());
							Potential potential = (Potential)potentialsFound.get(xx);
								
							if(potential.getCallIndex() >= aa){
								//if(DEBUG) echo(a+" Skipping Potential "+(1+xx)+" of "+potentialsFoundInResponses.size()+" as it is found in response "+potential.getCallIndex()+" (after current call "+(a+1)+").");
								continue;
							}
							
							String unFrag = in.getUnfragmentedValue();
							
							if(unFrag.length() < potential.getValue().length()){
								//if(DEBUG) echo(a+" Skipping as Potential value '"+potential.getValue()+"' longer than '"+unFrag+"'");
								continue;
							}
							
							if(unFrag.indexOf(potential.getValue()) == -1){
								//if(DEBUG) echo(a+" Skipping as Potential value '"+potential.getValue()+"' not found in '"+unFrag+"'");
								continue;
							}
							
							boolean rebuildIn = false;
							ArrayList<TEMStringFragment> inStrings = new ArrayList<TEMStringFragment>();
						
							if(in.getStringFragments() != null && in.getStringFragments().size() > 0){
								ArrayList<TEMStringFragment> sf = in.getStringFragments();
								
								for(int yy=0; yy<in.getStringFragments().size(); yy++){
									inStrings.add(((TEMStringFragment)sf.get(yy)));
								}
							}else{
								inStrings.add(new TEMStringFragment(in, in.getUnfragmentedValue(), 0));
							}
							
							//if(DEBUG)	//too much detail
							//	for(int vb=0; vb<inStrings.size(); vb++)
							//		echo(call.getProcedure()+" at index "+callIndex+" In string "+(1+vb)+" of "+inStrings.size()+"= "+((StringFragment)inStrings.get(vb)).getValue());
							
							ArrayList<TEMStringFragment> stringFragments = new ArrayList<TEMStringFragment>();
							
							for(int za=0; za<inStrings.size(); za++){
								TEMStringFragment stringFragment = (TEMStringFragment)inStrings.get(za);
								
								if(stringFragment.getParameter() != null){
									// potential is already a parameter
									//if(DEBUG) echo("Match/Skipping (potential "+(1+xx)+")'"+stringF.getParameter().getName()+"' already a parameter.");
									stringFragments.add(stringFragment);
									continue;
								}
								
								String value = stringFragment.getValue();		
								//if(DEBUG) echo(a+" "+call.getProcedure()+" at index "+callIndex+" In string value "+(1+za)+" of "+inStrings.size()+" is="+value);													
								//if(DEBUG) echo(a+"Searching calls using pattern: "+potential.getStringPattern());																
								Matcher requestCallMatcher = potential.getValuePattern().matcher(value);
								
								if(!requestCallMatcher.find()){
									stringFragments.add(stringFragment);
									continue;
								}
		
								String potKey = potential.getCallIndex()+"/"+potential.getOccurrence()+"/"+potential.getValue();
								if(!usedPotentialsKey.contains(potKey)) usedPotentialsKey.add(potKey);
								
								String endString = "";										
								
								do{		
									if(DEBUG) echo((aa+1)+" Match (potential "+(1+xx)+") in request call "+call.getProcedure()+" ("+responseIndexStr+")");
									
									TEMParameter theParameter =  null;									
									if(!existingParameters.containsKey(potential)){
										if(DEBUG) {
											echo("Adding '"+potential.getName()+"' with a sample value '"+potential.getValue()+"' to Scapa Declare Section");
											echo("Inserting Parse API call "+(potential.getCallIndex()+1)+" call ("+(mCallIndexList.get(potential.getCallIndex()).toString())+"),occurence "+ potential.getOccurrence()+",reuse "+conf.getReuseParameter()+")");
										}

										try {
											theParameter = insertParseResponse(tc,potential,conf.getReuseParameter(), conf.getPrintValue());
											keepCount++;
											existingParameters.put(potential, theParameter);
										} catch (Exception e) {
											e.printStackTrace();	// TODO Auto-generated catch block
										}
										
									}else{
										theParameter = (TEMParameter)existingParameters.get(potential);
									}												
									
									if(requestCallMatcher.group(1).length() > 0) stringFragments.add(new TEMStringFragment(in, requestCallMatcher.group(1),stringFragments.size()));
									TEMStringFragment newStringFragmentParameter = new TEMStringFragment(in, potential.getValue(),stringFragments.size());
									newStringFragmentParameter.setParameter(theParameter);											
									stringFragments.add(newStringFragmentParameter);
									if(requestCallMatcher.group(2).length() > 0) stringFragments.add(new TEMStringFragment(in, requestCallMatcher.group(2),stringFragments.size()));
									
									endString = value.substring(requestCallMatcher.end());
									
									rebuildIn = true;

								}while(requestCallMatcher.find());
								
								if(endString.length() > 0){
									stringFragments.add(new TEMStringFragment(in,endString,stringFragments.size()));
								}
							}
							if(rebuildIn)
								rebuildStringFragments(in, stringFragments);
						}
					}
				}
				
				if(!conf.getRemoveUnused()){
					if(DEBUG) echo("\r\n" + "REMOVE_UNUSED is false. Adding all remaining potentials.") ;
					insertPotentials(tc, potentialsFound,usedPotentialsKey,conf.getReuseParameter(),conf.getPrintValue());
				}
				else{
					if(DEBUG) echo("\r\n" + "REMOVE_UNUSED is true. Not adding remaining "+(potentialsFound.size()-keepCount)+" potentials.") ;
				}
			} //end else parameterise all
		}
	}
	
	public void applyRule(TEMTestComponent tc, String configRule, int ruleIndex, HashMap<String, Integer> keyMap, long startTime) throws Exception{
		String ruleName = getRuleName(configRule);
		echo(" - \"" + ruleName + "\". Please wait...");
		
		ParameterFinderConfig conf = new ParameterFinderConfig(configRule,displayer); //,false,DEBUG);
		DEBUG = conf.getVerbose();
		
		//AA pattern should be compiled only once per expression for speed - under switch as we have JSON patterns as well
		//Pattern pReq  = (requestPattern != null) ? Pattern.compile(requestPattern, Pattern.DOTALL) : null;
		//Pattern pResp = (responsePattern != null) ? Pattern.compile(responsePattern, Pattern.DOTALL) : null;		
		//if(DEBUG) echo("Rule "+(1+qq)+" of "+decryptedParameters.length+ ((regExpResponse != null) ? ": Response RegExp raw: "+regExpResponse : ""));

		switch(conf.getRuleMode()){
			case(ParameterFinderConfig.REQUEST_MODE):
				if(PROFILE) echo("Request mode - " + (System.currentTimeMillis() - startTime));
				runReqestMode(tc, ruleName, conf);
				if(PROFILE) echo("Done parametarizing - " + (System.currentTimeMillis() - startTime) + " ms");
				break;
			case(ParameterFinderConfig.RESPONSE_MODE):
				if(PROFILE) echo("Response mode - " + (System.currentTimeMillis() - startTime));
				runResponseMode(tc, ruleName, ruleIndex, conf, keyMap);
				if(PROFILE) echo("Done parametarizing - " + (System.currentTimeMillis() - startTime));
				break;
			case(ParameterFinderConfig.DUAL_MODE):
			default:
				if(PROFILE) echo("Dual mode - " + (System.currentTimeMillis() - startTime));
				runDualMode(tc, ruleName, ruleIndex, conf, keyMap);
				if(PROFILE) echo("Done parametarizing - " + (System.currentTimeMillis() - startTime));
				break;
		}
	}
	
	public void runReqestMode(TEMTestComponent tc, String ruleName, ParameterFinderConfig conf)throws Exception{
		
		String requestPattern  = conf.getRequestPattern();
		int validCallsCount = validExeCalls.size();
		//Application app = tc.getConnector();
		
		if(DEBUG) echo("Running in REQUEST_MODE...");
		if(conf.getParameterizeAll()) echo("Warning - PARAMETERIZE_ALL is ignored in the Reqest mode.");
		if(DEBUG) echo("Searching calls using request pattern: '"+requestPattern+"'");
		Pattern pReq  = (requestPattern != null) ? Pattern.compile(requestPattern, Pattern.DOTALL) : null;
	
		Matcher requestCallMatcher = pReq.matcher(""); //create only once; expects pattern (before)(name)(div)(value)(after)
		ArrayList<String> parametersFound = new ArrayList<String>(); //to keep a count of parameters found
		
		//For every valid call; Check all "string" arguments to find potential parameters by applying regExRequest regex
		for(int a=0; a<validCallsCount; a++){
			String responseIndexStr = ((Integer)mCallIndexList.get(a) > 0)? mCallIndexList.get(a).toString():"";
			TEMApiCall call = (TEMApiCall)validExeCalls.get(a);
			if( !conf.useRequest(call.getProcedure()) ){
				if(DEBUG) echo((a+1)+" Ignoring call "+call.getProcedure()+" ("+responseIndexStr+")");
				continue;
			}

			if(DEBUG) echo((a+1)+" Examining Call "+call.getProcedure()+ " (" + responseIndexStr+") ...");
			ArrayList<TEMData> datas = call.getDatas();
			if(DEBUG) echo("Checking "+ datas.size() +" Datas");

			for(int b=0; b<datas.size(); b++){	
				//boolean rebuildIn = false;
				Object dataObj = datas.get(b);
				if(!(dataObj instanceof TEMData)) continue;	
				TEMData data = (TEMData)dataObj;
				parameteriseData(tc, data, requestCallMatcher, parametersFound, conf);
			}							
		}
		//we are done here
		echo("Identified ("+parametersFound.size()+") reqest parameters for rule: '"+ruleName+"'.");
		if(DEBUG){
			int pSeq= 1;
			for (String name : parametersFound) {
				echo("Parameter "+pSeq+ " "+ name);
				pSeq++;
	        }
		}
		
		requestCallMatcher.reset("");
		requestCallMatcher = null;
		System.gc();
	}
	
	public void parameteriseData(TEMTestComponent tc, TEMData data, Matcher requestCallMatcher, ArrayList<String> parametersFound, ParameterFinderConfig conf) throws Exception{
		
		boolean rebuildIn = false;
		Application app = tc.getConnector();
		if(data.getIn() == null) return;
		
		//ignore data with a specific description (includes request ignore header and body settings)
		if (conf.ignoreDataDescription(data.getDescription())) return;
		
		TEMIn in = data.getIn();
		
		if (!in.getType().equals("string") && !app.getComplexBaseType(in.getType()).equals("string")) return;

		ArrayList<TEMStringFragment> stringFragments = new ArrayList<TEMStringFragment>();
		
		String value = in.getUnfragmentedValue();										
		requestCallMatcher.reset(value);
		if(!requestCallMatcher.find()) return;
		
		//We have a match!
		String endString = "";
		String matchFull,matchBefore,matchName,matchDiv,matchValue,matchAfter = "";
		String startString = value.substring(0, requestCallMatcher.start());
		//Add bit before the first match
		if(startString.length() > 0) stringFragments.add(new TEMStringFragment(in,startString,0));
		Integer lastMatchEnd = requestCallMatcher.end();

		do{			
			matchFull	= requestCallMatcher.group(0);
			matchBefore 	= requestCallMatcher.group(1);
			matchName		= requestCallMatcher.group(2);
			matchDiv		= requestCallMatcher.group(3);
			matchValue		= requestCallMatcher.group(4);
			matchAfter 		= requestCallMatcher.group(5);
			if (DEBUG){	echo("Match in request call: "+ matchFull); }
			
			//Add bit that was after the previous match and before the current match
			if (requestCallMatcher.start() > lastMatchEnd){
				stringFragments.add(new TEMStringFragment(in,value.substring(lastMatchEnd, requestCallMatcher.start()), stringFragments.size()));
			}
			
			if(matchName.length() < conf.getMinimumParameterLength()){												
				if(DEBUG) echo("Ignoring. Too small parameter name = "+matchName.length()+", minimum is "+conf.getMinimumParameterLength());
				stringFragments.add(new TEMStringFragment(in, matchFull,stringFragments.size()));													
				continue;
			}
			
			if(DEBUG) echo("Considering '"+matchName+"' with a value of '"+matchValue+"'...");
			
			rebuildIn = true;
			if(matchBefore.length() > 0) stringFragments.add(new TEMStringFragment(in, matchBefore,stringFragments.size()));
			if((matchName.length()+matchDiv.length()) > 0) stringFragments.add(new TEMStringFragment(in, matchName+matchDiv,stringFragments.size()));
			
			TEMStringFragment newStringFragmentParameter = new TEMStringFragment(in, matchValue,stringFragments.size());
			
			try {
				String pName = nameParameter(matchName, conf.getParameterName(), matchValue);
				TEMParameter useParameter = insertParameter(tc, pName, matchValue, conf.getReuseParameter());
				
				if ( !parametersFound.contains(useParameter.getName()))	
					parametersFound.add(useParameter.getName());
				
				newStringFragmentParameter.setParameter(useParameter);	
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
			//newStringFragmentParameter.setParameter(useParameter);	
			stringFragments.add(newStringFragmentParameter);
			if(matchAfter.length() > 0) stringFragments.add(new TEMStringFragment(in, matchAfter,stringFragments.size()));

			endString = value.substring(requestCallMatcher.end());
			lastMatchEnd = requestCallMatcher.end();
		}while(requestCallMatcher.find());

		//Add bit after the last match
		if(endString.length() > 0) stringFragments.add(new TEMStringFragment(in,endString,stringFragments.size()));
										
		if(rebuildIn)
			rebuildStringFragments(in, stringFragments);
		else {
			//TODO
			//Look for the value of the parameter 'standalone'.
			//This can happen in JS.
			//This search should be done only if the value is 'unique' enough to prevent
			//false discovery (i.e. the number 7 could be in various places but QWSDERT is unique enough).
			// we can alredy use REQUEST_PATTERN=()()()(<value regex here>)()
		}
	}
	
	public void rebuildStringFragments(TEMIn in, ArrayList<TEMStringFragment> stringFragments){

		if(in.hasChildren()){in.fragment();in.fragment();}
		ArrayList<TEMStringFragment> oldFrags = in.getStringFragments();
		oldFrags.clear();
		
		for(int yy=0;yy<stringFragments.size();yy++){
			oldFrags.add(stringFragments.get(yy));
		}
	}
	
	
	//TODO implementation of Request Mode JSON
	public void runReqestModeJSON(TEMTestComponent tc, String ruleName, ParameterFinderConfig conf)throws TEMInvalidTestException{
		
		String requestPatternJSON = conf.getRequestPattern();
		if (requestPatternJSON == null) requestPatternJSON = "";
		//int validCallsCount = validExeCalls.size();
		
		if(DEBUG) echo("Running in REQUEST_MODE_JSON...");
		if(DEBUG) echo("Searching calls using request pattern: '"+requestPatternJSON+"'");
		
		echo("Request Mode JSON is NoOp.");
	}
	
	public void runResponseMode(TEMTestComponent tc, String ruleName, int ruleIndex, ParameterFinderConfig conf, HashMap<String, Integer> keyMap)throws TEMInvalidTestException{
			
		String responsePattern  = conf.getResponsePattern();
		int validCallsCount = validExeCalls.size();
		
		if(DEBUG) echo("Running in RESPONSE_MODE...");
		if(DEBUG) echo("Searching calls using response pattern: '"+responsePattern+"'");	
		
		//create only once
		Pattern pResp = (responsePattern != null) ? Pattern.compile(responsePattern, Pattern.DOTALL) : null;
		Matcher responseCallMatcher = pResp.matcher("");
		Pattern pContentType = Pattern.compile("Content-Type:\\s([^;\\s]+)", Pattern.CASE_INSENSITIVE);	
		Matcher contentTypeMatcher = pContentType.matcher("");
										
		ArrayList<ParameterFinder.Potential> potentialsFound = new ArrayList<ParameterFinder.Potential>();
		int minIndex = mCallIndexList.size()+1;
		int responseIndex = 0;
		
		// For every valid call in execute Section, get response file (header+body) and find potential parameter using regex/json
		for(int a=0;a<validCallsCount;a++){
			TEMApiCall call = (TEMApiCall)validExeCalls.get(a);
			responseIndex = (Integer)mCallIndexList.get(a);
			String responseIndexStr = ((Integer)mCallIndexList.get(a) > 0)? mCallIndexList.get(a).toString():"";
			
			// examine only calls with valid response references and of valid type
			if( (a < 0) || !conf.useResponse(call.getProcedure())){
				if(DEBUG) echo((a+1)+" Ignoring call "+call.getProcedure()+" ("+responseIndexStr+")");
				continue;
			}
			
			webResponse webResp = getWebResponseAt(responseIndex);
			if (conf.checkContentType()){
				String error = validContentType(webResp, contentTypeMatcher, conf);
				if ( error.length() > 0 ){	//not a valid content type
					if(DEBUG) echo((a+1)+error+call.getProcedure()+" ("+responseIndexStr+")");
					continue;
				}
			}
	
			if(DEBUG) echo((a+1)+" Examining Response from Call "+call.getProcedure()+ " (" + responseIndexStr+") ...");
			//Ignore response header and Ignore response body?
			String resp = (conf.getIgnoreRespHeader()? "" : webResp.header) + (conf.getIgnoreRespBody()? "" : webResp.body);
			if(resp == null || resp == ""){
				if(DEBUG) echo("Response is not of a valid type to inspect, is empty or ignored.");
				continue;
			}
		
			//echo("parse mode: "+ conf.getParseMode());
			
			switch(conf.getParseMode()){
				case(ParameterFinderConfig.REGEX_PARSE):
					minIndex = findRegex(resp, responseCallMatcher, potentialsFound, ruleIndex, a, minIndex, conf, keyMap );
					break;
				case(ParameterFinderConfig.JSON_PARSE):
					minIndex = findJSON(resp, responsePattern,  potentialsFound, ruleIndex, a, minIndex, conf, keyMap);
					break;
				case(ParameterFinderConfig.START_END_PARSE):
					minIndex = findStartEnd(resp, responseCallMatcher, potentialsFound, ruleIndex, a, minIndex, conf, keyMap, webResp );
					break;
			}
			resp = null;
		}
		System.gc(); //AA may be better here. outside the loop
		//reset outside
		responseCallMatcher.reset("");
		responseCallMatcher = null;
		contentTypeMatcher.reset("");
		contentTypeMatcher = null;
		
		echo("Found ("+ potentialsFound.size()+") possible Response parameters for rule: '"+ruleName+"'.");
		if(DEBUG) echoPotentials(potentialsFound);
		
		parametriseAll(tc, validCallsCount, minIndex, potentialsFound, conf);
		System.gc();
	}
	
	public int findRegex(String resp, Matcher responseCallMatcher, ArrayList<ParameterFinder.Potential> potentialsFound, int ruleIndex, int callIndex, int minIndex, ParameterFinderConfig conf, HashMap<String, Integer> keyMap ){
		responseCallMatcher.reset(resp);	// AA reuse matcher
		if(responseCallMatcher.find()) {
			HashMap<String, Integer> occurrences = new HashMap<String, Integer>();	//occurrence is ALWAYS per call
			do{
				//TODO insert api needs to know how many groups to add. We search for all but create only 1 extra arg
				for(int i=0; i<responseCallMatcher.groupCount(); i++){
					//echo("Regex match in response call: "+responseCallMatcher.group(i+1));
					if (DEBUG) echo("Regex match in response call: "+responseCallMatcher.group(i+1));
					
					Potential potential = new Potential(callIndex, ruleIndex, responseCallMatcher, responseCallMatcher.group(i+1), conf);
	
					if (!potential.useOccurrence(occurrences, conf))
							continue;		
	
					if( potential.mValue.length() > 0 ){
						//TODO AA need to sort out keyMap update probably not in check occurrence but in here
						 if (potential.addKey(keyMap, potentialsFound, conf))
							 if(callIndex < minIndex)
								 minIndex = callIndex;		//reset min index only if using potential
					}else{								
						if(DEBUG) echo("value zero length");															
					}										
				}
			}while(responseCallMatcher.find());
		}
		return minIndex;
	}
	
	public int findJSON(String resp, String responsePattern,  ArrayList<ParameterFinder.Potential> potentialsFound, int ruleIndex, int callIndex, int minIndex, ParameterFinderConfig conf, HashMap<String, Integer> keyMap){
		String[] patterns = responsePattern.split(";");
		for(int pp=0; pp<patterns.length; pp++){		
			
			try {
				//parse each of patterns in the list
				System.out.println(patterns[pp]);
				System.out.println(resp);
				String value 		= "";
				value = ScapaBoost.jsonQuery(resp, patterns[pp], false);
		        if(DEBUG) echo((callIndex+1)+" Match found:[" + value + "]");

		        Potential potential = new Potential(callIndex, ruleIndex, patterns[pp], value, conf);
		        //int occurrence = 1; //occurrence is ALWAYS per call, with JSON parser we can get max 1 match; default is already 1
		        if (potential.addKey(keyMap,potentialsFound,conf))
		        	if(callIndex < minIndex)
		        		minIndex = callIndex;
		    }
		    catch (ScapaBoostException e) {
		    	if(DEBUG) echo((callIndex+1)+" Query Failed - " + e.getClass().getSimpleName() + " - " + e.getMessage());
		    }
		}
		return minIndex;
	}
	
	public int findStartEnd(String resp, Matcher responseCallMatcher, ArrayList<ParameterFinder.Potential> potentialsFound, int ruleIndex, int callIndex, int minIndex, ParameterFinderConfig conf, HashMap<String, Integer> keyMap, webResponse webResp ){
		responseCallMatcher.reset(resp);	// AA reuse matcher
		if(responseCallMatcher.find()) {
			HashMap<String, Integer> occurrences = new HashMap<String, Integer>();
			do{
				Potential potential = new Potential(callIndex, ruleIndex, responseCallMatcher, conf);			
	
				if (!potential.useOccurrence(occurrences, conf)) 
						continue;		
	
				if (DEBUG) echo("StartEnd match in response call: "+potential.getValue());
				if( potential.mValue.length() > 0 && ((potential.mStartDelimiter.length() > 0 && potential.mEndDelimiter.length() > 0) || (potential.mValue.length() == webResp.body.length())) ){
					if (potential.addKey(keyMap, potentialsFound, conf))
						if(callIndex < minIndex) 
							minIndex = callIndex;					
				}else{								
					if(DEBUG) echo("startDelim/endDelim/value zero length");															
				}										
	
			}while(responseCallMatcher.find());
		}
		return minIndex;
	}
	
	void runDualMode(TEMTestComponent tc, String ruleName, int ruleIndex, ParameterFinderConfig conf, HashMap<String, Integer> keyMap)throws TEMInvalidTestException{
		
		//TODO Dual mode cleanup
		/*
		String requestPattern = conf.getRequestPattern();
		String responsePattern = conf.getResponsePattern();
		int validCallsCount = validExeCalls.size();
		Application app = tc.getConnector();
		
		if(DEBUG) echo("Running in DUAL_MODE...");
		if(DEBUG) echo("Searching calls using reqest pattern: '"+requestPattern+"'");
		Pattern pReq  = (requestPattern != null) ? Pattern.compile(requestPattern, Pattern.DOTALL) : null;
		Pattern pResp = (responsePattern != null) ? Pattern.compile(responsePattern, Pattern.DOTALL) : null;	
		
		//create only once
		Matcher requestCallMatcher = pReq.matcher("");
		
		HashMap parametersFound = new HashMap();
		ArrayList parametersNotFound = new ArrayList();
		
		//int callIndex = 1;
		int responseIndex = 0;
		//int executeSectionCount = executeSection.size();
		//int validTaskCall = 0;
		//for(int a=0;a<executeSectionCount;a++){
		
		
		
		//For every valid call; Check all "string" arguments to find potential parameters by applying regExRequest regex
		for(int a=0;a<validCallsCount;a++){
			//if(mCallIndexList.containsKey(a)){ they overlap now
			String responseIndexStr = ((Integer)mCallIndexList.get(a) > 0)? mCallIndexList.get(a).toString():"";
			TEMApiCall call = (TEMApiCall)validExeCalls.get(a);
			if( !conf.useRequest(call.getProcedure()) ){
				if(DEBUG) echo((a+1)+" Ignoring call "+call.getProcedure()+" ("+responseIndexStr+")");
				continue;
			}

			if(DEBUG) echo((a+1)+" Examining Call "+call.getProcedure()+ " (" + responseIndexStr+") ...");

			ArrayList datas = call.getDatas();
			
			if(DEBUG) echo("Checking "+datas.size()+" Datas");
			
			for(int b=0;b<datas.size();b++){
				boolean rebuildIn = false;
				Object dataObj = datas.get(b);
				
				if(!(dataObj instanceof TEMData)) continue;										
				
				TEMData data = (TEMData)dataObj;
				
				if(data.getIn() == null) continue;								
				
				TEMIn in = data.getIn();
				
				//if(!in.getType().equals("string")) continue;
				if(!app.getComplexBaseType(in.getType()).equals("string") && !in.getType().equals("string")) continue;
				
				
				
				ArrayList stringFragments = new ArrayList();
				String value = in.getUnfragmentedValue();		
				
				if(DEBUG) echo("Unfragmented In values is="+value);
				
				if(conf == null) continue;										
				
				//Matcher requestCallMatcher = p.matcher(value);
				requestCallMatcher.reset(value);
				if(!requestCallMatcher.find()) continue;
				
				String endString = "";										
				
				do{
					boolean foundInResponse = false;

					//if(DEBUG) echo("Call index is "+a);
					
					for(int e=0;e<=requestCallMatcher.groupCount();e++){
						if(DEBUG) echo("Match in request call: Group count: "+requestCallMatcher.groupCount()+" G"+e+": "+requestCallMatcher.group(e));
						
					}
					
					if(requestCallMatcher.group(2).length() < conf.getMinimumParameterLength()){
						if(DEBUG) echo("Ignoring. Too small parameter name = "+requestCallMatcher.group(2).length()+", minimum is "+conf.getMinimumParameterLength());
					
						stringFragments.add(new TEMStringFragment(in, requestCallMatcher.group(0),stringFragments.size()));													
						continue;
					}
					
					if(DEBUG) echo("Considering '"+requestCallMatcher.group(2)+"' with a value of '"+requestCallMatcher.group(4)+"'...");
					
					if(parametersFound.containsKey(requestCallMatcher.group(2)+DIV+requestCallMatcher.group(4))){
						if(DEBUG) echo("Already found parameter '"+requestCallMatcher.group(2)+"' with value '"+requestCallMatcher.group(4)+"'");
						
						rebuildIn = true;
						TEMParameter paraX = (TEMParameter)parametersFound.get(requestCallMatcher.group(2)+DIV+requestCallMatcher.group(4));
						
						if(requestCallMatcher.group(1).length() > 0) stringFragments.add(new TEMStringFragment(in, requestCallMatcher.group(1),stringFragments.size()));
						stringFragments.add(new TEMStringFragment(in, requestCallMatcher.group(2)+requestCallMatcher.group(3),stringFragments.size()));
						TEMStringFragment newStringFragmentParameter = new TEMStringFragment(in, requestCallMatcher.group(4),stringFragments.size());
						newStringFragmentParameter.setParameter(paraX);											
						stringFragments.add(newStringFragmentParameter);
						if(requestCallMatcher.group(5).length() > 0) stringFragments.add(new TEMStringFragment(in, requestCallMatcher.group(5),stringFragments.size()));
						continue;
					}else if(parametersNotFound.contains(requestCallMatcher.group(2)+DIV+requestCallMatcher.group(4))){
						if(DEBUG) echo("Already NOT found parameter '"+requestCallMatcher.group(2)+"' with a value '"+requestCallMatcher.group(4)+"'");
						
						continue;
					}else{
						if(DEBUG) echo("Searching responses for parameter '"+requestCallMatcher.group(2)+"' with a value '"+requestCallMatcher.group(4)+"'...");
																
						if(DEBUG) echo("Loop Pass"+ruleIndex+": Response RegExp raw: "+responsePattern);
						
						//AA for each valid result from request search, replacing placeholders in response regex
						String regExpResponseDual = responsePattern;
						
						regExpResponseDual = regExpResponseDual.replaceAll("__PARAMETER_NAME__",requestCallMatcher.group(2));
						regExpResponseDual = regExpResponseDual.replaceAll("__PARAMETER_VALUE__",requestCallMatcher.group(4));
						
						if(DEBUG) echo("Looking in responses using RegExp pattern ["+regExpResponseDual+"]");
						
						//we need to compile here time as it is per match pattern
						Pattern pRespDual = Pattern.compile(regExpResponseDual, Pattern.DOTALL);
						Matcher responseCallMatcher = pRespDual.matcher("");
						
						for(int d=a-1;d>=1;d--){
							//use new method to get Response
							//String resp = assistant.getResponseAt(d);
							
							//TODO AA restrict which responses we will search
							webResponse webResp = getWebResponseAt(d);
							String resp = webResp.header + webResp.body;
							//String resp = getResponseAt(d);
						
							if(DEBUG) echo("Examining Response at index "+d);
							
							if(resp == null){
								if(DEBUG) echo("Response is not of a valid type to inspect");
								
								continue;
							}
							
							responseCallMatcher.reset(value);
							if(responseCallMatcher.find()){
								
								if(DEBUG) echo("Found '"+requestCallMatcher.group(2)+"' in response at index "+d+": "+responseCallMatcher.group(0));

								for(int e=0;e<=responseCallMatcher.groupCount();e++){
									if(DEBUG) echo("Match in response call: Group count: "+responseCallMatcher.groupCount()+" G"+e+": "+responseCallMatcher.group(e));															
								}
								
								String startDelim = responseCallMatcher.group(1);
								String endDelim = responseCallMatcher.group(2);
								
								if(startDelim.length() > 0 && endDelim.length() > 0){
								
									foundInResponse = true;
									rebuildIn = true;
									int occurence = 1;
									//TODO AA sort out naming of parameters. Here we must have name from regex. Which one to use first??
									String nameP = conf.getNameMyParameters() == null ? stripLeadingAndTrailingUnderscore(pCleanNames.matcher(requestCallMatcher.group(2).toUpperCase()).replaceAll("_")) : conf.getNameMyParameters();
									if(nameP.length()==0) {nameP = stripLeadingAndTrailingUnderscore(pCleanNames.matcher(requestCallMatcher.group(4).toUpperCase()).replaceAll("_"));}
									if(DEBUG) echo("insertParseAPI(): "+d+", "+nameP+", "+startDelim+", "+endDelim);
									
									try {
										//Parameter newParameter = assistant.insertParseAPI(tc,d,conf.getNameMyParameters() == null ? requestCallMatcher.group(2) : conf.getNameMyParameters(),startDelim,endDelim,occurence,requestCallMatcher.group(4), conf.getReuseParameter());
										TEMParameter newParameter;
										
										//insertParseResponseStartEnd replaced
										newParameter = insertParseResponseStartEnd(tc,d,nameP,startDelim,endDelim,occurence,requestCallMatcher.group(4), conf.getReuseParameter(), conf.getPrintValue());
										parametersFound.put(requestCallMatcher.group(2)+DIV+requestCallMatcher.group(4), newParameter);
										if(requestCallMatcher.group(1).length() > 0) stringFragments.add(new TEMStringFragment(in, requestCallMatcher.group(1),stringFragments.size()));
										stringFragments.add(new TEMStringFragment(in, requestCallMatcher.group(2)+requestCallMatcher.group(3),stringFragments.size()));
										TEMStringFragment newStringFragmentParameter = new TEMStringFragment(in, requestCallMatcher.group(4),stringFragments.size());
										newStringFragmentParameter.setParameter(newParameter);											
										stringFragments.add(newStringFragmentParameter);
										if(requestCallMatcher.group(5).length() > 0) stringFragments.add(new TEMStringFragment(in, requestCallMatcher.group(5),stringFragments.size()));
									} catch (Exception e) {
										// TODO Auto-generated catch block
										e.printStackTrace();
									}
									break;
								}else{
									String errMsg = "startDelim/endDelim zero length";
									
									if(DEBUG) echo(errMsg);															
								}
							}
							
							resp = null;
							responseCallMatcher.reset("");
							responseCallMatcher = null;
							//System.gc();
						}
						
						if(!foundInResponse){
							parametersNotFound.add(requestCallMatcher.group(2)+DIV+requestCallMatcher.group(4));
							stringFragments.add(new TEMStringFragment(in, requestCallMatcher.group(0),stringFragments.size()));
						}
					}
					
					endString = value.substring(requestCallMatcher.end());
					
					//System.gc();
				}while(requestCallMatcher.find());
				
				if(endString.length() > 0){
					stringFragments.add(new TEMStringFragment(in,endString,stringFragments.size()));
				}
				
				if(!rebuildIn){
					//TODO
					//Look for the value of the parameter 'standalone'.
					//This can happen in JS.
					//This search should be done only is the value is 'unique' enough to prevent
					//false discovery (i.e. the number 7 could be in various places but QWSDERT is unique enough).
				}
				
				if(rebuildIn){
					if(in.hasChildren()){in.fragment();in.fragment();}
					ArrayList oldFrags = in.getStringFragments();
					oldFrags.clear();
					
					for(int yy=0;yy<stringFragments.size();yy++){
						oldFrags.add(stringFragments.get(yy));
					}
				}
				//System.gc();
			}
			//System.gc();
		}
		System.gc();*/
	}

}