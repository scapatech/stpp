package com.scapatech.testeditor.models.testcomponent;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;

import com.remedy.arsys.api.ARException;
import com.remedy.arsys.api.ARServerUser;
import com.remedy.arsys.api.EnumLimitInfo;
import com.remedy.arsys.api.Field;
import com.remedy.arsys.api.FieldCriteria;
import com.remedy.arsys.api.FieldFactory;
import com.remedy.arsys.api.FieldListCriteria;
import com.remedy.arsys.api.FieldType;
import com.remedy.arsys.api.NameID;
import com.remedy.arsys.api.Timestamp;
import com.remedy.arsys.api.Util;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMDeclareSection;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMSampled;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecute;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteLoopSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMFinalisationSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMInitialisationSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.Invoker2Action;
import com.scapatech.utils.Utilities;

public class RemedyFormCacheTransformer extends Invoker2Action 
{
	public static void transformTask(TEMTestComponent tc) throws TEMInvalidTestException, ARException
	{
		//Parameter javaClientParameter = null;
		
		Hashtable formCache = new Hashtable();
		
		ArrayList calls = tc.getExecute().getAllChildren();
		
		boolean qualParserOn = true;
		
		for (int i=0; i<calls.size(); i++)
		{
			if (calls.get(i) instanceof TEMApiCall)
			{
				if (((TEMApiCall)calls.get(i)).getProcedure().equals("ScapaQualificationParserOn"))
				{
					qualParserOn = true;
				}
				else if (((TEMApiCall)calls.get(i)).getProcedure().equals("ScapaQualificationParserOff"))
				{
					qualParserOn = false;
				}
				if (((TEMApiCall)calls.get(i)).getProcedure().equals("ARInitialize"))
				{
					TEMParameter parameter = ((TEMData)((TEMApiCall)calls.get(i)).getDatas().get(0)).getParameter();
					
					if (parameter != null)
					{
						//if (javaClientParameter == null)
						//	javaClientParameter = getJavaClientParameter(tc);
						//formCache.put(parameter, new FormCache((Call)calls.get(i), javaClientParameter));
						
						formCache.put(parameter, new FormCache((TEMApiCall)calls.get(i)));
					}
				}
				else if (qualParserOn && (((TEMApiCall)calls.get(i)).getProcedure().equals("ARGetListEntry") || ((TEMApiCall)calls.get(i)).getProcedure().equals("ARGetListEntryWithFields") || ((TEMApiCall)calls.get(i)).getProcedure().equals("ARGetOneEntryWithFields") || ((TEMApiCall)calls.get(i)).getProcedure().equals("ARExpandQueryMenu") || ((TEMApiCall)calls.get(i)).getProcedure().equals("ARModifyEntry")))
				{
					TEMParameter parameter = ((TEMData)((TEMApiCall)calls.get(i)).getDatas().get(0)).getParameter();
					
					FormCache fc = (FormCache)formCache.get(parameter);
					
					if (fc != null)
						fc.add(calls.get(i));
				}
			}
		}
		
		Enumeration formCaches = formCache.elements();
		while (formCaches.hasMoreElements())
		{
			((FormCache)formCaches.nextElement()).fetch();
		}
	}
	
	static TEMParameter getJavaClientParameter(TEMTestComponent tc) throws TEMInvalidTestException
	{
		TEMDeclareSection declareSection = tc.getDeclare();

		TEMInitialisationSection iniSection = (TEMInitialisationSection)tc.getExecute().getSections()[TEMExecute.INITIALISE];
		TEMExecuteLoopSection loopSection = (TEMExecuteLoopSection)tc.getExecute().getSections()[TEMExecute.EXECUTE];
		TEMFinalisationSection finSection = (TEMFinalisationSection)tc.getExecute().getSections()[TEMExecute.FINALISE];
		
		TEMParameter javaClientParameter = new TEMParameter(declareSection, declareSection.getUniqueParameterName("p_java_client"));
		javaClientParameter.setType("javaClient");
		javaClientParameter.setVariable(true);
		javaClientParameter.setSampledIntent(TEMSampled.OUT);
		declareSection.addParameter(javaClientParameter);
		
		TEMApiCall call = new TEMApiCall(iniSection, "endMainLoopOnFirstFail");
		((TEMData)call.getDatas().get(0)).setParameter(javaClientParameter);
		((TEMData)call.getDatas().get(1)).getIn().setValue("false");
		iniSection.insertChild(call);
		
		call = new TEMApiCall(iniSection, "memorySavingOn");
		((TEMData)call.getDatas().get(0)).setParameter(javaClientParameter);
		iniSection.insertChild(call);
		
		call = new TEMApiCall(iniSection, "startup");
		((TEMData)call.getDatas().get(0)).setParameter(javaClientParameter);
		iniSection.insertChild(call);
		
		call = new TEMApiCall(loopSection, "startLoop");
		((TEMData)call.getDatas().get(0)).setParameter(javaClientParameter);
		loopSection.insertChild(call);

		call = new TEMApiCall(loopSection, "garbageCollection");
		((TEMData)call.getDatas().get(0)).setParameter(javaClientParameter);
		loopSection.addChild(call);

		call = new TEMApiCall(finSection, "memorySavingOff");
		((TEMData)call.getDatas().get(0)).setParameter(javaClientParameter);
		finSection.addChild(call);

		call = new TEMApiCall(finSection, "cleanup");
		((TEMData)call.getDatas().get(0)).setParameter(javaClientParameter);
		finSection.addChild(call);
		
		return javaClientParameter;
	}
	
