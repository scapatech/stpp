package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions;

import java.util.ArrayList;

import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.IInputValidator;
import org.eclipse.jface.viewers.ISelectionChangedListener;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.FocusAdapter;
import org.eclipse.swt.events.FocusEvent;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;
import org.eclipse.swt.widgets.ToolBar;
import org.eclipse.swt.widgets.ToolItem;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMDeclareSection;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;
import com.scapatech.ui.widgets.table.LegacyTableAdapter;

public class RandomDataGeneratorAction extends TestSuiteElementAction
{
	public RandomDataGeneratorAction(TEMTestComponentElement usecaseElement, ScapaTreeSection section)
	{
		super(usecaseElement, TestEditorPlugin.getString("NEW_GROUP_ACTION_ADD"), TestEditorPlugin.getString("NEW_GROUP_ACTION_CREATE"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_LASSIE), section);
		
		if (usecaseElement instanceof TEMGroup)
		{
			setText(TestEditorPlugin.getString("NEW_GROUP_ACTION_INSERT_NEW"));
			setToolTipText(TestEditorPlugin.getString("NEW_GROUP_ACTION_CREATE_NEW"));
		}
	}
			
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Creating a new Group element");
		section.setWaitCursor(true);
		
		RandomDataGeneratorDialog rdialog = new RandomDataGeneratorDialog(getShell());
		rdialog.open();
	
		/*
		try
		{
			InputDialog dialog = new InputDialog(getShell(), TestEditorPlugin.getString("NEW_GROUP_ACTION_SPECIFY_GROUP"), TestEditorPlugin.getString("NEW_GROUP_ACTION_GROUP_NAME"), "", new GroupNameValidator());
			
			dialog.open();
			
			if (dialog.getReturnCode() == InputDialog.OK)
			{
				Group newGroup = new Group((TestComponentElement)testSuiteElement, dialog.getValue());
				
				if (testSuiteElement instanceof Declare)
				{
					((TestComponentElement)testSuiteElement).getDeclare().addGroup(newGroup);
				}
				else if (testSuiteElement instanceof Group)
				{
					((TestComponentElement)testSuiteElement).getDeclare().insertGroup(newGroup, (Group)testSuiteElement);
				}
	
				section.markDirty();			
				section.getViewer().refresh(((TestComponentElement)testSuiteElement).getDeclare());
				section.getViewer().setSelection(new StructuredSelection(newGroup), true);
			}
		}
		catch (InvalidTestSuiteException e)
		{
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("NEW_GROUP_ACTION_CANT_CREATE"), TestEditorPlugin.getString("NEW_GROUP_ACTION_CANT_CREATE1")+"\n\n" + e.getClass().getName() + "\n" + e.getMessage());
		}
		*/
		
