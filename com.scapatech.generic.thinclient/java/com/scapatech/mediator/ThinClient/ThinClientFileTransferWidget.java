package com.scapatech.mediator.ThinClient;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.io.StringWriter;
import java.util.ArrayList;

import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.dialogs.IInputValidator;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.ISelectionChangedListener;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.jface.viewers.TextCellEditor;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.FocusAdapter;
import org.eclipse.swt.events.FocusEvent;
import org.eclipse.swt.events.ModifyEvent;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.VerifyEvent;
import org.eclipse.swt.events.VerifyListener;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.FileDialog;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.TabFolder;
import org.eclipse.swt.widgets.TabItem;
import org.eclipse.swt.widgets.Text;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.ui.widgets.table.ExportToCSVAction;
import com.scapatech.ui.widgets.table.LegacyTableAdapter;
import com.scapatech.utils.ScapaProcess;
import com.scapatech.utils.ScapaProcessException;
import com.scapatech.utils.Utilities;

public class ThinClientFileTransferWidget extends Composite
{
	TransferFileManager manager;
	RequiredFilesLock requiredFilesLock;

	Button addMachineButton, removeMachineButton, verifyMachineButton;
	MachinesTable machinesTable;
	
	Button sdmSpecifyButton, manualSpecifyButton, removeFileButton;
	FilesTable filesTable;
	
	Button pullButton, pushButton;
	
	Button connectionFileCheckBox;
	Text connectionFileText;
	Button connectionFileButton;
	Button connectionContentButton;
	Combo protocolCombo;
	Text serverInstallationText;
	Text usernameText;
	Text passwordText;
	Text domainText;
	Button extraKeystrokesCheckBox;
	Text extraKeystrokesText;
	Text keystrokesDelayText;
	
/* Manual Client
	Button manualClientCheckBox;
	Text manualClientText;
	Button manualClientButton;
*/
	ThinClientFileTransferDialogSelectionListener selectionListener = new ThinClientFileTransferDialogSelectionListener();
	ThinClientFileTransferDialogModifyListener keyListener = new ThinClientFileTransferDialogModifyListener();
	ThinClientFileTransferDialogNumericVerifyListener numericVerifyListener = new ThinClientFileTransferDialogNumericVerifyListener();
	
	public static final String [] protocols = new String[]{"ICA", "RDP"};
	
