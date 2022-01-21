package com.scapatech.testeditor.help.scapaapi;

import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.testeditor.help.connectors.ConnectorsHelpApplication;
import com.scapatech.ui.help.Help;
import com.scapatech.utils.application.Application;

public class ScapaApiHelpUserGuide extends TestEditorHelp
{
	ScapaApiHelpOverview overviewHelp;
	ScapaApiHelpDataTypes dataTypesHelp;
	
	public ScapaApiHelpUserGuide(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "scapaapi_user_guide");
		
		overviewHelp = new ScapaApiHelpOverview(this);
		dataTypesHelp = new ScapaApiHelpDataTypes(this);
		
		subTopicProviders.add(overviewHelp);
		subTopicProviders.add(dataTypesHelp);
		
		try
		{
			subTopicProviders.add(ConnectorsHelpApplication.getFunctionsReference(parent, new Application("com.scapatech.scapapapi"), true));
		}
		catch (Exception e){}
	}
}
