package com.scapatech.http.remedy;

import java.net.URLDecoder;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.scapatech.http.remedy.midtier701.CompileExternalQualification;
import com.scapatech.http.remedy.midtier701.CompileQualification;
import com.scapatech.http.remedy.midtier701.DeleteEntry;
import com.scapatech.http.remedy.midtier701.DeleteSearch;
import com.scapatech.http.remedy.midtier701.ExecuteService;
import com.scapatech.http.remedy.midtier701.ExpandMenu;
import com.scapatech.http.remedy.midtier701.GetARUserPreference;
import com.scapatech.http.remedy.midtier701.GetCurrencyExchangeRates;
import com.scapatech.http.remedy.midtier701.GetEntry;
import com.scapatech.http.remedy.midtier701.GetEntryList;
import com.scapatech.http.remedy.midtier701.GetFieldDefaults;
import com.scapatech.http.remedy.midtier701.GetGuideServerAndForm;
import com.scapatech.http.remedy.midtier701.GetMenuDefinition;
import com.scapatech.http.remedy.midtier701.GetPushFieldTypes;
import com.scapatech.http.remedy.midtier701.GetQBETableEntryList;
import com.scapatech.http.remedy.midtier701.GetSQLEntryList;
import com.scapatech.http.remedy.midtier701.GetServerTimestamp;
import com.scapatech.http.remedy.midtier701.GetTableEntryList;
import com.scapatech.http.remedy.midtier701.GetURLForForm;
import com.scapatech.http.remedy.midtier701.MarkAlert;
import com.scapatech.http.remedy.midtier701.ParseAndEncodeQualifier;
import com.scapatech.http.remedy.midtier701.ParseAndEvaluateQualifier;
import com.scapatech.http.remedy.midtier701.RefreshARUserPreferences;
import com.scapatech.http.remedy.midtier701.SaveSearch;
import com.scapatech.http.remedy.midtier701.SaveTableSettings;
import com.scapatech.http.remedy.midtier701.ServerRunProcess;
import com.scapatech.http.remedy.midtier701.SetARUserPreference;
import com.scapatech.http.remedy.midtier701.SetEntry;
import com.scapatech.http.remedy.midtier701.SetEntryList;
import com.scapatech.http.remedy.midtier701.SetOverride;
import com.scapatech.utils.Utilities;

public class HTTPCall
{
    private int mRemedyServerVersion = -1;
    
	private String mRequest = null;
	private String mResponse = null;
		
	private String mRemedyString = null;
	private String mCommand = null;	
	
	private RemedyCall mRemedyCall = null;
	
	private HTTPCall()
	{
	}
	
	public HTTPCall(String request,
	        		String response)throws Throwable
	{
	    // TODO
	    // Need to specify what version of the Remedy server we are dealing with.
	    // We can guess that if HTTP POSTs are used it is 6.3 and if HTTP GETs
	    // are used it is either 7.0.0 or 7.0.1.
	    // The HTTP responses or the format of the Remedy string could be used.
	    // Better to have it specified.
	    mRemedyServerVersion = Constants.REMEDY_MID_TIER_7_0_1;
	    
	    mRequest = request;
	    mResponse = response;
	    
	    process();	    
	}
	
	private void process()throws Throwable
	{
	    processRequest();
	    processResponse();
	}
	
