package com.scapatech.ui.iui.element;

import java.beans.PropertyChangeSupport;
import java.util.ArrayList;

import org.eclipse.jface.viewers.CellEditor;
import org.eclipse.jface.viewers.DialogCellEditor;
import org.eclipse.jface.viewers.ICellEditorValidator;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.FileDialog;
import org.eclipse.ui.views.properties.IPropertyDescriptor;
import org.eclipse.ui.views.properties.IPropertySource;
import org.eclipse.ui.views.properties.PropertyDescriptor;

import com.scapatech.ui.iui.properties.IPropertySourceUtils;
import com.scapatech.utils.iui.element.IUIElement;
import com.scapatech.utils.iui.properties.IUIProperty;

public abstract class UITreeElementIPropertySource extends UITreeElementAdapter implements IPropertySource
{
	private transient PropertyChangeSupport pcsDelegate = new PropertyChangeSupport(this);
	
	public UITreeElementIPropertySource(IUITreeElement parent) 
	{
		super(parent);
	}

	public PropertyChangeSupport getPropertyChangeSupport()
	{
		return pcsDelegate;
	}
	
	protected IPropertyDescriptor createPropertyDescriptor(IUIProperty property, Object id)
	{
		return IPropertySourceUtils.createPropertyDescriptor(property, id);
	}
	
	public IPropertyDescriptor[] getPropertyDescriptors() 
	{
		ArrayList <Object> propertyDescriptors = new ArrayList<Object>();
		
		for (int i=0; i<getUIProperties().size(); i++)
			if (getUIProperty(i).getVisible())
				propertyDescriptors.add(createPropertyDescriptor(getUIProperty(i), constructIPropertyID(getUIProperty(i), this)));

		IPropertyDescriptor [] descriptors = new IPropertyDescriptor[propertyDescriptors.size()];
		for (int i=0; i<descriptors.length; i++)
			descriptors[i] = (IPropertyDescriptor)propertyDescriptors.get(i);
		
		return descriptors;
	}
	
	private Object constructIPropertyID(IUIProperty property, IUIElement element)
	{
		return new String[]{element.getDomNodeName(), property.getAttributeName()};
	}

	protected abstract IUIProperty getIUIProperty(Object id);
	
	public Object getPropertyValue(Object id)
	{
		IUIProperty property = getIUIProperty(id);
		
		return IPropertySourceUtils.getPropertyValue(property);
	}
	
	public void setPropertyValue(Object id, Object value)
	{
		IUIProperty property = getIUIProperty(id);
		
		Object oldValue = property.getValueObject();
		
		IPropertySourceUtils.setPropertyValue(property, value);
		
		Display.getCurrent().syncExec(new PropertyChanger(property.getAttributeName(), oldValue, value));
	}
	
	class PropertyChanger implements Runnable
	{
		String propertyId;
		Object oldValue, newValue;
		
		public PropertyChanger(String propertyId, Object oldValue, Object newValue)
		{
			this.propertyId = propertyId;
			this.oldValue = oldValue;
			this.newValue = newValue;
		}
		
		public void run()
		{
			pcsDelegate.firePropertyChange(propertyId, oldValue, newValue);
		}
	}
	
	public Object getEditableValue()
	{
		return this;
	}

	public boolean isPropertySet(Object id)
	{
		return getIUIProperty(id).isDefault();
	}
	
	public void resetPropertyValue(Object id)
	{
		getIUIProperty(id).reset();
	}
	
	class IntegerCellEditorValidator implements ICellEditorValidator
	{
		public String isValid(Object value) 
		{
			int intValue = -1;
			try
			{
				intValue = Integer.parseInt((String) value);
			}
			catch (NumberFormatException exc) 
			{
				return "Not a number";
			}
			return (intValue >= 0) ? null : "Value must be >= 0";
		}
	}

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