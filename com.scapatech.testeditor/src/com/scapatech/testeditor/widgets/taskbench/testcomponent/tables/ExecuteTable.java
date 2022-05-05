package com.scapatech.testeditor.widgets.taskbench.testcomponent.tables;

import java.util.ArrayList;

import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.DialogCellEditor;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Listener;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentsContainerTest;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameterChild;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteChild;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMTimer;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMWait;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMIntent;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMStringFragment;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.TestSuiteImages;
import com.scapatech.testeditor.TestSuiteLabels;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.DeclareDisplayer;
import com.scapatech.ui.widgets.table.ExportToCSVAction;
import com.scapatech.ui.widgets.table.TableAdapter;

public class ExecuteTable extends TableAdapter implements DeclareDisplayer
{
	ElementEditor editor;
	TEMTestComponentsContainerTest test;
	TEMTestComponent usecase;
	
	TEMTestComponentElement element;

	ArrayList executeChildren = new ArrayList();
		
	int index = 0;
	
	boolean showSections;    
	
    public ExecuteTable(Composite parent, TEMTestComponentElement element, ArrayList executeChildren, ElementEditor editor, boolean showSections) throws TEMInvalidTestException
    {
        super(parent);
        
		TestEditorPlugin.DBG.info("Execute Table constructor");				

		this.element = element;
		this.executeChildren = executeChildren;
		this.showSections = showSections;
		
		usecase = element.getUsecase();
		
		if (usecase != null)
		{
			getViewer().getTable().setBackground(usecase.isReadOnly() ? TestEditorPlugin.SCAPA_DISABLED_BACKGROUND : TestEditorPlugin.SCAPA_ENABLED_BACKGROUND);

			if (executeChildren.size() > 0)
			{
				test = usecase.getTest();
				index = test.getDeclareNavigationIndex(usecase);
			}
		}
	
		this.editor = editor;
		
		int argumentColumnsCount = 0;
		for (int i=0; i<executeChildren.size(); i++)
		{
			TEMExecuteChild child = (TEMExecuteChild)executeChildren.get(i);
			
			if (child instanceof TEMApiCall)
			{
				if (((TEMApiCall)child).getChildren().length > argumentColumnsCount)
				{
					argumentColumnsCount = ((TEMApiCall)child).getChildren().length;
				}
			}
			else if (child instanceof TEMWait)
			{
				if (argumentColumnsCount == 0) argumentColumnsCount = 1;
			}
		}
		
		String [] names = new String[(showSections ? 2 : 1) + argumentColumnsCount];
		int [] types = new int[names.length];
		
		boolean [] autoSize = new boolean[names.length];
		boolean [] expands = new boolean[names.length];

		for (int i=0; i<names.length; i++)
		{
			names[i] = "";
			
			if (i == 0)
			{
				//names[i] = (showSections ? "Section" : "Invocation");
				//names[i] = (showSections ? TestEditorPlugin.getString("EXECUTE_TABLE_SECTION") : TestEditorPlugin.getString("EXECUTE_TABLE_INVOCATION"));
				types[i] = (showSections ? LABEL : CUSTOM);
				expands[i] = false;
				autoSize[i] = true; 
			}
			else if (i == 1 && showSections)
			{
				//names[i] = "Invocation";
				//names[i] = TestEditorPlugin.getString("EXECUTE_TABLE_INVOCATION1");
				types[i] = CUSTOM;
				expands[i] = false;
				autoSize[i] = true;
			}
			else
			{
				//names[i] = "Argument " + (i - (showSections ? 1 : 0));
				names[i] = TestEditorPlugin.getString("EXECUTE_TABLE_ARGUMENT")+ " " + (i - (showSections ? 1 : 0));
				types[i] = LABEL;
				expands[i] = true;
				autoSize[i] = true; 
			}
		}
		
		setColumnNames(names);
		setColumnTypes(types);
		
		setColumnEditor(new LinkCellEditor(getViewer().getTable()), showSections ? 1 : 0);
		
		autoSizeOnContents = autoSize;
		columnExpands = expands;
		
		TestEditorPlugin.DBG.info("Configuring Execute Table");
		configure();
		
		enablePopupMenu();
	}

	public void fillContributionManager(IContributionManager manager)
	{
		manager.add(new ExportToCSVAction(this));
	}

	public Object[] getElements(Object inputObject)
	{
		return executeChildren.toArray();
	}
	
	public boolean canModify(Object element, String property)
	{
		return usecase != null && usecase.isReadOnly() ? false : super.canModify(element, property);
	}
		