	public ThinClientFileTransferWidget(Composite parent, TransferFileManager manager, RequiredFilesLock requiredFilesLock)
	{
		super(parent, SWT.NONE);
		
		this.manager = manager;
		this.requiredFilesLock = requiredFilesLock;
	
		setLayout(new GridLayout());
		
		// Main Tab Folder
		TabFolder mainTabFolder = new TabFolder(this, SWT.TOP);
		mainTabFolder.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		addConnectionTab(mainTabFolder, TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_TAB_CONECT"));
		addFilesTab(mainTabFolder, TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_TAB_FILE"));
		
		Composite pullPushButtonsComposite = new Composite(this, SWT.NONE);
		//pullPushButtonsComposite.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_DARK_YELLOW));
		pullPushButtonsComposite.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_END));
		pullPushButtonsComposite.setLayout(new GridLayout(2, true));
		((GridLayout)pullPushButtonsComposite.getLayout()).marginHeight = 0;
		((GridLayout)pullPushButtonsComposite.getLayout()).marginWidth = 0;
		
		//Composite separator = new Composite(fileButtonsComposite, SWT.NONE);
		//separator.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_DARK_GRAY));
		//separator.setLayoutData(new GridData(GridData.FILL_BOTH));

		pullButton = new Button(pullPushButtonsComposite, SWT.PUSH);
		pullButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		pullButton.setText(TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_BUT_PUL_FIL"));
		pullButton.addSelectionListener(selectionListener);
		
		pushButton = new Button(pullPushButtonsComposite, SWT.PUSH);
		pushButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		pushButton.setText(TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_BUT_PUSH_FIL"));
		pushButton.addSelectionListener(selectionListener);
		
	}
		
	void addConnectionTab(TabFolder folder, String title)
	{
		Composite connectionComposite = new Composite(folder, SWT.NONE);
		//connectionComposite.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_WHITE));
		connectionComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
		connectionComposite.setLayout(new GridLayout());
		
		TabItem connectionTabItem = new TabItem(folder, SWT.NONE);
		connectionTabItem.setText(title);
		connectionTabItem.setControl(connectionComposite);
		
		// TabFolder
		TabFolder connectionTabFolder = new TabFolder(connectionComposite, SWT.TOP);
		connectionTabFolder.setLayoutData(new GridData(GridData.FILL_BOTH));

		// Connection Properties Composite
		Composite connectionComposite1 = new Composite(connectionTabFolder, SWT.NONE);
		//connectionComposite.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_CYAN));
		connectionComposite1.setLayout(new GridLayout());
		
		TabItem sutConnectionItem1 = new TabItem(connectionTabFolder, SWT.NONE);
		sutConnectionItem1.setText("Manual Settings");
		sutConnectionItem1.setControl(connectionComposite1);

		/*
		// Connection file
		ThreePanelTitleComposite connectionFileComposite = new ThreePanelTitleComposite(connectionComposite, TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_USE_CONEC_FIL"));
		connectionFileCheckBox = new Button(connectionFileComposite.getComposite(ThreePanelTitleComposite.LEFT), SWT.CHECK);
		//connectionFileCheckBox.addSelectionListener(mySelectionListener);
		connectionFileCheckBox.setToolTipText(ThinClientTaskProcessorDialog.USINGCONNECTIONFILE_TOOLTIP );
		connectionFileCheckBox.setSelection(manager.isUsingParametersFile());
		connectionFileCheckBox.addSelectionListener(selectionListener);
		
		connectionFileText = new Text(connectionFileComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.BORDER);
		connectionFileText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		connectionFileText.setToolTipText(ThinClientTaskProcessorDialog.CONNECTIONFILE_TOOLTIP);
		connectionFileText.setText(manager.getParametersFile());
		connectionFileText.addKeyListener(keyListener);
		connectionFileText.setEditable(manager.isUsingParametersFile());
		connectionFileText.setEnabled(manager.isUsingParametersFile());
		
		connectionFileButton = new Button(connectionFileComposite.getComposite(ThreePanelTitleComposite.RIGHT), SWT.PUSH);
		connectionFileButton.setText("...");
		connectionFileButton.setToolTipText(ThinClientTaskProcessorDialog.SELECTCONNECTIONFILE_TOOLTIP);
		connectionFileButton.addSelectionListener(selectionListener);
		connectionFileButton.setEnabled(manager.isUsingParametersFile());
		*/
		
		Composite connectToContainer = new Composite(connectionComposite1, SWT.NONE);
		//Group connectToContainer = new Group(connectionComposite, SWT.NONE);
		//connectToContainer.setText("Connect To");
		//connectToContainer.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_YELLOW));
		connectToContainer.setLayoutData(new GridData(GridData.FILL_BOTH));
		connectToContainer.setLayout(new GridLayout(2, false));
		//((GridLayout)connectToContainer.getLayout()).marginHeight = 0;
		//((GridLayout)connectToContainer.getLayout()).marginWidth = 0;
		
		machinesTable = new MachinesTable(connectToContainer);
		machinesTable.setLayoutData(new GridData(GridData.FILL_BOTH));
		machinesTable.getViewer().addSelectionChangedListener(new ThinClientFileTransferDialogSelectionChangedListener());
		machinesTable.getViewer().getControl().addFocusListener(new MachinesTableFocusListener());
		//if (manager.getMachines().size() > 0) machinesTable.getViewer().setSelection(new StructuredSelection(manager.getMachines().get(0)));
		Composite machineButtonsComposite = new Composite(connectToContainer, SWT.NONE);
		//machineButtonsComposite.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_DARK_YELLOW));
		machineButtonsComposite.setLayoutData(new GridData(GridData.VERTICAL_ALIGN_BEGINNING));
		machineButtonsComposite.setLayout(new GridLayout());
		((GridLayout)machineButtonsComposite.getLayout()).marginHeight = 0;
		((GridLayout)machineButtonsComposite.getLayout()).marginWidth = 0;
		
		addMachineButton = new Button(machineButtonsComposite, SWT.PUSH);
		addMachineButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		addMachineButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_ADD));
		addMachineButton.addSelectionListener(selectionListener);
		
		removeMachineButton = new Button(machineButtonsComposite, SWT.PUSH);
		removeMachineButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		removeMachineButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_REMOVE));
		removeMachineButton.addSelectionListener(selectionListener);
		removeMachineButton.setEnabled(false);

		// Protocol
		ThreePanelTitleComposite protocolComposite = new ThreePanelTitleComposite(connectionComposite1, TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_PROTOCOL"));
		protocolCombo = new Combo(protocolComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.DROP_DOWN | SWT.READ_ONLY | SWT.BORDER);
		protocolCombo.setItems(protocols);
		protocolCombo.setToolTipText(ThinClientTaskProcessorDialog.PROTOCOL_TOOLTIP);
		protocolCombo.select(protocolCombo.indexOf(manager.getProtocol()));
		protocolCombo.addSelectionListener(selectionListener);
		
		// Server Installation Directory
		ThreePanelTitleComposite serverInstallationComposite = new ThreePanelTitleComposite(connectionComposite1, TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_SCAPA_INS_LOC"));
		serverInstallationText = new Text(serverInstallationComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.BORDER);
		serverInstallationText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		serverInstallationText.setToolTipText(ThinClientTaskProcessorDialog.SCAPAINSTALL_TOOLTIP);
		serverInstallationText.setText(manager.getServerInstallation());
		serverInstallationText.addModifyListener(keyListener);
		
		// Username
		ThreePanelTitleComposite usernameComposite = new ThreePanelTitleComposite(connectionComposite1, TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_USERNAME"));
		usernameText = new Text(usernameComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.BORDER);
		usernameText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		usernameText.setToolTipText(ThinClientTaskProcessorDialog.USERNAME_TOOLTIP);
		usernameText.setText(manager.getUsername());
		usernameText.addModifyListener(keyListener);
		
		// Password
		ThreePanelTitleComposite passwordComposite = new ThreePanelTitleComposite(connectionComposite1, TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_PASS"));
		passwordText = new Text(passwordComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.BORDER);
		passwordText.setEchoChar('*');
		passwordText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		passwordText.setToolTipText(ThinClientTaskProcessorDialog.PASSWORD_TOOLTIP);
		passwordText.setText(manager.getPassword());
		passwordText.addModifyListener(keyListener);
		
		// Domain
		ThreePanelTitleComposite domainComposite = new ThreePanelTitleComposite(connectionComposite1, TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_DOMAIN"));
		domainText = new Text(domainComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.BORDER);
		domainText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		domainText.setToolTipText(ThinClientTaskProcessorDialog.DOMAIN_TOOLTIP);
		domainText.setText(manager.getDomain());
		domainText.addModifyListener(keyListener);

		// Extra Keystrokes
		ThreePanelTitleComposite extraKeystrokesComposite = new ThreePanelTitleComposite(connectionComposite1, TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_XTRA_KEYS"));
		extraKeystrokesCheckBox = new Button(extraKeystrokesComposite.getComposite(ThreePanelTitleComposite.LEFT), SWT.CHECK);
		//extraKeystrokesCheckBox.addSelectionListener(mySelectionListener);
		extraKeystrokesCheckBox.setToolTipText(ThinClientTaskProcessorDialog.USINGEXTRAKEYSTROKES_TOOLTIP );
		extraKeystrokesCheckBox.setSelection(manager.isUsingExtraKeystrokes());
		extraKeystrokesCheckBox.addSelectionListener(selectionListener);
		
		extraKeystrokesText = new Text(extraKeystrokesComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.BORDER);
		extraKeystrokesText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		extraKeystrokesText.setToolTipText(ThinClientTaskProcessorDialog.EXTRAKEYSTROKES_TOOLTIP );
		extraKeystrokesText.setText(manager.getExtraKeystrokes());
		extraKeystrokesText.addModifyListener(keyListener);
		extraKeystrokesText.setEditable(manager.isUsingExtraKeystrokes());
		extraKeystrokesText.setEnabled(manager.isUsingExtraKeystrokes());

		// Keystrokes Delay
		ThreePanelTitleComposite keystrokesDelayComposite = new ThreePanelTitleComposite(connectionComposite1, TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_XTRA_KEYS_DEL"));
		keystrokesDelayText = new Text(keystrokesDelayComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.BORDER);
		keystrokesDelayText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		keystrokesDelayText.setToolTipText(ThinClientTaskProcessorDialog.KEYSTROKESDELAY_TOOLTIP);
		keystrokesDelayText.setText(manager.getKeystrokesDelay());
		keystrokesDelayText.addVerifyListener(numericVerifyListener);
		keystrokesDelayText.addModifyListener(keyListener);
		keystrokesDelayText.setEditable(manager.isUsingExtraKeystrokes());
		keystrokesDelayText.setEnabled(manager.isUsingExtraKeystrokes());

		/* Manual Client * /
		ThreePanelTitleComposite manualClientComposite = new ThreePanelTitleComposite(connectionComposite1, "Use Manual Client :");
		manualClientCheckBox = new Button(manualClientComposite.getComposite(ThreePanelTitleComposite.LEFT), SWT.CHECK);
		manualClientCheckBox.setToolTipText(ThinClientTaskProcessorDialog.MANUALCLIENT_TOOLTIP );
		manualClientCheckBox.addSelectionListener(selectionListener);
		
		manualClientText = new Text(manualClientComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.BORDER);
		manualClientText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		manualClientText.setToolTipText(ThinClientTaskProcessorDialog.MANUALCLIENT_TOOLTIP );
		manualClientText.setText(manager.getManualClient());
		manualClientText.addModifyListener(keyListener);

		manualClientButton = new Button(manualClientComposite.getComposite(ThreePanelTitleComposite.RIGHT), SWT.PUSH);
		manualClientButton.setToolTipText(ThinClientTaskProcessorDialog.MANUALCLIENT_TOOLTIP );
		manualClientButton.setText("...");
		manualClientButton.addSelectionListener(selectionListener);
*/	
		addConnectionFileTab(connectionTabFolder, "Connection File");
		
		// Test Connection Button
		verifyMachineButton = new Button(connectionComposite, SWT.PUSH);
		verifyMachineButton.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_END));
		verifyMachineButton.setText(TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_TXT_TEST_CON"));
		verifyMachineButton.addSelectionListener(selectionListener);
		verifyMachineButton.setEnabled(false);
/* Manual Client		
		setManualClientCheckBoxDependencies(manualClientCheckBox.getSelection());
*/
	}
	
	void addConnectionFileTab(TabFolder folder, String title)
	{
	    // TestComponent/Script Properties Composite		
		Composite composite = new Composite(folder, SWT.NONE);
		composite.setLayout(new GridLayout());
		
		TabItem propertiesItem = new TabItem(folder, SWT.NONE);
		propertiesItem.setText(title);
		propertiesItem.setControl(composite);
		
		// Connections File
		Composite connectionFileComposite = new Composite(composite, SWT.NONE);
		connectionFileComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
		connectionFileComposite.setLayout(new GridLayout(1, false));

		System.out.println("File Transfer isUsingParametersFile = " + manager.isUsingParametersFile());
		
		connectionFileCheckBox = new Button(connectionFileComposite, SWT.CHECK);
		connectionFileCheckBox.setText("Use Connection File (matching manual settings will be overidden)");
		connectionFileCheckBox.setSelection(manager.isUsingParametersFile());
		connectionFileCheckBox.addSelectionListener(selectionListener);
		connectionFileCheckBox.setToolTipText(ThinClientTaskProcessorDialog.USINGCONNECTIONFILE_TOOLTIP );

		connectionFileText = new Text(connectionFileComposite, SWT.H_SCROLL | SWT.V_SCROLL | SWT.BORDER | SWT.MULTI);
		connectionFileText.setText(manager.getParametersFile());
		connectionFileText.setToolTipText(ThinClientTaskProcessorDialog.CONNECTIONFILE_TOOLTIP);
		connectionFileText.setLayoutData(new GridData(GridData.FILL_BOTH));
		connectionFileText.addModifyListener(keyListener);
		connectionFileText.setEditable(manager.isUsingParametersFile());
		connectionFileText.setEnabled(manager.isUsingParametersFile());
		
		Composite controlComposite = new Composite(composite, SWT.NONE);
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

		connectionContentButton = new Button(buttonsComposite, SWT.PUSH);
		connectionContentButton.setText("File Content");
		connectionContentButton.setToolTipText(ThinClientTaskProcessorDialog.SELECTCONNECTIONFILE_TOOLTIP);
		connectionContentButton.addSelectionListener(selectionListener);
		connectionContentButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		connectionContentButton.setEnabled(manager.isUsingParametersFile());

		connectionFileButton = new Button(buttonsComposite, SWT.PUSH);
		connectionFileButton.setText("File Reference");
		connectionFileButton.setToolTipText(ThinClientTaskProcessorDialog.SELECTCONNECTIONFILE_TOOLTIP);
		connectionFileButton.addSelectionListener(selectionListener);
		connectionFileButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		connectionFileButton.setEnabled(manager.isUsingParametersFile());
	}
	
	void addFilesTab(TabFolder folder, String title)
	{
		Composite filesComposite = new Composite(folder, SWT.NONE);
		//filesGroup.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_GREEN));
		filesComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
		filesComposite.setLayout(new GridLayout(2, false));
		
		TabItem filesTabItem = new TabItem(folder, SWT.NONE);
		filesTabItem.setText(title);
		filesTabItem.setControl(filesComposite);

		filesTable = new FilesTable(filesComposite);
		filesTable.setLayoutData(new GridData(GridData.FILL_BOTH));
		filesTable.getViewer().addSelectionChangedListener(new ThinClientFileTransferDialogSelectionChangedListener());
		filesTable.getViewer().getControl().addFocusListener(new FilesTableFocusListener());

		
		//Composite fileControlComposite = new Composite(filesGroup, SWT.NONE);
		//fileControlComposite.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_DARK_CYAN));
		//fileControlComposite.setLayoutData(new GridData(GridData.FILL_VERTICAL));
		//fileControlComposite.setLayout(new GridLayout());
		
		Composite fileButtonsComposite = new Composite(filesComposite, SWT.NONE);
		//fileButtonsComposite.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_MAGENTA));
		fileButtonsComposite.setLayoutData(new GridData(GridData.FILL_VERTICAL));
		fileButtonsComposite.setLayout(new GridLayout());
		((GridLayout)fileButtonsComposite.getLayout()).marginHeight = 0;
		((GridLayout)fileButtonsComposite.getLayout()).marginWidth = 0;
		
		sdmSpecifyButton = new Button(fileButtonsComposite, SWT.PUSH);
		sdmSpecifyButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		//sdmSpecifyButton.setText("Specify Files on SDM");
		sdmSpecifyButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_REMOTE_BROWSE));
		sdmSpecifyButton.addSelectionListener(selectionListener);
		
		manualSpecifyButton = new Button(fileButtonsComposite, SWT.PUSH);
		manualSpecifyButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		//manualSpecifyButton.setText("Specify Files Manually");
		manualSpecifyButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_ADD));
		manualSpecifyButton.addSelectionListener(selectionListener);
		
		removeFileButton = new Button(fileButtonsComposite, SWT.PUSH);
		removeFileButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		//removeFileButton.setText("Remove Selected File");
		removeFileButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_REMOVE));
		removeFileButton.addSelectionListener(selectionListener);
		removeFileButton.setEnabled(false);
	}
	
	public TransferFileManager getTransferFileManager()
	{
		return manager;
	}

	private void setConnectionArgs(String[] args)
	{
		String runApp = "applications\\com.scapatech.generic.thinclient\\ThinRunner.exe";
		args[ThinClientTaskProcessorDialog.INTERFACE] =  "\"" + Utilities.stdPath(runApp) + "\"";	

	   	if (connectionFileCheckBox.getSelection())
	   		args [ThinClientTaskProcessorDialog.CLIENT_OBJECT] = connectionFileText.getText().trim();
		else
			args[ThinClientTaskProcessorDialog.CLIENT_OBJECT] = "";
	   	
		args[ThinClientTaskProcessorDialog.PROTOCOL] = protocolCombo.getItem(protocolCombo.getSelectionIndex());		
		args[ThinClientTaskProcessorDialog.USERNAME] = usernameText.getText().trim();
		args[ThinClientTaskProcessorDialog.PASSWORD] = passwordText.getText().trim();
		args[ThinClientTaskProcessorDialog.ADDRESS] = "";
		args[ThinClientTaskProcessorDialog.CONNECTION_TYPE] = "0";  
		args[ThinClientTaskProcessorDialog.DOMAIN] = domainText.getText().trim();
		
		if (extraKeystrokesCheckBox.getSelection())
	   		args [ThinClientTaskProcessorDialog.KEYSTROKES] = extraKeystrokesText.getText().trim();
	   	else
	   		args [ThinClientTaskProcessorDialog.KEYSTROKES] = "";
		
   		args [ThinClientTaskProcessorDialog.KEY_DELAY] = keystrokesDelayText.getText().trim();
		args[ThinClientTaskProcessorDialog.H_RES] = "640";
		args[ThinClientTaskProcessorDialog.V_RES] = "480";
		args[ThinClientTaskProcessorDialog.SERVER_INSTALL] = serverInstallationText.getText().trim();
				
		args[ThinClientTaskProcessorDialog.INITIAL_PROG] = "";
		args[ThinClientTaskProcessorDialog.DELAY] = "500";
		/* manualClient
		if (manualClientCheckBox.getSelection())
		    args[ThinClientTaskProcessorDialog.MANUAL_CLIENT] = manualClientText.getText().trim();
		*/
	}
	
	private void verifyConnection() 
	{		
		String[] args = new String[ThinClientTaskProcessorDialog.STARTUP_ARGS_COUNT];
		for (int i=0; i<args.length;i++) 
			args[i] = "_";
		
		//set the common arguments, and set underscore for blank strings (java to C probs with blank strings)
		setConnectionArgs(args);
		args[ThinClientTaskProcessorDialog.DELAY] = "5000";//allows time for desktop to start before quit
		args[ThinClientTaskProcessorDialog.FUNCTION] = "verify"; //allows time for desktop to start before quit
		
		for (int i=0; i<args.length;i++)
		{
			if (args[i].compareTo("") == 0)
				args[i] = "_";
			
			System.out.println("args["+i+"]= "+args[i]); 
		}

		ISelection selection = machinesTable.getViewer().getSelection();
		if (selection.isEmpty())
		{
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_ERR_CANT_VER"), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_ERR_CANT_VER1"));
			return;
		}
		/* manualClient * /
		if(manualClientCheckBox.getSelection())
		{
		    //TODO use manual client
		}
		else*/
		{
			if (selection instanceof IStructuredSelection)
			{
				Object obj = ((IStructuredSelection)selection).getFirstElement();
			
				if (obj != null && obj instanceof TransferMachine)
				{
					args [ThinClientTaskProcessorDialog.ADDRESS] = machinesTable.getColumnText(obj, MachinesTable.NAME_COLUMN);			
					System.out.println("Server= "+args[ThinClientTaskProcessorDialog.ADDRESS]); 
					
				   	ScapaProcess wrapperProcess = new ScapaProcess(args); 	    
				    try 
					{			
				    	wrapperProcess.run(ScapaProcess.SYNC_MODE_EXIT);			
				    	int i = wrapperProcess.getReturnCode();			
				    	if (i!=0)
				    	{
							//MessageDialog.openInformation(getShell(), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_INF_TEST_CON"), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_INF_TEST_CON1"));
							return;
				    	}
					} 
				    catch (ScapaProcessException e) 
					{	
				    	//debug msg (error msg produced by wrapper)
						//MessageDialog.openInformation(getShell(), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_INF_TEST_CON"), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_INF_TEST_CON1")+" "+e);
						return;
					}	    
				    
			    	((TransferMachine)obj).verified = true;
					machinesTable.getViewer().refresh(true);

					MessageDialog.openInformation(getShell(), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_INF_TEST_CON"), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_INF_CON_SUCCE"));
				}
			}
		}
	}
	
	private void specifyFilesOnSDM() 
	{
		String[] args = new String[ThinClientTaskProcessorDialog.STARTUP_ARGS_COUNT + 3];
		for (int i=0; i<args.length;i++) 
			args[i] = "_";

		String scriptName = "tmp";
		setConnectionArgs(args);
		
		//connect to SDM machine
		args [ThinClientTaskProcessorDialog.ADDRESS] = manager.getSDM();
		if (args [ThinClientTaskProcessorDialog.ADDRESS].length() == 0)
		{
			MessageDialog.openWarning(getShell(), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_WAR_SDM_NOT_SPEC"), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_WAR_SDM_NOT_SPEC1"));
			return;
		}
	
		args[ThinClientTaskProcessorDialog.FUNCTION] = "pull"; 
		args[ThinClientTaskProcessorDialog.INITIAL_PROG] = args[ThinClientTaskProcessorDialog.SERVER_INSTALL] +
			"\\applications\\com.scapatech.generic.thinclient\\server\\bin\\config.exe " +
			 "\\\"" + scriptName + "\\\"" + " SetFiles";	//initial program to run
		args[ThinClientTaskProcessorDialog.CONNECTION_TYPE] = "-1";		//connect type -1, does not launch explorer 						
		args[ThinClientTaskProcessorDialog.DELAY] = "-1";				//waits for app to end
		args[ThinClientTaskProcessorDialog.FILE_COUNT] = "1";				//the config file

		//String filetoparsepath = Utilities.stdPath("projects\\" + scriptName + ".txt");
		String tmpdir = Utilities.getProperty("java.io.tmpdir");
		String filetoparsepath = tmpdir + ((tmpdir.endsWith("\\") || tmpdir.endsWith("/")) ? "" : "\\") + scriptName + ".txt";
		args[ThinClientTaskProcessorDialog.INITIAL_FILE] = filetoparsepath;
		
		String remoteFile = args[ThinClientTaskProcessorDialog.SERVER_INSTALL] + 
			"\\applications\\com.scapatech.generic.thinclient\\server\\scriptconfig\\" + scriptName + ".txt";
		args[ThinClientTaskProcessorDialog.INITIAL_FILE+1] = remoteFile;
		
		for (int i=0; i<args.length;i++)      	 
		{			
			if (args[i].compareTo("") == 0)
				args[i] = "_";
			
			System.out.println("args["+i+"]= "+args[i]); 
		}

	   	ScapaProcess wrapperProcess = new ScapaProcess(args); 	    
	    try 
		{			
	    	wrapperProcess.run(ScapaProcess.SYNC_MODE_EXIT);			
	    	int i = wrapperProcess.getReturnCode();			
	    	if (i!=0)
	    	{
				//MessageDialog.openInformation(getShell(), "Specify Files Error", "Failed to connect to server");
				return;
	    	}
		} 
	    catch (ScapaProcessException e) 
		{		
			//MessageDialog.openInformation(getShell(), "Specify Files Error", "Failed to connect to server "+e);
			return ;
		}	 
	    
	    try
		{										 			
	    	FileInputStream fin = new FileInputStream(filetoparsepath);
	    	BufferedReader bin = new BufferedReader(new InputStreamReader(fin));
						
	    	String tmpgen = bin.readLine();
	    	while(tmpgen != null) 	
	    	{	
	    		System.out.println(tmpgen);
		    	//update the file list
	    		if (tmpgen.trim().length()!=0)
	    			manager.addFile(tmpgen.trim());
	    			
	    		tmpgen = bin.readLine();				
	    	}
	    	fin.close();
	    	bin.close();

	    	File fooFile = new File (filetoparsepath);
	    	fooFile.delete();	
	    	
			filesTable.getViewer().refresh(true);	
		} 
	    catch (Exception e) 
		{
	    	MessageDialog.openError(getShell(), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_ERR_SPEC_FILE"), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_ERR_SPEC_FILE1")+"\n"+ e);
		}
	    return ;
	}
	
	private void pullFilesFromSDM()
	{
		if (manager.getSDM().length() == 0)
		{
			MessageDialog.openWarning(getShell(), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_WAR_SDM_NOT_SPEC"), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_WAR_SEL_SCRIPT"));
			return;
		}
		
		ArrayList pullFiles = new ArrayList();
		pullFiles = manager.getPullFiles();
		
		if (pullFiles.size() == 0)
		{
			MessageDialog.openWarning(getShell(), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_WAR_NO_FILE_SEL"), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_WAR_NO_FILE_SEL1"));
			return;
		}
		
		int numPullFiles = pullFiles.size();
		
		String[] args = new String[ThinClientTaskProcessorDialog.STARTUP_ARGS_COUNT + 1 + numPullFiles]; 
	
		for (int i=0; i<args.length;i++) 
			args[i] = "_";
		
		setConnectionArgs(args); //set the common arguments
		
		args[ThinClientTaskProcessorDialog.FUNCTION] = "pull"; 
		args[ThinClientTaskProcessorDialog.FILE_COUNT] = "" + numPullFiles / 2;	//the config file
		args[ThinClientTaskProcessorDialog.DELAY] = "-1";					//tells metagent to wait for the app to end
		args[ThinClientTaskProcessorDialog.CONNECTION_TYPE] = "-1";		//connect type -1, does not launch explorer 						
		args[ThinClientTaskProcessorDialog.ADDRESS] = manager.getSDM();
	
		int offset = ThinClientTaskProcessorDialog.STARTUP_ARGS_COUNT + 1;
		
		for (int i=0; i<numPullFiles; i++)
			args[offset+i] = pullFiles.get(i).toString();
		
		for (int i=0; i<args.length; i++)   
		{
			if (args[i].compareTo("") == 0)
				args[i] = "_";
			
			System.out.println("args["+i+"]= "+args[i]); 
		}  
		
	   	ScapaProcess wrapperProcess = new ScapaProcess(args); 	    
	    try 
		{			
	    	wrapperProcess.run(ScapaProcess.SYNC_MODE_EXIT);			
	    	int i = wrapperProcess.getReturnCode();			
	    	if (i==0)
				MessageDialog.openInformation(getShell(), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_INF_TRANS_FILE"), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_INF_TRANS_FILE1"));
	    	else
	    		return;
		} 
	    catch (ScapaProcessException e) 
		{		
			//MessageDialog.openInformation(getShell(), "TransferFiles", "Failed to connect to server "+e);
			return;
		}	    
	}
	
	private void pushFilesToSUT()
	{
		ArrayList SUTmachines = new ArrayList();
		ArrayList pushFiles = new ArrayList();
		
		SUTmachines = manager.getSUTmachines();
		if (SUTmachines.size() == 0)
		{
			MessageDialog.openWarning(getShell(), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_WAR_SUT_NOT_SPEC"), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_WAR_SUT_NOT_SPEC1"));
			return;
		}
		
		pushFiles = manager.getPushFiles();
		if (pushFiles.size() == 0)
		{
			MessageDialog.openWarning(getShell(), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_WAR_NO_FILE_SEL"), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_WAR_NO_FILE_SUT"));
			return;
		}
		
		int numPushFiles = pushFiles.size();
		int argcount;	
		argcount = ThinClientTaskProcessorDialog.STARTUP_ARGS_COUNT + 1 + numPushFiles;
		String[] args = new String[argcount];
		for (int i=0; i<args.length;i++) 
			args[i] = "_";
	
		setConnectionArgs(args); //set the common arguments
	
		args[ThinClientTaskProcessorDialog.FUNCTION] = "push";
		args[ThinClientTaskProcessorDialog.CONNECTION_TYPE] = "-1";		//connect type -1, does not launch explorer
		args[ThinClientTaskProcessorDialog.FILE_COUNT] = "" + numPushFiles / 2;
		
		int offset = ThinClientTaskProcessorDialog.STARTUP_ARGS_COUNT + 1;

		for (int i=0; i<numPushFiles; i++)
			args[offset+i] = pushFiles.get(i).toString();

			
		for (int i=0; i<args.length;i++)   
		{
			if (args[i].compareTo("") == 0)
				args[i] = "_";
			
			System.out.println("args["+i+"]= "+args[i]); 
		}
	
		String failedFiles = "";

		//TODO multithreaded 
		for (int mach = 0; mach < SUTmachines.size(); mach++)  
		{
			boolean hasSucceeded = true;
			args[ThinClientTaskProcessorDialog.ADDRESS] = SUTmachines.get(mach).toString();
			
		   	ScapaProcess wrapperProcess = new ScapaProcess(args); 	    
		    try 
			{			
		    	wrapperProcess.run(ScapaProcess.SYNC_MODE_EXIT);			
		    	int i = wrapperProcess.getReturnCode();			
		    	if (i!=0)
					hasSucceeded = false;
			} 
		    catch (ScapaProcessException e) 
			{		
		    	hasSucceeded = false;
			}	    
		    
		    if (!hasSucceeded)
		    {
		    	if (failedFiles.length() == 0)
		    		failedFiles = "\n\t- " + args[ThinClientTaskProcessorDialog.ADDRESS];  
		    	else
		    		failedFiles = failedFiles + "\n\t- " + args[ThinClientTaskProcessorDialog.ADDRESS];  		    		
		    }
		}
		
		if (failedFiles.length()>0)
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_ERR_TRAN_FIL_ERR"), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_ERR_TRAN_FIL_ERR1")+"\n" + failedFiles);
		else
			MessageDialog.openInformation(getShell(), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_INF_TRANS_FILE"), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_INF_SUC_TRAN_SUT") + failedFiles);

	}
	
	class FilesTable extends LegacyTableAdapter
	{
		public static final int LOCK_COLUMN = 0;
		public static final int REMOTE_COLUMN = 1;
		public static final int PULL_COLUMN = 2;
		public static final int PUSH_COLUMN = 3;
		public static final int LOCAL_COLUMN = 4;
		
		public FilesTable(Composite parent)
		{
			super(parent);
			
			setColumnNames(new String[]{" ", TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_MACH_TAB_COL_REM_FIL"), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_MACH_TAB_COL_PULL"), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_MACH_TAB_COL_PUSH"), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_MACH_TAB_COL_LOC_FIL")});
			
			setColumnTypes(new int[]{LABEL, TEXT, BOOLEAN, BOOLEAN, TEXT});
			
			autoSizeOnContents = new boolean[]{false, true, true, true, true};
			columnExpands = new boolean[]{false, true, false, false, true};
			
			configure();
			
			enablePopupMenu();
		}
		
		public void fillContributionManager(IContributionManager manager)
		{
			manager.add(new ExportToCSVAction(this));
		}

		public Object [] getElements(Object element)
		{
			return manager.getTransferFiles().toArray();
		}
		
		public String getColumnText(Object element, int column)
		{
			if (element instanceof TransferFile)
			{
				TransferFile tf = (TransferFile)element;
				switch (column)
				{
					case LOCK_COLUMN:
						return "";
					case REMOTE_COLUMN:
						return tf.remotePath;
					case PULL_COLUMN:
						return "";//Boolean.toString(tf.pull);
					case PUSH_COLUMN:
						return "";//Boolean.toString(tf.push);
					case LOCAL_COLUMN:
						return tf.localPath;
				}
			}
			return super.getColumnText(element, column);
		}

		public Image getColumnImage(Object element, int column)
		{
			if (element instanceof TransferFile)
			{
				TransferFile tf = (TransferFile)element;

				switch (column)
				{
					case LOCK_COLUMN:
						if (requiredFilesLock.isLocked(tf.remotePath))
							return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_LOCK);
						break;
					case PULL_COLUMN:
						return TestEditorImageManager.INSTANCE.getImage(tf.pull ? TestEditorImageManager.IMG_CHECK_ON : TestEditorImageManager.IMG_CHECK_OFF);
					case PUSH_COLUMN:
						return TestEditorImageManager.INSTANCE.getImage(tf.push ? TestEditorImageManager.IMG_CHECK_ON : TestEditorImageManager.IMG_CHECK_OFF);
				}
			}
			return null;
		}
		
		public Object getValue(Object element, String property)
		{
			if (element instanceof TransferFile)
			{
				TransferFile tf = (TransferFile)element;

				switch (this.getColumn(property))
				{
					case REMOTE_COLUMN:
						return tf.remotePath;
					case PULL_COLUMN:
						return new Boolean(tf.pull);
					case PUSH_COLUMN:
						return new Boolean(tf.push);
					case LOCAL_COLUMN:
						return tf.localPath;
				}
			}
			return super.getValue(element, property);
		}
		
		public void valueChanged(Object element, int column, String newValue)
		{
			if (element instanceof TransferFile)
			{
				TransferFile tf = (TransferFile)element;

				switch (column)
				{
					case REMOTE_COLUMN:
						if (!newValue.equals(""))
						{	
							if (!manager.isRemoteFilePathUsed(newValue, tf))
							{
								tf.remotePath = newValue;
							}
							else
								MessageDialog.openError(getShell(), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_ERR_INVL_REM_PATH"), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_ERR_INVL_REM_PATH", newValue));
						}
						break;
					case LOCAL_COLUMN:
						if (!newValue.equals(""))
						{	
							tf.localPath = newValue;
						}
						break;
				}
				
			}
		}

		public void valueChanged(Object element, int column, Boolean newValue)
		{
			if (element instanceof TransferFile)
			{
				TransferFile tf = (TransferFile)element;

				switch (column)
				{
					case PULL_COLUMN:
						tf.pull = newValue.booleanValue();
						getViewer().refresh(true);
						break;
					case PUSH_COLUMN:
						tf.push = newValue.booleanValue();
						break;
				}
			}
		}
		
		public boolean canModify(Object element, String property) 
		{
			if (element instanceof TransferFile)
			{
				TransferFile tf = (TransferFile)element;
			
				int column = getColumn(property);
				
				if (column == REMOTE_COLUMN) if (requiredFilesLock.isLocked(tf.remotePath)) return false;
				
				if (column == REMOTE_COLUMN || column == LOCAL_COLUMN)
				{
					((TextCellEditor)viewer.getCellEditors()[column]).getControl().addFocusListener(new FilesTableFocusListener());
				}
			}
			return super.canModify(element, property);
		}
	}

	class MachinesTable extends LegacyTableAdapter
	{
		public static final int NAME_COLUMN = 0;
		public static final int SDM_COLUMN = 1;
		public static final int SUT_COLUMN = 2;
		public static final int VERIFY_COLUMN = 3;
		
		public MachinesTable(Composite parent)
		{
			super(parent);
			
			setColumnNames(new String[]{TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_MACH_TAB_COL_CONECT"), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_MACH_TAB_COL_SDM"), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_MACH_TAB_COL_SUT"), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_MACH_TAB_COL_VER")});
			
			setColumnTypes(new int[]{TEXT, BOOLEAN, BOOLEAN, LABEL});
			
			autoSizeOnContents = new boolean[]{true, true, true, true};
			columnExpands = new boolean[]{true, false, false, false};
			
			configure();
			
			enablePopupMenu();
		}
		
		public void fillContributionManager(IContributionManager manager)
		{
			manager.add(new ExportToCSVAction(this));
		}
		
		public Object [] getElements(Object element)
		{
			return manager.getMachines().toArray();
		}
		
		public String getColumnText(Object element, int column)
		{
			if (element instanceof TransferMachine)
			{
				TransferMachine tm = (TransferMachine)element;

				switch (column)
				{
					case NAME_COLUMN:
						return tm.name;
					case SDM_COLUMN:
						return "";//tm.sdm ? "Yes" : "No";
					case SUT_COLUMN:
						return "";//tm.sut ? "Yes" : "No";
					case VERIFY_COLUMN:
						return "";//tm.verified ? "Yes" : "No";
				}
			}
			return super.getColumnText(element, column);
		}
		
		public Image getColumnImage(Object element, int column)
		{
			if (element instanceof TransferMachine)
			{
				TransferMachine tm = (TransferMachine)element;

				switch (column)
				{
					case SDM_COLUMN:
						return TestEditorImageManager.INSTANCE.getImage(tm.sdm ? TestEditorImageManager.IMG_RADIO_ON : TestEditorImageManager.IMG_RADIO_OFF);
					case SUT_COLUMN:
						return TestEditorImageManager.INSTANCE.getImage(tm.sut ? TestEditorImageManager.IMG_CHECK_ON : TestEditorImageManager.IMG_CHECK_OFF);
					case VERIFY_COLUMN:
						return TestEditorImageManager.INSTANCE.getImage(tm.verified ? TestEditorImageManager.IMG_TICK : TestEditorImageManager.IMG_CROSS);
				}
			}
			return null;
		}
		
		public Object getValue(Object element, String property)
		{
			if (element instanceof TransferMachine)
			{
				TransferMachine tm = (TransferMachine)element;

				switch (this.getColumn(property))
				{
					case NAME_COLUMN:
						return tm.name;
					case SDM_COLUMN:
						return new Boolean(tm.sdm);
					case SUT_COLUMN:
						return new Boolean(tm.sut);
				}
			}
			return super.getValue(element, property);
		}
		
		public void valueChanged(Object element, int column, String newValue)
		{
			if (element instanceof TransferMachine)
			{
				TransferMachine tm = (TransferMachine)element;

				switch (column)
				{
					case NAME_COLUMN:
						if (!manager.isMachineNameUsed(newValue, tm))
						{
							tm.name = newValue;
						}
						else
							MessageDialog.openError(getShell(), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_ERR_INV_NAME"), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_ERR_INV_NAME1", newValue));
						break;
				}
			}
		}

		public void valueChanged(Object element, int column, Boolean newValue)
		{
			if (element instanceof TransferMachine)
			{
				TransferMachine tm = (TransferMachine)element;

				switch (column)
				{
					case SDM_COLUMN:
						boolean sdm = newValue.booleanValue();
						if (sdm)
							manager.setSDM(tm);
						else
							tm.sdm = sdm;
						getViewer().refresh(true);
						break;
					case SUT_COLUMN:
						tm.sut = newValue.booleanValue();
						break;
				}
			}
		}
		
		public boolean canModify(Object element, String property) 
		{
			int column = getColumn(property);
			
			if (column == NAME_COLUMN)
			{
				((TextCellEditor)viewer.getCellEditors()[column]).getControl().addFocusListener(new MachinesTableFocusListener());
			}

			return super.canModify(element, property);
		}

	}
	
	class ThinClientFileTransferDialogSelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			Object source = e.getSource();
			
			if (source == addMachineButton)
			{
				InputDialog dialog = new InputDialog(getShell(), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_MACHINE_NAME"), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_MACHINE_NAME1"), "", new MachineNameValidator());
				dialog.open();
				
				if (dialog.getReturnCode() == InputDialog.OK)
				{
					TransferMachine tm = new TransferMachine(dialog.getValue());
					manager.addTransferMachine(tm);
					machinesTable.getViewer().refresh(true);
					machinesTable.getViewer().setSelection(new StructuredSelection(tm));
					machinesTable.getViewer().getControl().forceFocus();
				}
			}
			else if (source == removeMachineButton)
			{
				ISelection selection = machinesTable.getViewer().getSelection();
				
				if (selection.isEmpty())
				{
					MessageDialog.openError(getShell(), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_ERR_CANT_RMV_MACH"), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_ERR_CANT_RMV_MACH1"));
				}
				else
				{
					if (selection instanceof IStructuredSelection)
					{
						Object obj = ((IStructuredSelection)selection).getFirstElement();
					
						if (obj != null)
						{
							if (obj instanceof TransferMachine)
							{
								int index = manager.getMachines().indexOf(obj);
								
								if (index >= 0)
								{
									manager.removeTransferMachine((TransferMachine)obj);
									
									machinesTable.getViewer().refresh(true);
									
									while (index >= manager.getMachines().size()) index--;
									
									if (index >= 0)
									{
										machinesTable.getViewer().setSelection(new StructuredSelection(manager.getMachines().get(index)));
										machinesTable.getViewer().getControl().forceFocus();
									}
								}
							}
						}
					}
				}
			}
			else if (source == verifyMachineButton)
			{
				verifyConnection();
				machinesTable.getViewer().getControl().forceFocus();
			}
			else if (source == connectionFileCheckBox)
			{
				manager.setUsingParametersFile(connectionFileCheckBox.getSelection());
				
				connectionFileText.setEditable(connectionFileCheckBox.getSelection());
				connectionFileText.setEnabled(connectionFileCheckBox.getSelection());
				connectionFileButton.setEnabled(connectionFileCheckBox.getSelection());
				connectionContentButton.setEnabled(connectionFileCheckBox.getSelection());
			}
			else if (source == connectionFileButton)
			{
				getConnectionFile(false);
			}
			else if (source == connectionContentButton)
			{
				getConnectionFile(true);
			}
			else if (source == protocolCombo)
			{
				manager.setProtocol(protocolCombo.getItem(protocolCombo.getSelectionIndex()));
			}
			else if (source == extraKeystrokesCheckBox)
			{
				manager.setUsingExtraKeystrokes(extraKeystrokesCheckBox.getSelection());
				
				extraKeystrokesText.setEditable(extraKeystrokesCheckBox.getSelection());
				extraKeystrokesText.setEnabled(extraKeystrokesCheckBox.getSelection());
				
				keystrokesDelayText.setEditable(extraKeystrokesCheckBox.getSelection());
				keystrokesDelayText.setEnabled(extraKeystrokesCheckBox.getSelection());

			}
