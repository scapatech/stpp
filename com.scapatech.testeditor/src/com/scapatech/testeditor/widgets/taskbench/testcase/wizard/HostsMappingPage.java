package com.scapatech.testeditor.widgets.taskbench.testcase.wizard;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;

import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.TableViewer;
import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Group;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.TableColumn;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHost;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHosts;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMMachineHost;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.ui.widgets.table.ExportToCSVAction;
import com.scapatech.ui.widgets.table.LegacyTableAdapter;

public class HostsMappingPage extends WizardPage
{
	VariantsTable variantsTable;
	Combo hostColumnCombo, portColumnCombo, protocolCombo;
	Button portColumnButton, appendButton, replaceButton;
	Label variantsLabel;
	
	public HostsMappingPage(String pageName)
	{
		super(pageName);
		
		TestEditorPlugin.DBG.info("Hosts Mapping Page constructor");
		
		setTitle(TestEditorPlugin.getString("HOSTS_MAPPING_PAGE_TITLE"));
		setDescription(TestEditorPlugin.getString("HOSTS_MAPPING_PAGE_DESCRIPTION"));
	}
	
	public boolean updateTestCase()
	{
		return variantsTable.updateTestCase();
	}
	
	/**
	 * @see org.eclipse.jface.dialogs.IDialogPage#createControl(org.eclipse.swt.widgets.Composite)
	 */
	public void createControl(Composite parent)
	{
		TestEditorPlugin.DBG.info("Variants Mapping Page create control");		
		
		HMPSelectionListener selectionListener = new HMPSelectionListener();
		
		Composite composite = new Composite(parent, SWT.NONE);
		composite.setLayout(new GridLayout());
		
		Composite mappingComposite = new Composite(composite, SWT.NONE);
		mappingComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		mappingComposite.setBackground(parent.getBackground());
		mappingComposite.setLayout(new GridLayout());
		
		Composite hostColumnComposite = new Composite(mappingComposite, SWT.NONE);
		hostColumnComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		hostColumnComposite.setLayout(new GridLayout(2, false));
		
		Label hostColumnLabel = new Label(hostColumnComposite, SWT.NONE);
		hostColumnLabel.setText(TestEditorPlugin.getString("HOSTS_MAPPING_PAGE_HOST_COLUMN_COMBO"));
		
		hostColumnCombo = new Combo(hostColumnComposite, SWT.READ_ONLY);
		hostColumnCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		Composite portColumnComposite = new Composite(mappingComposite, SWT.NONE);
		portColumnComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		portColumnComposite.setLayout(new GridLayout(3, false));
		
		portColumnButton = new Button(portColumnComposite, SWT.CHECK);
		portColumnButton.setText(TestEditorPlugin.getString("HOSTS_MAPPING_PAGE_PORT_COLUMN_COMBO"));
		
		portColumnCombo = new Combo(portColumnComposite, SWT.READ_ONLY);
		portColumnCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		portColumnButton.addSelectionListener(selectionListener);
		
		Composite protocolComposite = new Composite(mappingComposite, SWT.NONE);
		protocolComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		protocolComposite.setLayout(new GridLayout(2, false));
		
		Label protocolLabel = new Label(protocolComposite, SWT.NONE);
		protocolLabel.setText(TestEditorPlugin.getString("HOSTS_MAPPING_PAGE_PROTOCOL_COMBO"));
		
		protocolCombo = new Combo(protocolComposite, SWT.DROP_DOWN | SWT.READ_ONLY | SWT.BORDER);
		protocolCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));		
		protocolCombo.setItems(TEMHost.protocolDescriptions);
		protocolCombo.select(0);

		Group modeGroup = new Group(mappingComposite, SWT.NONE);
		modeGroup.setLayout(new FillLayout(SWT.VERTICAL));
		((FillLayout)modeGroup.getLayout()).marginHeight = 5;
		((FillLayout)modeGroup.getLayout()).marginWidth = 5;
		((FillLayout)modeGroup.getLayout()).spacing = 5;
		modeGroup.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		modeGroup.setText(TestEditorPlugin.getString("HOSTS_MAPPING_PAGE_MODE_GROUP"));
		
		appendButton = new Button(modeGroup, SWT.RADIO);
		appendButton.setText(TestEditorPlugin.getString("HOSTS_MAPPING_PAGE_APPEND_MODE"));
		appendButton.setSelection(true);
		
		replaceButton = new Button(modeGroup, SWT.RADIO);
		replaceButton.setText(TestEditorPlugin.getString("HOSTS_MAPPING_PAGE_REPLACE_MODE"));

		Composite variantsComposite = new Composite(composite, SWT.NONE);
		variantsComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
		variantsComposite.setBackground(parent.getBackground());
		variantsComposite.setLayout(new GridLayout());

		variantsLabel = new Label(variantsComposite, SWT.NONE);
		variantsLabel.setBackground(parent.getBackground());
		variantsLabel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		variantsLabel.setText(TestEditorPlugin.getString("VARIANTS_MAPPING_PAGE_VARIANTS_TEXT"));
		
		variantsTable = new VariantsTable(variantsComposite);
		variantsTable.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		setControl(composite);		
	}
	
	public void displayVariantsFile() throws FileNotFoundException, IOException
	{
		String file = ((ImportHostsWizard)getWizard()).getFileSelectionPage().getFile();
		char separator = ((ImportHostsWizard)getWizard()).getFileSelectionPage().getSeparatorCharacter();
		boolean contiguous = ((ImportHostsWizard)getWizard()).getFileSelectionPage().isContiguousSeparator();
		boolean headers = ((ImportHostsWizard)getWizard()).getFileSelectionPage().isFirstRowHeaders();
		
		variantsLabel.setText(file);
		((Composite)variantsLabel.getParent()).layout(true);
		
		variantsTable.setFile(file, separator, contiguous, headers);
		variantsTable.expandColumns();
		
		int selectedHostColumn = hostColumnCombo.getSelectionIndex();
		int selectedPortColumn = portColumnCombo.getSelectionIndex();
		
		if (selectedHostColumn == -1)
			selectedHostColumn = 0;
		
		if (selectedPortColumn == -1)
			selectedPortColumn = 0;

		hostColumnCombo.setItems(variantsTable.getColumnNames());
		portColumnCombo.setItems(variantsTable.getColumnNames());
		
		while (selectedHostColumn >= hostColumnCombo.getItemCount())
			selectedHostColumn--;

		while (selectedPortColumn >= portColumnCombo.getItemCount())
			selectedPortColumn--;
		
		if (selectedHostColumn >= 0)
		{
			hostColumnCombo.select(selectedHostColumn);
			portColumnCombo.select(selectedPortColumn);
		}
		
		enablePortControls();
	}
	
	class VariantsTable extends LegacyTableAdapter
	{
		ArrayList rows = new ArrayList();
		
		public VariantsTable(Composite parent)
		{
			super(parent);
			
			enablePopupMenu();
		}
		
		public void fillContributionManager(IContributionManager manager)
		{
			manager.add(new ExportToCSVAction(this));
		}
		
		public boolean updateTestCase()
		{
			TEMHosts hosts = ((ImportHostsWizard)getWizard()).getHosts();
			
			if (replaceButton.getSelection())
				hosts.clear();
			
			int added = 0;
			int rejected = 0;
			
			StringBuffer rejectedHosts = new StringBuffer();
			
			int column = hostColumnCombo.getSelectionIndex();
			
			try
			{
				for (int i=0; i<rows.size(); i++)
				{
					String hostNameCell = (String)((ArrayList)rows.get(i)).get(column);
					
					if (hostNameCell != null)
					{
						if (hostNameCell.length() != 0)
						{
							String hostName = TEMHost.getHostFromValue(hostNameCell);
							
							int portNumber = TEMHost.DEFAULT_PORT;
							
							if (portColumnButton.getSelection())
							{
								int portColumn = portColumnCombo.getSelectionIndex();
								
								String portNumberCell = (String)((ArrayList)rows.get(i)).get(portColumn);
								
								try
								{
									portNumber = Integer.parseInt(portNumberCell);
								}
								catch (Exception e) {}
							}
							else
							{
								portNumber = TEMHost.getPortFromValue(hostNameCell);
							}
			
							if (!hosts.isHostNameUsed(hostName, portNumber, null))
							{
								hosts.addHost(new TEMMachineHost(hosts, hostName, protocolCombo.getSelectionIndex(), portNumber));
								added++;
							}
							else
							{
								rejectedHosts.append((rejectedHosts.length() == 0 ? "" : "\n") + hostName + ":" + portNumber);
								rejected++;
							}
						}
					}
				}
				
				if (rejected > 0)
				{
					if (added == 0)
					{
						MessageDialog.openInformation(getShell(), TestEditorPlugin.getString("HOSTS_MAPPING_PAGE_ERROR_TITLE"), TestEditorPlugin.getString("HOSTS_MAPPING_PAGE_ALL_REJECTED_MSG"));
					}
					else
					{
						if (rejected <= 10)
						{
							MessageDialog.openInformation(getShell(), TestEditorPlugin.getString("HOSTS_MAPPING_PAGE_ERROR_TITLE"), TestEditorPlugin.getString("HOSTS_MAPPING_PAGE_DISPLAY_REJECTED_MSG", new String[]{("" + rejected), rejectedHosts.toString()}));
						}
						else
						{
							MessageDialog.openInformation(getShell(), TestEditorPlugin.getString("HOSTS_MAPPING_PAGE_ERROR_TITLE"), TestEditorPlugin.getString("HOSTS_MAPPING_PAGE_SOME_REJECTED_MSG", new String[]{"" + rejected}));
						}
					}
				}
			}
			catch (TEMInvalidTestException e)
			{
				MessageDialog.openInformation(getShell(), TestEditorPlugin.getString("HOSTS_MAPPING_PAGE_ERROR_TITLE"), TestEditorPlugin.getString("HOSTS_MAPPING_PAGE_UNEXPECTED_ERROR_MSG", new String[]{e.getMessage()}));
			}
			
			return added > 0;
		}
		
		public void setFile(String file, char separator, boolean contiguous, boolean headers) throws FileNotFoundException, IOException
		{
			rows = new ArrayList();
			int columnCount = 0;

			BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file)));
			
			char charBuffer;
			StringBuffer stringBuffer = new StringBuffer();
			
			String line = reader.readLine();
			
			while (line != null) 
			{
				ArrayList row = new ArrayList();
				
				for (int i=0; i<line.length(); i++) 
				{
					charBuffer = line.charAt(i);
					
					if (charBuffer == separator)
					{
						if (contiguous)
						{
							try
							{
								while(line.charAt(i+1) == separator) i++;
							}
							catch(StringIndexOutOfBoundsException e){};
						}
						row.add(stringBuffer.toString());
						stringBuffer = new StringBuffer();
					}
					else
					{
						stringBuffer.append(charBuffer); 	
					}
				}
				
				row.add(stringBuffer.toString());
				stringBuffer = new StringBuffer();
				
				rows.add(row);
				
				if (row.size() > columnCount) columnCount = row.size();
				
				line = reader.readLine();
			}
			
			if (rows.size() == 0)
			{
				TestEditorPlugin.DBG.warning("Could not find any variants in the file");
				//throw new IOException("Could not find any variants in the file");
				throw new IOException(TestEditorPlugin.getString("VARIANTS_MAPPING_PAGE_EXCEPTION_CANT_FIND_VAR"));
			}
			
			// pad out data
			for (int i=0; i<rows.size(); i++)
			{
				ArrayList row = (ArrayList)rows.get(i);
				
				for (int j=row.size(); j<columnCount; j++)
				{
					row.add("");
				}
			}
			
			TableColumn [] columns = ((TableViewer)viewer).getTable().getColumns(); 
			for (int i=0; i<columns.length; i++)
			{
				((TableViewer)viewer).getTable().getColumns()[0].dispose();
			}

			ArrayList titles = null;
			if (headers)
			{
				titles = (ArrayList)rows.get(0);
				rows.remove(0);
			}
			
			String [] names = new String[columnCount];
			int [] types = new int[columnCount];

			for (int i=0; i<columnCount; i++)
			{
				if (headers && i < titles.size())
				{
					names[i] = (String)titles.get(i);
				}
				else
				{
					names[i] = TestEditorPlugin.getString(TestEditorPlugin.getString("VARIANTS_MAPPING_PAGE_COLUMN"))+" " + (i+1);
				}
				types[i] = TEXT;
			}
			setColumnNames(names);			
			setColumnTypes(types);
			
			for (int i=0; i<columnCount; i++)
			{
				columnExpands[i] = true;
				autoSizeOnContents[i] = false;
			}

			configure();
		}
		
		public Object [] getElements(Object element)
		{
			return rows.toArray();
		}
		
		public String getColumnText(Object element, int columnIndex)
		{
			if (element instanceof ArrayList)
			{
				try
				{
					return (String)((ArrayList)element).get(columnIndex);
				}
				catch (IndexOutOfBoundsException e)
				{
					TestEditorPlugin.DBG.warning("Column index in Variants Mapping Page is out of bounds");
				}
			}
			return "";
		}
		
		public boolean canModify(Object element, String property) 
		{
			return (getColumn(property) < ((ArrayList)element).size());
		}
		
		public void valueChanged(Object element, int column, String newValue)
		{
			try
			{
				((ArrayList)element).set(column, newValue);
				viewer.refresh(element);
			}
			catch (Exception e)
			{
				TestEditorPlugin.DBG.error("Variants Table valueChanged(" + element + ", " + column + ", " + newValue + ") caught " + e);
			}
		}
	}
	
	class HMPSelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			Object src = e.getSource();
			
			if (src == portColumnButton)
			{
				enablePortControls();
			}
		}
	}
	
	void enablePortControls()
	{
		portColumnCombo.setEnabled(portColumnButton.getSelection());
		
		if (portColumnButton.getSelection())
		{
			portColumnCombo.setItems(hostColumnCombo.getItems());
			
			if (portColumnCombo.getItemCount() > 0)
			{
				portColumnCombo.select(0);
			}
		}
		else
		{
			portColumnCombo.removeAll();
		}
	}
}

