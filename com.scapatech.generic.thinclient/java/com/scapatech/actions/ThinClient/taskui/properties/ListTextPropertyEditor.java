package com.scapatech.actions.ThinClient.taskui.properties;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.StackLayout;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;
import org.eclipse.swt.widgets.ToolBar;
import org.eclipse.swt.widgets.ToolItem;

import com.scapatech.actions.ThinClient.taskui.ThinClientTaskUI;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.models.testcomponent.taskproperties.DataTextProperty;
import com.scapatech.testeditor.widgets.testcomponent.taskproperties.BigTextDialog;
import com.scapatech.testeditor.widgets.testcomponent.taskproperties.fragments.FragmentsDialog;
import com.scapatech.ui.widgets.treeble.InvalidTreeTableValueException;
import com.scapatech.ui.widgets.treeble.TableAdapter;
import com.scapatech.ui.widgets.treeble.TreebleColumn;
import com.scapatech.utils.document.DocumentHelperException;

public class ListTextPropertyEditor extends Composite implements SelectionListener
{
	DataTextProperty property;
	
	ThinClientTaskUI taskUI;
	
	Label titleImageLabel;
	Label titleLabel;
	Text mainText;
	Button checkBox;
	Button editFragmentsButton;
	StackLayout stackLayout;
	Composite stackComposite;
	Composite listEditorComposite;
	ListTable listTable;
	ToolItem addItem, insertItem, upItem, downItem, editItem, removeItem;
	
	String separator;
	
	boolean allowDuplicates;
	 
