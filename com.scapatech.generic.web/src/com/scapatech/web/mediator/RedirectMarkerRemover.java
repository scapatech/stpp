package com.scapatech.web.mediator;

import java.util.ArrayList;

import com.scapatech.controller.mediator.TestComponentMediatorAdapter;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameterChild;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteChild;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMIn;
/**
 * Scapa Redirect Markers may be placed in the Task during capture, rendering Redirects more visible in the Task (which is useful).
 * 
 * The Markers basically allow the equivalence processor to correctly match webGET type calls with their earlier webRedirect call (if any).
 * 
 * Once the equivalence processor has done its job the markers can be removed. Indeed they must be removed if the task is to be replayed successfully.
 * 
 * This mediator removes all the markers. If first removes them from all the Parameters (which should really be all that's necessary), and then,
 * just in case, it also removes them from any relevant, non-parameterised api call arguments.
 * 
 * @author NeilS
 *
 */
public class RedirectMarkerRemover extends TestComponentMediatorAdapter
{
	static String OPEN_MARKER = "[SCAPA_REDIRECT]";
	static String CLOSE_MARKER = "[/SCAPA_REDIRECT]";
	
	public void transformTestComponent(TEMTestComponent tc) throws TEMInvalidTestException
	{
		// These are the data types in which redirect markers may be found.
		ArrayList<String> types = new ArrayList<String>();
		types.add("WebHost");
		types.add("WebPort");
		types.add("WebResource");
		types.add("WebQuery");
		
		// These are the api calls in which redirect markers may be found.
		ArrayList<String> apis = new ArrayList<String>();
		apis.add("webRedirect");
		apis.add("webGET");
		apis.add("webPOST");
		apis.add("webPUT");
		apis.add("webPATCH");
		apis.add("webDELETE");
		apis.add("itsmBackChannelGET");
		apis.add("itsmBackChannelPOST");
		apis.add("itsmBackChannelGET_ExtraParams");
		apis.add("itsmBackChannelPOST_ExtraParams");

		// These are the data sets that we'll cycle through
		ArrayList allParameters = tc.getDeclare().getAllParameters();
		ArrayList executeKids = tc.getExecute().getAllChildren();

		// These are just temporary variables we'll use as we cycle through the data sets.
		TEMParameter parameter;
		ArrayList variants;
		TEMParameterChild variant;
		String value;
		int index;
		int closeMarkerLen = CLOSE_MARKER.length();
		TEMExecuteChild executeChild;
		ArrayList datas;
		TEMData data;
		TEMIn in;
		ArrayList fragments;
		
		// Here we go, first remove redirect markers from all Parameters
		for (int i=0; i<allParameters.size(); i++)
		{
			parameter = (TEMParameter)allParameters.get(i);
			
			if (types.contains(parameter.getType()))
			{
				variants = parameter.getVariants();
				
				for (int j=0; j<variants.size(); j++)	// There should only really be one (the sampled value), but we might as well do all the variants, why not.
				{
					variant = (TEMParameterChild)parameter.getVariants().get(j);
			
					value = variant.getValue();
				
					if (value != null && value.startsWith(OPEN_MARKER) && (index = value.indexOf(CLOSE_MARKER)) > 0)
						variant.setValue(value.substring(index + closeMarkerLen));
				}
			}
		}
		
		// In normal circumstances, just doing the Parameters should've done the job, but we might as well
		// check for redirect markers in any unparameterised api call arguments as well, just in case, why not.
		for (int i=0; i<executeKids.size(); i++)
		{
			if ((executeChild = (TEMExecuteChild)executeKids.get(i)) instanceof TEMApiCall)
			{
				if (apis.contains(((TEMApiCall)executeChild).getProcedure()))
				{
					datas = ((TEMApiCall)executeChild).getDatas();
				
					for (int j=0; j<datas.size(); j++)
					{
						data = (TEMData)datas.get(j);
						
						if (types.contains(data.getType()))
						{
							in = data.getIn();
						
							if (in != null && in.getParameter() == null)	// If the arg's parameterised then it should already have been dealt with.
								if ((fragments = in.getStringFragments()) == null || fragments.isEmpty())	// If the arg's fragmented we'll just leave it alone.
								{
									value = in.getValue();
									
									if (value != null && value.startsWith(OPEN_MARKER) && (index = value.indexOf(CLOSE_MARKER)) > 0)
										in.setValue(value.substring(index + closeMarkerLen));
								}
						}
					}
				}
			}
		}
	}
}
