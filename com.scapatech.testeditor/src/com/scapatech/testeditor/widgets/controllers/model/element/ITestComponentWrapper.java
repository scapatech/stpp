package com.scapatech.testeditor.widgets.controllers.model.element;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.utils.document.DocumentHelperException;

public interface ITestComponentWrapper
{
	public TEMTestComponent getTestComponent(ScapaJapiController cntrlr) throws ScapaJapiException, TEMInvalidTestException, DocumentHelperException;
	
	public boolean isModified();
	
	public boolean saveTestComponent() throws ScapaJapiException, TEMInvalidTestException, DocumentHelperException;
	
	public String getUniqueSettingsId();
}