	public ListTextPropertyEditor(ThinClientTaskUI taskUI, Composite parent, String listSeparator, boolean orderIsSignificant, boolean allowDuplicates)
	{
		super(parent, SWT.NONE);
		
		this.taskUI = taskUI;
		
		this.allowDuplicates = allowDuplicates;
		
		separator = listSeparator;
		
		setLayout(new GridLayout());
		((GridLayout)getLayout()).marginWidth = 0;
		((GridLayout)getLayout()).marginHeight = 0;
		((GridLayout)getLayout()).verticalSpacing = 1;
		
		Composite titleComposite = new Composite(this, SWT.NONE);
		titleComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		titleComposite.setLayout(new GridLayout(3, false));
		((GridLayout)titleComposite.getLayout()).marginWidth = 0;
		((GridLayout)titleComposite.getLayout()).marginHeight = 0;
		
		titleImageLabel = new Label(titleComposite, SWT.NONE);
		titleLabel = new Label(titleComposite, SWT.NONE);
		titleLabel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		editFragmentsButton = new Button(titleComposite, SWT.PUSH);
		editFragmentsButton.setLayoutData(new GridData());
		((GridData)editFragmentsButton.getLayoutData()).heightHint = 16;
		editFragmentsButton.setText("...");
		
		stackLayout = new StackLayout();
		
		stackComposite = new Composite(this, SWT.NONE);
		stackComposite.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_RED));
		stackComposite.setLayout(stackLayout);
		stackComposite.setLayoutData(new GridData(GridData.FILL_BOTH));

		listEditorComposite = new Composite(stackComposite, SWT.NONE);
		listEditorComposite.setLayout(new GridLayout(2, false));
		((GridLayout)listEditorComposite.getLayout()).marginWidth = 0;
		((GridLayout)listEditorComposite.getLayout()).marginHeight = 0;
		
		listTable = new ListTable(listEditorComposite);
		listTable.setLayoutData(new GridData(GridData.FILL_BOTH));
		listTable.getTableViewer().getTable().addSelectionListener(this);

	    ToolBar toolbar = new ToolBar(listEditorComposite, SWT.FLAT | SWT.WRAP | SWT.RIGHT | SWT.VERTICAL);
	    toolbar.setLayoutData(new GridData(GridData.VERTICAL_ALIGN_BEGINNING));
	    toolbar.setBackground(getBackground());
	    
	    addItem = new ToolItem(toolbar, SWT.PUSH);
	    addItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_ADD));
	    addItem.addSelectionListener(this);
	    
	    if (orderIsSignificant)
	    {
		    insertItem = new ToolItem(toolbar, SWT.PUSH);
		    insertItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_INSERT));
		    insertItem.addSelectionListener(this);

		    upItem = new ToolItem(toolbar, SWT.PUSH);
		    upItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_UP));
		    upItem.addSelectionListener(this);
		    
		    downItem = new ToolItem(toolbar, SWT.PUSH);
		    downItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_DOWN));
		    downItem.addSelectionListener(this);
	    }
        
        editItem = new ToolItem(toolbar, SWT.PUSH);
        editItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_EDIT));
        editItem.addSelectionListener(this);

        removeItem = new ToolItem(toolbar, SWT.PUSH);
        removeItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_REMOVE));
        removeItem.addSelectionListener(this);
		
		mainText = new Text(stackComposite, SWT.BORDER|SWT.MULTI|SWT.WRAP|SWT.V_SCROLL);
		
		editFragmentsButton.addSelectionListener(this);
	}
	
	public void setDataTextProperty(DataTextProperty property)
	{
		this.property = property;
		refresh();
	}
	
	public DataTextProperty getDataTextProperty()
	{
		return property;
	}
	
	public void refresh()
	{
		boolean visible = property.getVisible();
		boolean fragmented = property.getTaskProperty().getData().hasChildren();
		boolean readOnly = property.getTaskProperty().isReadOnly();
		
		titleImageLabel.setImage(property.getTaskProperty().getImage());
		titleLabel.setText(getDataTextProperty().getName());
		mainText.setText(getDataTextProperty().getValue());
		
		titleLabel.setEnabled(visible);
		titleImageLabel.setEnabled(visible);
		
		mainText.setEnabled(visible);
		mainText.setEditable(visible && !fragmented && !readOnly);
		
		editFragmentsButton.setEnabled(visible && fragmented && !readOnly);
		editFragmentsButton.setVisible(visible && fragmented);
		
		stackLayout.topControl = fragmented ? mainText : listEditorComposite;
		
		if (stackLayout.topControl == listEditorComposite)
			refreshEditor();
		
		stackComposite.layout();
		
		layout(true);
	}
	
	public void displayParameter()
	{
		try
		{
			if (getDataTextProperty() != null)
				if (getDataTextProperty().getTaskProperty().isGeneralised())
					refresh();
		}
		catch (Throwable t){t.printStackTrace();}
	}
	
	void refreshEditor()
	{
		listTable.getTableViewer().getTable().setBackground(property.getTaskProperty().isReadOnly() ? TestEditorPlugin.SCAPA_DISABLED_BACKGROUND : TestEditorPlugin.SCAPA_ENABLED_BACKGROUND);
		listTable.refresh();
		refreshControlButtons();
	}
	
	void refreshControlButtons()
	{
		boolean readOnly = property.getTaskProperty().isReadOnly();
		
		addItem.setEnabled(!readOnly);
		
		if (insertItem != null)
			insertItem.setEnabled(!readOnly && listTable.getTableViewer().getTable().getSelectionCount() == 1);
		
		if (upItem != null)
			upItem.setEnabled(!readOnly && listTable.getTableViewer().getTable().getSelectionCount() == 1 && listTable.getTableViewer().getTable().getSelectionIndex() > 0);

		if (downItem != null)
			downItem.setEnabled(!readOnly && listTable.getTableViewer().getTable().getSelectionCount() == 1 && listTable.getTableViewer().getTable().getSelectionIndex() < (listTable.getTableViewer().getTable().getItemCount() - 1));
		
		removeItem.setEnabled(!readOnly && listTable.getTableViewer().getTable().getSelectionCount() > 0);
		editItem.setEnabled(!readOnly && listTable.getTableViewer().getTable().getSelectionCount() == 1);
	}
	
	public void widgetDefaultSelected(SelectionEvent arg0) 
	{
		widgetSelected(arg0);
	}

	public void widgetSelected(SelectionEvent arg0) 
	{
		Object source = arg0.getSource();
		
		if (source == editFragmentsButton)
			editFragmented();
		else if (source == addItem)
			addNew();
		else if (source == insertItem)
			insertNew();
		else if (source == editItem)
			editSelected();
		else if (source == removeItem)
			removeSelected();
		else if (source == upItem)
			moveSelectedUp();
		else if (source == downItem)
			moveSelectedDown();
		else if (source == listTable.getTableViewer().getTable())
			refreshControlButtons();
	}
	
	void editFragmented()
	{
		DataTextProperty clone = getDataTextProperty().clone();
		
		FragmentsDialog dialog = new FragmentsDialog(getShell(), clone);
		dialog.open();
		
		if (dialog.getReturnCode() == FragmentsDialog.OK)
		{
			try
			{
				getDataTextProperty().getTaskProperty().getData().setDomElement(clone.getTaskProperty().getData().getDomElement());
				
				refresh();
				
				if (taskUI != null)
					taskUI.configureDeclareNavigator();
			}
			catch (DocumentHelperException e){e.printStackTrace();}
			catch (TEMInvalidTestException e){e.printStackTrace();}
		}			
	}
	
	protected void itemCountChanged(int oldCount, int newCount)
	{
		// Default behaviour - do nothing. Can be overridden by sub-classes.
	}
	
	public int getItemCount()
	{
		return listTable.getTableViewer().getTable().getItemCount();
		
	}
	
	void addNew()
	{
		String title = getDataTextProperty().getName() + " - Add New";
		BigTextDialog dialog = new BigTextDialog(getShell(), title, "");
		dialog.setFreeText(false);
		
		dialog.open();
		
		if (dialog.getReturnCode() == BigTextDialog.OK)
		{
			String result = dialog.getResult().trim();
			
			if (result.length() == 0)
				MessageDialog.openError(getShell(), title, "Empty string is not a valid value!");
			else
			{
				boolean alreadyExists = false;
				
				String currentValue = getDataTextProperty().getValue();
				
				if (!allowDuplicates)
				{
					if (currentValue.contains(separator))
					{
						String [] elements = currentValue.split(separator);
					
						for (int i=0; i<elements.length && !alreadyExists; i++)
							if (dialog.getResult().equals(elements[i]))
								alreadyExists = true;
					}
					else
						alreadyExists = dialog.getResult().equals(currentValue);
				}
				
				if (alreadyExists)
					MessageDialog.openError(getShell(), title, "Duplicate Value!\n\n\"" + dialog.getResult() + "\"\nalready exists in the list");
				else
				{
					int oldCount = getItemCount();
					
					getDataTextProperty().setValue(getDataTextProperty().getValue() + (currentValue.length() > 0 ? separator:"") + dialog.getResult());
					
					refreshEditor();
					
					itemCountChanged(oldCount, getItemCount());
				}
			}
		}
	}
	
	void insertNew()
	{
		int selectedIndex = listTable.getTableViewer().getTable().getSelectionIndex();
		
		if (selectedIndex >= 0)
		{
			String title = getDataTextProperty().getName() + " - Insert New";
			BigTextDialog dialog = new BigTextDialog(getShell(), title, "");
			dialog.setFreeText(false);
	
			dialog.open();
			
			if (dialog.getReturnCode() == BigTextDialog.OK)
			{
				String result = dialog.getResult().trim();
				
				if (result.length() == 0)
					MessageDialog.openError(getShell(), title, "Empty string is not a valid value!");
				else
				{
					boolean alreadyExists = false;
					
					String currentValue = getDataTextProperty().getValue();
					String [] elements = currentValue.split(separator);
					
					if (!allowDuplicates)
					{
						if (currentValue.contains(separator))
						{
							for (int i=0; i<elements.length && !alreadyExists; i++)
								if (result.equals(elements[i]))
									alreadyExists = true;
						}
						else
							alreadyExists = result.equals(currentValue);
					}
					
					if (alreadyExists)
						MessageDialog.openError(getShell(), title, "Duplicate Value!\n\n\"" + result + "\"\nalready exists in the list");
					else
					{
						int oldCount = getItemCount();
						
						StringBuffer buffy = new StringBuffer();
						
						for (int i=0; i<elements.length; i++)
						{
							if (i == selectedIndex)
								buffy.append((buffy.length() > 0 ? separator:"") + result);
							
							buffy.append((buffy.length() > 0 ? separator:"") + elements[i]);
						}
					
						getDataTextProperty().setValue(buffy.toString());
					
						refreshEditor();
						
						itemCountChanged(oldCount, getItemCount());
					}
				}
			}
		}
	}
	
	void editSelected()
	{
		int selectedIndex = listTable.getTableViewer().getTable().getSelectionIndex();
		
		if (selectedIndex >= 0)
		{
			String title = getDataTextProperty().getName() + " - Edit";
			
			String [] elements = getDataTextProperty().getValue().split(separator);
			
			BigTextDialog dialog = new BigTextDialog(getShell(), title, elements[selectedIndex]);
			
			dialog.open();
			
			if (dialog.getReturnCode() == BigTextDialog.OK)
			{
				setValue(dialog.getResult().trim(), selectedIndex);
				refreshEditor();
			}
		}
	}
	
	void removeSelected()
	{
		int [] selectedIndices = listTable.getTableViewer().getTable().getSelectionIndices();
		
		if (selectedIndices.length > 0)
		{
			int oldCount = getItemCount();
			int selectedIndex = 0;
			
			String [] elements = getDataTextProperty().getValue().split(separator);
			
			for (int i=0; i<selectedIndices.length; i++)
			{
				elements[selectedIndices[i]] = "";
				
				if (i==0 || selectedIndices[i] < selectedIndex)
					selectedIndex = selectedIndices[i];
			}
	
			StringBuffer buffy = new StringBuffer();
			
			for (int i=0; i<elements.length; i++)
				if (elements[i].length() > 0)
					buffy.append((buffy.length() > 0 ? separator:"") + elements[i]);
			
			getDataTextProperty().setValue(buffy.toString());
			
			refreshEditor();
			
			elements = getDataTextProperty().getValue().split(separator);
			if (elements.length > 0)
			{
				while (selectedIndex > elements.length - 1)
					selectedIndex--;
				
				listTable.getTableViewer().getTable().setSelection(selectedIndex);
				
				refreshControlButtons();
			}
			
			itemCountChanged(oldCount, getItemCount());
		}
	}
	
	void setValue(String value, int index)
	{
		String title = getDataTextProperty().getName() + " - Edit";
		
		if (value.length() == 0)
			MessageDialog.openError(getShell(), title, "Empty string is not a valid value!");
		else
		{
			String [] elements = getDataTextProperty().getValue().split(separator);
			
			if (!value.equals(elements[index]))
			{
				boolean alreadyExists = false;
				
				if (!allowDuplicates)
					for (int i=0; i<elements.length && !alreadyExists; i++)
						if (i != index && value.equals(elements[i]))
							alreadyExists = true;
				
				if (alreadyExists)
					MessageDialog.openError(getShell(), title, "Duplicate Value!\n\n\"" + value + "\"\nalready exists in the list");
				else
				{
					StringBuffer buffy = new StringBuffer();
				
					for (int i=0; i<elements.length; i++)
					{
						if (i == index)
							buffy.append((buffy.length() > 0 ? separator:"") + value);
						else
							buffy.append((buffy.length() > 0 ? separator:"") + elements[i]);
					}
				
					getDataTextProperty().setValue(buffy.toString());
				}
			}
		}
		
	}
	
	void moveSelectedUp()
	{
		int selectedIndex = listTable.getTableViewer().getTable().getSelectionIndex();
		
		if (selectedIndex > 0)
		{
			String [] elements = getDataTextProperty().getValue().split(separator);
			
			String origVal = elements[selectedIndex - 1];
			String newVal = elements[selectedIndex];
			
			setValue(newVal, selectedIndex - 1);
			setValue(origVal, selectedIndex);
			
			refreshEditor();
		}
	}
	
	void moveSelectedDown()
	{
		int selectedIndex = listTable.getTableViewer().getTable().getSelectionIndex();
		
		if (selectedIndex < (listTable.getTableViewer().getTable().getItemCount() - 1))
		{
			String [] elements = getDataTextProperty().getValue().split(separator);
			
			String origVal = elements[selectedIndex + 1];
			String newVal = elements[selectedIndex];
			
			setValue(newVal, selectedIndex + 1);
			setValue(origVal, selectedIndex);
			
			refreshEditor();
		}
	}

	class LittleButton extends Button
	{
		public LittleButton(Composite parent)
		{
			super(parent, SWT.PUSH);
		}
		
		public Point computeSize(int wHint, int hHint)
		{
			return super.computeSize(wHint, 20);
		}
	}
	
	class ListTable extends TableAdapter
	{
		TreebleColumn [] columns;
		
		public ListTable(Composite parent)
		{
			super(parent);
			
			getTableViewer().getTable().setHeaderVisible(false);
			getTableViewer().getTable().setLinesVisible(false);
		}

		public TreebleColumn[] getColumns()
		{
			return columns == null ? (columns = new TreebleColumn[]{new TreebleColumn("File", TreebleColumn.EXPAND_AUTO, true)}) : columns;
		}
		
		/*
		 * Switch off cell editing for now. It seems to upset the buttons behaviour
		 *
		public int getColumnType(Object object, int column)
		{
			return TEXT;
		}
		*/
		
		public boolean canModify(Object object, String propertyName)
		{
			return property.getTaskProperty().isReadOnly() ? false : super.canModify(object, propertyName);
		}

		public Object[] getElements(Object inputObject) 
		{
			if (getDataTextProperty() != null)
			{
				String s = getDataTextProperty().getValue();
				
				if (s != null && s.length() > 0)
				{
					return getDataTextProperty().getValue().split(separator);
				}
			}

			return new String[0];
		}
		
		public String getStringValue(Object element, int column)
		{
			return (String)element;
		}
		
		public void setStringValue(Object element, int column, String newValue) throws InvalidTreeTableValueException		
		{
			int selectionIndex = getTableViewer().getTable().getSelectionIndex();
			
			if (selectionIndex >= 0)
				setValue(newValue, selectionIndex);
		}
	}
}
