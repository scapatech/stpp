package com.scapatech.mediator.http_1_1;

import java.util.ArrayList;

import com.scapatech.controller.mediator.TestComponentMediatorAdapter;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMStringFragment;

// NS - 9th March 2010 - this new invoker parameterises the nfuse token value returned 
// from silentDetection.aspx before continuing with SM's original NFuse invoker.
//
// NS - 24th March 2010 - the new invoker completely replaces SM's original NFuse invoker
// (which failed with multiple launch.ica requests in task).

public final class Http_1_1NFuseMediatorInvoker  extends TestComponentMediatorAdapter
{
	static final boolean VERBOSE = false;
	
	static final String TOKEN_RESOURCE_1 = "clientDetectionPreInputs.aspx";
	static final String TOKEN_RESOURCE_2 = "silentDetection.aspx";

	static final String LAUNCH_ICA_RESOURCE = "launch.ica";
	
	static final int VERSION_1 = 1;
	static final int VERSION_2 = 2;
	
	static final String SEARCH_STRING_1 = "name=\"SessionToken\" value=\"";
	static final String SEARCH_STRING_2 = "name=\"SESSION_TOKEN\" value=\"";
	
	public final void transformTestComponent(TEMTestComponent tc) throws TEMInvalidTestException
	{
		try
	    {
	    	// The State object helps keeps track of the current api call using its index.
			// This helps with the insertion of new api calls without breaking out of the iteration.
			// It also means that this mediator can handle multiple, consecutive NFuse token-handling api-sequences within the testcomponent. 
			State state = new State(tc);
	    	
	    	// parameteriseSessionTokens(State) looks for a request for TOKEN_RESOURCE and then inserts
			// api calls to parse the resultant response to obtain an NFuse Session Token and store its 
			// value in a new parameter. This parameter is then mapped to fragments within the headers and content
			// of various following api calls, if found.
			// Each call to parameteriseSessionTokens processes a whole (expected) api sub-sequence and then
			// returns the State index pointer to the end of that sub-sequence. The fact that parameteriseSessionTokens
			// is contained within a loop means that multiple such api sub-sequences could/should be processed correctly,
			// though in reality this invariably never happens.
			while (call(state) != null)
	    		parameteriseSessionTokens(state);
	    	
			// re-initialise the State object, ready to iterate through the api calls again.
	    	state = new State(tc);
	    	
	    	// parameteriseLaunchICAFiles(State) looks for a request to LAUNCH_ICA_RESOURCE and then inserts api calls
	    	// to store the resultant response body in a parameter. This should be the actual .ica file content.
	    	// The use of the loop ensures that multiple occurences of requests for LAUNCH_ICA_RESOURCE are handled.
	    	while (call(state) != null)
	    		parameteriseLaunchICAFiles(state);

	    	// Do it all again for the new api calls
	    	state = new State(tc);
	    	while (call(state) != null)
	    		parameteriseSessionTokens2(state);
	    	state = new State(tc);
	    	while (call(state) != null)
	    		parameteriseLaunchICAFiles2(state);
	    }
		catch(Throwable t)
		{
		    throw (new TEMInvalidTestException(t.getMessage()));
		}
	}
	
	int getVersion(String str){
		int version = VERSION_2;
		
		if(str.indexOf(TOKEN_RESOURCE_1) >= 0)
		{
			version = VERSION_1;
		}
		else if(str.indexOf(TOKEN_RESOURCE_2) >= 0)
		{
			version = VERSION_2;
		}
		
		return version;
	}
	
	String getTokenResource(int version){
		String tokenResource = TOKEN_RESOURCE_2;
		
		switch(version)
		{
			case(VERSION_1):{
				tokenResource = TOKEN_RESOURCE_1;
				break;
			}
			
			default:
			case(VERSION_2):{
				tokenResource = TOKEN_RESOURCE_2;
				break;
			}
		}
		return tokenResource;
	}
	
	String getSearchString(int version){
		String searchString = SEARCH_STRING_2;
		
		switch(version)
		{
			case(VERSION_1):{
				searchString = SEARCH_STRING_1;
				break;
			}
			
			default:
			case(VERSION_2):{
				searchString = SEARCH_STRING_2;
				break;
			}
		}
		return searchString;
	}
	
