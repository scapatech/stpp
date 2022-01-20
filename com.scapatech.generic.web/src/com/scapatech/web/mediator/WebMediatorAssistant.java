package com.scapatech.web.mediator;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FilenameFilter;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

import com.scapatech.controller.mediator.MediatorAssistant;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.web.collator.EclipsePrefsPropertyManager;
import com.scapatech.web.collator.proxy.PropertyManager;

public class WebMediatorAssistant extends MediatorAssistant{
	
	private PropertyManager mPropertyManager;
	private Map mCachedResponses;
	
	private HashMap parametersCreated;
	
	public WebMediatorAssistant(String responseDir)throws Exception{
		super(responseDir);
	
		if(!(new File(responseDir)).exists() || !(new File(responseDir)).isDirectory()){
			throw new Exception("Directory '"+responseDir+"' does not exist or isn't a directory");
		}
		
		try{
			mPropertyManager = new EclipsePrefsPropertyManager();
		}catch(Exception e){e.printStackTrace();}
		
		mCachedResponses = new HashMap();		
		parametersCreated = new HashMap();
	}
	
	public TEMParameter insertParseAPI(TEMTestComponent tc,int index,String pName,String startDelim,String endDelim,int occurence, String sampleValue, boolean reuseParameter)throws Exception{
		
		ArrayList exe = tc.getExecute().getAllChildren();
		
		int callIndex = 1;
		
		for(int a=0;a<exe.size();a++){
			Object callObj = exe.get(a);
			

			
			if(!(callObj instanceof TEMApiCall)){
				continue;
			}

			
			TEMApiCall call = (TEMApiCall)callObj;
			
			try{
				callIndex = getCallIndex(call);
			}catch(Exception ex){
				continue;
			}
			
			TEMApiCall insertAfterMe = call;
			
			for(int b=a+1;b<exe.size();b++){
				Object testCallObj = exe.get(b);
				
				if(!(testCallObj instanceof TEMApiCall)){
					continue;
				}
				
				TEMApiCall testCall = (TEMApiCall)testCallObj;
				
				if(testCall.getProcedure().equals("webParseResponse")){
					insertAfterMe = testCall;
					continue;
				}else{
					break;
				}
			}
			
			if(index != callIndex) continue;
			
			Pattern patt  = Pattern.compile("\\W");
			String nameP = patt.matcher(pName.toUpperCase()).replaceAll("");
			
			TEMParameter p = null;
			
			if(reuseParameter && parametersCreated.containsKey(sampleValue)){
				p = (TEMParameter)parametersCreated.get(sampleValue);
			}else{
				p = new TEMParameter(tc.getDeclare(), tc.getDeclare().getUniquelyIndexedParameterName("P_"+nameP+"_"), "string", sampleValue);
				p.setLength(256);
				tc.getDeclare().addParameter(p);
				
				parametersCreated.put(sampleValue, p);
			}
			
			TEMApiCall parseResponseCall = new TEMApiCall(tc.getExecute(), "webParseResponse");
			((TEMData)parseResponseCall.getDatas().get(0)).getIn().setValue(((TEMData)call.getDatas().get(0)).getIn().getUnfragmentedValue());
			((TEMData)parseResponseCall.getDatas().get(0)).setParameter(((TEMData)call.getDatas().get(0)).getParameter());
			((TEMData)parseResponseCall.getDatas().get(1)).getIn().setValue(startDelim);
			((TEMData)parseResponseCall.getDatas().get(2)).getIn().setValue(endDelim);
			((TEMData)parseResponseCall.getDatas().get(3)).getIn().setValue(""+occurence);
			((TEMData)parseResponseCall.getDatas().get(4)).setParameter(p);
			
			((TEMExecuteSection)call.getParent()).insertChildAfter(parseResponseCall, insertAfterMe);
			
			return p;
		}
		
		return null;
	}
	
	public int getCallIndex(TEMApiCall call){
		return Integer.parseInt(((TEMData)call.getDatas().get(1)).getIn().getValue());
	}
	
	public String getResponseAt(final int index){
		
		if(mCachedResponses.containsKey(new Integer(index))){
			return (String)mCachedResponses.get(new Integer(index));
		}
		
		try{
			File dir = new File(mResponseDir);
			
			if(!dir.isDirectory()){
				return null;
			}
			
			File[] files = dir.listFiles(new FilenameFilter(){
				public boolean accept(File f, String n){
					try{
						int i = Integer.parseInt(n.substring(0,5));
						
						if(i == index){
							return true;
						}
					}catch(Exception e){
					}
					
					return false;
				}
			});
			
			StringBuilder sb = new StringBuilder();
			
			String responseHeaders = "";
			String responseBody = "";
			
			for(int a=0;a<files.length;a++){
				BufferedInputStream in = new BufferedInputStream(new FileInputStream(files[a]));
				int b;
				
				while((b=in.read()) != -1){
					sb.append((char)b);
				}
				
				in.close();
				
				if(files[a].getName().endsWith("_http.txt")){
					responseHeaders = sb.toString();
					sb = new StringBuilder();
				}else{
					responseBody = sb.toString();
					sb = new StringBuilder();
				}
			}
			
			sb = null;
			System.gc();
			
			if(responseHeaders.indexOf("<-- HTTP Response ") != -1){
				BufferedReader reader = new BufferedReader(new StringReader(responseHeaders.toString()));
				String line = reader.readLine();
				
				while(!line.startsWith("<-- HTTP Response ")){
					line = reader.readLine();
				}
				
				reader.readLine();
				
				StringBuilder rh = new StringBuilder();
				
				while((line = reader.readLine()) != null && !line.startsWith("Body: ")){
					if(line.length() > 0) rh.append(line+"\r\n");
				}
				
				reader.close();
				
				responseHeaders = null;
				System.gc();
				
				responseHeaders = rh.toString();
			}
			
			String str = responseHeaders + responseBody;			
			responseHeaders = null;
			responseBody = null;
			System.gc();			
			
			mCachedResponses.put(new Integer(index), str);
			
			str = null;
			responseHeaders = null;
			responseBody = null;
			System.gc();
			
			String resp = (String)mCachedResponses.get(new Integer(index));
			return resp;
		}catch(Exception e){
			e.printStackTrace();
		}
		
		return null;
	}
}