	static class FormCache extends ArrayList
	{
		TEMApiCall initializeCall;
		ARServerUser user;
		
		String server = null;
		String userName = null;
		String password = null;
		int tcpPort = 0;
		int rpcPort = 0;
		
		String splitterChar = ":";
		
		//Parameter javaClientParameter;
		
		//public FormCache(Call call, Parameter javaClientParameter) throws InvalidTestSuiteException
		public FormCache(TEMApiCall call) throws TEMInvalidTestException
		{
			super();
			
			this.initializeCall = call;
		}
		
		void connect() throws TEMInvalidTestException
		{
			System.out.println("Scapa Remedy TestComponent pre-processor trying to connect to Remedy Server...");
			
			try
			{
				server = ((TEMData)initializeCall.getDatas().get(1)).getIn().getVariantValue();
				userName = ((TEMData)initializeCall.getDatas().get(2)).getIn().getVariantValue();
				password = ((TEMData)initializeCall.getDatas().get(3)).getIn().getVariantValue();
				tcpPort = Integer.parseInt(((TEMData)initializeCall.getDatas().get(4)).getIn().getVariantValue());
				rpcPort = Integer.parseInt(((TEMData)initializeCall.getDatas().get(5)).getIn().getVariantValue());
			}
			catch (Exception e)
			{
				String msg = "\nProblem with Scapa TestComponent pre-processor trying to pull connection parameters from ARInitialize call...\nServer=\"" + server + "\", username=\"" + userName + "\", password=\"" + password + "\", tcp=\"" + tcpPort + "\", rpc=\"" + rpcPort + "\"";
				
				throw new TEMInvalidTestException(msg + "\n\n" + e.getClass().getName() + "\n" + e.getMessage());
			}
			
			try
			{
				user = new ARServerUser(userName, password, "en", server);
			}
			catch (Exception e)
			{
				String msg = "\nProblem with Scapa TestComponent pre-processor trying to call ARServerUser...\nServer=\"" + server + "\", username=\"" + userName + "\", password=\"" + password + "\"";
				
				throw new TEMInvalidTestException(msg + "\n\n" + e.getClass().getName() + "\n" + e.getMessage());
			}
			try
			{
				
				if (tcpPort != 0 || rpcPort != 0)
				{
					Util.ARSetServerPort(user, new NameID(server), tcpPort, rpcPort);
				}
	   			
				/*
				VerifyUserCriteria verifyUserCriteria = new VerifyUserCriteria();
				verifyUserCriteria.setPropertiesToRetrieve(VerifyUserCriteria.ADMIN_FLAG);
	
				user.verifyUser(verifyUserCriteria);
				*/
			}
			catch (Exception e)
			{
				String msg = "\nProblem with Scapa Remedy TestComponent pre-processor trying to call ARSetServerPort...\nServer=\"" + server + "\", username=\"" + userName + "\", password=\"" + password + "\", tcp=\"" + tcpPort + "\", rpc=\"" + rpcPort + "\"";
				
				throw new TEMInvalidTestException(msg + "\n\n" + e.getClass().getName() + "\n" + e.getMessage());
			}
			
			System.out.println("Scapa Remedy TestComponent pre-processor successfully connected to Server=\"" + server + "\", username=\"" + userName + "\", password=\"" + password + "\", tcp=\"" + tcpPort + "\", rpc=\"" + rpcPort + "\"");
		}
		
