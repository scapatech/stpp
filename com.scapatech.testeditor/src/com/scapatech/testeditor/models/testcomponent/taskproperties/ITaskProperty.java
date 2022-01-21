package com.scapatech.testeditor.models.testcomponent.taskproperties;

import org.eclipse.jface.viewers.CellEditor;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;

public interface ITaskProperty 
{
	public TaskProperty getTaskProperty();
	
	public void setTaskProperty(TaskProperty tp) throws TEMInvalidTestException;
	
	public String getPresentationValue();
	
	public int getTreebleColumnType();
	
	public CellEditor getTreebleCellEditor(Composite parent);
	
	public Object getCustomValue();
	
	public void setCustomValue(Object newValue);
	
	public boolean supportsEngineType(String type);
	
	public String getTypedDefaultValue();
}
