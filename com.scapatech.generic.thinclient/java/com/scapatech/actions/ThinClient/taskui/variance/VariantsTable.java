package com.scapatech.actions.ThinClient.taskui.variance;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;

import org.eclipse.jface.action.IContributionManager;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.actions.ThinClient.model.ThinClientTask;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.TEMUseageException;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameterChild;
import com.scapatech.controller.testruntimemodel.XMLHolder;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.models.testcomponent.taskproperties.DataEnumerationProperty;
import com.scapatech.testeditor.models.testcomponent.taskproperties.DataTextProperty;
import com.scapatech.testeditor.models.testcomponent.taskproperties.ITaskProperty;
import com.scapatech.testeditor.models.testcomponent.taskproperties.TaskProperty;
import com.scapatech.ui.ScapaUIImageManager;
import com.scapatech.ui.widgets.iui.UIElementTable2;
import com.scapatech.ui.widgets.treeble.ShowPTAction;
import com.scapatech.ui.widgets.treeble.TableAdapter;
import com.scapatech.ui.widgets.treeble.Treeble;
import com.scapatech.ui.widgets.treeble.TreebleColumn;
import com.scapatech.utils.iui.properties.IUIProperty;
import com.scapatech.utils.iui.properties.UICheckProperty;

public class VariantsTable extends TableAdapter
{
	static final int INDEX_COLUMN = 0;
	
	ThinClientTask task;
	Object source;
	
	ArrayList<IUIProperty> parameterisedProperties = new ArrayList<IUIProperty>();
	
	boolean encryptedParamExists = false;
	
	public VariantsTable(Composite parent, ThinClientTask tct, String uniqueSettingsId)
	{
		super(parent, SWT.FULL_SELECTION | SWT.MULTI, false, uniqueSettingsId);
		
		task = tct;
		
		getTableViewer().getTable().setBackground(task.isReadOnly() ? TestEditorPlugin.SCAPA_DISABLED_BACKGROUND : TestEditorPlugin.SCAPA_ENABLED_BACKGROUND);
		
		getSettings().open();
		configure();
		
		enablePopupMenu();
	}
	
	public void setSource(Object src)
	{
		encryptedParamExists = false;
		source = src;
		
		if (source instanceof TEMGroup)
			parameterisedProperties = task.getParameterisedProperties((TEMGroup)source);
		else if (source instanceof IUIProperty)
		{
			parameterisedProperties = new ArrayList<IUIProperty>();
			parameterisedProperties.add((IUIProperty)source);
		}
			
		configure();
	}
	
	public Object getSource()
	{
		return source;
	}
	
	public boolean needsSquared()
	{
		boolean needsSquared = false;
		
		if (hasMultipleProperties())
		{
			int variantCount = ((ITaskProperty)parameterisedProperties.get(0)).getTaskProperty().getParameter().getVariants().size();
			
			for (int i=1; i<parameterisedProperties.size() && !needsSquared; i++)
				needsSquared = ((ITaskProperty)parameterisedProperties.get(i)).getTaskProperty().getParameter().getVariants().size() != variantCount;
		}
		
		return needsSquared;
	}
	
	public boolean hasMultipleProperties()
	{
		return parameterisedProperties.size() > 1;
	}
	
	public Object [] getElements(Object object)
	{
		try
		{
			Object [] elements = new Object[0];
			
			if (source instanceof TEMGroup)
				elements = new Object[task.getMaxVariantCount((TEMGroup)source, false)];
			else
				elements = new Object[((ITaskProperty)source).getTaskProperty().getParameter().getVariants().size()];
			
			for (int i=0; i<elements.length; i++)
				elements[i] = new Integer(i);

			if (elements.length == 0)
			{
				elements = new Object[1];
				elements[0] = new Integer(0);
			}
			
			return elements;
		}
		catch (Exception e)
		{
			return new Object[0];
		}
	}
	
