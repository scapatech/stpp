package com.scapatech.testeditor.models.testcomponent.taskproperties;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMDeclareSection;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.models.dirtiable.IDirtiable;
import com.scapatech.utils.document.DocumentHelperException;

public class TaskProperty
{
	protected TEMData data;

	protected String defaultGroupName;
	protected String defaultParameterName;
	protected String defaultParameterType;
	
	protected String [] aliases = new String[0];
	
	protected ITaskProperty uiProperty;
	
	boolean customUI = false;
	
	String typeErrorMsg = null;
	
	DataCheckProperty	autoQuoteControlProperty = null;
	
	IDirtiable dirtiable = null;
	
	public TaskProperty(TEMData data, String gName, String pName, String pType, boolean customUI, DataCheckProperty autoQuoteControlProperty)
	{
		this(data, gName, pName, pType, new String[0], customUI, autoQuoteControlProperty);
	}
	
	public TaskProperty(TEMData data, String gName, String pName, String pType, String [] aliases, boolean customUI, DataCheckProperty autoQuoteControlProperty)
	{
		this.data = data;
		
		this.defaultGroupName = gName;
		this.defaultParameterName = pName;
		this.defaultParameterType = pType;
		
		this.autoQuoteControlProperty = autoQuoteControlProperty;
		
		if (aliases != null)
		{
			this.aliases = new String[aliases.length];
			for (int i=0; i<aliases.length; i++)
				this.aliases[i] = aliases[i];
		}
		
		this.customUI = customUI;
	}
	
	public void setUIProperty(ITaskProperty property)
	{
		uiProperty = property;
	}
	
	public void setValue(String value) throws TEMInvalidTestException
	{
		getData().getIn().setVariantValue(getData().getTest().getDeclareNavigationIndex(getData().getUsecase()), value);
		
		markDirty();
	}
	
	public boolean isReadOnly()
	{
		try
		{
			return data.getUsecase().isReadOnly();
		}
		catch (Throwable ignore){}
		
		return false;
	}
	
	public void markDirty()
	{
		if (dirtiable != null)
			dirtiable.markDirty();
	}
	
	public String getValue() throws TEMInvalidTestException
	{
		return getData().getIn().getUnfragmentedVariantValue(getData().getTest().getDeclareNavigationIndex(getData().getUsecase()));
	}
	
	public TEMData getData()
	{
		return data;
	}
	
	public void setData(TEMData data)
	{
		this.data = data;
	}
	
	public void setParameter(TEMParameter parameter)
	{
		/*
		if (parameter == null)
		{
			Parameter oldParameter = getData().getParameter();
			
			if (oldParameter != null)
			{
				try
				{
					setValue(((ParameterChild)oldParameter.getVariants().get(0)).getValue());
				}
				catch (InvalidTestSuiteException e){}
			}
		}
		*/
		if (getData() != null)
		{
			getData().setParameter(parameter);
			markDirty();
		}
	}

	public TEMParameter getParameter()
	{
		return getData() == null ? null : getData().getParameter();
	}
	
	public boolean isCustomUI()
	{
		return customUI;
	}
	
	public DataCheckProperty getAutoQuoteControlProperty()
	{
		return autoQuoteControlProperty;
	}
	
	public boolean isFragmented()
	{
		return getData() != null && getData().hasChildren();
	}
	
	public boolean isGeneralised()
	{
		return getParameter() != null; // && getParameter().getVariants().size() > 1;
	}
	
	public void generalise(boolean generalise)
	{
		try
		{
			if (generalise)
			{
				
				if (getParameter() == null)
					setParameter();
			}
			else
			{
				if (getParameter() != null)
				{
					String v = getValue();
					setParameter(null);
					setValue(v);
				}
			}
		}
		catch (Exception e)
		{
			displayException(e);
		}
	}
	
	protected void setParameter()
	{
		try
		{
			TEMParameter tmp = getDefaultParameter();
			
			if (uiProperty.supportsEngineType(tmp.getType()) || uiProperty.supportsEngineType(getData().getTest().getApplication(getData().getUsecase().getApplicationName()).getComplexBaseType(tmp.getType())))
			{
				setParameter(tmp);
			}
		}
		catch (Exception e){e.printStackTrace();}
	}
	
	public TEMParameter getDefaultParameter()
	{
		TEMParameter tmp = null;
		
		try
		{
			tmp = getData().getDeclare().getParameter(defaultParameterName);
			
			if (tmp == null)
			{
				TEMTestComponentElement parent = getData().getDeclare();
				
				if (defaultGroupName != null)
				{
					parent = getData().getDeclare().getGroup(defaultGroupName);
					
					if (parent == null)
					{
						parent = new TEMGroup(getData().getDeclare(), defaultGroupName);
						((TEMGroup)parent).setPicker(TEMGroup.INDEX);
						
						getData().getDeclare().addGroup((TEMGroup)parent);
					}
				}
				
				tmp = new TEMParameter(parent, defaultParameterName, defaultParameterType, getValue());
				
				if (parent instanceof TEMGroup)
					((TEMGroup)parent).addParameter(tmp);
				else
					((TEMDeclareSection)parent).addParameter(tmp);
			}
		}
		catch (Exception e){e.printStackTrace();}

		return tmp;
	}
	
	public String getTypeErrorMsg()
	{
		return typeErrorMsg;
	}
	
	public void setTypeErrorMsg(String msg)
	{
		typeErrorMsg = msg;
	}
	
	public Image getImage()
	{
		if (getData().hasChildren())
			return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_COMPLEX);
		else
			return TestEditorImageManager.INSTANCE.getImage(getData().getParameter() == null ? TestEditorImageManager.IMG_IN : (getData().getParameter().getVariants().size() > 1 && getData().getParameter().getGroup() != null ? TestEditorImageManager.IMG_IN_PARAMETERISED : TestEditorImageManager.IMG_IN_SAMPLED));
	}
	
	public void displayException(Exception e)
	{
		MessageDialog.openError(getShell(), getShell().getText(), e.getClass().getName() + "\n" + e.getMessage());
		e.printStackTrace();
	}
	
	Shell getShell()
	{
		return Display.getDefault().getActiveShell();
	}
	
	public void setDirtiable(IDirtiable dirtiable)
	{
		this.dirtiable = dirtiable;
	}
	
	public TaskProperty clone()
	{
		try
		{
			TEMData dataClone = new TEMData(data.getParent());
			dataClone.setDomElement(data.getDomElement());
			
			TaskProperty clone = new TaskProperty(dataClone, defaultGroupName, defaultParameterName, defaultParameterType, aliases, customUI, autoQuoteControlProperty);
			
			return clone;
		}
		catch (DocumentHelperException e){e.printStackTrace();}
		catch (TEMInvalidTestException e){e.printStackTrace();}
		
		return null;
	}
}
