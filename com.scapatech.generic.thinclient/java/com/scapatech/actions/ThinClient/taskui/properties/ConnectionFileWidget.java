package com.scapatech.actions.ThinClient.taskui.properties;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.FileDialog;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;

public class ConnectionFileWidget extends Composite
{
	Button	connectionFileCheckBox;
	Text 	connectionFileText;
	Button	connectionFileButton; 
	Button	connectionFileContentButton;
	
	ConnectionFileWidgetSelectionListener selectionListener = new ConnectionFileWidgetSelectionListener();
	
	public ConnectionFileWidget(Composite parent)
	{
		super(parent, SWT.NONE);
		
		setLayout(new GridLayout());

		//connectionFileCheckBox = new Button(this, SWT.CHECK);
		//connectionFileCheckBox.setText("Use Connection File (matching manual settings will be overidden)");
		//connectionFileCheckBox.addSelectionListener(selectionListener);
		//connectionFileCheckBox.setToolTipText(USINGCONNECTIONFILE_TOOLTIP );

		connectionFileText = new Text(this, SWT.H_SCROLL | SWT.V_SCROLL | SWT.BORDER | SWT.MULTI);
		connectionFileText.setLayoutData(new GridData(GridData.FILL_BOTH));
		//connectionFileText.setToolTipText(CONNECTIONFILE_TOOLTIP);

		Composite controlComposite = new Composite(this, SWT.NONE);
		controlComposite.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_END));
		controlComposite.setLayout(new GridLayout(2, false));
		((GridLayout)controlComposite.getLayout()).marginHeight = 0;
		((GridLayout)controlComposite.getLayout()).marginWidth = 0;

		Label importLabel = new Label(controlComposite, SWT.NONE);
		importLabel.setText("Set Connection File as :");
		
		Composite buttonsComposite = new Composite(controlComposite, SWT.NONE);
		buttonsComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		buttonsComposite.setLayout(new GridLayout(2, true));
		((GridLayout)buttonsComposite.getLayout()).marginHeight = 0;
		((GridLayout)buttonsComposite.getLayout()).marginWidth = 0;

		connectionFileContentButton = new Button(buttonsComposite, SWT.PUSH);
		connectionFileContentButton.setText("File Content");
		//connectionFileContentButton.setToolTipText(CONNECTIONFILE_TOOLTIP);
		connectionFileContentButton.addSelectionListener(selectionListener);
		connectionFileContentButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		connectionFileButton = new Button(buttonsComposite, SWT.PUSH);
		connectionFileButton.setText("File Reference");
		//connectionFileButton.setToolTipText(CONNECTIONFILE_TOOLTIP);
		connectionFileButton.addSelectionListener(selectionListener);
		connectionFileButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
	}
	
	public String getText()
	{
		return connectionFileText.getText();
	}
	
	public void setText(String text)
	{
		connectionFileText.setText(text);
	}
	
	class ConnectionFileWidgetSelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			Object source = e.getSource();
			
			if (source == connectionFileCheckBox)
			{
				//setConnectionFileCheckBoxDependencies();
			}
			else if (source == connectionFileButton)
			{
				getConnectionFile(false);
			}
			else if (source == connectionFileContentButton)
			{
				getConnectionFile(true);
			}
		}
	}
	
	private void getConnectionFile(boolean content)
	{
		FileDialog fileDialog = new FileDialog(getShell(), SWT.OPEN);
		fileDialog.setText("Select Connection File");
		
		String[] extString = new String[5];
		extString[0] = "*.ini";
		extString[1] = "*.ica";
		extString[2] = "*.rdp";
		extString[3] = "*.ptrv";
		extString[4] = "*.*";
		
		fileDialog.setFilterExtensions(extString);
		//fileDialog.setFilterPath(Utilities.stdPath(userFilesDir));
			
		String fileName = fileDialog.open();

		if ( fileName != null )
		{
			if (content)
			{
				try
				{
					File source = new File(fileName);
					FileInputStream fin = new FileInputStream(source);
					ByteArrayOutputStream bout = new ByteArrayOutputStream();
					
					int n = fin.read();
					while (n != -1)
					{
					    bout.write(n);
					    n = fin.read();
					}
					
					byte [] result = bout.toByteArray();
					
					String resultString;
					
					// Deal with files in unicode format (RDP)
					if(fileName.endsWith(".rdp"))
					    resultString = new String(result, "Unicode");
					else
					    resultString = new String(result, "ASCII");
				
					// Push content to apporopriate text field
					setText(resultString);
				}
				catch (Exception e) 
				{
					MessageDialog.openError(getShell(), "Open File Error", "Could not read file : \n\"" + fileName + "\"\n\n" + e.getClass().getName() + "\n" + e.getMessage());
				}
			}
			else
				setText(fileName);
		}
	}
}