	public TreebleColumn[] getColumns() 
	{
		TreebleColumn [] columns;
		
		try
		{
			columns = new TreebleColumn[1 + parameterisedProperties.size()];
			
			for (int i=1; i<columns.length; i++)
				columns[i] = new TreebleColumn(parameterisedProperties.get(i-1).getName(), TreebleColumn.EXPAND_AUTO, true);
		}
		catch (Exception e)
		{
			 columns = new TreebleColumn[1];
		}
		
		columns[0] = new TreebleColumn("", TreebleColumn.EXPAND_NONE, true);
		
		return columns;		
	}
	
	public String getColumnText(Object element, int columnIndex)
	{
		if (columnIndex > INDEX_COLUMN)
		{
			switch (getColumnType(element, columnIndex))
			{
				case INTEGER:
				
					try
					{
						Integer.parseInt(getVariantValue(element, columnIndex));
					}
					catch (NumberFormatException e)
					{
						return "<nan>";
					}
					break;
					
				case CHOICE:
					
					try
					{
						String v = getVariantValue(element, columnIndex);
						int index = ((DataEnumerationProperty)getITaskProperty(element, columnIndex)).getOptionIndex(v);
						
						if (index >= 0)
							return getComboChoices(element, columnIndex)[index];
						else
							return "<invalid option>";
					}
					catch (Exception e)
					{
						return "<invalid>";
					}
			}
		}
			
		return super.getColumnText(element, columnIndex);
	}
	
	TaskProperty getTaskProperty(Object element, int column)
	{
		return getITaskProperty(element, column).getTaskProperty();
	}
	
	ITaskProperty getITaskProperty(Object element, int column)
	{
		return (ITaskProperty)parameterisedProperties.get(column - 1);
	}

	public String getVariantValue(Object element, int column)
	{
		try
		{
			return ((TEMParameterChild)getTaskProperty(element, column).getParameter().getVariants().get(((Integer)element).intValue())).getValue();
		}
		catch (IndexOutOfBoundsException e)
		{
			return null;
		}
	}
	
	public void setVariantValue(Object element, int column, String newValue)
	{
		try
		{
			TaskProperty tp = getTaskProperty(element, column);
			
			((TEMParameterChild)tp.getParameter().getVariants().get(((Integer)element).intValue())).setValue(newValue);
			tp.markDirty();
		}
		catch (TEMInvalidTestException e){e.printStackTrace();}
	}

	public boolean canModify(Object object, String propertyName)
	{
		return task.isReadOnly() ? false : super.canModify(object, propertyName);
	}
	
	public int getColumnType(Object object, int column)
	{
		if (column == INDEX_COLUMN)
			return LABEL;
		
		String v = getVariantValue(object,column);
		
		if (v == null)
			return LABEL;
		else
		{
			IUIProperty p = parameterisedProperties.get(column - 1);
			
			if (p instanceof DataTextProperty)
			{
				TEMParameter param = ((DataTextProperty)p).getTaskProperty().getParameter();
				
				if (param != null && param.getType().equals(XMLHolder.SCAPA_ENC_TYPE))
				{
					encryptedParamExists = true;
					return Treeble.ENC;
				}
			}
			
			return UIElementTable2.getUIPropertyTreebleType(p);
		}
	}
	
	public String getStringValue(Object element, int column)
	{
		String value = "";
		
		if (column == INDEX_COLUMN)
		{
			int index = ((Integer)element).intValue();
			
			if (index == 0)
				value = "Default";
			else
				value = "Variant " + (index - 1);
		}
		else
		{
			value = getVariantValue(element, column);
			
			if (value == null)
				value = TestEditorPlugin.getString("GENERIC_TABLE_NO_MORE_VARIANTS");
			else if (value.length() == 0)
				value = TestEditorPlugin.getString("GENERIC_TABLE_EMPTY_STRING");
		}
		
		return value;
	}
	