		void disconnect() throws TEMInvalidTestException
		{
			if (user != null)
			{
				try
				{
					user.logout();
				}
				catch (Exception e)
				{
					String msg = "\nProblem with Scapa Remedy TestComponent pre-processor trying to logout ARSystem user...\nServer=\"" + server + "\", username=\"" + userName + "\", password=\"" + password + "\", tcp=\"" + tcpPort + "\", rpc=\"" + rpcPort + "\"";
				
					throw new TEMInvalidTestException(msg + "\n\n" + e.getClass().getName() + "\n" + e.getMessage());
				}
			}
		}
		
		public void fetch() throws TEMInvalidTestException, ARException
		{
			if (size() > 0)
			{
				connect();
				
				FieldCriteria criteria = new FieldCriteria();
		    	criteria.setRetrieveAll(true);
	
		    	String ARHandle = ((TEMData)initializeCall.getDatas().get(0)).getOut().getValue();
		    	
		    	String groupName = Utilities.cleanForSea("FORM_CACHE_" + ARHandle);
		    	groupName = initializeCall.getDeclare().getUniqueGroupName(groupName);
		    	TEMGroup group = new TEMGroup(initializeCall.getDeclare(), groupName);
		    	
		    	initializeCall.getDeclare().addGroup(group);
		    	
		    	Hashtable form2Parameter = new Hashtable();
		    	
				for (int i=0; i<size(); i++)
				{
					StringBuffer buffy = new StringBuffer();
					
					String formName = ((TEMData)((TEMApiCall)get(i)).getDatas().get(1)).getIn().getVariantValue(0);
					
					TEMParameter parameter = (TEMParameter)form2Parameter.get(formName);
					
					if (parameter == null)
					{
						//buffy.append("### " + formName + " ###\n");
						fetchARFormCache(formName, criteria, buffy);
						
						String parameterName = Utilities.cleanForSea(groupName + "_" + formName);
						parameterName = initializeCall.getDeclare().getUniqueParameterName(parameterName);
						
						parameter = new TEMParameter(group, parameterName);
						
						System.out.println("FormCacheTaskTransformer - " + formName + "\n" + buffy);
						
						((TEMSampled)parameter.getChildren()[0]).setValue(buffy.toString());
						
						group.addParameter(parameter);
						
						form2Parameter.put(formName, parameter);
					}
					
					((TEMApiCall)get(i)).setProcedure(((TEMApiCall)get(i)).getProcedure() + "_FormCache");
					
					/*
					Data javaClientData = new Data((Call)get(i));
					((Call)get(i)).insertChildBeforeExtraArgs(javaClientData);
					javaClientData.setDescription("Java Client");
					javaClientData.setType("javaClient");
					javaClientData.setParameter(javaClientParameter);
					
					Data formCacheData = new Data((Call)get(i));
					((Call)get(i)).insertChild(formCacheData, javaClientData);
					formCacheData.setDescription("Form Cache");
					formCacheData.setParameter(parameter);
					*/
	
					TEMData formCacheData = new TEMData((TEMApiCall)get(i));
					((TEMApiCall)get(i)).insertChildBeforeExtraArgs(formCacheData);
					formCacheData.setDescription("Form Cache");
					formCacheData.setParameter(parameter);
	
					((TEMApiCall)get(i)).refreshFromConnector();
				}
				
				disconnect();
			}
		}
		