	void parameteriseSessionTokens(State state) throws TEMInvalidTestException
	{
		// First we have to find an httpCreateRequest call with TOKEN_RESOURCE in the resource argument.
		
		if(call(state).getProcedure().equalsIgnoreCase("httpCreateRequest"))	//$NON-NLS-1$
		{
			int version = getVersion(((TEMData)call(state).getDatas().get(4)).getIn().getUnfragmentedValue());
			String tokenResource = getTokenResource(version);			
			String searchString = getSearchString(version);
			
			boolean sessionTokenInResponse = false;
			
			if(((TEMData)call(state).getDatas().get(4)).getIn().getUnfragmentedValue().indexOf(tokenResource) >= 0){
				
				//Look for the Cookie "WIClientInfo".
				
				String cookie = ((TEMData)call(state).getDatas().get(5)).getIn().getUnfragmentedValue();
				
				if(cookie != null && cookie.length() > 0 && cookie.indexOf("WIClientInfo") >= 0){
					sessionTokenInResponse = true;
					
					if(VERBOSE){
						displayer.setStatus("Found 'WIClientInfo' Cookie in 'httpCreateRequest' call.");
					}
				}else{
					int x = 1;
					TEMApiCall setCookieCall = null;
					
					while(!((state.index - x) <= 0)){
						Object tempObj = state.kids.get(state.index - x);
						
						if(tempObj instanceof TEMApiCall && ((TEMApiCall)tempObj).getProcedure().equalsIgnoreCase("httpSetCookie")){
							setCookieCall = (TEMApiCall)tempObj;
							break;
						}else if(tempObj instanceof TEMApiCall && ((TEMApiCall)tempObj).getProcedure().equalsIgnoreCase("httpDestroyRequest")){
							break;
						}
						
						x++;
					}

					if(setCookieCall != null && setCookieCall instanceof TEMApiCall && ((TEMData)setCookieCall.getDatas().get(3)).getIn().getUnfragmentedValue().indexOf("WIClientInfo") >= 0){
						sessionTokenInResponse = true;
						
						if(VERBOSE){
							displayer.setStatus("Found 'WIClientInfo' Cookie in 'httpSetCookie' call.");
						}
					}
				}
			}
				
			if (sessionTokenInResponse)	//$NON-NLS-1$
			{
				// Once we've found the right httpCreateRequest we continue to search through the 
				// following calls till we find the corresponding httpRunRequest.
				
				TEMData createRequestHandle = (TEMData)call(state).getDatas().get(9);
				
				boolean foundRunRequest = false;
				boolean validSequence = true;
				
				state.index++;
				
				if (VERBOSE)
					displayer.setStatus("Found httpCreateRequest call for resource \" " + tokenResource + " \". Looking for corresponding httpRunRequest call...");
				
				while (!foundRunRequest && validSequence)
				{
					TEMApiCall call = call(state);
					
					if (call == null)
					{
						validSequence = false;
						
						displayer.setWarning("Unable to find httpRunRequest call for resource \" " + tokenResource + " \". Reached end of calls.");
					}
					else if (call.getProcedure().equalsIgnoreCase("httpRunRequest"))
					{
						TEMData runRequestHandle = (TEMData)call.getDatas().get(0);
						
						if (runRequestHandle.getParameter() != null && createRequestHandle.getParameter() != null)
						{
							if (runRequestHandle.getParameter() == createRequestHandle.getParameter())
							{
								foundRunRequest = true;
							}
							else
							{
								displayer.setWarning("Unable to find httpRunRequest call for resource \" " + tokenResource + " \". First httpRunRequest found with non-matching request handle parameterisation.");
								validSequence = false;
							}
						}
						else
						{
							displayer.setWarning("Unable to find httpRunRequest call for resource \" " + tokenResource + " \". Request handle not parameterised.");
							validSequence = false;
						}
					}
					else if (call.getProcedure().equalsIgnoreCase("httpCreateRequest"))
					{
						displayer.setWarning("Unable to find httpRunRequest call for resource \" " + tokenResource + " \". Another httpCreateRequest call was encountered first.");
						validSequence = false;
					}
					else if (call.getProcedure().equalsIgnoreCase("httpDestroyRequest"))
					{
						displayer.setWarning("Unable to find httpRunRequest call for resource \" " + tokenResource + " \". An httpDestroyRequest call was encountered first.");
						validSequence = false;
					}
					else
					{
						state.index++;
					}
				}
				
				if (foundRunRequest)
				{
					if (VERBOSE)
						displayer.setStatus("Found httpRunRequest call for resource \" " + tokenResource + " \"");
					
					TEMParameter nFuseSessionTokenParameter = new TEMParameter(state.testComponent.getDeclare(), state.testComponent.getDeclare().getUniquelyIndexedParameterName("P_NFUSE_SESSION_TOKEN_"), "string", "");
					nFuseSessionTokenParameter.setLength(256);
					nFuseSessionTokenParameter.setVariable(true);
	
					TEMApiCall parseResponseCall = new TEMApiCall(state.testComponent.getExecute(), "httpParseResponse");
					((TEMData)parseResponseCall.getDatas().get(0)).getIn().setValue(createRequestHandle.getOut().getUnfragmentedValue());
					((TEMData)parseResponseCall.getDatas().get(0)).setParameter(createRequestHandle.getParameter());
					((TEMData)parseResponseCall.getDatas().get(1)).getIn().setValue(searchString);
					((TEMData)parseResponseCall.getDatas().get(2)).getIn().setValue("\"");
					((TEMData)parseResponseCall.getDatas().get(3)).getIn().setValue("0");
					((TEMData)parseResponseCall.getDatas().get(4)).setParameter(nFuseSessionTokenParameter);
	
					state.testComponent.getDeclare().addParameter(nFuseSessionTokenParameter);
						
					((TEMExecuteSection)call(state).getParent()).insertChildAfter(parseResponseCall, call(state));
						
					refreshKids(state);
					
					state.index += 2;
					
					if (VERBOSE)
						displayer.setStatus("Inserted httpParseResponse call for resource \" " + tokenResource + " \" to obtain NFuse Session Token and store it in parameter " + nFuseSessionTokenParameter.getName() + ". Looking for following, dependent httpCreateRequest calls...");
					
					validSequence = true;

					ArrayList NFuse_CTX_Token_GetResources = new ArrayList();
					NFuse_CTX_Token_GetResources.add("nativeClientDetection.aspx");
					NFuse_CTX_Token_GetResources.add("finish.aspx");
					NFuse_CTX_Token_GetResources.add("reconnect.aspx");
					NFuse_CTX_Token_GetResources.add("launcher.aspx");
					NFuse_CTX_Token_GetResources.add(LAUNCH_ICA_RESOURCE);
					
					ArrayList SessionToken_PostResources = new ArrayList();
					SessionToken_PostResources.add("start.aspx");
					
					ArrayList SESSION_TOKEN_PostResources = new ArrayList();
					SESSION_TOKEN_PostResources.add("clientDetectionOutputs.aspx");
					SESSION_TOKEN_PostResources.add("login.aspx");
					
					while (validSequence)
					{
						TEMApiCall call = call(state);
						
						if (call == null)
						{
							validSequence = false;
						}
						else if (call.getProcedure().equalsIgnoreCase("httpCreateRequest"))
						{
							for (int i=0; i<NFuse_CTX_Token_GetResources.size(); i++)
							{
								if (((TEMData)call(state).getDatas().get(3)).getIn().getValue().equals("GET"))
								{
									if (((TEMData)call(state).getDatas().get(4)).getIn().getUnfragmentedValue().indexOf((String)NFuse_CTX_Token_GetResources.get(i)) >= 0)
									{
										ArrayList resourceFragments = ((TEMData)call(state).getDatas().get(4)).getIn().getStringFragments();
										
										if(resourceFragments.size() > 1){
											int j = 0;
											while (j < resourceFragments.size() && !(((TEMStringFragment)resourceFragments.get(j)).getValue().equals("NFuse_Token=") || ((TEMStringFragment)resourceFragments.get(j)).getValue().equals("CTX_Token=")))
												j++;
											
											String tokenName = ((TEMStringFragment)resourceFragments.get(j)).getValue().equals("NFuse_Token=") ? "NFuse_Token" : "CTX_Token";
											j++;
											((TEMStringFragment)resourceFragments.get(j)).setParameter(nFuseSessionTokenParameter);
											
											if (VERBOSE)
												displayer.setStatus("Found httpCreateRequest call for " + ((TEMData)call(state).getDatas().get(3)).getIn().getValue() + " resource \"" + NFuse_CTX_Token_GetResources.get(i) + "\" and parameterised '" + tokenName + "' value in resource with parameter " + nFuseSessionTokenParameter.getName());
										}
										else
										{
											displayer.setWarning("Unable to process httpCreateRequest call for " + ((TEMData)call(state).getDatas().get(3)).getIn().getValue() + " resource \"" + NFuse_CTX_Token_GetResources.get(i) + "\". Found httpCreateRequest call, but its resource parameter is not fragmented as required.");
										}
									}
								}
							}
							
							for (int i=0; i<SessionToken_PostResources.size(); i++)
							{
								if (((TEMData)call(state).getDatas().get(3)).getIn().getValue().equals("POST"))
								{
									if (((TEMData)call(state).getDatas().get(4)).getIn().getUnfragmentedValue().indexOf((String)SessionToken_PostResources.get(i)) >= 0)
									{
										ArrayList bodyFragments = ((TEMData)call(state).getDatas().get(7)).getIn().getStringFragments();
										
										if(bodyFragments.size() > 1){
											int j = 0;
											while (j < bodyFragments.size() && !((TEMStringFragment)bodyFragments.get(j)).getValue().equals("SessionToken="))
												j++;
											
											j++;
											((TEMStringFragment)bodyFragments.get(j)).setParameter(nFuseSessionTokenParameter);
											
											if (VERBOSE)
												displayer.setStatus("Found httpCreateRequest call for " + ((TEMData)call(state).getDatas().get(3)).getIn().getValue() + " resource \"" + SessionToken_PostResources.get(i) + "\" and parameterised 'SessionToken' value in body with parameter " + nFuseSessionTokenParameter.getName());
										}
										else
										{
											displayer.setWarning("Unable to process httpCreateRequest call for " + ((TEMData)call(state).getDatas().get(3)).getIn().getValue() + " resource \"" + SessionToken_PostResources.get(i) + "\". Found httpCreateRequest call, but its body parameter is not fragmented as required.");
										}
									}
								}
							}
							
							for (int i=0; i<SESSION_TOKEN_PostResources.size(); i++)
							{
								if (((TEMData)call(state).getDatas().get(3)).getIn().getValue().equals("POST"))
								{
									if (((TEMData)call(state).getDatas().get(4)).getIn().getUnfragmentedValue().indexOf((String)SESSION_TOKEN_PostResources.get(i)) >= 0)
									{
										ArrayList bodyFragments = ((TEMData)call(state).getDatas().get(7)).getIn().getStringFragments();
										
										if(bodyFragments.size() > 1){
											int j = 0;
											while (j < bodyFragments.size() && !((TEMStringFragment)bodyFragments.get(j)).getValue().equals("SESSION_TOKEN="))
												j++;
											
											j++;
											((TEMStringFragment)bodyFragments.get(j)).setParameter(nFuseSessionTokenParameter);
											
											if (VERBOSE)
												displayer.setStatus("Found httpCreateRequest call for " + ((TEMData)call(state).getDatas().get(3)).getIn().getValue() + " resource \"" + SESSION_TOKEN_PostResources.get(i) + "\" and parameterised 'SESSION_TOKEN' value in body with parameter " + nFuseSessionTokenParameter.getName());
										}
										else
										{
											displayer.setWarning("Unable to process httpCreateRequest call for " + ((TEMData)call(state).getDatas().get(3)).getIn().getValue() + " resource \"" + SESSION_TOKEN_PostResources.get(i) + "\". Found httpCreateRequest call, but its body parameter is not fragmented as required.");
										}
									}
								}
							}
							
							state.index++;
						}
						else
						{
							state.index++;
						}
					}
				}
			}
			else
			{
				state.index++;
			}
		}
		else
		{
			state.index++;
		}
	}
	
