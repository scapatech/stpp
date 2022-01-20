package com.scapatech.generic.ThinClient.scripting;

import com.scapatech.generic.ThinClient.ThinClientHelp;
import com.scapatech.ui.help.Help;

public class ThinClientHelpScripting extends ThinClientHelp
{
	ThinClientHelpBBExternal	bbexternalHelp;
	
	public ThinClientHelpScripting(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "scripting");
		
		bbexternalHelp = new ThinClientHelpBBExternal(this);
		
		subTopicProviders.add(bbexternalHelp);
	}
	
	public ThinClientHelpBBExternal getBBExternalHelp()
	{
		return bbexternalHelp;
	}
}
