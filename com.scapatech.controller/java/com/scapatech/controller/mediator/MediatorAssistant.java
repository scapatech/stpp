package com.scapatech.controller.mediator;

import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;

public abstract class MediatorAssistant
{
	public static final String SCAPA_RESPONSE_DIR_PARAMETER_NAME = "_DEBUG_DIRECTORY_";
	
	protected final String mResponseDir;
	
	protected MediatorAssistant(String responseDir)
	{
		mResponseDir = responseDir;
	}
	
	public abstract int getCallIndex(TEMApiCall call);
	
	public abstract String getResponseAt(int index);
	
	public abstract TEMParameter insertParseAPI(TEMTestComponent tc,int index,String pName,String startDelim,String endDelim,int occurence, String sampleValue, boolean reuseParameter)throws Exception;
}