	private void processRequest()throws Throwable
	{
	    String regExp1 = Constants.HTTP_REQUEST_REG_EXP;
		Pattern p1 = Pattern.compile(regExp1, 
		        					 Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
		Matcher m1 = p1.matcher(mRequest);
		
		if(m1.find())
		{
			String method = m1.group(1);
			String resource = m1.group(2);
			String body = m1.group(5);
			
			String relativeResource = Utilities.getRelativeResource(resource);
			
			if(relativeResource == null || (relativeResource != null && !relativeResource.startsWith("/arsys/BackChannel"))) 
		    {
			    String errMsg = new StringBuffer().append("Error. HTTP resource '").append(relativeResource).append("' doesn't start with '/arsys/BackChannel'.").toString(); 
			    throw new Exception(errMsg);
		    }
			
			// Get the full Remedy command string.
			
			String s2 = null;
			
			if(method.toLowerCase().equals("get")) 
			{
			    String regExp2 = "[\\?&]+param=([^&]*)";
				Pattern p2 = Pattern.compile(regExp2, 
				        					 Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
			    Matcher m2 = p2.matcher(relativeResource);
				
			    if(!m2.find())
			    {
			        String errMsg = new StringBuffer().append("Error. HTTP resource '").append(relativeResource).append("' doesn't contain 'param='.").toString(); 
		    		throw new Exception(errMsg);
			    }
			    
			    s2 = URLDecoder.decode(m2.group(1),
			            		  	   "UTF-8"); 			    			    			   
			}
			else if(method.toLowerCase().equals("post")) 
			{
			    s2 = body;
			}
			else
			{
			    String errMsg = new StringBuffer().append("Error. HTTP GET or POST method expected. Got '").append(method).append("'.").toString(); 
		    	throw new Exception(errMsg);
			}
			
			String num1 = s2.substring(0,
		            				   s2.indexOf("/"));
		    int len1 = Integer.parseInt(num1);			    			   			   
		    mRemedyString = s2.substring(0,
		            					 s2.indexOf("/")+1+len1);					
		    
		    // Get the various bits of data needed from this command string.
		    
		    // 148/GetTableEntryList/8/sunblock14/Remedy Support26/Default Administrator View9/35020100012/1/8/sunblock12/SHR:Bulletin1/01/52/0/9/('7' = 0)2/0/2/0/2/0/
			String temp = mRemedyString;
			
			// GetTableEntryList/8/sunblock14/Remedy Support26/Default Administrator View9/35020100012/1/8/sunblock12/SHR:Bulletin1/01/52/0/9/('7' = 0)2/0/2/0/2/0/
		    temp = temp.substring(temp.indexOf("/")+1);
		    
		    mCommand = temp.substring(0,
		            				  temp.indexOf("/"));
		    
		    // 8/sunblock14/Remedy Support26/Default Administrator View9/35020100012/1/8/sunblock12/SHR:Bulletin1/01/52/0/9/('7' = 0)2/0/2/0/2/0/
		    temp = temp.substring(0,
		            			  temp.indexOf("/")+1);
		    
		    switch(mRemedyServerVersion)
		    {
		    	case(Constants.REMEDY_MID_TIER_6_3):
		    	{
		    	    // TODO
		    	    break;
		    	}
		    
		    	case(Constants.REMEDY_MID_TIER_7_0_0):
		    	{
		    	    // TODO
		    	    break;
		    	}
		    	
		    	case(Constants.REMEDY_MID_TIER_7_0_1):
		    	{
		    	    if(mCommand.equals(Constants.GET_ENTRY_LIST))
		    	    {
		    	        mRemedyCall = new GetEntryList(temp);
		    	    }
		    	    else if(mCommand.equals(Constants.SET_ENTRY_LIST))
		    	    {
		    	        mRemedyCall = new SetEntryList(temp);
		    	    }
		    	    else if(mCommand.equals(Constants.GET_ENTRY))
		    	    {
		    	        mRemedyCall = new GetEntry(temp);
		    	    }
		    	    else if(mCommand.equals(Constants.SET_ENTRY))
		    	    {
		    	        mRemedyCall = new SetEntry(temp);
		    	    }
		    	    else if(mCommand.equals(Constants.GET_SQL_ENTRY_LIST))
		    	    {
		    	        mRemedyCall = new GetSQLEntryList(temp);
		    	    }
		    	    else if(mCommand.equals(Constants.DELETE_ENTRY))
		    	    {
		    	        mRemedyCall = new DeleteEntry(temp);
		    	    }
		    	    else if(mCommand.equals(Constants.COMPILE_QUALIFICATION))
		    	    {
		    	        mRemedyCall = new CompileQualification(temp);
		    	    }
		    	    else if(mCommand.equals(Constants.COMPILE_EXTERNAL_QUALIFICATION))
		    	    {
		    	        mRemedyCall = new CompileExternalQualification(temp);
		    	    }
		    	    else if(mCommand.equals(Constants.SERVER_RUN_PROCESS))
		    	    {
		    	        mRemedyCall = new ServerRunProcess(temp);
		    	    }
		    	    else if(mCommand.equals(Constants.EXPAND_MENU))
		    	    {
		    	        mRemedyCall = new ExpandMenu(temp);
		    	    }
		    	    else if(mCommand.equals(Constants.GET_MENU_DEFINITION))
		    	    {
		    	        mRemedyCall = new GetMenuDefinition(temp);
		    	    }
		    	    else if(mCommand.equals(Constants.GET_ARUSER_PREFERENCE))
		    	    {
		    	        mRemedyCall = new GetARUserPreference(temp);
		    	    }
		    	    else if(mCommand.equals(Constants.SET_ARUSER_PREFERENCE))
		    	    {
		    	        mRemedyCall = new SetARUserPreference(temp);
		    	    }
		    	    else if(mCommand.equals(Constants.REFRESH_ARUSER_PREFERENCES))
		    	    {
		    	        mRemedyCall = new RefreshARUserPreferences(temp);
		    	    }
		    	    else if(mCommand.equals(Constants.GET_URL_FOR_FORM))
		    	    {
		    	        mRemedyCall = new GetURLForForm(temp);
		    	    }
		    	    else if(mCommand.equals(Constants.GET_TABLE_ENTRY_LIST))
		    	    {
		    	        mRemedyCall = new GetTableEntryList(temp);
		    	    }
		    	    else if(mCommand.equals(Constants.GET_QBE_TABLE_ENTRY_LIST))
		    	    {
		    	        mRemedyCall = new GetQBETableEntryList(temp);
		    	    }
		    	    else if(mCommand.equals(Constants.GET_GUIDE_SERVER_AND_FORM))
		    	    {
		    	        mRemedyCall = new GetGuideServerAndForm(temp);
		    	    }
		    	    else if(mCommand.equals(Constants.GET_CURRENCY_EXCHANGE_RATES))
		    	    {
		    	        mRemedyCall = new GetCurrencyExchangeRates(temp);
		    	    }
		    	    else if(mCommand.equals(Constants.GET_PUSH_FIELD_TYPES))
		    	    {
		    	        mRemedyCall = new GetPushFieldTypes(temp);
		    	    }
		    	    else if(mCommand.equals(Constants.GET_SERVER_TIMESTAMP))
		    	    {
		    	        mRemedyCall = new GetServerTimestamp(temp);
		    	    }
		    	    else if(mCommand.equals(Constants.MARK_ALERT))
		    	    {
		    	        mRemedyCall = new MarkAlert(temp);
		    	    }
		    	    else if(mCommand.equals(Constants.PARSE_AND_ENCODE_QUALIFIER))
		    	    {
		    	        mRemedyCall = new ParseAndEncodeQualifier(temp);
		    	    }
		    	    else if(mCommand.equals(Constants.PARSE_AND_EVALUATE_QUALIFIER))
		    	    {
		    	        mRemedyCall = new ParseAndEvaluateQualifier(temp);
		    	    }
		    	    else if(mCommand.equals(Constants.GET_FIELD_DEFAULTS))
		    	    {
		    	        mRemedyCall = new GetFieldDefaults(temp);
		    	    }
		    	    else if(mCommand.equals(Constants.SET_OVERRIDE))
		    	    {
		    	        mRemedyCall = new SetOverride(temp);
		    	    }
		    	    else if(mCommand.equals(Constants.SAVE_SEARCH))
		    	    {
		    	        mRemedyCall = new SaveSearch(temp);
		    	    }
		    	    else if(mCommand.equals(Constants.DELETE_SEARCH))
		    	    {
		    	        mRemedyCall = new DeleteSearch(temp);
		    	    }
		    	    else if(mCommand.equals(Constants.SAVE_TABLE_SETTINGS))
		    	    {
		    	        mRemedyCall = new SaveTableSettings(temp);
		    	    }
		    	    else if(mCommand.equals(Constants.EXECUTE_SERVICE))
		    	    {
		    	        mRemedyCall = new ExecuteService(temp);
		    	    }
		    	    else
	    	        {
		    	        String errMsg = new StringBuffer().append("Error. Unknown Remedy Mid-Tier API [").append(mCommand).append("].").toString();
		    	    	throw new Exception(errMsg);
	    	        }
		    	    
		    	    break;
		    	}
		    	
		    	default:
		    	{
		    	    String errMsg = new StringBuffer().append("Error. Unknown Remedy Mid-Tier version [").append(mRemedyServerVersion).append("].").toString();
		    	    throw new Exception(errMsg);
		    	}
		    }
		}
		else
		{
		    String errMsg = "Error. Unable to process HTTP request string."; 
		    throw new Exception(errMsg);
		}
	}
	
	private void processResponse()throws Throwable
	{
	    // TODO
	}
	
	public String getRequest()
	{
	    return mRequest;
	}
	
	public String getResponse()
	{
	    return mResponse;
	}
	
	public String getCommand()
	{
	    return mCommand;
	}	
}