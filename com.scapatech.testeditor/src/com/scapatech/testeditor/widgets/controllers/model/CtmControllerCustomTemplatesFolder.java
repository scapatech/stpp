package com.scapatech.testeditor.widgets.controllers.model;

import java.util.ArrayList;

import com.scapatech.controller.SCController;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;
import com.scapatech.testeditor.widgets.controllers.model.runningtests.CtmRunningTestsTreeNode;

public class CtmControllerCustomTemplatesFolder extends CtmControllerSpecialFolder
{
	public CtmControllerCustomTemplatesFolder(CtmController controller)
	{
		super(controller, CtmControllerSpecialFolder.CUSTOM_TEMPLATES);
	}
	
	protected void cacheChildren() throws ScapaJapiException
	{
		children.clear();
		
		children.add(new CtmProject(this, SCController.CUSTOM_TEMPLATES_PROJECT_ID));
		
		markChildrenCached(true);
	}
	
	public void scan(ScapaJapiController cntrlr, ArrayList<CtmElement> changedNodes, boolean fullScan, CtmIPollee pollee, CtmRunningTestsTreeNode runningTests, ArrayList<CtmElement> autoSelect) throws ScapaJapiException
	{
		handleScanChange(cntrlr, false, false, changedNodes, fullScan, pollee, null, autoSelect);
	}
}