	public Image getColumnImage(Object element, int columnIndex)
	{
		if (columnIndex == 0)
		{
			if (showSections)
				return TestSuiteImages.getImage(((TEMExecuteChild)element).getParent());
			else
			{
				if (element instanceof TEMTimer)
					return TestSuiteImages.getFlattenedTimerImage((TEMTimer)element);
				else
					return TestSuiteImages.getImage(((TEMExecuteChild)element));
			}
		}
		else if (columnIndex == 1 && showSections)
		{
			if (element instanceof TEMTimer)
				return TestSuiteImages.getFlattenedTimerImage((TEMTimer)element);
			else
				return TestSuiteImages.getImage(((TEMExecuteChild)element));
		}
		else
		{
			if (element instanceof TEMWait) return null;
			else if (element instanceof TEMTimer) return null;
			else if (element instanceof TEMApiCall)
			{
				try
				{
					return TestSuiteImages.getImage((TEMData)((TEMApiCall)element).getDatas().get(columnIndex - (showSections ? 2 : 1)));
				}
				catch (IndexOutOfBoundsException e)
				{
					TestEditorPlugin.DBG.warning("Execute Table column index out of bounds");
					return null;
				}
			}
		}
		return null;
	}
		
	public String getColumnText(Object element, int columnIndex)
	{
		if (columnIndex == 0)
		{
			if (showSections)
				return TestSuiteLabels.getLabel(((TEMExecuteChild)element).getParent(), false);
			else
			{
				if (element instanceof TEMTimer)
					return TestSuiteLabels.getFlattenedTimerLabel((TEMTimer)element, false);
				else
					return TestSuiteLabels.getLabel((TEMExecuteChild)element, false);
			}
		}
		else if (columnIndex == 1 && showSections)
		{
			if (element instanceof TEMTimer)
				return TestSuiteLabels.getFlattenedTimerLabel((TEMTimer)element, false);
			else
				return TestSuiteLabels.getLabel((TEMExecuteChild)element, false);
		}
		else
		{
			if (element instanceof TEMApiCall)
			{
				try
				{
					TEMData data = (TEMData)((TEMApiCall)element).getDatas().get(columnIndex - (showSections ? 2 : 1));
					
					if (data.getIn() != null && data.getOut() != null)
					{
						return getVariantLabel(data.getIn()) + "\\" + getVariantLabel(data.getOut()); 
					}
					else if (data.getIn() != null)
					{
						return getVariantLabel(data.getIn());
					}
					else if (data.getOut() != null)
					{
						return getVariantLabel(data.getOut());
					}
					return "";
				}
				catch (IndexOutOfBoundsException e)
				{
					TestEditorPlugin.DBG.warning("Execute Table column index out of bounds");					
					return "";
				}
			}
			else if(element instanceof TEMWait)
			{
				return "";
			}
			else 
			{
				return "";
			}
		}
	}
	
	String getVariantLabel(TEMIntent intent)
	{
		if (intent == null) return "";
		
		if (intent.hasChildren())
		{
			StringBuffer buffer = new StringBuffer();
			ArrayList fragments = intent.getStringFragments();
			
			for (int i=0; i<fragments.size(); i++)
			{
				String value = ((TEMIntent)fragments.get(i)).getVariantValue(index);
				//if (value == null) value = "<No more variants>";
				if (value == null) value = TestEditorPlugin.getString("GENERIC_TABLE_NO_MORE_VARIANTS");
				//else if (value.length() == 0) value = "<empty string>";
				else if (value.length() == 0) value = TestEditorPlugin.getString("GENERIC_TABLE_EMPTY_STRING");
				
				buffer.append(value);
			}
			return buffer.toString();
		}
		else
		{
			String value = intent.getVariantValue(index);
			//if (value == null) value = "<No more variants>";
			//if (value == null) value = TestEditorPlugin.getString("EXECUTE_TABLE_NO_MORE_VARIANTS1");
			if (value == null) value = TestEditorPlugin.getString("GENERIC_TABLE_NO_MORE_VARIANTS");
			//else if (value.length() == 0) value = "<empty string>";
			//else if (value.length() == 0) value = TestEditorPlugin.getString("EXECUTE_TABLE_EMPTY_STRING1");
			else if (value.length() == 0) value = TestEditorPlugin.getString("GENERIC_TABLE_EMPTY_STRING");
			return value;
		}
	}
	
	public int getMaxImageWidth(int columnIndex)
	{
		return 20;
	}
	
