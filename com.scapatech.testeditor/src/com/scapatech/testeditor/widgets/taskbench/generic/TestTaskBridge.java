package com.scapatech.testeditor.widgets.taskbench.generic;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testruntimemodel.Modality;
import com.scapatech.utils.document.DocumentHelperException;

public interface TestTaskBridge
{
	public String addModality(Modality modality, boolean overwriteTestComponents) throws DocumentHelperException, TEMInvalidTestException;
}