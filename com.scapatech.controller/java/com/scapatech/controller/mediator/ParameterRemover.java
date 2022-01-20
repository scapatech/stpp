package com.scapatech.controller.mediator;

import java.util.ArrayList;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteChild;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMIn;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMOut;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMStringFragment;

/**
 * Deletes any Parameters (of specified types) in the Task which are used exclusively as inputs by 1 or fewer API calls.
 * 
 * @author NeilS
 *
 */
public class ParameterRemover extends TestComponentMediatorAdapter
{
	public void transformTestComponent(TEMTestComponent tc) throws TEMInvalidTestException
	{
		if (parameters != null && parameters.length > 0)
		{
			// The mediator's configuration arguments (parameters) provides the set of Parameter types to which the mediator applies. 
			ArrayList<String> types = new ArrayList<String>();
			for (int i=0; i<parameters.length; i++)
				types.add(parameters[i]);
	
			// These are the data sets we cycle through
			ArrayList allParameters = tc.getDeclare().getAllParameters();
			ArrayList executeKids = tc.getExecute().getAllChildren();
	
			// These are transient variables we re-use as we cycle through the data sets. 
			TEMParameter parameter;
			TEMExecuteChild executeChild;
			ArrayList datas;
			TEMData data;
			TEMIn in;
			TEMOut out;
			boolean matchedOut;
			ArrayList fragments;
			
			// This ArrayList is the basic mechanism by which we keep track of the number of referencing api calls for each Parameter.
			ArrayList<TEMApiCall> referencingApis = new ArrayList<TEMApiCall>();
			
			// Here we go
			for (int i=0; i<allParameters.size(); i++)	// Cycle through all the Parameters
			{
				parameter = (TEMParameter)allParameters.get(i);
				
				if (types.size() == 0 || types.contains(parameter.getType()))	// Make sure its of one of the specified types
				{
					// Reset things
					referencingApis.clear();
					matchedOut = false;
					
					for (int j=0; j<executeKids.size() && !matchedOut && referencingApis.size() < 2; j++)	// Cycle through all the api calls (for each Parameter)
					{
						if ((executeChild = (TEMExecuteChild)executeKids.get(j)) instanceof TEMApiCall)
						{
							boolean matchedIn = false;
							
							datas = ((TEMApiCall)executeChild).getDatas();
							
							for (int k=0; k<datas.size() && !matchedOut && !matchedIn; k++)	// Cycle through the api call arguments
							{
								data = (TEMData)datas.get(k);
		
								out = data.getOut();
								
								if (!(matchedOut = out != null && out.getParameter() == parameter))	// If the Parameter is used an output (to receive data at runtime) then we don't touch it.
								{
									in = data.getIn();
								
									if (in != null)
										if (!(matchedIn = in.getParameter() == parameter))
											if ((fragments = in.getStringFragments()) != null && !fragments.isEmpty())
												for (int l=0; l<fragments.size() && !matchedIn; l++)
													matchedIn = ((TEMStringFragment)fragments.get(l)).getParameter() == parameter;
								}
							}
							
							if (matchedIn && !matchedOut)
								referencingApis.add((TEMApiCall)executeChild);
						}
					}
					
					//displayer.setStatus("Parameter " + parameter.getName() + " - Referenced by " + referencingApis.size() + " apis");
					
					if (!matchedOut && referencingApis.size() < 2)	// After cycling through all the api calls, we only delete the Parameter if it's only used as inputs and by only 1 (or fewer) api calls.
					{
						for (int j=0; j<referencingApis.size(); j++)
							referencingApis.get(j).removeParameterReferences(parameter);
					
						parameter.getParent().removeChild(parameter);
					}
				}
			}
		}
		else
			displayer.setStatus("No configuration parameters found - No changes made.");
	}
}