	void parameteriseSessionTokens2(State state) throws TEMInvalidTestException
	{
		// First we have to find an httpCreateRequest call with TOKEN_RESOURCE in the resource argument.
		
		if(call(state).getProcedure().equalsIgnoreCase("httpGET") || call(state).getProcedure().equalsIgnoreCase("httpPOST"))	//$NON-NLS-1$
		{
			int version = getVersion(((TEMData)call(state).getDatas().get(4)).getIn().getUnfragmentedValue());
			String tokenResource = getTokenResource(version);			
			String searchString = getSearchString(version);
			
			boolean sessionTokenInResponse = false;
			
			if(((TEMData)call(state).getDatas().get(4)).getIn().getUnfragmentedValue().indexOf(tokenResource) >= 0){
				
				//Look for the Cookie "WIClientInfo".
				
				String cookie = ((TEMData)call(state).getDatas().get(5)).getIn().getUnfragmentedValue();
				
				if(cookie != null && cookie.length() > 0 && cookie.indexOf("WIClientInfo") >= 0){
					sessionTokenInResponse = true;
					
					if(VERBOSE){
						displayer.setStatus("Found 'WIClientInfo' Cookie in '"+call(state).getProcedure()+"' call.");
					}
				}else{
					int x = 1;
					TEMApiCall setCookieCall = null;
					
					while(!((state.index - x) <= 0)){
						Object tempObj = state.kids.get(state.index - x);
						
						if(tempObj instanceof TEMApiCall && ((TEMApiCall)tempObj).getProcedure().equalsIgnoreCase("httpSetCookie")){
							setCookieCall = (TEMApiCall)tempObj;
							break;
						}else if(tempObj instanceof TEMApiCall 
									&& (((TEMApiCall)tempObj).getProcedure().equalsIgnoreCase("httpGET")
											||
											((TEMApiCall)tempObj).getProcedure().equalsIgnoreCase("httpPOST"))){
							break;
						}
						
						x++;
					}

					if(setCookieCall != null && setCookieCall instanceof TEMApiCall && ((TEMData)setCookieCall.getDatas().get(3)).getIn().getUnfragmentedValue().indexOf("WIClientInfo") >= 0){
						sessionTokenInResponse = true;
						
						if(VERBOSE){
							displayer.setStatus("Found 'WIClientInfo' Cookie in 'httpSetCookie' call.");
						}
					}
				}
			}
			
			if (sessionTokenInResponse)	//$NON-NLS-1$
			{
				TEMData clientHandle = (TEMData)call(state).getDatas().get(0);
				
				TEMParameter nFuseSessionTokenParameter = new TEMParameter(state.testComponent.getDeclare(), state.testComponent.getDeclare().getUniquelyIndexedParameterName("P_NFUSE_SESSION_TOKEN_"), "string", "");
				nFuseSessionTokenParameter.setLength(256);
				nFuseSessionTokenParameter.setVariable(true);

				TEMApiCall parseLastResponseCall = new TEMApiCall(state.testComponent.getExecute(), "httpParseLastResponse");
				((TEMData)parseLastResponseCall.getDatas().get(0)).getIn().setValue(clientHandle.getIn().getUnfragmentedValue());
				((TEMData)parseLastResponseCall.getDatas().get(0)).setParameter(clientHandle.getParameter());
				((TEMData)parseLastResponseCall.getDatas().get(1)).getIn().setValue(searchString);
				((TEMData)parseLastResponseCall.getDatas().get(2)).getIn().setValue("\"");
				((TEMData)parseLastResponseCall.getDatas().get(3)).getIn().setValue("0");
				((TEMData)parseLastResponseCall.getDatas().get(4)).setParameter(nFuseSessionTokenParameter);

				state.testComponent.getDeclare().addParameter(nFuseSessionTokenParameter);
					
				((TEMExecuteSection)call(state).getParent()).insertChildAfter(parseLastResponseCall, call(state));
					
				refreshKids(state);
				
				state.index += 2;
				
				if (VERBOSE)
					displayer.setStatus("Inserted httpParseLastResponse call for resource \" " + tokenResource + " \" to obtain NFuse Session Token and store it in parameter " + nFuseSessionTokenParameter.getName() + ". Looking for following, dependent httpGETs or httpPOSTs calls...");
				
				boolean validSequence = true;

				ArrayList NFuse_CTX_Token_GetResources = new ArrayList();
				NFuse_CTX_Token_GetResources.add("nativeClientDetection.aspx");
				NFuse_CTX_Token_GetResources.add("finish.aspx");
				NFuse_CTX_Token_GetResources.add("reconnect.aspx");
				NFuse_CTX_Token_GetResources.add("launcher.aspx");
				NFuse_CTX_Token_GetResources.add(LAUNCH_ICA_RESOURCE);
				
				ArrayList SessionToken_PostResources = new ArrayList();
				SessionToken_PostResources.add("start.aspx");
				
				ArrayList SESSION_TOKEN_PostResources = new ArrayList();
				SESSION_TOKEN_PostResources.add("clientDetectionOutputs.aspx");
				SESSION_TOKEN_PostResources.add("login.aspx");
				
				while (validSequence)
				{
					TEMApiCall call = call(state);
					
					if (call == null)
					{
						validSequence = false;
					}
					else if (call.getProcedure().equalsIgnoreCase("httpGET") || call.getProcedure().equalsIgnoreCase("httpPOST"))
					{
						for (int i=0; i<NFuse_CTX_Token_GetResources.size(); i++)
						{
							if (call.getProcedure().equalsIgnoreCase("httpGET"))
							{
								if (((TEMData)call.getDatas().get(4)).getIn().getUnfragmentedValue().indexOf((String)NFuse_CTX_Token_GetResources.get(i)) >= 0)
								{
									ArrayList resourceFragments = ((TEMData)call.getDatas().get(4)).getIn().getStringFragments();
									
									if(resourceFragments.size() > 1){
										int j = 0;
										while (j < resourceFragments.size() && !(((TEMStringFragment)resourceFragments.get(j)).getValue().equals("NFuse_Token=") || ((TEMStringFragment)resourceFragments.get(j)).getValue().equals("CTX_Token=")))
											j++;
										
										String tokenName = ((TEMStringFragment)resourceFragments.get(j)).getValue().equals("NFuse_Token=") ? "NFuse_Token" : "CTX_Token";
										j++;
										((TEMStringFragment)resourceFragments.get(j)).setParameter(nFuseSessionTokenParameter);
										
										if (VERBOSE)
											displayer.setStatus("Found httpGET call for resource \"" + NFuse_CTX_Token_GetResources.get(i) + "\" and parameterised '" + tokenName + "' value in resource with parameter " + nFuseSessionTokenParameter.getName());
									}
									else
									{
										displayer.setWarning("Unable to process httpGET call for resource \"" + NFuse_CTX_Token_GetResources.get(i) + "\". Found httpGET call, but its resource parameter is not fragmented as required.");
									}
								}
							}
						}
						
						for (int i=0; i<SessionToken_PostResources.size(); i++)
						{
							if (call.getProcedure().equalsIgnoreCase("httpPOST"))
							{
								if (((TEMData)call.getDatas().get(4)).getIn().getUnfragmentedValue().indexOf((String)SessionToken_PostResources.get(i)) >= 0)
								{
									ArrayList bodyFragments = ((TEMData)call.getDatas().get(6)).getIn().getStringFragments();
									
									if(bodyFragments.size() > 1){
										int j = 0;
										while (j < bodyFragments.size() && !((TEMStringFragment)bodyFragments.get(j)).getValue().equals("SessionToken="))
											j++;
										
										j++;
										((TEMStringFragment)bodyFragments.get(j)).setParameter(nFuseSessionTokenParameter);
										
										if (VERBOSE)
											displayer.setStatus("Found httpPOST call for resource \"" + SessionToken_PostResources.get(i) + "\" and parameterised 'SessionToken' value in body with parameter " + nFuseSessionTokenParameter.getName());
									}
									else
									{
										displayer.setWarning("Unable to process httpPOST call for resource \"" + SessionToken_PostResources.get(i) + "\". Found httpPOST call, but its body parameter is not fragmented as required.");
									}
								}
							}
						}
						
						for (int i=0; i<SESSION_TOKEN_PostResources.size(); i++)
						{
							if (call.getProcedure().equalsIgnoreCase("httpPOST"))
							{
								if (((TEMData)call.getDatas().get(4)).getIn().getUnfragmentedValue().indexOf((String)SESSION_TOKEN_PostResources.get(i)) >= 0)
								{
									ArrayList bodyFragments = ((TEMData)call.getDatas().get(6)).getIn().getStringFragments();
									
									if(bodyFragments.size() > 1){
										int j = 0;
										while (j < bodyFragments.size() && !((TEMStringFragment)bodyFragments.get(j)).getValue().equals("SESSION_TOKEN="))
											j++;
										
										j++;
										((TEMStringFragment)bodyFragments.get(j)).setParameter(nFuseSessionTokenParameter);
										
										if (VERBOSE)
											displayer.setStatus("Found httpPOST call for resource \"" + SESSION_TOKEN_PostResources.get(i) + "\" and parameterised 'SESSION_TOKEN' value in body with parameter " + nFuseSessionTokenParameter.getName());
									}
									else
									{
										displayer.setWarning("Unable to process httpPOST call for resource \"" + SESSION_TOKEN_PostResources.get(i) + "\". Found httpPOST call, but its body parameter is not fragmented as required.");
									}
								}
							}
						}
						
						state.index++;
					}
					else
					{
						state.index++;
					}
				}
			}
			else
			{
				state.index++;
			}
		}
		else
		{
			state.index++;
		}
	}

