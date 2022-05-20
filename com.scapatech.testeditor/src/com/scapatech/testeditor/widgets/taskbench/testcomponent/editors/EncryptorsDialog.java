package com.scapatech.testeditor.widgets.taskbench.testcomponent.editors;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.ISelectionChangedListener;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.FileDialog;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;
import org.eclipse.swt.widgets.ToolBar;
import org.eclipse.swt.widgets.ToolItem;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.widgets.dialogs.PersistedBoundsDialog;
import com.scapatech.ui.widgets.dialogs.PwdDialog;
import com.scapatech.ui.widgets.treeble.TableAdapter;
import com.scapatech.ui.widgets.treeble.TreebleColumn;
import com.scapatech.utils.ScapaBoost;
import com.scapatech.utils.ScapaBoostException;
import com.scapatech.utils.Utilities;

public class EncryptorsDialog extends PersistedBoundsDialog implements SelectionListener, ISelectionChangedListener
{
	static final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");
	static final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy");
	
	static final String ADD_KEY_TOOLTIP 	= "Create a new Encryption Key and add it to the Controller's collection.";
	static final String EDIT_KEY_TOOLTIP 	= "Edit the currently selected Encryption Key's description.";
	static final String REMOVE_KEY_TOOLTIP 	= "Delete the currently selected Encryption Key(s) from the Controller's collection.";
	static final String IMPORT_KEY_TOOLTIP	= "Import an Encryption Key from file and add it to the Controller's collection.";
	static final String EXPORT_KEY_TOOLTIP	= "Export the currently selected Encryption Key to file.";

	ScapaJapiController cntrlr;
	KeysTable keysTable;
	ToolItem addKeyItem, editKeyItem, importKeyItem, exportKeyItem, removeKeyItem;
	Text selectedText;
	
	String initSel = null;
	String selected = null;
	
	boolean selectMode = false;
	
	public EncryptorsDialog(Shell shell, ScapaJapiController cntrlr, String selectedKey, boolean selectMode)
	{
		super(shell);
		this.cntrlr = cntrlr; 
		this.initSel = selectedKey;		
		this.selectMode = selectMode;
	}
	