	public Integer getIntegerValue(Object element, int column)
	{
		if (getColumnType(element, column) == CHOICE)
		{
			try
			{
				int index = ((DataEnumerationProperty)getITaskProperty(element, column)).getOptionIndex(getVariantValue(element, column));
				
				if (index >= 0)
					return new Integer(index);
				else
					return new Integer(0);
			}
			catch (Exception e)
			{
				return new Integer(0);
			}
		}
		else
		{
			try
			{
				return new Integer(getVariantValue(element, column));
			}
			catch (NumberFormatException e)
			{
				return new Integer(getITaskProperty(element, column).getTypedDefaultValue());
			}
		}
	}

	public Boolean getBooleanValue(Object element, int column)
	{
		return new Boolean(getVariantValue(element, column));
	}
	
	public void setStringValue(Object element, int column, String newValue)
	{
		setVariantValue(element, column, newValue);
	}
	
	public void setIntegerValue(Object element, int column, Integer newValue)
	{
		if (getColumnType(element, column) == CHOICE)
		{
			try
			{
				setVariantValue(element, column, ((DataEnumerationProperty)getITaskProperty(element, column)).getOptions()[newValue.intValue()].getAttributeValue());
			}
			catch (Exception e)
			{
				e.printStackTrace();
			}
		}
		else
			setVariantValue(element, column, newValue.toString());
	}
	
	public void setBooleanValue(Object element, int column, Boolean newValue)
	{
		setVariantValue(element, column, newValue.toString());
	}
	
	public String [] getComboChoices(Object element, int column)
	{
		if (column > INDEX_COLUMN)
		{
			try
			{
				return ((DataEnumerationProperty)getITaskProperty(element, column)).getOptionStrings();
			}
			catch (Exception e){}
		}
		
		return super.getComboChoices(element, column);
	}

	public Image getColumnImage(Object object, int column)
	{
		if (column == INDEX_COLUMN)
		{
			return TestEditorImageManager.INSTANCE.getImage(((Integer)object).intValue() == 0 ? TestEditorImageManager.IMG_SAMPLED : (((ITaskProperty)parameterisedProperties.get(0)).getTaskProperty().getParameter().getGroup() == null ? TestEditorImageManager.IMG_VARIANT_UNGROUPED : TestEditorImageManager.IMG_VARIANT));
		}
		else
		{
			if (getITaskProperty(object, column) instanceof UICheckProperty)
			{
				if (getVariantValue(object, column) == null)
					return null;
				else
					return ScapaUIImageManager.INSTANCE.getImage(getBooleanValue(object, column).booleanValue() ? ScapaUIImageManager.IMG_CHECK_ON : ScapaUIImageManager.IMG_CHECK_OFF);
			}
		}
		return null;
	}
	
	public void fillContributionManager(IContributionManager manager)
	{
		if (encryptedParamExists)
			manager.add(new ShowPTAction(this));
	}
	
	public String getEncryptionBlockingMsg()
	{
		String msg = null;	// Returning null indicates that encryption is available
		
		if (task.getController() != null)
		{
			try
			{
				int ss = task.getController().getSecurityStatus();
				
				if (ss != 2)
				{
					try
					{
						InetAddress ia = InetAddress.getLocalHost();
						msg = "Controller is locked for host: '" + ia.getHostName() + "' (" + ia.getHostAddress() + ").";
					}
					catch (UnknownHostException e)
					{
						msg = "Controller is locked.";
					}
				}
			}
			catch (ScapaJapiException e)
			{
				msg = "Unexpected problem querying Controller's security status (" + e.getMessage() + ")";
			}
		}
		else
			msg = super.getEncryptionBlockingMsg();
		
		return msg;
	}

	public String scapaEncrypt(String plainText) throws TEMUseageException
	{
		return TestEditorPlugin.crypt(plainText, task.getController(), task.getTC(), true);
	}
	
	public String scapaDecrypt(String encrypted) throws TEMUseageException
	{
		return TestEditorPlugin.crypt(encrypted, task.getController(), task.getTC(), false);
	}
}

