package com.scapatech.generic.ThinClient;

import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.ui.help.Help;

public class ThinClientHelp extends TestEditorHelp
{
	public static final String THINCLIENT = "com.scapatech.generic.ThinClient";
	
	public ThinClientHelp(Help parent, String type, String id)
	{
		super(parent, type, THINCLIENT + "_" + id);
	}
	
	public ThinClientHelp(Help parent, String type, String id, String iconId)
	{
		super(parent, type, THINCLIENT + "_" + id, iconId);
	}
	
	public ConnectorHelp getConnectorRootHelp()
	{
		if (getHelpParent() instanceof ConnectorHelp)
			return (ConnectorHelp)getHelpParent();
		
		return ((ThinClientHelp)getHelpParent()).getConnectorRootHelp();
	}
}
