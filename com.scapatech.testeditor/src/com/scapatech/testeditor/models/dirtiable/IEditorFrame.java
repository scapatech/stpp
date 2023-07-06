package com.scapatech.testeditor.models.dirtiable;

public interface IEditorFrame extends IDirtiable
{
	public void updateFrame(String selectedType, String selectedDescription);
	
	public void updateCommand(String id);
}