	void parameteriseLaunchICAFiles(State state) throws TEMInvalidTestException
	{
		if(call(state).getProcedure().equalsIgnoreCase("httpCreateRequest"))	//$NON-NLS-1$
		{
			if (((TEMData)call(state).getDatas().get(3)).getIn().getValue().equals("GET"))
			{
				if (((TEMData)call(state).getDatas().get(4)).getIn().getUnfragmentedValue().indexOf(LAUNCH_ICA_RESOURCE) >= 0)
				{
					TEMData launchICACreateRequestHandle = (TEMData)call(state).getDatas().get(9);
				
					boolean foundLaunchICARunRequest = false;
					boolean validSequence = true;
					state.index++;
				
					if (VERBOSE)
						displayer.setStatus("Found httpCreateRequest call for resource \"launch.ica\". Looking for corresponding httpRunRequest call...");
					
					while (!foundLaunchICARunRequest && validSequence)
					{
						TEMApiCall call = call(state);
						
						if (call == null)
						{
							validSequence = false;
							
							displayer.setWarning("Unable to find httpRunRequest call for resource \"launch.ica\". Reached end of calls.");
						}
						else if (call.getProcedure().equalsIgnoreCase("httpRunRequest"))
						{
							TEMData launchICARunRequestHandle = (TEMData)call.getDatas().get(0);
							
							if (launchICARunRequestHandle.getParameter() != null && launchICACreateRequestHandle.getParameter() != null)
							{
								if (launchICARunRequestHandle.getParameter() == launchICACreateRequestHandle.getParameter())
								{
									foundLaunchICARunRequest = true;
								}
								else
								{
									displayer.setWarning("Unable to find httpRunRequest call for resource \"launch.ica\". First httpRunRequest found with non-matching request handle parameterisation.");
									validSequence = false;
								}
							}
							else
							{
								displayer.setWarning("Unable to find httpRunRequest call for resource \"launch.ica\". Request handle not parameterised.");
								validSequence = false;
							}
						}
						else if (call.getProcedure().equalsIgnoreCase("httpCreateRequest"))
						{
							displayer.setWarning("Unable to find httpRunRequest call for resource \"launch.ica\". Another httpCreateRequest call was encountered first.");
							validSequence = false;
						}
						else if (call.getProcedure().equalsIgnoreCase("httpDestroyRequest"))
						{
							displayer.setWarning("Unable to find httpRunRequest call for resource \"launch.ica\". An httpDestroyRequest call was encountered first.");
							validSequence = false;
						}
						else
						{
							state.index++;
						}
					}
					
					if (foundLaunchICARunRequest)
					{
						if (VERBOSE)
							displayer.setStatus("Found httpRunRequest call for resource \"launch.ica\"");
						
						TEMParameter icaFileParameter = new TEMParameter(state.testComponent.getDeclare(),state.testComponent.getDeclare().getUniquelyIndexedParameterName("P_ICA_FILE_"), "string", "");
						icaFileParameter.setLength(5000);
						icaFileParameter.setVariable(true);
	
						TEMApiCall getResponseBodyCall = new TEMApiCall(state.testComponent.getExecute(), "httpGetResponseBody");
						((TEMData)getResponseBodyCall.getDatas().get(0)).getIn().setValue(launchICACreateRequestHandle.getOut().getUnfragmentedValue());
						((TEMData)getResponseBodyCall.getDatas().get(0)).setParameter(launchICACreateRequestHandle.getParameter());
						((TEMData)getResponseBodyCall.getDatas().get(1)).setParameter(icaFileParameter);
		
						state.testComponent.getDeclare().addParameter(icaFileParameter);
							
						((TEMExecuteSection)call(state).getParent()).insertChildAfter(getResponseBodyCall, call(state));
							
						refreshKids(state);
						state.index+=2;
						
						if (VERBOSE)
							displayer.setStatus("Inserted httpGetResponseBody call for resource \"launch.ica\" to obtain launch.ica file contents and store it in parameter " + icaFileParameter.getName() + ".");
					}
				}
				else
					state.index++;
			}
			else
				state.index++;
		}
		else
			state.index++;
	}