	public Control createDialogArea(Composite parent)
	{
		if (selectMode)
			getShell().setText(TestEditorPlugin.getString("SELECT") + " " + TestEditorPlugin.getString("ENCRYPTION_KEY"));
		else
			getShell().setText(TestEditorPlugin.getString("MANAGE") + " " + TestEditorPlugin.getString("ENCRYPTION_KEYS"));
		
		Composite composite = (Composite)super.createDialogArea(parent);
		composite.setLayout(new GridLayout(2, false));
		
		Label label = new Label(composite, SWT.NONE);
		label.setText("Controller's Encryption Keys");
		label.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		((GridData)label.getLayoutData()).horizontalSpan = 2;
		
		keysTable = new KeysTable(composite);
		keysTable.setLayoutData(new GridData(GridData.FILL_BOTH));
		((GridData)keysTable.getLayoutData()).widthHint = 690;
		((GridData)keysTable.getLayoutData()).heightHint = 270;
		
		keysTable.getViewer().addSelectionChangedListener(this);
		
	    ToolBar toolbar = new ToolBar(composite, SWT.FLAT | SWT.WRAP | SWT.RIGHT | SWT.VERTICAL);
	    toolbar.setLayoutData(new GridData(GridData.VERTICAL_ALIGN_BEGINNING));
	    toolbar.setBackground(composite.getBackground());

	    addKeyItem = new ToolItem(toolbar, SWT.PUSH);
	    addKeyItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_ADD));
	    addKeyItem.addSelectionListener(this);
	    addKeyItem.setToolTipText(ADD_KEY_TOOLTIP);
        
	    editKeyItem = new ToolItem(toolbar, SWT.PUSH);
	    editKeyItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_EDIT));
	    editKeyItem.addSelectionListener(this);
	    editKeyItem.setToolTipText(EDIT_KEY_TOOLTIP);

	    importKeyItem = new ToolItem(toolbar, SWT.PUSH);
	    importKeyItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_IMPORT));
	    importKeyItem.addSelectionListener(this);
	    importKeyItem.setToolTipText(IMPORT_KEY_TOOLTIP);

	    exportKeyItem = new ToolItem(toolbar, SWT.PUSH);
	    exportKeyItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_EXPORT));
	    exportKeyItem.addSelectionListener(this);
	    exportKeyItem.setToolTipText(EXPORT_KEY_TOOLTIP);

	    removeKeyItem = new ToolItem(toolbar, SWT.PUSH);
	    removeKeyItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_REMOVE));
	    removeKeyItem.addSelectionListener(this);
	    removeKeyItem.setToolTipText(REMOVE_KEY_TOOLTIP);

		selectedText = new Text(composite, SWT.READ_ONLY);
		selectedText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		return composite;
	}
	
	protected void createButtonsForButtonBar(Composite parent)
	{
		if (selectMode)
			super.createButtonsForButtonBar(parent);
		else
			createButton(parent, IDialogConstants.CANCEL_ID, "Done", true);

		keysTable.refresh();
		keysTable.select(Utilities.isBlank(initSel) ? "<none>" : initSel);
		keySelected();
	}
	
	public void widgetDefaultSelected(SelectionEvent e){widgetSelected(e);}
	public void widgetSelected(SelectionEvent e)
	{
		if (e.getSource() == addKeyItem)
			addKey();
		else if (e.getSource() == editKeyItem)
			editKey();
		else if (e.getSource() == importKeyItem)
			importKey();
		else if (e.getSource() == exportKeyItem)
			exportKey();
		else if (e.getSource() == removeKeyItem)
			removeKey();
	}
	
	public void selectionChanged(SelectionChangedEvent event)
	{
		if (event.getSource() == keysTable.getViewer())
			keySelected();
	}

	private void keySelected()
	{
		Object tmp = keysTable.getSelectedObject();

		selected = tmp != null ? (String)tmp : null;
		
		boolean selectionAvailable = selected != null;
		boolean noneSelected = selectionAvailable && selected.equals("");

		selectedText.setText(noneSelected || !selectionAvailable ? "" : getKeyId(selected));
		if (getButton(IDialogConstants.OK_ID) != null)
			getButton(IDialogConstants.OK_ID).setEnabled(selectionAvailable);
		editKeyItem.setEnabled(selectionAvailable && !noneSelected);
		exportKeyItem.setEnabled(selectionAvailable && !noneSelected);
		removeKeyItem.setEnabled(selectionAvailable && !noneSelected);
	}
	
	private void addKey()
	{
		if (cntrlr != null)
		{
			String title = "Create Encryption Key";
			try
			{
				InputDialog dialog = new InputDialog(getShell(), title, ScapaUIPlugin.getString("Description"), "", null);
				dialog.open();
				
				if (dialog.getReturnCode() == InputDialog.OK)
				{
					cntrlr.createKey(dialog.getValue());
				
					keysTable.refresh();
					keysTable.getTableViewer().getTable().select(keysTable.getTableViewer().getTable().getItemCount() - 1);
					keySelected();
				}
			}
			catch (ScapaJapiException e)
			{
				MessageDialog.openError(getShell(), title + " Failed", e.getMessage());
			}
		}
	}
	
	private void editKey()
	{
		if (cntrlr != null && !Utilities.isBlank(selected))
		{
			String title = "Edit Encryption Key";
			try
			{
				InputDialog dialog = new InputDialog(getShell(), title, ScapaUIPlugin.getString("Description"), getKeyDesc(selected), null);
				dialog.open();
				
				if (dialog.getReturnCode() == InputDialog.OK)
				{
					int selectionIndex = keysTable.getTableViewer().getTable().getSelectionIndex();
					
					cntrlr.setKeyDescription(getKeyId(selected), dialog.getValue());
				
					keysTable.refresh();
					keysTable.getTableViewer().getTable().select(selectionIndex);
					keySelected();
				}
			}
			catch (ScapaJapiException e)
			{
				MessageDialog.openError(getShell(), title + " Failed", e.getMessage());
			}
		}
	}
	
	private void importKey()
	{
		if (cntrlr != null)
		{
			String title = "Import Encryption Key";
			
			FileDialog fileDialog = new FileDialog(getShell(), SWT.OPEN);
			fileDialog.setText(title);
			fileDialog.setFilterExtensions(new String [] {"*.key"});

			String file = fileDialog.open();
			
			if (file != null)
			{
				String info = "Please enter the password for this encryption key file;\nthe one created when it was exported from it's Scapa Controller.";
				PwdDialog pwdDialog = new PwdDialog(getShell(), title, info, "Key-File Password", false);
				pwdDialog.open();
	
				if (pwdDialog.getReturnCode() == InputDialog.OK)
				{
					InputDialog descDialog = new InputDialog(getShell(), title, ScapaUIPlugin.getString("Key Description"), "", null);
					descDialog.open();
					
					if (descDialog.getReturnCode() == InputDialog.OK)
					{
						try
						{
							cntrlr.importKey(Utilities.readFile(new File(file)).toString(), descDialog.getValue(), pwdDialog.getPwd());
							
							keysTable.refresh();
							keysTable.getTableViewer().getTable().select(keysTable.getTableViewer().getTable().getItemCount() - 1);
							keySelected();
						}
						catch (Exception ex)
						{
							MessageDialog.openError(getShell(), title, "Key import failed.\n\n" + ex.getMessage());
						}
					}
				}
			}
		}
	}

	private void exportKey()
	{
		if (cntrlr != null && !Utilities.isBlank(selected))
		{
			String title = "Export Encryption Key";
			
			String info = "Create a secure password to encrypt the exported key.\nThe password will be specific to the exported key file,\nand will be required to import it into another Scapa Controller.";
			
			PwdDialog pwdDialog = new PwdDialog(getShell(), title, info, "Key-File Password", true);
			pwdDialog.open();

			if (pwdDialog.getReturnCode() == InputDialog.OK)
			{
				FileDialog fileDialog = new FileDialog(getShell(), SWT.SAVE);
				fileDialog.setText(title);
				fileDialog.setFilterExtensions(new String [] {"*.key"});

				String file = fileDialog.open();
				
				if (file != null)
				{
					if (!(new File(file).exists()) || MessageDialog.openConfirm(getShell(), title, "File: '" + file + "' already exists.\n\nOverwrite existing file?"))
						try
						{
							Utilities.stringToFile(file, cntrlr.exportKey(getKeyId(selected), pwdDialog.getPwd()));
							
							MessageDialog.openInformation(getShell(), title, "Encryption Key successfully exported to file\n'" + file + "'");
						}
						catch (Throwable t)
						{
							MessageDialog.openError(getShell(), title, "Key export failed.\n\n" + t.getMessage());
						}
				}
			}
		}
	}

	private void removeKey()
	{
		if (cntrlr != null && !Utilities.isBlank(selected))
		{
			String title = "Delete Encryption Key";
			try
			{
				if (MessageDialog.openConfirm(getShell(), title, "Are you sure you want to delete the selected Encryption Key"))
				{
					int selectedIndex = keysTable.getTableViewer().getTable().getSelectionIndex();
					
					cntrlr.deleteKey(getKeyId(selected));
					
					keysTable.refresh();
					
					int maxIndex = keysTable.getTableViewer().getTable().getItemCount() - 1;
					
					if (maxIndex >= 0)
					{
						selectedIndex = selectedIndex > maxIndex ? maxIndex : selectedIndex;
						
						keysTable.getTableViewer().getTable().select(selectedIndex);
						keySelected();
					}
				}
			}
			catch (ScapaJapiException e)
			{
				MessageDialog.openError(getShell(), title + " Failed", e.getMessage());
			}
		}
	}
	
	class KeysTable extends TableAdapter
	{
		static final int ID_COLUMN = 0;
		static final int CREATED_COLUMN = 1;
		static final int DESCRIPTION_COLUMN = 2;
		
		String [] keys;

		public KeysTable(Composite parent)
		{
			super(parent);
		}

		public TreebleColumn[] getColumns()
		{
			return new TreebleColumn []{
			    	new TreebleColumn(TestEditorPlugin.getString("KEY_ID"), TreebleColumn.EXPAND_NONE, true),
			    	new TreebleColumn(TestEditorPlugin.getString("CREATED"), TreebleColumn.EXPAND_NONE, true),
			    	new TreebleColumn(TestEditorPlugin.getString("DESCRIPTION"), TreebleColumn.EXPAND_AUTO, false)
			    };
		}

		public Object[] getElements(Object inputObject)
		{
			if (cntrlr != null)
			{
				try
				{
					String [] actualKeys = cntrlr.getKeys();
					
					if (selectMode)
					{
						keys = new String[actualKeys.length + 1];
						
						keys[0] = new String();
						for (int i=1; i<keys.length; i++)
							keys[i] = actualKeys[i-1];
					}
					else
						keys = actualKeys;
					
					return keys;
				}
				catch (ScapaJapiException e)
				{
					e.printStackTrace();
				}
			}
			return new Object[0];
		}
		
		public String getStringValue(Object element, int column)
		{
			switch (column)
			{
				case ID_COLUMN:
					return getKeyId((String)element);
				case CREATED_COLUMN:
					return getKeyCreated((String)element);
				case DESCRIPTION_COLUMN:
					return getKeyDesc((String)element);
				default:
					return element.toString();
			}
		}
		
		public boolean canModify(Object element, String property)
		{
			return Utilities.isBlank((String)element) ? false : super.canModify(element, property);
		}
		
		public void setStringValue(Object element, int columnIndex, String newValue)
		{
			if (columnIndex == DESCRIPTION_COLUMN)
			{
				try
				{
					if (cntrlr != null)
					{
						cntrlr.setKeyDescription(getKeyId((String)element), newValue);
						refresh();
					}
				}
				catch (Exception e)
				{
					MessageDialog.openError(getShell(), "Edit Encryption Key Failed", e.getMessage());
				}
			}
		}

		public Image getColumnImage(Object element, int column)
		{
			return column == ID_COLUMN ? TestEditorPlugin.img.getImage(TestEditorImageManager.IMG_KEY) : null;
		}
		
		public int getColumnType(Object object, int column)
		{
			return column == DESCRIPTION_COLUMN ? TEXT : LABEL;
		}
		
		public void select(String key)
		{
			if (!Utilities.isBlank(key))
			{
				boolean selected = false;
			
				for (int i=0; i<keys.length && !selected; i++)
					if (selected = key.equalsIgnoreCase(getKeyId(keys[i])))
						getTableViewer().getTable().select(i);
			}
		}
	}
	
	static String getKeyId(String s)
	{
		return Utilities.isBlank(s) ? "<none>" : s.split(":")[0];
	}
	
	static String getKeyDesc(String s)
	{
		try
		{
			return Utilities.isBlank(s) ? "" : new String(ScapaBoost.base64Decode(s.split(":")[1]));
		}
		catch (ScapaBoostException e)
		{
			return "";
		}
	}
	
	static String getKeyCreated(String s)
	{
		try
		{
			return Utilities.isBlank(s) ? "" : formatTime(Long.parseLong(s.split(":")[2]));
		}
		catch (NumberFormatException e)
		{
			return "";
		}
	}
	
	static String getKeyUTCOffset(String s)
	{
		return Utilities.isBlank(s) ? "" : s.split(":")[3];
	}

	static String formatTime(long t)
	{
		Date startTimeDate = new Date(t);
		
		String result = timeFormat.format(startTimeDate);
		
        Calendar startTimeCal = Calendar.getInstance();
        startTimeCal.setTime(startTimeDate);
        
        Calendar nowCal = Calendar.getInstance();
        nowCal.setTime(new Date(System.currentTimeMillis()));
        
        if (startTimeCal.get(Calendar.DAY_OF_YEAR) != nowCal.get(Calendar.DAY_OF_YEAR) || startTimeCal.get(Calendar.YEAR) != nowCal.get(Calendar.YEAR) || startTimeCal.get(Calendar.ERA) != nowCal.get(Calendar.ERA))
        	result += ", " + dateFormat.format(startTimeDate);
        else
        	result += ", Today";
        
        return result;
	}
	
	public String getSelectedKey()
	{
		return selected == null ? null : (selected.equals("") ? selected : getKeyId(selected));
	}
}