	public void valueChanged(Object element, int column, String newValue)
	{
		if (element != null)
		{
			if (element instanceof TEMApiCall)
			{
				try
				{	
					TEMData data = (TEMData)((TEMApiCall)element).getDatas().get(column - (showSections ? 2 : 1));
					
					if (data.getIn() != null)
					{
						data.getIn().setVariantValue(test.getDeclareNavigationIndex(usecase), newValue);
						editor.markDirty();
						editor.updateTree((TEMParameterChild)data.getIn().getParameter().getVariants().get(index));						
					}
					else if (data.getOut() != null)
					{
						data.getOut().setVariantValue(test.getDeclareNavigationIndex(usecase), newValue);
						editor.markDirty();
						editor.updateTree((TEMParameterChild)data.getOut().getParameter().getVariants().get(index));
					} 
				}
				catch (TEMInvalidTestException e)
				{
					//TestEditorPlugin.DBG.logVisibleError(e,"Cannot Update TestComponent",false);
					TestEditorPlugin.DBG.logVisibleError(e,TestEditorPlugin.getString("GENERIC_LOG_VISIBLE_ERROR"),false);
					TestEditorPlugin.DBG.error("Cannot Update TestComponent");
					//MessageDialog.openError(getShell(), "Cannot Update TestComponent", e.getMessage());
					MessageDialog.openError(getShell(), TestEditorPlugin.getString("GENERIC_OPEN_ERROR"), e.getMessage());
				}
			}
		}
	}
	
	public void displayParameter()
	{
		if (usecase != null)
		{
			index = test.getDeclareNavigationIndex(usecase);
			
			for (int i=0; i<executeChildren.size(); i++)
			{
				if (executeChildren.get(i) instanceof TEMApiCall)
				{
					Object [] datas = ((TEMApiCall)executeChildren.get(i)).getChildren();
					
					for (int j=0; j<datas.length; j++)
					{
						TEMData data = (TEMData)datas[j];
	
						String text = new String();
						
						boolean refreshCell = false;
						
						if (data.getIn() != null)
						{
							if (data.getIn().hasChildren())
							{
								for (int k=0; k<data.getIn().getStringFragments().size(); k++)
								{
									if (((TEMStringFragment)data.getIn().getStringFragments().get(k)).getParameter() != null)
									{
										text = getVariantLabel(data.getIn());
										refreshCell = true;
										break;
									}
								}
							}
							else
							{
								if (data.getIn().getParameter() != null)
								{
									text = getVariantLabel(data.getIn());
									refreshCell = true;
								}
							}
						}
						
						if (data.getOut() != null)
						{
							if (text.length() > 0) text += "\\";
							
							if (data.getOut().hasChildren())
							{
								for (int k=0; k<data.getOut().getStringFragments().size(); k++)
								{
									if (((TEMStringFragment)data.getOut().getStringFragments().get(k)).getParameter() != null)
									{
										text += getVariantLabel(data.getOut());
										refreshCell = true;
										break;
									}
								}
							}
							else
							{
								if (data.getOut().getParameter() != null)
								{
									text += getVariantLabel(data.getOut());
									refreshCell = true;
								}
							}
						}
						
						if (refreshCell) viewer.getTable().getItems()[i].setText(j + (showSections ? 2 : 1), text);
					}
				}
			}
		}
	}
	
	class LinkCellEditor extends DialogCellEditor implements SelectionListener
	{
		public LinkCellEditor(Composite parent) 
		{
			this(parent, SWT.NONE);
		}
		
		public LinkCellEditor(Composite parent, int style)
		{
			super(parent, style);
		}
		
		protected Control createControl(Composite parent)
		{
			Control control = super.createControl(parent);
			
			try
			{
				// Remove the default selection listener from the button, and add one of our own
				
				Button button = (Button)((Composite)control).getChildren()[1];
				
				Listener [] listeners = button.getListeners(SWT.Selection);
				
				for (int i=0; i<listeners.length; i++)
					button.removeListener(SWT.Selection, listeners[i]);

				button.addSelectionListener(this);
			}
			catch (Exception e){e.printStackTrace();}
						
			return control;
		}
		
		protected Button createButton(Composite parent)
		{
			Button button = super.createButton(parent);
			
			button.setText("");
			button.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_LINK));
			
			return button;
		}

		protected Object openDialogBox(Control cellEditorWindow)
		{
			return null;
		}
		
		public void widgetDefaultSelected(SelectionEvent arg0) 
		{
			widgetSelected(arg0);
		}

		public void widgetSelected(SelectionEvent arg0) 
		{
			editor.setSelection((TEMElement)getValue());
		}
	}
}