		section.setWaitCursor(false);
	}
	
	
	class RandomDataGeneratorDialog extends Dialog
	{
		ToolItem addGroupItem, removeGroupItem, upGroupItem, downGroupItem;
		GroupTable groupTable;
		
		RandomVariantGenerator generator = new RandomVariantGenerator();
		
		//ArrayList groupSubstrings = new ArrayList();
		
		Button stressTestControlButton, launchConfigurationButton, configureDataCollectorButton;
		
		public static final int STRESSTEST_CONTROL = 0;
		public static final int LAUNCH_CONFIGURATION = 1;
		public static final int METRIC_CONFIGURATION = 2;
		
		int selection = 0;
		
		public RandomDataGeneratorDialog(Shell shell)
		{
			super(shell);
		}
		
		public Control createDialogArea(Composite parent)
		{
			getShell().setText(TestEditorPlugin.getString("Generate Random Variants"));
			
			Composite mainComposite = new Composite(parent, SWT.NONE);
	    	mainComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
	    	mainComposite.setLayout(new GridLayout());
	    	mainComposite.setBackground(parent.getBackground());

			Composite nameComposite = new Composite(mainComposite, SWT.NONE);
	    	nameComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
	    	nameComposite.setLayout(new GridLayout(2, false));
	    	nameComposite.setBackground(parent.getBackground());
	    	
			Label nameLabel = new Label(nameComposite, SWT.NONE);
			nameLabel.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_BEGINNING));
			nameLabel.setText("Parameter Base Name");
			nameLabel.setBackground(parent.getBackground());
			
			Text nameText = new Text(nameComposite, SWT.BORDER);
			nameText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			
	    	Composite groupComposite = new Composite(mainComposite, SWT.NONE);        	
	    	groupComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
	    	groupComposite.setLayout(new GridLayout(2,false));
	    	groupComposite.setBackground(parent.getBackground());
			
			groupTable = new GroupTable(groupComposite);
			groupTable.setLayoutData(new GridData(GridData.FILL_BOTH));
			((GridData)groupTable.getLayoutData()).heightHint = 110;
			
	        ToolBar toolbar = new ToolBar(groupComposite, SWT.FLAT | SWT.WRAP | SWT.RIGHT | SWT.VERTICAL);
	        toolbar.setLayoutData(new GridData(GridData.VERTICAL_ALIGN_BEGINNING));
	        toolbar.setBackground(parent.getBackground());
	        
	        RBSSelectionListener selectionListener = new RBSSelectionListener();
	        
	        groupTable.getViewer().addSelectionChangedListener(new RBSSelectionChangedListener());
	        groupTable.getViewer().getControl().addFocusListener(new GroupTableFocusListener());

	        addGroupItem = new ToolItem(toolbar, SWT.PUSH);
	        addGroupItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_ADD));
	        addGroupItem.addSelectionListener(selectionListener);
	        //addGroupItem.setToolTipText(ReportingPlugin.getString("RPRT_BIRT_COMP_ADD_COL"));

	        removeGroupItem = new ToolItem(toolbar, SWT.PUSH);
	        removeGroupItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_REMOVE));
	        removeGroupItem.addSelectionListener(selectionListener);
	        //removeGroupItem.setToolTipText(ReportingPlugin.getString("RPRT_BIRT_COMP_RMV_COL"));

	        upGroupItem = new ToolItem(toolbar, SWT.PUSH);
	        upGroupItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_UP));
	        upGroupItem.addSelectionListener(selectionListener);
	        //upGroupItem.setToolTipText(ReportingPlugin.getString("RPRT_BIRT_COMP_MV_COL"));
	        
	        downGroupItem = new ToolItem(toolbar, SWT.PUSH);
	        downGroupItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_DOWN));
	        downGroupItem.addSelectionListener(selectionListener);
	        //downGroupItem.setToolTipText(ReportingPlugin.getString("RPRT_BIRT_COMP_MV_COL_DW"));

			return groupComposite;
		}
		
		class GroupTable extends LegacyTableAdapter
		{
			public static final int GENERATOR_COLUMN = 0;
			public static final int NUMBER_COLUMN = 1;
			public static final int LENGTH_COLUMN = 2;
			
			public GroupTable(Composite parent) {
				super(parent);
				
				setColumnNames(new String[]{"Generator", "Number of Variants", "Length"});//ReportingPlugin.getString("RPRT_BIRT_COMP_CALC_COL"), ReportingPlugin.getString("RPRT_BIRT_COMP_CALC_VAR")});
				
				setColumnTypes(new int[]{CHOICE, INTEGER, INTEGER});
				
				autoSizeOnContents = new boolean[]{true, true, true};
				columnExpands = new boolean[]{true, true, true};
				
				configure();
			}
	
			public Object[] getElements(Object inputObject) 
			{
				return generator.groupSubstrings.toArray();
			}
			
			public String getColumnText(Object element, int column)
			{
				if (element instanceof GroupSubString)
				{
					switch (column)
					{
						case GENERATOR_COLUMN:
							return generator.descriptions[((GroupSubString)element).type];
						case LENGTH_COLUMN:
							return "" + ((GroupSubString)element).length;
						case NUMBER_COLUMN:
							return "" + ((GroupSubString)element).number;

					}
				}
				
				return super.getColumnText(element, column);
			}
			
			public String [] getComboChoices(Object element, int columnIndex)
			{
				return generator.descriptions;
			}
			
			/*
			public int getColumnType(Object element, int column)
			{
				switch (column)
				{
					case CALC_COLUMN:
						return LABEL;
					case VAR_COLUMN:
						if (element instanceof StandardCalculation)
							return LABEL;
						else if (element instanceof PercentileCalculation)
							return DOUBLE;
						else if (element instanceof PercentRankCalculation)
							return INTEGER;
					default:
						return super.getColumnType(element, column);
				}
			}
			*/
			
			/*
			public Image getColumnImage(Object element, int column)
			{
				if (column == CALC_COLUMN)
				{
					return ReportingImageManager.INSTANCE.getImage(ReportingImageManager.IMG_COLUMN);
				}
				return null;
			}
			
			public void valueChanged(Object element, int column, Double newValue)
			{
				if (column == VAR_COLUMN)
				{
					if (element instanceof PercentileCalculation)
					{
						double d = newValue.doubleValue();
						d = Math.abs(d);
						if (d > 100)
							d = 100;
						
						d = d/100;
						
						if (d != ((PercentileCalculation)element).getPercentile())
						{
							((PercentileCalculation)element).setPercentile(d);
							
							ReportBirtComposite.this.notifyListeners(CALCULATION_CONFIG_CHANGE, new Event());
						}
					}
				}
			}
			*/
			
			public void valueChanged(Object element, int column, Integer newValue)
			{
				if (element instanceof GroupSubString)
				{
					switch (column)
					{
						case GENERATOR_COLUMN:
							((GroupSubString)element).type = newValue.intValue();
							break;
						case NUMBER_COLUMN:
							((GroupSubString)element).number = newValue.intValue();
							break;
						case LENGTH_COLUMN:
							((GroupSubString)element).length = newValue.intValue();
							break;
					}
				}
			}
	
			/*
			public Object getValue(Object element, String property)
			{
				switch (getColumn(property))
				{		
					case VAR_COLUMN:
						if (element instanceof PercentileCalculation)
						{
							return "" + ((PercentileCalculation)element).getPercentile() * 100;
						}
						else if (element instanceof PercentRankCalculation)
						{
							return "" + ((PercentRankCalculation)element).getRank();
						}
					default:
						return super.getValue(element, property);
				}
			}
			*/
		}
		
	class RBSSelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			Object source = e.getSource();
			
			GroupSubString selected = (GroupSubString)((IStructuredSelection)groupTable.getViewer().getSelection()).getFirstElement();
			
			if (source == addGroupItem)
			{
				generator.createGroupSubString();
				
				groupTable.getViewer().refresh();
				groupTable.getViewer().setSelection(new StructuredSelection((GroupSubString)generator.groupSubstrings.get(generator.groupSubstrings.size() - 1)));
				
				enableGroupByButtons();

				/*
				if (columnNames.size() == ReportBirtSettings.GROUP_LIST.length)
				{
					MessageDialog.openInformation(getShell(), ReportingPlugin.getString("RPRT_BIRT_COMP_CANT_ADD_COL"), ReportingPlugin.getString("RPRT_BIRT_COMP_CANT_ADD_COL1"));
				}
				else
				{
					ColumnSelectionDialog dialog = new ColumnSelectionDialog();
					dialog.open();
					
					if (dialog.getReturnCode() == ListDialog.OK)
					{
						if (dialog.getResult().length > 0)
						{
							for (int i=0; i<dialog.getResult().length; i++)
							{
								columnNames.add((String)dialog.getResult()[i]);
							}
						
							groupTable.getViewer().refresh();
							groupTable.getViewer().setSelection(new StructuredSelection((String)columnNames.get(columnNames.size() - 1)));
							
							enableGroupByButtons();
						}
					}
				}
				*/
			}
			else if (source == removeGroupItem)
			{
				if (generator.groupSubstrings.size() <= 1)
				{
					//MessageDialog.openInformation(getShell(), ReportingPlugin.getString("RPRT_BIRT_COMP_CANT_RMV_COL"), ReportingPlugin.getString("RPRT_BIRT_COMP_CANT_RMV_COL1"));
				}
				else
				{
					int i = generator.groupSubstrings.indexOf(selected);
					generator.groupSubstrings.remove(i);
					
					groupTable.getViewer().refresh();
					groupTable.getViewer().setSelection(new StructuredSelection((GroupSubString)generator.groupSubstrings.get(i)));
					
					enableGroupByButtons();
				}
			}
			else if (source == upGroupItem)
			{
				int i = generator.groupSubstrings.indexOf(selected);
				if (i > 0)
				{
					generator.groupSubstrings.remove(i);
					generator.groupSubstrings.add(i-1, selected);
					
					groupTable.getViewer().refresh();
					
					enableGroupByButtons();
				}
			}
			else if (source == downGroupItem)
			{
				int i = generator.groupSubstrings.indexOf(selected);
				if (i >= 0 && i < generator.groupSubstrings.size() - 1)
				{
					generator.groupSubstrings.remove(i);
					generator.groupSubstrings.add(i+1, selected);
					
					groupTable.getViewer().refresh();
					
					enableGroupByButtons();
				}
			}
		}
	}

		void enableGroupByButtons()
		{
			if (groupTable.getViewer().getControl().isFocusControl())
			{
				removeGroupItem.setEnabled(generator.groupSubstrings.size() > 1);
				//addGroupItem.setEnabled(summaryCalculations.size() < ReportBirtSettings.GROUP_LIST.length);
				
				GroupSubString selected = (GroupSubString)((IStructuredSelection)groupTable.getViewer().getSelection()).getFirstElement();
				
				int selectionIndex = generator.groupSubstrings.indexOf(selected);
				
				upGroupItem.setEnabled(selectionIndex > 0);
				downGroupItem.setEnabled(selectionIndex < generator.groupSubstrings.size() - 1 && selectionIndex > -1);
			}
			else
			{
				//addGroupItem.setEnabled(true);
				removeGroupItem.setEnabled(false);
				upGroupItem.setEnabled(false);
				downGroupItem.setEnabled(false);
			}
		}
		
		
		public void okPressed()
		{
			if (stressTestControlButton.getSelection()) selection = STRESSTEST_CONTROL; 
			else if (launchConfigurationButton.getSelection()) selection = LAUNCH_CONFIGURATION;
			else selection = METRIC_CONFIGURATION;
			
			super.okPressed();
		}
		
		public int getSelection()
		{
			return selection;
		}
		
		class RBSSelectionChangedListener implements ISelectionChangedListener
		{
			public void selectionChanged(SelectionChangedEvent event)
			{
				Object src = event.getSource();
				
				if (src == groupTable.getViewer())
				{
					enableGroupByButtons();
				}
			}
		}
		
		class GroupTableFocusListener extends FocusAdapter
		{
			public void focusLost(FocusEvent event)
			{
				enableGroupByButtons();
			}
			
			public void focusGained(FocusEvent event)
			{
				enableGroupByButtons();
			}
		}
	}
	
	class RandomVariantGenerator
	{
		ArrayList groupSubstrings = new ArrayList();
		
		String[] descriptions = new String[]{"None", "Random Alphanumeric", "Random Alphabetic", "Random Numberic", "Ordered Numeric"};
		
		public void createGroupSubString()
		{
			groupSubstrings.add(new GroupSubString());
		}
		
		public boolean removeGroupSubString(GroupSubString gss)
		{
			return groupSubstrings.remove(gss);
		}
		
		public boolean moveGroupSubString(GroupSubString gss, boolean up)
		{
			int i = groupSubstrings.indexOf(gss);
			
			if (up)
			{
				if (i > 0)
				{
					groupSubstrings.remove(i);
					groupSubstrings.add(i-1, gss);
					
					return true;
				}
			}
			else
			{
				if (i >= 0 && i < groupSubstrings.size() - 1)
				{
					groupSubstrings.remove(i);
					groupSubstrings.add(i+1, gss);
					return true;
				}
			}
			
			return false;
		}
	}
	
	class GroupSubString
	{
		public int type = 1;
		public int length = 4;
		public int number = 10;
	}
	
	class GroupNameValidator implements IInputValidator
	{
		TEMDeclareSection declare;
		
		public GroupNameValidator() throws TEMInvalidTestException
		{
			declare = ((TEMTestComponentElement)testSuiteElement).getDeclare();
		}
		
		public String isValid(String name)
		{
			if (name.equals(""))
			{
				return TestEditorPlugin.getString("NEW_GROUP_ACTION_RETURN_CANT_BE_EMPTY");
			}
			else if (declare.isGroupNameUsed(name, null))
			{
				return TestEditorPlugin.getString("NEW_GROUP_ACTION_RETURN_GROUP_NAME", name);
			}
			//TODO Group name validation is not looking for valid sea tokens - in order to let the Remedy connector through
			/*
			else if (!Utilities.isValidSeaToken(name))
			{
				return "Only alphanumeric, dash and underscore characters are valid";
			}
			*/
			else
			{
				return null;
			}
		}
	}
}
