package com.scapatech.testeditor.widgets.taskbench.testcomponent.tables;

import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentsContainerTest;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.TestSuiteImages;
import com.scapatech.testeditor.models.testcomponent.ResourceBasedTestComponent;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.ConnectorLabels;
import com.scapatech.ui.widgets.table.ExportToCSVAction;
import com.scapatech.ui.widgets.table.LegacyTableAdapter;

public class TestCasesTable extends LegacyTableAdapter
{
	public static final int NAME_COLUMN = 0;
	public static final int FILE_COLUMN = 1;
	public static final int CONNECTOR_COLUMN = 2;
	public static final int DESCRIPTION_COLUMN = 3;
	
	ElementEditor editor;
	TEMTestComponentsContainerTest test;
	ScapaTreeSection section;
	
    public TestCasesTable(Composite parent, TEMTestComponentsContainerTest test, ElementEditor editor, ScapaTreeSection section) throws TEMInvalidTestException
    {
        super(parent);
        
		TestEditorPlugin.DBG.info("TestCases Table constructor");
        
        this.section = section;
        
		this.test = test;
	
		this.editor = editor;

		setColumnNames(new String[]{TestEditorPlugin.getString("TESTCOMPONENT_TABLE_HEADER_TESTCOMPONENT"), TestEditorPlugin.getString("TESTCOMPONENT_TABLE_HEADER_TASK_FILE"), TestEditorPlugin.getString("TESTCOMPONENT_TABLE_HEADER_SUT_CONNECTOR"), TestEditorPlugin.getString("TESTCOMPONENT_TABLE_HEADER_DESCRIPTION")});
		
		setColumnTypes(new int[]{TEXT, LABEL, LABEL, TEXT});
		
		autoSizeOnContents = new boolean[]{true, true, true, true};
		columnExpands = new boolean[]{false, false, false, true};
		
		configure();
		
		enablePopupMenu();
	}

	public void fillContributionManager(IContributionManager manager)
	{
		manager.add(new ExportToCSVAction(this));
	}

	public Object[] getElements(Object inputObject)
	{
		return test.getChildren();
	}
		
	public Image getColumnImage(Object element, int columnIndex)
	{
		switch (columnIndex)
		{
			case NAME_COLUMN:
				return TestSuiteImages.getImage((TEMTestComponent)element);
		}
		return null;
	}
		
	public String getColumnText(Object element, int columnIndex)
	{
		if (element instanceof TEMTestComponent)
		{
			TEMTestComponent usecase = (TEMTestComponent)element;
			
			switch (columnIndex)
			{
				case NAME_COLUMN:
					return usecase.getName();
				case FILE_COLUMN:
					return usecase instanceof ResourceBasedTestComponent ? ((ResourceBasedTestComponent)usecase).getFilePath().toString() : "";
				case CONNECTOR_COLUMN:
					return ConnectorLabels.getConnectorDescription(usecase);
				case DESCRIPTION_COLUMN:
					return usecase.getDescription();
			}
		}
		TestEditorPlugin.DBG.warning("Invalid column state detected in Testcases Table");		
		return TestEditorPlugin.getString("TESTCOMPONENT_TABLE_RETURN_NOT_A_STATE");
		
	} 
	
	public Object getValue(Object element, String property)
	{
		int column = getColumn(property);
		return super.getValue(element, property);
	}
	
	public void valueChanged(Object element, int column, String newValue)
	{
		if (element != null)
		{
			if (element instanceof TEMTestComponent)
			{
				try
				{
					switch (column)
					{																			
						case NAME_COLUMN:
						
							String oldname = ((TEMTestComponent)element).getName();						

							((TEMTestComponent)element).setName(newValue);
							
							section.renameMacros(oldname,newValue);							
							
							editor.markDirty();
							
							editor.refreshTree((TEMTestComponent)element);

							break;
							
						case DESCRIPTION_COLUMN:
							
							((TEMTestComponent)element).setDescription(newValue);
							
							editor.markDirty();						

					}
				}
				catch (TEMInvalidTestException e)
				{
					TestEditorPlugin.DBG.error("Cannot update TestComponent");
					//TestEditorPlugin.DBG.logVisibleError(e,TestEditorPlugin.getString("TESTCOMPONENT_TABLE_LOGVISIBLEERROR"),false);
					MessageDialog.openError(getShell(), TestEditorPlugin.getString("GENERIC_OPEN_ERROR"), e.getMessage());
				}
			}
		}		
	}
	
	/*
	public void valueChanged(Object element, int column, Integer newValue)
	{
		if (element != null)
		{
			if (element instanceof Usecase)
			{
				Usecase usecase = (Usecase)element;
				try
				{	
					switch (column)
					{
						case POPULATION_SIZE_COLUMN:
							usecase.setPopulationSize(newValue.intValue());										
							editor.markDirty();
							editor.refreshTree((Usecase)element);
							break;
							
						case WAIT_TIME_COLUMN:
							usecase.setWaitTime(newValue.intValue());										
							editor.markDirty();
							editor.refreshTree((Usecase)element);
							break;
													
						case RAMP_VALUE_COLUMN:
							switch (usecase.getRampMode())
							{
								case Usecase.AUTO_RAMP:
									usecase.setResponseTimeMultiplier(newValue.intValue());
									break;
								case Usecase.USER_RAMP:
									usecase.setRampPeriod(newValue.intValue());
									break;
							}
							editor.markDirty();
							break;
															
						case RAMP_MODE_COLUMN:							
							((Usecase)element).setRampMode(newValue.intValue());
							editor.markDirty();
							editor.refreshTree((Usecase)element);
							break;
					}
				}
				catch (InvalidTestSuiteException e)
				{
					TestEditorPlugin.DBG.error("Cannot update TestComponent");
					TestEditorPlugin.DBG.logVisibleError(e,"Cannot update TestComponent",false);
					
					MessageDialog.openError(getShell(), "Cannot Update TestComponent", e.getMessage());
				}
			}
		}
	}
	*/
	
	/*
	protected int getColumnType(Object element, int column)
	{
		switch (column)
		{
			case RAMP_VALUE_COLUMN:
			{
				switch (((Usecase)element).getRampMode())
				{
					case Usecase.AUTO_RAMP:
						return CHOICE;
					case Usecase.USER_RAMP:
						return INTEGER;
				}
			}
		}
		return super.getColumnType(element, column);		
	}
	*/
		
	/*
	public String [] getComboChoices(Object element, int columnIndex)
	{
		switch (columnIndex)
		{
			case DRIVING_MODE_COLUMN:
				return Usecase.drivingMetricDescriptions;
			case RAMP_MODE_COLUMN:
				return Usecase.rampModeDescriptions;
			case RAMP_VALUE_COLUMN:
				return Usecase.getResponseTimeMultiplierDescriptions();
		}
		
		return super.getComboChoices(element, columnIndex);		
	}
	*/
}