	void parameteriseLaunchICAFiles2(State state) throws TEMInvalidTestException
	{
		if(call(state).getProcedure().equalsIgnoreCase("httpGET") || call(state).getProcedure().equalsIgnoreCase("httpPOST"))	//$NON-NLS-1$
		{
			if (call(state).getProcedure().equalsIgnoreCase("httpGET"))
			{
				if (((TEMData)call(state).getDatas().get(4)).getIn().getUnfragmentedValue().indexOf(LAUNCH_ICA_RESOURCE) >= 0)
				{
					TEMData clientHandle = (TEMData)call(state).getDatas().get(0);
					
					TEMParameter icaFileParameter = new TEMParameter(state.testComponent.getDeclare(),state.testComponent.getDeclare().getUniquelyIndexedParameterName("P_ICA_FILE_"), "string", "");
					icaFileParameter.setLength(5000);
					icaFileParameter.setVariable(true);

					TEMApiCall getLastResponseCall = new TEMApiCall(state.testComponent.getExecute(), "httpGetLastResponse");
					((TEMData)getLastResponseCall.getDatas().get(0)).getIn().setValue(clientHandle.getIn().getUnfragmentedValue());
					((TEMData)getLastResponseCall.getDatas().get(0)).setParameter(clientHandle.getParameter());
					((TEMData)getLastResponseCall.getDatas().get(1)).getIn().setValue("false");
					((TEMData)getLastResponseCall.getDatas().get(2)).setParameter(icaFileParameter);
	
					state.testComponent.getDeclare().addParameter(icaFileParameter);
						
					((TEMExecuteSection)call(state).getParent()).insertChildAfter(getLastResponseCall, call(state));
						
					refreshKids(state);
					state.index+=2;
						
					if (VERBOSE)
						displayer.setStatus("Inserted httpGetLastResponse call for resource \"launch.ica\" to obtain launch.ica file contents and store it in parameter " + icaFileParameter.getName() + ".");
				}
				else
					state.index++;
			}
			else
				state.index++;
		}
		else
			state.index++;
	}

	boolean complete(State state)
	{
		return state.index >= state.kids.size();
	}
	
	void refreshKids(State state) throws TEMInvalidTestException
	{
		state.kids = state.testComponent.getExecute().getAllChildren();
	}
	
	TEMApiCall call(State state)
	{
		while (!complete(state) && !(state.kids.get(state.index) instanceof TEMApiCall))
			state.index++;
		
		return complete(state) ? null : (TEMApiCall)state.kids.get(state.index);
	}
	
	class State
	{
		TEMTestComponent testComponent;
		ArrayList kids;
		int index = 0;
		
		State(TEMTestComponent tc) throws TEMInvalidTestException
		{
			testComponent = tc;
			refreshKids(this);
		}
	}
}