package com.scapatech.mediator.http_1_1;

import java.util.ArrayList;

import com.scapatech.controller.mediator.TestComponentMediatorAdapter;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.testeditor.TestEditorPlugin;

public final class Http_1_1NFuseMediatorInvokerOld extends TestComponentMediatorAdapter
{
	public final void transformTestComponent(TEMTestComponent tc)throws TEMInvalidTestException
	{
	    try
	    {
	        ArrayList execute_kids = tc.getExecute().getAllChildren();
	        ArrayList declare_kids = tc.getDeclare().getAllParameters();
	        
	        for(int a=0; a<execute_kids.size(); a++) 
			{				
				if(!(execute_kids.get(a) instanceof TEMApiCall))
				{
					continue;
				}
										
				TEMApiCall call = (TEMApiCall)execute_kids.get(a);
				
				if(!call.getProcedure().equalsIgnoreCase("httpCreateRequest"))//$NON-NLS-1$
				{										
					continue;
				}
				
				ArrayList datas = call.getDatas();																								
				String in4_value = ((TEMData)datas.get(4)).getIn().getUnfragmentedValue();		
				
				if((in4_value.indexOf("launch.ica") == -1) || ((in4_value.indexOf("NFuse_UID") == -1) && (in4_value.indexOf("NFuse_Token") == -1) && (in4_value.indexOf("CTX_Token") == -1)))
				{
				    if(!((in4_value.indexOf(".ica") != -1) && (in4_value.indexOf("launch.ica") == -1)))
				    {
				        continue;
				    }
				}								
				
				StringBuffer buffy = new StringBuffer().append("P_ICA_FILE_");//$NON-NLS-1$
				String ica_parameter_name = null;
				int num = 0;
				ArrayList list = new ArrayList();
				
				for(int b=0; b<declare_kids.size(); b++)
				{
				    list.add(((TEMParameter)declare_kids.get(b)).getName());
				}
				
				do
				{
				    num++;
				    ica_parameter_name = buffy.append(String.valueOf(num)).toString();
				}
				while(list.contains(ica_parameter_name));
				
				TEMParameter new_parameter = new TEMParameter(tc.getDeclare(),
														ica_parameter_name,
														"string",//$NON-NLS-1$
														"BLANK");//$NON-NLS-1$
				new_parameter.setLength(5000);
				tc.getDeclare().addParameter(new_parameter);
				String out9_value = ((TEMData)datas.get(9)).getOut().getUnfragmentedValue();				
				TEMApiCall new_call = new TEMApiCall(tc.getExecute(),
										 "httpGetResponseBody");//$NON-NLS-1$
				ArrayList new_datas = new_call.getDatas();
				TEMData data0 = (TEMData)new_datas.get(0);
				TEMData data1 = (TEMData)new_datas.get(1);
				data0.getIn().setValue(out9_value);
				data0.setParameter(((TEMData)datas.get(9)).getParameter());
				data1.getIn().setValue("BLANK");//$NON-NLS-1$
				data1.setParameter(new_parameter);
				TEMApiCall des_req_call = null;
				
				for(int b=a+1; b<execute_kids.size(); b++)
				{
					if(!(execute_kids.get(b) instanceof TEMApiCall))
					{
					    continue;
					}
					
					if(((TEMApiCall)execute_kids.get(b)).getProcedure().equalsIgnoreCase("httpDestroyRequest"))//$NON-NLS-1$
					{
					    des_req_call = ((TEMApiCall)execute_kids.get(b));
						break;
					}										
				}
				
				if(des_req_call == null)
				{
					String err_msg = TestEditorPlugin.getString("HTTP_NFUSE_MED_IVK_MSG_1");
					throw (new Exception(err_msg));
				}
				
				((TEMExecuteSection)((TEMTestComponentElement)call.getParent())).insertChild(new_call,
																					   des_req_call);
			}
	    }
		catch(Throwable thr)
		{
		    throw (new TEMInvalidTestException(thr.getMessage()));
		}
	}
}