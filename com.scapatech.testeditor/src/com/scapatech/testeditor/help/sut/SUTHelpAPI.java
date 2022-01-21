package com.scapatech.testeditor.help.sut;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.ui.help.Help;

public class SUTHelpAPI extends TestEditorHelp
{
	public SUTHelpAPI(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "sut_api", TestEditorImageManager.IMG_API_32);
	}
}
