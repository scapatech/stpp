package com.scapatech.testeditor.widgets.taskbench.testcomponent.tables;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Vector;

import org.eclipse.jface.action.IContributionManager;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.TEMUseageException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameterChild;
import com.scapatech.controller.testruntimemodel.XMLHolder;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.ui.widgets.table.ExportToCSVAction;
import com.scapatech.ui.widgets.table.InvalidTableValueException;
import com.scapatech.ui.widgets.table.ShowPTAction;
import com.scapatech.ui.widgets.table.TableAdapter;

public class VariantsTable extends TableAdapter
{
	TEMTestComponentElement element;
	
	ArrayList parameters;
	
	Vector indices = new Vector();
	
	ScapaTreeSection section;
	
    public VariantsTable(Composite parent, TEMTestComponentElement element, ArrayList parameters, ScapaTreeSection section)
    {
        super(parent);
        
		TestEditorPlugin.DBG.info("Variants Table constructor");
		
		this.element = element;
		this.parameters = parameters;
		this.section = section;
		
		String [] names = new String[parameters.size() + 1];
		int [] types = new int[names.length];
		
		names[0] = "";//TestEditorPlugin.getString("VARIANTS_TABLE_INDEX");
		types[0] = LABEL;
		for (int i=1; i<names.length; i++)
		{
			names[i] = ((TEMParameter)parameters.get(i-1)).getName();
			types[i] = ((TEMParameter)parameters.get(i-1)).getType().equalsIgnoreCase(XMLHolder.SCAPA_ENC_TYPE) ? ENC : TEXT;
		} 
		setColumnNames(names);			
		setColumnTypes(types);

		for (int i=0; i<names.length; i++)
		{
			columnExpands[i] = (i != 0);
			autoSizeOnContents[i] = true;
		}
		
		getViewer().getTable().setHeaderVisible(!(element instanceof TEMParameter));
		
		int rows = 0;
		
		for (int i=0; i<parameters.size(); i++)
			if (((TEMParameter)parameters.get(i)).getVariants().size() > rows)
				rows = ((TEMParameter)parameters.get(i)).getVariants().size();
		
		try
		{
			getViewer().getTable().setBackground(element.getUsecase().isReadOnly() ? TestEditorPlugin.SCAPA_DISABLED_BACKGROUND : TestEditorPlugin.SCAPA_ENABLED_BACKGROUND);
		}
		catch (TEMInvalidTestException e){e.printStackTrace();}

		for (int i=0; i<rows; i++)
			indices.add(new Integer(i));
			
		configure();
		
		enablePopupMenu();
	}
    
	public void fillContributionManager(IContributionManager manager)
	{
		boolean encFound = false;
		
		manager.add(new ExportToCSVAction(this));
		
		for (int i=0; i<columnTypes.length && !encFound; i++)
			if (encFound = (columnTypes[i] == ENC))
				manager.add(new ShowPTAction(this));
	}

	public Image getColumnHeaderImage(int columnIndex)
    {
    	return columnIndex == 0 ? super.getColumnHeaderImage(columnIndex) :	TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_PARAMETER);
    }
    
    protected int getColumnHeaderImageWidth(int columnIndex)
    {
    	return columnIndex == 0 ? super.getColumnHeaderImageWidth(columnIndex) : 26;
    }

	public Object[] getElements(Object inputObject)
	{
		return indices.toArray();
	}
	
	public boolean canModify(Object element, String property) 
	{
		try
		{
			if (((TEMParameter)parameters.get(0)).getUsecase().isReadOnly())
				return false; 
		}
		catch (Throwable t){}
		return super.canModify(element, property);
	}
	
	public int getMaxColumnImageWidth(int columnIndex)
	{
		return 16;
	}
		
	public Image getColumnImage(Object element, int columnIndex)
	{
		if (columnIndex == 0)
		{
			if (((Integer)element).intValue() == 0)
			{
				return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_SAMPLED);
			}
			else
			{
				return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_VARIANT);
			}
		}
		return null;
	}
	
		
	public String getColumnText(Object element, int columnIndex)
	{
		if (element instanceof Integer)
		{
			int i = ((Integer)element).intValue();

			switch (columnIndex)
			{
				case 0:
				{
					return (i==0 ? TestEditorPlugin.getString("VARIANTS_TABLE_DEFAULT") : TestEditorPlugin.getString("VARIANTS_TABLE_VARIANT")+" " + (i - 1));
				}
				default:
					String value = "";
					try
					{
						if (i < (((TEMParameter)parameters.get(columnIndex - 1)).getVariants()).size())
							if ((value = ((TEMParameterChild)((TEMParameter)parameters.get(columnIndex - 1)).getVariants().get(i)).getValue()).length() == 0)
								value = TestEditorPlugin.getString("VARIANTS_TABLE_EMPTY_STRING");
					}
					catch (IndexOutOfBoundsException e)
					{
						TestEditorPlugin.DBG.error("getColumnText Variants Table column index out of bounds");
					}
					return value; 
			}
		}
		return TestEditorPlugin.getString("VARIANTS_TABLE_RETURN_NOT_AN_INTEGER");
	}
	
	public int getMaxImageWidth(int columnIndex)
	{
		if (columnIndex == 0)
			return 16;
		return 0;
	}
	
	public String getLongestText(int columnIndex)
	{
		if (columnIndex == 0)
		{
			return TestEditorPlugin.getString("VARIANTS_TABLE_VARIANT1") + getElements(null).length;
		}
		return ((TEMParameter)parameters.get(columnIndex - 1)).getLongestVariantValue();
	}
	
	public Object getValue(Object element, String property)
	{
		int column = getColumn(property);
		
		try
		{
			String value = ((TEMParameterChild)((TEMParameter)parameters.get(column - 1)).getVariants().get(((Integer)element).intValue())).getValue();
			if (value == null)
				return "";

			return value;
		}
		catch (IndexOutOfBoundsException e)
		{
			TestEditorPlugin.DBG.error("Variants Table column index out of bounds");			
			return "";
		}
	}
	
	public String getEncryptionBlockingMsg()
	{
		String msg = null;	// Returning null indicates that encryption is available
		
		if (section != null && section.getController() != null)
		{
			try
			{
				int ss = section.getController().getSecurityStatus();
				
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
		try
		{
			return TestEditorPlugin.crypt(plainText, section != null ? section.getController() : null, element.getUsecase(), true);
		}
		catch (TEMInvalidTestException e)
		{
			throw new TEMUseageException("No Usecase object found.");
		}
	}
	
	public String scapaDecrypt(String encrypted) throws TEMUseageException
	{
		try
		{
			return TestEditorPlugin.crypt(encrypted, section != null ? section.getController() : null, element.getUsecase(), false);
		}
		catch (TEMInvalidTestException e)
		{
			throw new TEMUseageException("No Usecase object found.");
		}
	}
	
	public void valueChanged(Object element, int column, String newValue) throws InvalidTableValueException
	{
		if (element instanceof Integer)
		{
			int index = ((Integer)element).intValue();
			
			try
			{
				((TEMParameter)parameters.get(column - 1)).setVariant(index, newValue);
				
				section.markDirty();
				section.getViewer().update(((TEMParameter)parameters.get(column - 1)).getVariants().get(index), null);
			}
			catch (TEMInvalidTestException e)
			{
				TestEditorPlugin.DBG.warning("Unable to change Variants Table value");
				throw new InvalidTableValueException(e.getMessage());
			}
		}
	}
}

