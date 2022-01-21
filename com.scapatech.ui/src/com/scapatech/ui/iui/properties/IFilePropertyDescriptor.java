package com.scapatech.ui.iui.properties;

import org.eclipse.jface.viewers.CellEditor;
import org.eclipse.jface.viewers.DialogCellEditor;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.FileDialog;
import org.eclipse.ui.views.properties.PropertyDescriptor;

public class IFilePropertyDescriptor extends PropertyDescriptor
{
	/**
	 * Creates a property descriptor with the given id and display name.
	 * 
	 * @param id the id of the property
	 * @param displayName the name to display for the property
	 */
	public IFilePropertyDescriptor(Object id, String displayName) 
	{
		super(id, displayName);
		//setLabelProvider(new FontDataLabelProvider());
	}

	/**
	 * @see org.eclipse.ui.views.properties.IPropertyDescriptor#createPropertyEditor(Composite)
	 */
	public CellEditor createPropertyEditor(Composite parent) 
	{
		CellEditor editor = new FileDialogCellEditor(parent);
		
		if (getValidator() != null)
			editor.setValidator(getValidator());
		return editor;
	}
	
	public class FileDialogCellEditor extends DialogCellEditor
	{
		/**
		 * Creates a new Font dialog cell editor parented under the given control.
		 * The cell editor value is <code>null</code> initially, and has no 
		 * validator.
		 *
		 * @param parent the parent control
		 */
		protected FileDialogCellEditor(Composite parent) 
		{
		   super(parent);
		}

		/**
		 * @see org.eclipse.jface.viewers.DialogCellEditor#openDialogBox(Control)
		 */
		protected Object openDialogBox(Control cellEditorWindow) 
		{
			FileDialog ftDialog = new FileDialog(cellEditorWindow.getShell());
			String value = (String) getValue();
			
			if (value != null)
			{
				ftDialog.setFileName(value);
			}
			String file = ftDialog.open();
				
			if (file != null) 
			{
				return file;
			}
			return getValue();
		}
	}
}
	   
