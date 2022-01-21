package com.scapatech.testeditor.help.scapaapi;

import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.ui.help.Help;

public class ScapaApiHelpDataTypes extends TestEditorHelp
{
	ScapaApiHelpTasksAsData tasksAsDataHelp;
	
	public ScapaApiHelpDataTypes(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "scapaapi_datatypes");
		
		tasksAsDataHelp = new ScapaApiHelpTasksAsData(this);
		
		subTopicProviders.add(tasksAsDataHelp);
		subTopicProviders.add(new TestEditorHelp(this, Help.CONCEPT_TYPE, "scapaapi_datatypes_strings"));
	}
}
