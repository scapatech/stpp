package com.scapatech.testeditor.widgets.taskbench.testcomponent.tables;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;

import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.CellEditor;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.TEMUseageException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentsContainerTest;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMIn;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMIntent;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMOut;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMStringFragment;
import com.scapatech.controller.testruntimemodel.XMLHolder;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.TestSuiteImages;
import com.scapatech.testeditor.TestSuiteLabels;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.ConnectorLabels;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.DeclareDisplayer;
import com.scapatech.ui.widgets.table.ExportToCSVAction;
import com.scapatech.ui.widgets.table.ShowPTAction;
import com.scapatech.ui.widgets.table.TableAdapter;
import com.scapatech.ui.widgets.treeble.PwdCellEditor;

public class IntentsTable extends TableAdapter implements DeclareDisplayer
{
	public static final int DESCRIPTION_COLUMN = 0;
	public static final int VALUE_COLUMN = 1;
	public static final int PARAMETER_COLUMN = 2;
	public static final int TYPE_COLUMN = 3;
	
	ElementEditor editor;
	TEMTestComponentsContainerTest test;
	TEMTestComponent usecase;
	
	TEMTestComponentElement element;

	ArrayList intents = new ArrayList();
		
	int index = 0;
	
	String [] types;
	String [] nlsTypes;
	
    public IntentsTable(Composite parent, TEMTestComponentElement element, ElementEditor editor) throws TEMInvalidTestException
    {
        super(parent);
        
		TestEditorPlugin.DBG.info("Intents Table constructor");        
		
		this.element = element;
		this.usecase = element.getUsecase();
		this.test = element.getTest();
		
		getViewer().getTable().setBackground(usecase != null && usecase.isReadOnly() ? TestEditorPlugin.SCAPA_DISABLED_BACKGROUND : TestEditorPlugin.SCAPA_ENABLED_BACKGROUND);
		
		types = element.getConnector().getTypes();
		nlsTypes = new String[types.length];
		for (int i=0; i<types.length; i++)
			nlsTypes[i] = ConnectorLabels.getType(element, types[i]);
		
		this.editor = editor;

		index = test.getDeclareNavigationIndex(usecase);
		
		if (element instanceof TEMApiCall)
		{
			setColumnNames(new String[]{""/*TestEditorPlugin.getString("INTENTS_TABLE_CALL_COLUMN_ARGUMENT")*/, TestEditorPlugin.getString("INTENTS_TABLE_CALL_COLUMN_VALUE"), TestEditorPlugin.getString("INTENTS_TABLE_CALL_COLUMN_PARAMETER"), TestEditorPlugin.getString("INTENTS_TABLE_CALL_COLUMN_TYPE")});
		}
		else if (element instanceof TEMIntent)
		{
			setColumnNames(new String[]{""/*TestEditorPlugin.getString("INTENTS_TABLE_INTENT_FRAGMENT")*/, TestEditorPlugin.getString("INTENTS_TABLE_CALL_COLUMN_VALUE"), TestEditorPlugin.getString("INTENTS_TABLE_CALL_COLUMN_PARAMETER"), TestEditorPlugin.getString("INTENTS_TABLE_CALL_COLUMN_TYPE")});
		}
		
		setColumnTypes(new int[]{LABEL, TEXT, CHOICE, LABEL});
		
		autoSizeOnContents = new boolean[]{true, true, true, true};
		columnExpands = new boolean[]{false, true, false, false};
		
		if (element instanceof TEMIntent)
		{
			Object [] datas = ((TEMIntent)element).getChildren();
				
			for (int i=0; i<datas.length; i++)
			{
				intents.add(datas[i]);
			}
		}
		else if (element instanceof TEMApiCall)
		{
			Object [] datas = ((TEMApiCall)element).getChildren();
				
			for (int i=0; i<datas.length; i++)
			{
				TEMData data = (TEMData)datas[i];
				
				if (data.getIn() != null && data.getOut() != null)
				{
					intents.add(data.getIn());
					intents.add(data.getOut());
				}
				else if (data.getIn() != null)
				{
					TEMIn in = data.getIn();
					
					if (in.hasChildren())
					{
						Object [] fragments = in.getChildren();
						
						for (int j=0; j<fragments.length; j++)
						{
							intents.add((TEMIntent)fragments[j]);
						}
					}
					else
					{
						intents.add(in);
					}
				}
				else
				{
					intents.add(data.getOut());
				}
			}
		}
		
		configure();
		
		enablePopupMenu();
	}
    
	public void fillContributionManager(IContributionManager manager)
	{
		boolean foundEnc = false;
		
		manager.add(new ExportToCSVAction(this));
		
		for (int i=0; i<intents.size() && !foundEnc; i++)
			if (foundEnc = (getColumnType(intents.get(i), VALUE_COLUMN) == ENC))
				manager.add(new ShowPTAction(this));
	}

