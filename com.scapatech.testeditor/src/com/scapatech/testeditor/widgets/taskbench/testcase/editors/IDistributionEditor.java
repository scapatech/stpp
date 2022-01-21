package com.scapatech.testeditor.widgets.taskbench.testcase.editors;

import com.scapatech.controller.testeditmodel.TEMElement;

public interface IDistributionEditor
{
	public void hostNameUpdated();
	
	public void markDirty();
	
	public void refreshTree(TEMElement element);
}
