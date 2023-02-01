package com.scapatech.testeditor.widgets.taskbench.testcomponent.editors;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Text;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.search.TEMSearchProperty;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameterChild;
import com.scapatech.controller.testruntimemodel.XMLHolder;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.IShEdit;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.ShEditor;

public class ParameterChildEditor extends ElementEditor implements IShEdit
{
	ShEditor sheditor;
	
    public ParameterChildEditor(Composite parent, TEMParameterChild parameterChild, ScapaTreeSection section) throws TEMInvalidTestException
    {
        super(parent, parameterChild, section);
        
		TestEditorPlugin.DBG.info(getClass().getSimpleName() + " constructor");        

		TEMElement parentElement = parameterChild.getParent();
		String value = parameterChild.getValue();
		boolean readOnly = parameterChild.getUsecase().isReadOnly();
		boolean encrypted = parentElement instanceof TEMParameter && ((TEMParameter)parentElement).getType().equals(XMLHolder.SCAPA_ENC_TYPE);
    	
		sheditor = new ShEditor(centerPanel, this);
		sheditor.setText(value, encrypted, readOnly);
		
		setMinHeight(150);
		
		setContent(content);
    }
    
	public void showSearchResult(TEMSearchProperty searchProperty)
	{
		if (searchProperty.propertyName.equals("value"))
		{
			Text text = sheditor.getTextControl();

			if (text != null)
				showSearchResult(searchProperty, text);
		}
	}
	
	public void shEdited(String value, ShEditor sheditor)
	{
		try
		{
			((TEMParameterChild)element).setValue(value);
			
			markDirty();
			refreshTree(element);
		}
		catch (TEMInvalidTestException ex)
		{
			TestEditorPlugin.DBG.error("Cannot Update Component");
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("GENERIC_OPEN_ERROR"), ex.getMessage());
		}
	}
}