	public Object[] getElements(Object inputObject)
	{
		return intents.toArray();
	}
	
    public Image getColumnHeaderImage(int columnIndex)
    {
    	return columnIndex == PARAMETER_COLUMN ? TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_PARAMETER): super.getColumnHeaderImage(columnIndex);
    }
    
    protected int getColumnHeaderImageWidth(int columnIndex)
    {
    	return columnIndex == PARAMETER_COLUMN ? 0 : super.getColumnHeaderImageWidth(columnIndex);
    }
	
	public Image getColumnImage(Object element, int columnIndex)
	{
		if (columnIndex == 0)
		{
			return TestSuiteImages.getImage((TEMIntent)element);
		}
		return null;
	}
		
	public String getColumnText(Object element, int columnIndex)
	{
		if (element instanceof TEMIntent)
		{
			TEMIntent intent = (TEMIntent)element;
			
			switch (columnIndex)
			{
				case DESCRIPTION_COLUMN:
					TEMData data = null;
					
					if (intent instanceof TEMIn || intent instanceof TEMOut)
					{
						data = (TEMData)intent.getParent();
					}
					else if (intent instanceof TEMStringFragment)
					{
						data = (TEMData)intent.getParent().getParent();
					}
					
					String description = TestSuiteLabels.getLabel(data, false);
					
					if (intent instanceof TEMIn)
					{
						return description;
					}
					else if (intent instanceof TEMOut)
					{
						if (data.getIn() == null)
						{
							return description;
						}
						else
						{
							return "";
						}
					}
					else if (intent instanceof TEMStringFragment)
					{
						if (((TEMStringFragment)intent).getIndex() == 0)
						{
							return description;
						}
						else
						{
							return "";
						}
					}
				case TYPE_COLUMN:
					return ConnectorLabels.getType(usecase, intent.getType());
				case PARAMETER_COLUMN:
					if (intent.getParameter() == null)
						
						return TestEditorPlugin.getString("INTENTS_TABLE_RETURN_NONE");
					
					else
						return intent.getParameter().getName();
				case VALUE_COLUMN:
					String value = intent.getVariantValue(index);
					if (value != null)
					{
						if (value.length() == 0)
						{
							return TestEditorPlugin.getString("GENERIC_TABLE_EMPTY_STRING");
						}
						else
						{
							return value; 
						}
					}
					else return TestEditorPlugin.getString("GENERIC_TABLE_NO_MORE_VARIANTS");
			}
		}
		TestEditorPlugin.DBG.warning("Unable to get Intents Table column text");
		return TestEditorPlugin.getString("INTENTS_TABLE_RETURN_NOT_A_INTENT");
	}
	
	public boolean canModify(Object element, String property) 
	{
		if (usecase != null && usecase.isReadOnly())
			return false;
		else
		{
			if (super.canModify(element, property))
			{
				if (getColumn(property) == VALUE_COLUMN)
					return ((TEMIntent)element).getVariantValue(index) != null;

				return true;
			}
		}
		return false;
	}
	
	public int getColumnType(Object element, int column)
	{
		if (element instanceof TEMIntent)
		{
			TEMIntent intent = (TEMIntent)element;
			
			switch (column)
			{
				case DESCRIPTION_COLUMN:
					if (intent instanceof TEMIn || intent instanceof TEMOut)
					{
						return intent.getData().isExtra() ? TEXT : LABEL;
					}
					else if (intent instanceof TEMStringFragment)
					{
						return LABEL;
					}
					break;
					
				case TYPE_COLUMN:
					if (intent instanceof TEMIn || intent instanceof TEMOut)
					{
						return intent.getData().isExtra() ? CHOICE : LABEL;
					}
					else if (intent instanceof TEMStringFragment)
					{
						return LABEL;
					}
					break;
					
				case PARAMETER_COLUMN:
					return CHOICE;

				case VALUE_COLUMN:
					if (intent instanceof TEMIn)
					{
						TEMParameter p;
						
						if (((TEMIn)intent).getData().getType().equalsIgnoreCase(XMLHolder.SCAPA_ENC_TYPE))
							return ENC;
						
						if ((p = intent.getParameter()) != null && p.getType().equalsIgnoreCase(XMLHolder.SCAPA_ENC_TYPE))
							return ENC;
					}
					return TEXT;

				default:
					return LABEL;
			}
		}
		return LABEL;
	}
	
	public Object getValue(Object element, String property)
	{
		int column = getColumn(property);
		
		if (column == VALUE_COLUMN)
		{
			String value = ((TEMIntent)element).getVariantValue(index);
			if (value == null)
				return "";
			
			return value;
		}
		else
		{
			return super.getValue(element, property);
		}
	}
	
	public String getEncryptionBlockingMsg()
	{
		String msg = null;	// Returning null indicates that encryption is available
		
		if (editor != null && editor.getScapaTreeSection() != null && editor.getScapaTreeSection().getController() != null)
		{
			try
			{
				int ss = editor.getScapaTreeSection().getController().getSecurityStatus();
				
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
		return TestEditorPlugin.crypt(plainText, editor != null && editor.getScapaTreeSection() != null ? editor.getScapaTreeSection().getController() : null, usecase, true);
	}
	
	public String scapaDecrypt(String encrypted) throws TEMUseageException
	{
		return TestEditorPlugin.crypt(encrypted, editor != null && editor.getScapaTreeSection() != null ? editor.getScapaTreeSection().getController() : null, usecase, false);
	}
	
	public void valueChanged(Object element, int column, String newValue)
	{
		if (element != null)
		{
			if (element instanceof TEMIntent)
			{
				try
				{	
					switch (column)
					{
						case DESCRIPTION_COLUMN:
							if (!((TEMIntent)element).getData().getDescription().equals(newValue))
							{
								((TEMIntent)element).getData().setDescription(newValue);

								editor.refreshTree(((TEMIntent)element).getData());
								editor.markDirty();
							}
							break;
							
						case VALUE_COLUMN:
							if (!((TEMIntent)element).getVariantValue(test.getDeclareNavigationIndex(usecase)).equals(newValue))
							{
								((TEMIntent)element).setVariantValue(test.getDeclareNavigationIndex(usecase), newValue);
								
								if (((TEMIntent)element).getParameter() != null)
									editor.refreshTree(((TEMIntent)element).getParameter());
								editor.markDirty();
							}
							break;
					}
				}
				catch (TEMInvalidTestException e)
				{
					TestEditorPlugin.DBG.error("Cannot Update TestComponent");
					TestEditorPlugin.DBG.logVisibleError(e,TestEditorPlugin.getString("GENERIC_LOG_VISIBLE_ERROR"),false);
					MessageDialog.openError(getShell(), TestEditorPlugin.getString("GENERIC_OPEN_ERROR"), e.getMessage());
				}
			}
		}
	}
	
	public void valueChanged(Object element, int column, Integer newValue)
	{
		if (element != null)
		{
			if (element instanceof TEMIntent)
			{
				try
				{	
					switch (column)
					{
						case TYPE_COLUMN:
						{
							String newType = types[newValue.intValue()];
							if (!((TEMIntent)element).getData().getType().equals(newType))
							{
								((TEMIntent)element).getData().setType(newType);
								editor.markDirty();
								editor.refreshTree(((TEMIntent)element).getData().getParent());
							}
						}
						break;

						case PARAMETER_COLUMN:
						{
							TEMParameter newParameter = usecase.getDeclare().getParameter(getComboChoices(element, column)[newValue.intValue()]);
							TEMParameter oldParameter = ((TEMIntent)element).getParameter();
							
							if (!(oldParameter == null && newParameter == null))
							{
								if ((oldParameter != null && newParameter == null) || (newParameter != null && oldParameter == null) || !oldParameter.getName().equals(newParameter.getName()))
								{
									((TEMIntent)element).setParameter(newParameter);
						
									editor.markDirty();
									viewer.refresh(element);
									editor.refreshTree(((TEMIntent)element).getData().getParent());
								}
							}
						}
						break;
					}
				}
				catch (TEMInvalidTestException e)
				{
					MessageDialog.openError(getShell(), TestEditorPlugin.getString("GENERIC_OPEN_ERROR"), e.getMessage());
				}
			}
		}
	}
	
	public String [] getComboChoices(Object element, int columnIndex)
	{
		try
		{
			if (element == null)
			{
				switch (columnIndex)
				{
					case PARAMETER_COLUMN:
						return usecase.getDeclare().getSortedParameterNamesPlusNone(null);
				}
			}
			else if (element instanceof TEMIntent)
			{
				TEMIntent intent = (TEMIntent)element;
				
				switch (columnIndex)
				{
					case PARAMETER_COLUMN:
						return usecase.getDeclare().getSortedParameterNamesPlusNone(intent.getType());
					case TYPE_COLUMN:
						return nlsTypes;//usecase.getConnector().getTypes();
				}
			}
		}
		catch (TEMInvalidTestException e){}
		
		return super.getComboChoices(element, columnIndex);
	}
	
	public void displayParameter()
	{
		index = test.getDeclareNavigationIndex(usecase);
		
		for (int i=0; i<intents.size(); i++)
		{
			if (((TEMIntent)intents.get(i)).getParameter() != null)
			{
				viewer.getTable().getItems()[i].setText(VALUE_COLUMN, getColumnText((TEMIntent)intents.get(i), VALUE_COLUMN));
			}
		}
	}
}
