package com.scapatech.ui.widgets.table;

import java.io.FileWriter;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.ModifyEvent;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.FileDialog;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;

public class ExportToCSVAction extends Action
{
	static char separator = ',';
	
	LegacyTableAdapter tableAdapter;
		
	public ExportToCSVAction(LegacyTableAdapter adapter)
	{
		super("Export table contents to CSV file...");
		tableAdapter = adapter;
	}
	
	public void run()
	{
		ExportDialog exportDialog = new ExportDialog();
		exportDialog.open();
		
		if (exportDialog.getReturnCode() == ExportDialog.OK)
		{
			String separator = exportDialog.getSeparator();
			
			FileDialog fileDialog = new FileDialog(tableAdapter.getShell(), SWT.SAVE);
			fileDialog.setText("Save Table Contents to CSV");
			fileDialog.setFilterExtensions(new String [] {"*.csv"});

			String file = fileDialog.open();
			
			if ( file != null )
			{
				FileWriter writer = null;
				
				try
				{
					writer = new FileWriter(file);

					int index=0;
					Object element = tableAdapter.getViewer().getElementAt(index);
					while (element != null)
					{
						writer.write(index == 0 ? "" : "\n");
						
						for (int i=0; i<tableAdapter.getViewer().getTable().getColumnCount(); i++)
						{
							writer.write((i== 0 ? "" : separator) + tableAdapter.getColumnText(element, i));
						}
						element = tableAdapter.getViewer().getElementAt(index++);
					}

					writer.close();
				}
				catch (Exception e)
				{
					try
					{
						writer.close();
					}
					catch (Exception x) {}
					
					MessageDialog.openError(tableAdapter.getShell(), "Export to CSV Failed", e.getMessage());
				}
			}
		}
	}
	
	class ExportDialog extends Dialog implements SelectionListener, ModifyListener
	{
		public static final int TAB_SEPARATOR		= 0;
		public static final int SPACE_SEPARATOR		= 1;
		public static final int COMMA_SEPARATOR		= 2;
		public static final int COLON_SEPARATOR		= 3;
		public static final int SEMICOLON_SEPARATOR	= 4;
		public static final int AND_SEPARATOR		= 5;
		public static final int BAR_SEPARATOR		= 6;
		public static final int CUSTOM_SEPARATOR	= 7;

		public static final char DEFAULT_CUSTOM_SEPARATOR = '-';

		/*
		 * NOTE - in the separatorValues array, the last character should 
		 * be the default, custom separator value, and MUST NOT match any of the others.
		 */
		char [] separatorValues = new char[]{'\t', ' ', ',', ':', ';', '&', '|', DEFAULT_CUSTOM_SEPARATOR};
		
		String [] separatorDescriptions = new String[]{"TAB", "SPACE", "COMMA", "COLON", "SEMI_COLON", "AMPERSAND", "BAR", "Custom..."};
		
		char defaultSeparator = separatorValues[COMMA_SEPARATOR];
		
		Combo separatorCombo;
		Text separatorText;

		public ExportDialog()
		{
			super(tableAdapter.getShell());
		}
		
		public Control createDialogArea(Composite parent)
		{
			getShell().setText("Select Delimiter");
			Composite separatorComposite = new Composite(parent, SWT.NONE);
			separatorComposite.setBackground(parent.getBackground());
			separatorComposite.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_END));
			separatorComposite.setLayout(new GridLayout(3, false));		
			
				Label separatorLabel = new Label(separatorComposite, SWT.NONE);
				separatorLabel.setBackground(parent.getBackground());
				separatorLabel.setText("Field Delimiter Character");
				
				separatorCombo = new Combo(separatorComposite, SWT.NONE);
				separatorCombo.setItems(separatorDescriptions);
				separatorCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
				
				separatorCombo.addSelectionListener(this);
				
				separatorText = new Text(separatorComposite, SWT.BORDER);
				separatorText.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_BEGINNING));
				((GridData)separatorText.getLayoutData()).widthHint = 10;
				separatorText.addModifyListener(this);
				
				displaySeparator();
			
			return separatorComposite;
		}
		
		public void widgetDefaultSelected(SelectionEvent e)
		{
			widgetSelected(e);
		}
		
		public void widgetSelected(SelectionEvent e)
		{		
			Object source = e.getSource();
			if (source == separatorCombo)
			{
				char oldSeparator = separator;
				separator = separatorValues[separatorCombo.getSelectionIndex()];
				displaySeparator();
			}
		}

		public void modifyText(ModifyEvent e) 
		{
			Object source = e.getSource();
			if (source == separatorText)
			{
				try
				{
					char oldSeparator = separator;
					separator = separatorText.getText().toCharArray()[0];
				}
				catch (Exception x){}
				displaySeparator();
			}		
		}
		
		private void displaySeparator()
		{
			if (!(separatorCombo == null || separatorCombo.isDisposed()))
			{
				int separatorIndex = CUSTOM_SEPARATOR;

				for (int i=0; i<separatorValues.length; i++)
				{
					if (separator == separatorValues[i])
					{
						separatorIndex = i;
						break;
					}
				}
				
				if (separatorIndex == CUSTOM_SEPARATOR)
				{
					storeCustomSeparator();
				}

				if (separatorCombo.getSelectionIndex() != separatorIndex)
					 separatorCombo.select(separatorIndex);
				
				updateSeparatorText();
			}
		}

		private void updateSeparatorText()
		{
			if (!(separatorText == null || separatorText.isDisposed()))
			{		
				if (!Character.toString(separator).equals(separatorText.getText()))
				{
					separatorText.setText(Character.toString(separator));
				}

				separatorText.setEnabled(true);
				for (int i=0; i<separatorValues.length-1; i++)
				{
					if (separator == separatorValues[i])
					{
						separatorText.setEnabled(false);	
					}
					
				}
				if (separatorText.isEnabled())
				{
					separatorText.setFocus();
					separatorText.selectAll();
				}
			}
		}

		private void storeCustomSeparator()
		{
			for (int i=0; i<separatorValues.length; i++)
			{
				if (separator == separatorValues[i])
					return;
			}
			separatorValues[CUSTOM_SEPARATOR] = separator;
		}
		
		public String getSeparator()
		{
			return Character.toString(separator);
		}
	}
}