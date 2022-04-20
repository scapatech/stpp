package com.scapatech.testeditor.help.platform;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class STPPHelpAcknowledgements extends TestEditorHelp
{
	public STPPHelpAcknowledgements(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "acknowledgements", TestEditorImageManager.IMG_SCAPA_RED);
	}
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
		
			helpObjects.add(new HelpObject(HelpObject.HTML_TYPE, "<p>The Eclipse Foundation (<a href=\"http://www.eclipse.org/\">http://www.eclipse.org/</a>).</p>"));
			helpObjects.add(new HelpObject(HelpObject.HTML_TYPE, "<p>The Boost Community (<a href=\"http://www.boost.org/\">http://www.boost.org/</a>).</p>"));
			helpObjects.add(new HelpObject(HelpObject.HTML_TYPE, "<p>The Mozilla Foundation (<a href=\"http://www.mozilla.org/\">http://www.mozilla.org/</a>).</p>"));
			helpObjects.add(new HelpObject(HelpObject.HTML_TYPE, "<p>The Legion of the Bouncy Castle (<a href=\"https://www.bouncycastle.org/\">https://www.bouncycastle.org/</a>).</p>"));
			helpObjects.add(new HelpObject(HelpObject.HTML_TYPE, "<p>The d3 Community (<a href=\"https://d3js.org/\">https://d3js.org/</a>).</p>"));
			helpObjects.add(new HelpObject(HelpObject.HTML_TYPE, "<p>VMWare, Inc (<a href=\"http://www.vmware.com/\">http://www.vmware.com/</a>).</p>"));
			helpObjects.add(new HelpObject(HelpObject.HTML_TYPE, "<p>Citrix Systems, Inc (<a href=\"http://www.citrix.com/\">http://www.citrix.com/</a>).</p>"));
			helpObjects.add(new HelpObject(HelpObject.HTML_TYPE, "<p>Microsoft Corporation (<a href=\"http://www.microsoft.com/\">http://www.microsoft.com/</a>).</p>"));
			helpObjects.add(new HelpObject(HelpObject.HTML_TYPE, "<p>Xerial (<a href=\"http://www.xerial.org/\">http://www.xerial.org/</a>).</p>"));
		}
		
		return helpObjects;
	}
}