		void fetchARFormCache(String formName, FieldCriteria criteria, StringBuffer buffy) throws TEMInvalidTestException
		{
			FieldListCriteria listCriteria = new FieldListCriteria(new NameID(formName), new Timestamp(0), FieldType.AR_DATA_FIELD);
	    	
			FieldFactory fieldFactory = FieldFactory.getFactory();
	    	
			/*
			if (formName.indexOf("People") >= 0)
				System.out.println("NS - " + formName);
			*/
			
			try
			{
				Field[] fieldList = FieldFactory.findObjects(user, listCriteria, criteria);
	
		    	for (int i=0; i<fieldList.length; i++)
		    	{
		    		Field f = fieldList[i];
		    		
		    		buffy.append(f.getFieldID() + splitterChar + f.getDataType().toInt());
		    		
		    		/*
		    		if (f.getDataType().toInt() == DataType.TIME.toInt())
					{
						String [] values = new String[] {"01/15/2006 12:00:00", "04/15/2006 12:00:00", "07/15/2006 12:00:00", "11/15/2006 12:00:00"};
						
						for (int j=0; j<values.length; j++)
						{
	    					String qualification = "'" + f.getFieldID() + "' >= \"" + values[j] + "\"";
	    					
	    					System.out.println("Qualification String (HR) = " + qualification);
	    					
	    					qualification = getQualifierStringHumanReadableFormat(user, formName, qualification);
	    					
	    					System.out.println("Qualification String (Internal)= " + qualification);
	    					
	    					QualifierInfo info = Util.ARDecodeARQualifierStruct(user, qualification);
	    					
	    					System.out.println("Constructed QualifierInfo " + info);
	    					
	    					RelationalOperationInfo rel = info.getRelationalOperationInfo();
	    					
	    					System.out.println("Got RelationalOperationInfo " + rel);
	    					
	    					ArithmeticOrRelationalOperand rightOp = rel.getRightOperand();
	    					
	    					System.out.println("Got RightOperand " + rightOp);
	    					
	    					((Value)rightOp.getValue()).describe();
						}
						
						//buffy.append(splitterChar + ((Value)rightOp.getValue()).toString());
					}
					*/
	
		    		if (f.getFieldLimit() != null)
		    		{
		    			if (f.getFieldLimit().getDataType() == f.getDataType().toInt())
		    			{
		    				if (f.getFieldLimit() instanceof EnumLimitInfo)
		    				{
			    				NameID [] names = ((EnumLimitInfo)f.getFieldLimit()).getEnumRegularLimit();
			    				
			    				if (names != null)
			    					for (int j=0; j<names.length; j++)
			    						buffy.append(splitterChar + names[j].getValue());
		    				}
		    				
		    				/* 
		    				 * Field DataTypes
		    				 * 
		    				switch (f.getDataType())
							{
								case DataType.ATTACHMENT_POOL:
									//Attachment pool field.
								case DataType.BITMASK.toInt():
									//32-bit unsigned integer value in which each bit represents a flag turned on or off.
								case DataType.BYTES.toInt():
									//List of bytes containing binary data.
								case DataType.CHAR.toInt():
									//Null-terminated string that requires freeing allocated space.
								case DataType.COLUMN.toInt():
									//Column field.
								case DataType.CONTROL.toInt():
									//Control field.
								case DataType.COORDS.toInt():
									//List of (x,y) coordinate pairs.
								case DataType.CURRENCY.toInt():
									//Currency field.
								case DataType.DATE.toInt():
									//Date field.
								case DataType.DECIMAL.toInt():
									//Fixed-point decimal field.
								case DataType.DIARY.toInt():
									//Null-terminated string that requires freeing allocated space.
								case DataType.DISPLAY.toInt():
									//Specifies a display field (e.g., flashboards; character data).
								case DataType.ENUM.toInt():
									//Set of integer values (beginning with zero)that represents possible selection values as an indexed list.
								case DataType.INTEGER.toInt():
									//32-bit signed integer data type.
								case DataType.JOIN.toInt():
									// 
								case DataType.KEYWORD.toInt():
									//Integer identifying the particular keyword
								case DataType.NULL.toInt():
									//Specifies NULL value.
								case DataType.PAGE.toInt():
									//Page field.
								case DataType.PAGE_HOLDER.toInt():
									//Page holder field.
								case DataType.REAL.toInt():
									//64-bit floating-point data type.
								case DataType.TABLE.toInt():
									//Table field.
								case DataType.TIME.toInt():
									//UNIX-style date/time stamp (number of seconds since midnight January 1,1970).
								case DataType.TIME_OF_DAY.toInt():
									//Specifies time (number of seconds midnight).
								case DataType.TRIM.toInt():
									//Trim field.
								case DataType.ULONG.toInt():
									//32-bit unsigned integer value.
								case DataType.VIEW.toInt():
									//Specifies a view field (character data).
							}
		    				*/
		    			}
		    		}
		    		buffy.append("\n");
		    	}
		    	fieldFactory.releaseInstance(fieldList);
			}
			catch (ARException e)
			{
				String msg = "\nProblem with Scapa/ARSystem TestComponent pre-processor trying to fetch form info...\nForm=\"" + formName + "\" Server=\"" + server + "\", username=\"" + userName + "\", password=\"" + password + "\"";
				
				throw new TEMInvalidTestException(msg + "\n\n" + e.getClass().getName() + "\n" + e.getMessage());
			}
		}
	}
	
    public static String getQualifierStringHumanReadableFormat(ARServerUser user, String form, String qualifierStringIDFormat) throws ARException 
	{
        // we will retrieve the required Human Readable Format by using the process command Application-Parse-Qual-SField
        String processCommand = "Application-Parse-Qual-SField \"" + form + "\" \"" + form + "\" " + qualifierStringIDFormat;
        //System.out.println(processCommand);
        return Util.ARExecuteProcess(user, processCommand, true).getOutput();
    }
}