/*			else if (source == manualClientCheckBox)
			{
			    setManualClientCheckBoxDependencies(manualClientCheckBox.getSelection());
			}
			else if (source == manualClientButton)
			{
				FileDialog fileDialog = new FileDialog(getShell(), SWT.OPEN);
				fileDialog.setText("Specify Manual Client");
				
				String[] extString = new String[3];
				extString[0] = "*.exe";
				extString[1] = "*.bat";
				extString[2] = "*.*";
				
				fileDialog.setFilterExtensions(extString);
				fileDialog.setFilterPath("c:\\program files\\"); 
				
				String file = fileDialog.open();

				if ( file != null )
				{
			        if (file.endsWith(".exe"))
			        {
					    manualClientText.setText("\"" + file + "\" <ConnectionFile>");
				        
				        if (file.endsWith("RemoteView.exe"))
					    {
				            manualClientText.append(" /p:\"metagent.exe\" /a:\"RDP <SessionTimeout>\"");
					    }
			        }
			        else
			        {
					    manualClientText.setText("\"" + file + "\"");
			        }
				}			    
			}*/
			else if (source == sdmSpecifyButton)
			{
				specifyFilesOnSDM();
			}
			else if (source == manualSpecifyButton)
			{
				InputDialog dialog = new InputDialog(getShell(), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_SPEC_FILE"), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_SPEC_FILE1"), "", new FileNameValidator());
				dialog.open();
				
				if (dialog.getReturnCode() == InputDialog.OK)
				{
					TransferFile tf = new TransferFile(dialog.getValue());
					manager.addTransferFile(tf);
					filesTable.getViewer().refresh(true);
					filesTable.getViewer().setSelection(new StructuredSelection(tf));
					filesTable.getViewer().getControl().forceFocus();
				}
			}
			else if (source == removeFileButton)
			{
				ISelection selection = filesTable.getViewer().getSelection();
				
				if (selection.isEmpty())
				{
					MessageDialog.openError(getShell(), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_ERR_CANT_RMV_FIL"), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_ERR_CANT_RMV_FIL1"));
				}
				else
				{
					if (selection instanceof IStructuredSelection)
					{
						Object obj = ((IStructuredSelection)selection).getFirstElement();
					
						if (obj != null)
						{
							if (obj instanceof TransferFile)
							{
								TransferFile tf = (TransferFile)obj;
								
								int index = manager.getTransferFiles().indexOf(tf);
								
								if (index >= 0)
								{
									if (requiredFilesLock.isLocked(tf.remotePath))
									{
										MessageDialog.openInformation(getShell(), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_ERR_CANT_RMV_FIL"), TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_OPEN_INF_FIL_REQUIR", tf.remotePath));
									}
									else
									{
										manager.removeTransferFile((TransferFile)obj);
										
										filesTable.getViewer().refresh(true);
									}
										
									while (index >= manager.getTransferFiles().size()) index--;
									
									if (index >= 0)
									{
										filesTable.getViewer().setSelection(new StructuredSelection(manager.getTransferFiles().get(index)));
										filesTable.getViewer().getControl().forceFocus();
									}
								}
							}
						}
					}
				}
			}
			else if (source == pullButton)
			{
				pullFilesFromSDM();
			}
			else if (source == pushButton)
			{
				pushFilesToSUT();
			}
		}
	}
	
	private void getConnectionFile(boolean content)
	{
		FileDialog fileDialog = new FileDialog(getShell(), SWT.OPEN);
		fileDialog.setText(TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_TXT_SPEC_CON_FIL"));
		
		String[] extString = new String[2];
		extString[0] = "*.ini";
/*		extString[1] = "*.ica";
		extString[2] = "*.rdp";
		extString[3] = "*.ptrv";
*/		extString[4] = "*.*";
		
		fileDialog.setFilterExtensions(extString);
		fileDialog.setFilterPath(Utilities.stdPath("..\\..\\..\\..\\UserFiles\\"));
			
		String file = fileDialog.open();

		if ( file != null )
		{
			if (content)
			{
				try
				{
					File source = new File(file);
					
					FileReader reader = new FileReader(source);
					StringWriter writer = new StringWriter();
	
					int c = reader.read();
					while (c != -1)
					{
						writer.write(c);
						c = reader.read();
					}
					
					reader.close();
					writer.close();
					
					connectionFileText.setText(writer.getBuffer().toString());
				}
				catch (Exception e) 
				{
					MessageDialog.openError(getShell(), "Open File Error", "Could not read file : \n\"" + file + "\"\n\n" + e.getClass().getName() + "\n" + e.getMessage());
				}
			}
			else
			{
				connectionFileText.setText(file);
			}
		}
	}

	
	class MachineNameValidator implements IInputValidator
	{
		public String isValid(String name)
		{
			if (name.equals(""))
			{
				return TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_RETRN_MACH_NO_EMPTY");
			}
			else if (manager.isMachineNameUsed(name, null))
			{
				return TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_RETRN_MACH_SPEC", name);
			}
			else
			{
				return null;
			}
		}
	}

	class FileNameValidator implements IInputValidator
	{
		public String isValid(String name)
		{
			if (name.equals(""))
			{
				return TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_RETRN_FILE_NO_EMPTY");
			}
			else if (manager.isRemoteFilePathUsed(name, null))
			{
				return TestEditorPlugin.getString("THIN_CLI_FIL_TRAN_WID_RETRN_FILE_SPEC", name);
			}
			else
			{
				return null;
			}
		}
	}

	class ThinClientFileTransferDialogSelectionChangedListener implements ISelectionChangedListener
	{
		public void selectionChanged(SelectionChangedEvent event)
		{
			Object src = event.getSource();
			
			if (src == machinesTable.getViewer())
			{
				removeMachineButton.setEnabled(!event.getSelection().isEmpty());
				verifyMachineButton.setEnabled(!event.getSelection().isEmpty());
			}
			else if (src == filesTable.getViewer())
			{
				removeFileButton.setEnabled(!event.getSelection().isEmpty());
			}
		}
	}

	class MachinesTableFocusListener extends FocusAdapter
	{
		public void focusLost(FocusEvent event)
		{
			if (!removeMachineButton.isFocusControl() && !verifyMachineButton.isFocusControl())
			{
				removeMachineButton.setEnabled(false);
				verifyMachineButton.setEnabled(false);
			}
		}
		
		public void focusGained(FocusEvent event)
		{
			removeMachineButton.setEnabled(!machinesTable.getViewer().getSelection().isEmpty());
			verifyMachineButton.setEnabled(removeMachineButton.isEnabled());
		}
	}

	class FilesTableFocusListener extends FocusAdapter
	{
		public void focusLost(FocusEvent event)
		{
			if (!removeFileButton.isFocusControl())
			{
				removeFileButton.setEnabled(false);
			}
		}
		
		public void focusGained(FocusEvent event)
		{
			removeFileButton.setEnabled(!filesTable.getViewer().getSelection().isEmpty());
		}
	}
	
	class ThinClientFileTransferDialogModifyListener implements ModifyListener
	{
		public void modifyText(ModifyEvent event)
		{
			Object source = event.getSource();

			if (source == connectionFileText)
			{
				manager.setParametersFile(connectionFileText.getText());
			}
			else if (source == serverInstallationText)
			{
				manager.setServerInstallation(serverInstallationText.getText());
			}
			else if (source == usernameText)
			{
				manager.setUsername(usernameText.getText());
			}
			else if (source == passwordText)
			{
				manager.setPassword(passwordText.getText());
			}
			else if (source == domainText)
			{
				manager.setDomain(domainText.getText());
			}
			else if (source == extraKeystrokesText)
			{
				manager.setExtraKeystrokes(extraKeystrokesText.getText());
			}
			else if (source == keystrokesDelayText)
			{
				String delay = keystrokesDelayText.getText().trim();
				if (delay.length() == 0)
				{
					delay = "0";
				}
				try
				{
					Integer.parseInt(delay);
					manager.setKeystrokesDelay(delay);
				}
				catch (Exception e)
				{
					delay = "0";
				}
				if (!delay.equals(keystrokesDelayText.getText()))
				{
					keystrokesDelayText.setText(delay);
				}
			}
		}
	}
	
	class ThinClientFileTransferDialogNumericVerifyListener implements VerifyListener
	{
		public void verifyText(VerifyEvent event)
		{
			if (event.text.length() > 0)
			{
				try
				{
					Integer.parseInt(event.text);
				}
				catch (NumberFormatException e)
				{
					event.doit = false;
				}
			}
		}
	}

	public void display() 
	{
		connectionFileCheckBox.setSelection(manager.isUsingParametersFile());
		connectionFileText.setText(manager.getParametersFile());
		connectionFileText.setEnabled(manager.isUsingParametersFile());
		connectionFileText.setEditable(manager.isUsingParametersFile());
		connectionFileButton.setEnabled(manager.isUsingParametersFile());
		connectionContentButton.setEnabled(manager.isUsingParametersFile());

		protocolCombo.select(protocolCombo.indexOf(manager.getProtocol()));
		serverInstallationText.setText(manager.getServerInstallation());
		usernameText.setText(manager.getUsername());
		passwordText.setText(manager.getPassword());
		domainText.setText(manager.getDomain());
		extraKeystrokesCheckBox.setSelection(manager.isUsingExtraKeystrokes());
		extraKeystrokesText.setText(manager.getExtraKeystrokes());
		keystrokesDelayText.setText(manager.getKeystrokesDelay());

/*		manualClientCheckBox.setselection(manager.isUsingManualClient());
		manualClientText.setText(manager.getManualClient());
		
		setManualClientCheckBoxDependencies(manager.isUsingManualClient());
*/		
		machinesTable.getViewer().refresh(true);
		filesTable.getViewer().refresh(true);
	}
/*	
	private void setManualClientCheckBoxDependencies(boolean bEnable)
	{
	    manager.setUsingManualClient(bEnable);
	    
		manualClientText.setEnabled(bEnable);
		manualClientButton.setEnabled(bEnable);
			
		serverInstallationText.setEnabled(!bEnable);
		usernameText.setEnabled(!bEnable);
		passwordText.setEnabled(!bEnable);
		domainText.setEnabled(!bEnable);
		extraKeystrokesCheckBox.setEnabled(!bEnable);
		
	    addMachineButton.setEnabled(!bEnable);
	    machinesTable.setEnabled(!bEnable);

	    verifyMachineButton.setEnabled(bEnable);
		
		if(bEnable)
		    removeMachineButton.setEnabled(!bEnable);

	}*/
}
