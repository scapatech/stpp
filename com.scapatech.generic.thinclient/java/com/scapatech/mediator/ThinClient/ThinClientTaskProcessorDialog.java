package com.scapatech.mediator.ThinClient;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Vector;

import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.dialogs.Dialog;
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
import org.eclipse.swt.graphics.Cursor;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.FileDialog;
import org.eclipse.swt.widgets.Group;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.List;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.TabFolder;
import org.eclipse.swt.widgets.TabItem;
import org.eclipse.swt.widgets.Text;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMDeclareSection;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMVariant;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.TitlePanel;
import com.scapatech.ui.widgets.table.ExportToCSVAction;
import com.scapatech.ui.widgets.table.LegacyTableAdapter;
import com.scapatech.utils.ScapaProcess;
import com.scapatech.utils.ScapaProcessException;
import com.scapatech.utils.Utilities;

public class ThinClientTaskProcessorDialog extends Dialog implements RequiredFilesLock
{
	Cursor waitCursor;

	public static final String USINGCONNECTIONFILE_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_USE_CON_FIL");
	public static final String CONNECTIONFILE_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_FIL_CONT_CONEC"); 
	public static final String SELECTCONNECTIONFILE_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_SEL_CONEC_FIL");
	public static final String CONNECTTO_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_NAME_SERVER");
	public static final String PROTOCOL_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_PROT_XCHANGE");
	public static final String CONNECTTYPE_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_TYPE_CONEC");
	public static final String SCAPAINSTALL_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_DIREC_INSTAL");
	public static final String RESOLUTION_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_SCREEN_RES");
	public static final String HRES_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_HORZ_RES");
	public static final String VRES_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_VERT_RES");
	public static final String USERNAME_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_USERNAME");
	public static final String PASSWORD_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_PASSWORD");
	public static final String DOMAIN_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_DOM_SRVER");
	public static final String USINGEXTRAKEYSTROKES_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_XTRA_KEYS");
	public static final String EXTRAKEYSTROKES_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_ANY_XTRA_KEYS");
	public static final String KEYSTROKESDELAY_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_DELAY_APPLY");
	public static final String VERIFY_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_OPEN_CLOSE");
	public static final String MANUALCLIENT_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_MAN_CLIENT");
	
	public static final String LOOPING_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_MUST_CHECK");
	public static final String SCAPAFUNCT_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_MUST_CHECK_SCAPA");
	public static final String PERSISTENTSESSION_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_SESS_PERSIST");
	public static final String LOGINREUSE_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_SESS_LOGINS");
	public static final String USELOGINFILE_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_USE_SESS_LOG");
	public static final String LOGINFILE_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_LOGIN_FILE");
	public static final String SELECTLOGINFILE_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_IMPORT_LOG");
	public static final String LOGINDELAY_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_DELAY_SESS");
	public static final String EXECUTABLE_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_EXEC_AUTOM");
	public static final String SCRIPT_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_SCRIPT_EXEC");
	public static final String INITIALIZE_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_EXEC_BATCH");
	public static final String SPECIFYFILES_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_SPEC_FILE");
	public static final String TRANSFERFILES_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_FAC_FILE");
	public static final String SUPPORTINGFILES_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_FILE_NECES");
	public static final String ADD_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_ADD_REQU");
	public static final String REMOVE_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_RMV_SEL_FILE");
	public static final String RECOVERYCONFIG_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_SPEC_FILE_VALUE");
	public static final String SELECTRECOVERYCONFIG_TOOLTIP = TestEditorPlugin.getString("THIN_CLI_TASK_PRO_DIA_TOOL_TIP_SEL_REC_CONFIG");
	
	
	
	// START BACK HERE
	
	
	public static final int INTERFACE = 0;   
   	public static final int PROTOCOL = 1;   
	public static final int USERNAME = 2;
	public static final int PASSWORD = 3;
	public static final int ADDRESS = 4;
	public static final int CONNECTION_TYPE = 5;   
	public static final int DOMAIN = 6;
	public static final int KEYSTROKES = 7;
	public static final int KEY_DELAY = 8;
	public static final int H_RES = 9; 
	public static final int V_RES = 10;
	public static final int SERVER_INSTALL = 11;
	public static final int CLIENT_OBJECT = 12;
	public static final int INITIAL_PROG = 13;
	public static final int DELAY = 14;
	public static final int MANUAL_CLIENT = 15;
	public static final int FUNCTION = 16;
	
	public static final int FILE_COUNT = 17;
	public static final int INITIAL_FILE = 18;
	
	public static final int STARTUP_ARGS_COUNT = 17;
	
	static final int FILES_LABEL_WIDTH = 110;
	public static final String [] protocols = new String[]{"ICA", "RDP", "none"};
	public static final String [] newUIProtocols = new String[]{"ICA", "RDP", "none", "MAN"};
	
	static final String [] connectionTypes = new String[]{"Session", "Published Application"};
	//static final String [] sdmConnectionTypes = new String[]{"Show desktop", "Hide desktop"};
	static final String[] resolutions = {"640 x 480","800 x 600", "1024 x 768", "1280 x 1024", "Other..."};
	static final int res640x480Idx = 0 ;
	static final int res800x600Idx = 1 ;
	static final int res1024x768Idx = 2 ;
	static final int res1280x1024Idx = 3 ;
	static final int resOtherIdx = 4 ;
	static final String[][] resolutionDetails = {{"640", "480"},{"800", "600"},{"1024", "768"},{"1280","1024"},{"", ""}};
	
	static final String userFilesDir = "..\\..\\..\\..\\UserFiles";
	
	ThinClientTaskCreator task;
	
	// Connection Properties Tab Widgets
	Button	connectionFileCheckBox;
	Text 	connectionFileText;
	Button	connectionFileButton; 
	Button	connectionFileContentButton;
	Text 	connectToText;
	Combo 	protocolCombo;
	Combo 	connectionTypeCombo;
	Text	serverInstallationText;
	ResolutionWidget resolutionWidget;
	Text	usernameText;
	Text	passwordText;
	Text	domainText;
	Button	extraKeystrokesCheckBox;
	Text 	extraKeystrokesText;
	Text 	keystrokesDelayText;
	Button	manualClientCheckBox;
	Text 	manualClientText;
	Button	manualClientButton;

	Button	verifyButton;
	
	// TestComponent/Script Properties Tab Widgets
	Button	scapaLoopCheckBox;
	Button	scapaFunctionsCheckBox;
	Button	persistentSessionCheckBox;
	Composite loginsTableComposite;
	Composite loginsTableDisposableComposite;
	Button	loginReuseCheckBox;
	//Button	loginsFileCheckBox;
	Button	loginsFileButton;
	//Text	loginsFileText;
	Text	loginDelayText;
	Button	addLoginButton;
	Button	insertLoginButton;
	Button	removeLoginButton;
	Combo	executeCombo;
	Button	executeButton;
	Combo	scriptCombo;
	Button	scriptButton;
	Combo	initializationCombo;
	Button	initializationButton;
	List	additionalFilesList;
	Text	recoveryConfigFileText;
	Button	specifyFilesButton;
	Button	addButton;
	Button	removeButton;  
	Button	recoveryConfigFileFileButton;
	Button	recoveryConfigFileContentButton;
	Button	recoveryConfigDefaultButton;
	Button generaliseUsernameButton, generalisePasswordButton, generaliseExtraKeystrokesButton;
	

	TransferFileManager transferFileManager = new TransferFileManager();
	
	// Script Editing widgets
	Button	sdmConnectionFileCheckBox;
	Text 	sdmConnectionFileText;
	Button	sdmConnectionFileButton; 
	Button	sdmConnectionContentButton;
	Text 	sdmConnectToText;
	Combo 	sdmProtocolCombo;
	//Combo 	sdmConnectionTypeCombo;
	Text	sdmServerInstallationText;
	ResolutionWidget sdmResolutionWidget;
	Text	sdmUsernameText;
	Text	sdmPasswordText;
	Text	sdmDomainText;
	Button	sdmExtraKeystrokesCheckBox;
	Text 	sdmExtraKeystrokesText;
	Text 	sdmKeystrokesDelayText;
	Button	sdmManualClientCheckBox;
	Text 	sdmManualClientText;
	Button 	sdmManualClientButton;
	Button 	sdmVerifyButton;

	Text scriptEditorText;
	Button specifyScriptEditorButton;
	Button editScriptButton;
	Button addSourceFileButton;
	Button removeSourceFileButton;
	Button editSourceFileButton;
	
	SourceFilesTable sourceFilesTable;
	
	LoginsTable loginsTable;
	
	String defaultLoginsFile = "";
	String scriptEditorDefaultPath = "c:\\program files\\scapa platform\\UserFiles";
	
	ThinClientFileTransferWidget fileTransferWidget;
	
	ArrayList sourceFilePaths = new ArrayList();
	
	ArrayList logins = new ArrayList();
	
	ThinClientTaskProcessorDialogSelectionListener mySelectionListener;
	ThinClientTaskProcessorDialogNumericVerifyListener verifyListener = new ThinClientTaskProcessorDialogNumericVerifyListener();
	ThinClientTaskProcessorDialogModifyListener modifyListener = new ThinClientTaskProcessorDialogModifyListener();
	
	public ThinClientTaskProcessorDialog(Shell shell, ThinClientTaskCreator task)
	{
		super(shell);
		setShellStyle(super.getShellStyle() | SWT.RESIZE);
		
		this.task = task;
	}
	
	public Point getInitialSize()
	{
		return new Point(550, 550);
	}
	
	public ThinClientTaskCreator getTask()
	{
		return task;
	}
	
	public Control createDialogArea(Composite parent)
	{
		getShell().setText("Script Configuration");
		
		mySelectionListener = new ThinClientTaskProcessorDialogSelectionListener();
		
		// Main Tab Folder
		TabFolder mainTabFolder = new TabFolder(parent, SWT.TOP);
		mainTabFolder.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		addSUTTab(mainTabFolder, "Test Execution");
		addSDMTab(mainTabFolder, "Script Development");
		addFileTransferTab(mainTabFolder, "File Transfer");
		
		display();
		
		return mainTabFolder;
	}
	
	void addSUTTab(TabFolder folder, String title)
	{
		Composite sutComposite = new Composite(folder, SWT.NONE);
		sutComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
		sutComposite.setLayout(new GridLayout());
		
		TabItem sutTabItem = new TabItem(folder, SWT.NONE);
		sutTabItem.setText(title);
		sutTabItem.setControl(sutComposite);

		TabFolder sutTabFolder = new TabFolder(sutComposite, SWT.TOP);
		sutTabFolder.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		addSUTConnectionTab(sutTabFolder, "SUT (System Under Test)");
		addSUTFilesTab(sutTabFolder, "Runtime Files");
		addSUTLoginsTab(sutTabFolder, "Runtime Logins");
		addRecoveryTab(sutTabFolder, "Recovery Configuration");
		
		//set default tab on open
		if (task.connectionName.trim().equals("") && task.clientObjectPath.trim().equals("") && !task.protocolType.equals("none"))
		{
			//Connection Properties tab
			sutTabFolder.setSelection(0);
		}
		else
		{
			//TestComponent Properties tab
			sutTabFolder.setSelection(1);
		}
	}
	
	void addSDMTab(TabFolder folder, String title)
	{
		Composite sdmComposite = new Composite(folder, SWT.NONE);
		sdmComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
		sdmComposite.setLayout(new GridLayout());

		TabItem sdmTabItem = new TabItem(folder, SWT.NONE);
		sdmTabItem.setText(title);
		sdmTabItem.setControl(sdmComposite);

		// TabFolder
		TabFolder sdmTabFolder = new TabFolder(sdmComposite, SWT.TOP);
		sdmTabFolder.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		addSDMConnectionTab(sdmTabFolder, "SDM (Script Development Machine)");
		addSDMSourceTab(sdmTabFolder, "Script Source Files");
		
		Composite buttonsComposite = new Composite(sdmComposite, SWT.NONE);
		//buttonsComposite.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_DARK_YELLOW));
		buttonsComposite.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_END));
		buttonsComposite.setLayout(new GridLayout());
		((GridLayout)buttonsComposite.getLayout()).marginHeight = 0;
		((GridLayout)buttonsComposite.getLayout()).marginWidth = 0;

		editScriptButton = new Button(buttonsComposite, SWT.PUSH);
		editScriptButton.setText("Edit Script");
		editScriptButton.addSelectionListener(mySelectionListener);
	}
	
	void addFileTransferTab(TabFolder folder, String title)
	{
		fileTransferWidget = new ThinClientFileTransferWidget(folder, transferFileManager, this);

		TabItem ftTabItem = new TabItem(folder, SWT.NONE);
		ftTabItem.setText(title);
		ftTabItem.setControl(fileTransferWidget);
	}
	
	void addSUTConnectionTab(TabFolder folder, String title)
	{
		// Connection Properties Composite
		Composite sutConnectionComposite = new Composite(folder, SWT.NONE);
		//connectionComposite.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_CYAN));
		sutConnectionComposite.setLayout(new GridLayout());
		
		TabItem sutConnectionItem = new TabItem(folder, SWT.NONE);
		sutConnectionItem.setText(title);
		sutConnectionItem.setControl(sutConnectionComposite);
		
		// TabFolder
		TabFolder sutConnectionTabFolder = new TabFolder(sutConnectionComposite, SWT.TOP);
		sutConnectionTabFolder.setLayoutData(new GridData(GridData.FILL_BOTH));

		// Connection Properties Composite
		Composite sutConnectionComposite1 = new Composite(sutConnectionTabFolder, SWT.NONE);
		//connectionComposite.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_CYAN));
		sutConnectionComposite1.setLayout(new GridLayout());
		
		TabItem sutConnectionItem1 = new TabItem(sutConnectionTabFolder, SWT.NONE);
		sutConnectionItem1.setText("Manual Settings");
		sutConnectionItem1.setControl(sutConnectionComposite1);


		// Connection file
/*		ThreePanelTitleComposite connectionFileComposite = new ThreePanelTitleComposite(sutConnectionComposite, "Use Connection File :");
		connectionFileCheckBox = new Button(connectionFileComposite.getComposite(ThreePanelTitleComposite.LEFT), SWT.CHECK);
		connectionFileCheckBox.addSelectionListener(mySelectionListener);
		connectionFileCheckBox.setToolTipText(USINGCONNECTIONFILE_TOOLTIP );
		
		connectionFileText = new Text(connectionFileComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.BORDER);
		connectionFileText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		connectionFileText.setToolTipText(CONNECTIONFILE_TOOLTIP);
		
		connectionFileButton = new Button(connectionFileComposite.getComposite(ThreePanelTitleComposite.RIGHT), SWT.PUSH);
		connectionFileButton.setText("...");
		connectionFileButton.setToolTipText(SELECTCONNECTIONFILE_TOOLTIP);
		connectionFileButton.addSelectionListener(mySelectionListener);
*/		
		// Connect To
		ThreePanelTitleComposite connectToComposite = new ThreePanelTitleComposite(sutConnectionComposite1, "Connect To :");
		connectToText = new Text(connectToComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.BORDER);
		connectToText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		connectToText.setToolTipText(CONNECTTO_TOOLTIP);
		
		// Protocol
		ThreePanelTitleComposite protocolComposite = new ThreePanelTitleComposite(sutConnectionComposite1, "Protocol :");
		protocolCombo = new Combo(protocolComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.DROP_DOWN | SWT.READ_ONLY | SWT.BORDER);
		protocolCombo.setItems(newUIProtocols);
		protocolCombo.setToolTipText(PROTOCOL_TOOLTIP);
		protocolCombo.addSelectionListener(mySelectionListener);

		// Connection Type
		ThreePanelTitleComposite connectionTypeComposite = new ThreePanelTitleComposite(sutConnectionComposite1, "Connection Type :");
		connectionTypeCombo = new Combo(connectionTypeComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.DROP_DOWN | SWT.READ_ONLY | SWT.BORDER);
		connectionTypeCombo.setItems(connectionTypes);
		connectionTypeCombo.setToolTipText(CONNECTTYPE_TOOLTIP);

		// Server Installation Directory
		ThreePanelTitleComposite serverInstallationComposite = new ThreePanelTitleComposite(sutConnectionComposite1, "Server Install Location :");
		serverInstallationText = new Text(serverInstallationComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.BORDER);
		serverInstallationText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		serverInstallationText.setToolTipText(SCAPAINSTALL_TOOLTIP);
		
		// Screen Resolution
		ThreePanelTitleComposite screenResolutionComposite = new ThreePanelTitleComposite(sutConnectionComposite1, "Screen Resolution:");
		resolutionWidget = new ResolutionWidget(screenResolutionComposite.getComposite(ThreePanelTitleComposite.MIDDLE));
		
		// Username
		ThreePanelTitleComposite usernameComposite = new ThreePanelTitleComposite(sutConnectionComposite1, "Username :");
		usernameText = new Text(usernameComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.BORDER);
		usernameText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		usernameText.setToolTipText(USERNAME_TOOLTIP);
		
		// Password
		ThreePanelTitleComposite passwordComposite = new ThreePanelTitleComposite(sutConnectionComposite1, "Password :");
		passwordText = new Text(passwordComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.BORDER);
		passwordText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		passwordText.setToolTipText(PASSWORD_TOOLTIP);
		passwordText.setEchoChar('*');
		
		// Domain
		ThreePanelTitleComposite domainComposite = new ThreePanelTitleComposite(sutConnectionComposite1, "Domain :");
		domainText = new Text(domainComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.BORDER);
		domainText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		domainText.setToolTipText(DOMAIN_TOOLTIP);

		// Extra Keystrokes
		ThreePanelTitleComposite extraKeystrokesComposite = new ThreePanelTitleComposite(sutConnectionComposite1, "Use Extra Keystrokes :");
		extraKeystrokesCheckBox = new Button(extraKeystrokesComposite.getComposite(ThreePanelTitleComposite.LEFT), SWT.CHECK);
		extraKeystrokesCheckBox.addSelectionListener(mySelectionListener);
		extraKeystrokesCheckBox.setToolTipText(USINGEXTRAKEYSTROKES_TOOLTIP );
		
		extraKeystrokesText = new Text(extraKeystrokesComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.BORDER);
		extraKeystrokesText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		extraKeystrokesText.setToolTipText(EXTRAKEYSTROKES_TOOLTIP );
		
		// Keystrokes Delay
		ThreePanelTitleComposite keystrokesDelayComposite = new ThreePanelTitleComposite(sutConnectionComposite1, "Extra Keystrokes Delay :");
		keystrokesDelayText = new Text(keystrokesDelayComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.BORDER);
		keystrokesDelayText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		keystrokesDelayText.setToolTipText(KEYSTROKESDELAY_TOOLTIP);
		keystrokesDelayText.addVerifyListener(verifyListener);
		keystrokesDelayText.addModifyListener(modifyListener);

		// Manual Client
		ThreePanelTitleComposite manualClientComposite = new ThreePanelTitleComposite(sutConnectionComposite1, "Use Manual Client :");
		manualClientCheckBox = new Button(manualClientComposite.getComposite(ThreePanelTitleComposite.LEFT), SWT.CHECK);
		manualClientCheckBox.addSelectionListener(mySelectionListener);
		manualClientCheckBox.setToolTipText(MANUALCLIENT_TOOLTIP );

		manualClientText = new Text(manualClientComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.BORDER);
		manualClientText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		manualClientText.setToolTipText(MANUALCLIENT_TOOLTIP );
		
		manualClientButton = new Button(manualClientComposite.getComposite(ThreePanelTitleComposite.RIGHT), SWT.PUSH);
		manualClientButton.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_END));
		manualClientButton.setText("...");
		manualClientButton.addSelectionListener(mySelectionListener);

		addSUTConnectionFileTab(sutConnectionTabFolder, "Connection File");

		// Control Composite
		Composite controlComposite = new Composite(sutConnectionComposite, SWT.NONE);
		controlComposite.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_END));
		controlComposite.setLayout(new GridLayout());
		((GridLayout)controlComposite.getLayout()).marginHeight = 0;
		((GridLayout)controlComposite.getLayout()).marginWidth = 0;
		
		// TestConnection
		verifyButton = new Button(controlComposite, SWT.PUSH);		
		verifyButton.setText("Test Connection");
		verifyButton.setToolTipText(VERIFY_TOOLTIP);
		verifyButton.addSelectionListener(mySelectionListener);
	}

	void addSUTFilesTab(TabFolder folder, String title)
	{
		// TestComponent/Script Properties Composite		
		Composite composite = new Composite(folder, SWT.NONE);
		composite.setLayout(new GridLayout());
		
		TabItem propertiesItem = new TabItem(folder, SWT.NONE);
		propertiesItem.setText(title);
		propertiesItem.setControl(composite);
		
		//FileComboModifyListener fileComboModifyListener = new FileComboModifyListener();
		FileComboFocusListener fileComboFocusListener = new FileComboFocusListener();

		// Session Files Group
		Group sessionsGroup = new Group(composite, SWT.SHADOW_NONE);
		sessionsGroup.setText("ICA/RDP Session Control");
		sessionsGroup.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		sessionsGroup.setLayout(new GridLayout());

		int SESSION_GROUP_LABEL_WIDTH = 90;
		
		// Initialization File
		Composite initializationComposite = new Composite(sessionsGroup, SWT.NONE);
		//initializationComposite.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_GREEN));
		initializationComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		initializationComposite.setLayout(new GridLayout(3, false));
		((GridLayout)initializationComposite.getLayout()).marginHeight = 0;
		((GridLayout)initializationComposite.getLayout()).marginWidth = 0;

		Label initializationLabel = new Label(initializationComposite, SWT.NONE);
		initializationLabel.setText("Initialization File :");
		initializationLabel.setAlignment(SWT.RIGHT);
		initializationLabel.setLayoutData((new GridData()));
		((GridData)initializationLabel.getLayoutData()).widthHint = SESSION_GROUP_LABEL_WIDTH;

		initializationCombo = new Combo(initializationComposite, SWT.DROP_DOWN | SWT.BORDER);
		initializationCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		initializationCombo.setToolTipText(INITIALIZE_TOOLTIP);
		//initializationCombo.addModifyListener(fileComboModifyListener);
		initializationCombo.addFocusListener(fileComboFocusListener);
		
		initializationButton = new Button(initializationComposite, SWT.PUSH);
		initializationButton.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_END));
		initializationButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_BROWSE));	
		initializationButton.addSelectionListener(mySelectionListener);

		Composite persistentSessionComposite = new Composite(sessionsGroup, SWT.NONE);
		//persistentSessionComposite.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_GREEN));
		persistentSessionComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		persistentSessionComposite.setLayout(new GridLayout(2, false));
		((GridLayout)persistentSessionComposite.getLayout()).marginHeight = 0;
		((GridLayout)persistentSessionComposite.getLayout()).marginWidth = 0;

		Label persistentSessionLabel = new Label(persistentSessionComposite, SWT.NONE);
		persistentSessionLabel.setAlignment(SWT.RIGHT);
		persistentSessionLabel.setLayoutData((new GridData()));
		((GridData)persistentSessionLabel.getLayoutData()).widthHint = SESSION_GROUP_LABEL_WIDTH;

		// Persistent Sessions
		persistentSessionCheckBox = new Button(persistentSessionComposite, SWT.CHECK);
		persistentSessionCheckBox.setText("Persistent Sessions");
		persistentSessionCheckBox.setToolTipText(PERSISTENTSESSION_TOOLTIP);
		
		// Runtime Files Group
		Group executionGroup = new Group(composite, SWT.SHADOW_NONE);
		executionGroup.setText("Script Execution");
		executionGroup.setLayoutData(new GridData(GridData.FILL_BOTH));
		executionGroup.setLayout(new GridLayout());

		int RUNTIME_GROUP_LABEL_WIDTH = 60;
		
		// Execute File
		Composite executeComposite = new Composite(executionGroup, SWT.NONE);
		//executeComposite.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_GREEN));
		executeComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		executeComposite.setLayout(new GridLayout(3, false));
		((GridLayout)executeComposite.getLayout()).marginHeight = 0;
		((GridLayout)executeComposite.getLayout()).marginWidth = 0;

		Label executeLabel = new Label(executeComposite, SWT.NONE);
		executeLabel.setText("Executable :");
		executeLabel.setAlignment(SWT.RIGHT);
		executeLabel.setLayoutData((new GridData()));
		((GridData)executeLabel.getLayoutData()).widthHint = RUNTIME_GROUP_LABEL_WIDTH;

		executeCombo = new Combo(executeComposite, SWT.DROP_DOWN | SWT.BORDER);
		executeCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		executeCombo.setToolTipText(EXECUTABLE_TOOLTIP);
		//executeCombo.addModifyListener(fileComboModifyListener);
		executeCombo.addFocusListener(fileComboFocusListener);
		
		executeButton = new Button(executeComposite, SWT.PUSH);
		executeButton.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_END));
		executeButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_BROWSE));
		executeButton.addSelectionListener(mySelectionListener);

				
		// Script File
		Composite scriptComposite = new Composite(executionGroup, SWT.NONE);
		//scriptComposite.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_GREEN));
		scriptComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		scriptComposite.setLayout(new GridLayout(3, false));
		((GridLayout)scriptComposite.getLayout()).marginHeight = 0;
		((GridLayout)scriptComposite.getLayout()).marginWidth = 0;

		Label scriptLabel = new Label(scriptComposite, SWT.NONE);
		scriptLabel.setText("Script :");
		scriptLabel.setAlignment(SWT.RIGHT);
		scriptLabel.setLayoutData((new GridData()));
		((GridData)scriptLabel.getLayoutData()).widthHint = RUNTIME_GROUP_LABEL_WIDTH;

		scriptCombo = new Combo(scriptComposite, SWT.DROP_DOWN | SWT.BORDER);
		scriptCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		scriptCombo.setToolTipText(SCRIPT_TOOLTIP);
		//scriptCombo.addModifyListener(fileComboModifyListener);
		scriptCombo.addFocusListener(fileComboFocusListener);
		
		scriptButton = new Button(scriptComposite, SWT.PUSH);
		scriptButton.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_END));
		scriptButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_BROWSE));
		scriptButton.addSelectionListener(mySelectionListener);
		
		// Scapa Loop
		Composite scapaLoopComposite = new Composite(executionGroup, SWT.NONE);
		//scapaLoopComposite.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_GREEN));
		scapaLoopComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		scapaLoopComposite.setLayout(new GridLayout(2, false));
		((GridLayout)scapaLoopComposite.getLayout()).marginHeight = 0;
		((GridLayout)scapaLoopComposite.getLayout()).marginWidth = 0;

		Label scapaLoopLabel = new Label(scapaLoopComposite, SWT.NONE);
		scapaLoopLabel.setAlignment(SWT.RIGHT);
		scapaLoopLabel.setLayoutData((new GridData()));
		((GridData)scapaLoopLabel.getLayoutData()).widthHint = RUNTIME_GROUP_LABEL_WIDTH;

		scapaLoopCheckBox = new Button(scapaLoopComposite, SWT.CHECK);
		scapaLoopCheckBox.setText("Contains Scapa Loop");
		scapaLoopCheckBox.setToolTipText(LOOPING_TOOLTIP);
		scapaLoopCheckBox.setLayoutData((new GridData()));
		scapaLoopCheckBox.addSelectionListener(mySelectionListener);
		
		Composite scapaFunctionsComposite = new Composite(executionGroup, SWT.NONE);
		//scapaFunctionsComposite.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_GREEN));
		scapaFunctionsComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		scapaFunctionsComposite.setLayout(new GridLayout(2, false));
		((GridLayout)scapaFunctionsComposite.getLayout()).marginHeight = 0;
		((GridLayout)scapaFunctionsComposite.getLayout()).marginWidth = 0;

		Label scapaFunctionsLabel = new Label(scapaFunctionsComposite, SWT.NONE);
		scapaFunctionsLabel.setAlignment(SWT.RIGHT);
		scapaFunctionsLabel.setLayoutData((new GridData()));
		((GridData)scapaFunctionsLabel.getLayoutData()).widthHint = RUNTIME_GROUP_LABEL_WIDTH;

		// Scapa Functions
		scapaFunctionsCheckBox = new Button(scapaFunctionsComposite, SWT.CHECK);
		scapaFunctionsCheckBox.setText("Contains Scapa Functions");
		scapaFunctionsCheckBox.setToolTipText(SCAPAFUNCT_TOOLTIP);
		
		// Required Files Group
		Group supportingFilesGroup = new Group(executionGroup, SWT.SHADOW_NONE);
		supportingFilesGroup.setText("Supporting Files");
		supportingFilesGroup.setLayoutData(new GridData(GridData.FILL_BOTH));
		supportingFilesGroup.setLayout(new GridLayout(2, false));
		
		additionalFilesList = new List(supportingFilesGroup, SWT.MULTI|SWT.BORDER|SWT.V_SCROLL|SWT.H_SCROLL);
		additionalFilesList.setLayoutData(new GridData(GridData.FILL_BOTH));
		additionalFilesList.setToolTipText(SUPPORTINGFILES_TOOLTIP);
				
		// Addition Files Control Composite
		Composite additionalFilesControlComposite = new Composite(supportingFilesGroup, SWT.NONE);
		//additionalFilesControlComposite.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_GREEN));
		additionalFilesControlComposite.setLayoutData(new GridData((GridData.VERTICAL_ALIGN_BEGINNING | GridData.HORIZONTAL_ALIGN_FILL)));
		additionalFilesControlComposite.setLayout(new GridLayout());
		((GridLayout)additionalFilesControlComposite.getLayout()).marginWidth = 0;		

		// Add
		addButton = new Button(additionalFilesControlComposite, SWT.PUSH);
		addButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_ADD));
		addButton.setToolTipText(ADD_TOOLTIP);
		addButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		addButton.addSelectionListener(mySelectionListener);

		// Remove
		removeButton = new Button(additionalFilesControlComposite, SWT.PUSH);
		removeButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_REMOVE));
		removeButton.setToolTipText(REMOVE_TOOLTIP);
		removeButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		removeButton.addSelectionListener(mySelectionListener);
/*
		// Recovery Configuration File
		Composite recoveryConfigFileComposite = new Composite(composite, SWT.NONE);
		recoveryConfigFileComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		recoveryConfigFileComposite.setLayout(new GridLayout(3, false));
		
		Label recoveryConfigFileLabel = new Label(recoveryConfigFileComposite, SWT.NONE);
		recoveryConfigFileLabel.setText("Recovery Configuration File:");
		
		recoveryConfigFileText = new Text(recoveryConfigFileComposite, SWT.BORDER);
		recoveryConfigFileText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		recoveryConfigFileText.setToolTipText(RECOVERYCONFIG_TOOLTIP);
		
		recoveryConfigFileButton = new Button(recoveryConfigFileComposite, SWT.PUSH);
		recoveryConfigFileButton.setText("...");
		recoveryConfigFileButton.setToolTipText(SELECTRECOVERYCONFIG_TOOLTIP);
		recoveryConfigFileButton.addSelectionListener(mySelectionListener);
*/		
	}
	
	void addRecoveryTab(TabFolder folder, String title)
	{
	    // TestComponent/Script Properties Composite		
		Composite composite = new Composite(folder, SWT.NONE);
		composite.setLayout(new GridLayout());
		
		TabItem propertiesItem = new TabItem(folder, SWT.NONE);
		propertiesItem.setText(title);
		propertiesItem.setControl(composite);
		
		// Recovery Configuration File
		Composite recoveryConfigFileComposite = new Composite(composite, SWT.NONE);
		recoveryConfigFileComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
		recoveryConfigFileComposite.setLayout(new GridLayout(1, false));
		
		Label recoveryConfigFileLabel = new Label(recoveryConfigFileComposite, SWT.NONE);
		recoveryConfigFileLabel.setText("Recovery Configuration :");
		
		recoveryConfigFileText = new Text(recoveryConfigFileComposite, SWT.H_SCROLL | SWT.V_SCROLL | SWT.BORDER | SWT.MULTI);
		recoveryConfigFileText.setLayoutData(new GridData(GridData.FILL_BOTH));
		recoveryConfigFileText.setToolTipText(RECOVERYCONFIG_TOOLTIP);

		Composite controlComposite = new Composite(composite, SWT.NONE);
		controlComposite.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_END));
		controlComposite.setLayout(new GridLayout(2, false));
		((GridLayout)controlComposite.getLayout()).marginHeight = 0;
		((GridLayout)controlComposite.getLayout()).marginWidth = 0;

		Label importLabel = new Label(controlComposite, SWT.NONE);
		importLabel.setText("Set Recovery Configuration as :");
		
		Composite buttonsComposite = new Composite(controlComposite, SWT.NONE);
		buttonsComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		buttonsComposite.setLayout(new GridLayout(3, true));
		((GridLayout)buttonsComposite.getLayout()).marginHeight = 0;
		((GridLayout)buttonsComposite.getLayout()).marginWidth = 0;

		recoveryConfigFileContentButton = new Button(buttonsComposite, SWT.PUSH);
		recoveryConfigFileContentButton.setText("File Content");
		recoveryConfigFileContentButton.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_FILL));
		recoveryConfigFileContentButton.setToolTipText(SELECTRECOVERYCONFIG_TOOLTIP);
		recoveryConfigFileContentButton.addSelectionListener(mySelectionListener);

		recoveryConfigDefaultButton = new Button(buttonsComposite, SWT.PUSH);
		recoveryConfigDefaultButton.setText("Default Content");
		recoveryConfigDefaultButton.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_FILL));
		recoveryConfigDefaultButton.setToolTipText(SELECTRECOVERYCONFIG_TOOLTIP);
		recoveryConfigDefaultButton.addSelectionListener(mySelectionListener);

		recoveryConfigFileFileButton = new Button(buttonsComposite, SWT.PUSH);
		recoveryConfigFileFileButton.setText("File Reference");
		recoveryConfigFileFileButton.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_FILL));
		recoveryConfigFileFileButton.setToolTipText(SELECTRECOVERYCONFIG_TOOLTIP);
		recoveryConfigFileFileButton.addSelectionListener(mySelectionListener);
	}

	void addSUTConnectionFileTab(TabFolder folder, String title)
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

		connectionFileCheckBox = new Button(connectionFileComposite, SWT.CHECK);
		connectionFileCheckBox.setText("Use Connection File (matching manual settings will be overidden)");
		connectionFileCheckBox.addSelectionListener(mySelectionListener);
		connectionFileCheckBox.setToolTipText(USINGCONNECTIONFILE_TOOLTIP );

		connectionFileText = new Text(connectionFileComposite, SWT.H_SCROLL | SWT.V_SCROLL | SWT.BORDER | SWT.MULTI);
		connectionFileText.setLayoutData(new GridData(GridData.FILL_BOTH));
		connectionFileText.setToolTipText(CONNECTIONFILE_TOOLTIP);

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

		connectionFileContentButton = new Button(buttonsComposite, SWT.PUSH);
		connectionFileContentButton.setText("File Content");
		connectionFileContentButton.setToolTipText(CONNECTIONFILE_TOOLTIP);
		connectionFileContentButton.addSelectionListener(mySelectionListener);
		connectionFileContentButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		connectionFileButton = new Button(buttonsComposite, SWT.PUSH);
		connectionFileButton.setText("File Reference");
		connectionFileButton.setToolTipText(CONNECTIONFILE_TOOLTIP);
		connectionFileButton.addSelectionListener(mySelectionListener);
		connectionFileButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
	}

	void addSDMConnectionFileTab(TabFolder folder, String title)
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
		
		sdmConnectionFileCheckBox = new Button(connectionFileComposite, SWT.CHECK);
		sdmConnectionFileCheckBox.setText("Use Connection File (matching manual settings will be overidden)");
		sdmConnectionFileCheckBox.addSelectionListener(mySelectionListener);
		sdmConnectionFileCheckBox.setToolTipText(USINGCONNECTIONFILE_TOOLTIP );

		sdmConnectionFileText = new Text(connectionFileComposite, SWT.H_SCROLL | SWT.V_SCROLL | SWT.BORDER | SWT.MULTI);
		sdmConnectionFileText.setLayoutData(new GridData(GridData.FILL_BOTH));
		sdmConnectionFileText.setToolTipText(CONNECTIONFILE_TOOLTIP);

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

		sdmConnectionContentButton = new Button(buttonsComposite, SWT.PUSH);
		sdmConnectionContentButton.setText("File Content");
		sdmConnectionContentButton.setToolTipText(CONNECTIONFILE_TOOLTIP);
		sdmConnectionContentButton.addSelectionListener(mySelectionListener);
		sdmConnectionContentButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));

		sdmConnectionFileButton = new Button(buttonsComposite, SWT.PUSH);
		sdmConnectionFileButton.setText("File Reference");
		sdmConnectionFileButton.setToolTipText(CONNECTIONFILE_TOOLTIP);
		sdmConnectionFileButton.addSelectionListener(mySelectionListener);
		sdmConnectionFileButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
	}

	void addSUTLoginsTab(TabFolder folder, String title)
	{
		// TestComponent/Script Properties Composite		
		Composite loginsComposite = new Composite(folder, SWT.NONE);
		loginsComposite.setLayout(new GridLayout());
		
		TabItem loginsItem = new TabItem(folder, SWT.NONE);
		loginsItem.setText(title);
		loginsItem.setControl(loginsComposite);

		// Logins file
		/*
		ThreePanelTitleComposite loginsFileComposite = new ThreePanelTitleComposite(loginsComposite, "Logins File :");
		loginsFileCheckBox = new Button(loginsFileComposite.getComposite(ThreePanelTitleComposite.LEFT), SWT.CHECK);
		loginsFileCheckBox.setToolTipText(USELOGINFILE_TOOLTIP);
		loginsFileCheckBox.addSelectionListener(mySelectionListener);
		
		loginsFileText = new Text(loginsFileComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.BORDER);
		loginsFileText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		loginsFileText.setToolTipText(LOGINFILE_TOOLTIP);
		
		loginsFileButton = new Button(loginsFileComposite.getComposite(ThreePanelTitleComposite.RIGHT), SWT.PUSH);
		loginsFileButton.setText("...");
		loginsFileButton.setToolTipText(SELECTLOGINFILE_TOOLTIP);
		loginsFileButton.addSelectionListener(mySelectionListener);
		*/
				
		Group loginsGroup = new Group(loginsComposite, SWT.NONE);
		loginsGroup.setLayoutData(new GridData(GridData.FILL_BOTH));
		loginsGroup.setLayout(new GridLayout(2, false));
		loginsGroup.setText("Login Variants");
		
		Composite checkBoxesComposite = new Composite(loginsGroup, SWT.NONE);
		checkBoxesComposite.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_BEGINNING));
		((GridData)checkBoxesComposite.getLayoutData()).horizontalSpan = 2;
		checkBoxesComposite.setLayout(new GridLayout());
		
		generaliseUsernameButton = new Button(checkBoxesComposite, SWT.CHECK);
		generaliseUsernameButton.setText("Generalize Username");
		generaliseUsernameButton.addSelectionListener(mySelectionListener);
		
		generalisePasswordButton = new Button(checkBoxesComposite, SWT.CHECK);
		generalisePasswordButton.setText("Generalize Password");
		generalisePasswordButton.addSelectionListener(mySelectionListener);
		
		generaliseExtraKeystrokesButton = new Button(checkBoxesComposite, SWT.CHECK);
		generaliseExtraKeystrokesButton.setText("Generalize Extra-Keystrokes");
		generaliseExtraKeystrokesButton.addSelectionListener(mySelectionListener);
		
		loginsTableComposite = new Composite(loginsGroup, SWT.NONE);
		loginsTableComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
		loginsTableComposite.setLayout(new GridLayout());
		((GridLayout)loginsTableComposite.getLayout()).marginHeight = 0;
		((GridLayout)loginsTableComposite.getLayout()).marginWidth = 0;
		
		//loginsTable = new LoginsTable(loginsGroup);
		//loginsTable.setLayoutData(new GridData(GridData.FILL_BOTH));
		//loginsTable.getViewer().addSelectionChangedListener(new LoginsTableSelectionChangedListener());
		//loginsTable.getViewer().getControl().addFocusListener(new LoginssTableFocusListener());
		
		Composite loginsButtonsComposite = new Composite(loginsGroup, SWT.NONE);
		loginsButtonsComposite.setLayoutData(new GridData(GridData.VERTICAL_ALIGN_BEGINNING | GridData.HORIZONTAL_ALIGN_FILL));
		loginsButtonsComposite.setLayout(new GridLayout());
		
		addLoginButton = new Button(loginsButtonsComposite, SWT.PUSH);
		addLoginButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_ADD));
		addLoginButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		addLoginButton.addSelectionListener(mySelectionListener);
		addLoginButton.setToolTipText("Add a new Login Variant");
		
		insertLoginButton = new Button(loginsButtonsComposite, SWT.PUSH);
		insertLoginButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_INSERT));
		insertLoginButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		insertLoginButton.setEnabled(false);
		insertLoginButton.addSelectionListener(mySelectionListener);
		insertLoginButton.setToolTipText("Insert a new Login Variant before the selected one");

		removeLoginButton = new Button(loginsButtonsComposite, SWT.PUSH);
		removeLoginButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_REMOVE));
		removeLoginButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		removeLoginButton.setEnabled(false);
		removeLoginButton.addSelectionListener(mySelectionListener);
		removeLoginButton.setToolTipText("Remove the selected Login Variant");
		
		loginsFileButton = new Button(loginsButtonsComposite, SWT.PUSH);
		loginsFileButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_IMPORT));
		loginsFileButton.setToolTipText(SELECTLOGINFILE_TOOLTIP);
		loginsFileButton.addSelectionListener(mySelectionListener);
		loginsFileButton.setToolTipText("Import Login Variants from a file");
		
		// Login Reuse
		loginReuseCheckBox = new Button(loginsGroup, SWT.CHECK);
		loginReuseCheckBox.setText("Allow Login Re-use");
		loginReuseCheckBox.setToolTipText(LOGINREUSE_TOOLTIP);

		// Logins Delay
		TitlePanel loginDelayComposite = new TitlePanel(loginsComposite, "Login Delay (ms) :");
		loginDelayComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		loginDelayText = new Text(loginDelayComposite, SWT.BORDER);
		loginDelayText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		loginDelayText.setToolTipText(LOGINDELAY_TOOLTIP);
		loginDelayText.addVerifyListener(verifyListener);
		loginDelayText.addModifyListener(modifyListener);
	}
	
	void addSDMConnectionTab(TabFolder folder, String title)
	{
		Composite sdmConnectionComposite = new Composite(folder, SWT.NONE);
		sdmConnectionComposite.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_FILL));
		//sdmConnectionComposite.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_CYAN));
		sdmConnectionComposite.setLayout(new GridLayout());

		TabItem editingItem = new TabItem(folder, SWT.NONE);
		editingItem.setText(title);
		editingItem.setControl(sdmConnectionComposite);

		// TabFolder
		TabFolder sdmConnectionTabFolder = new TabFolder(sdmConnectionComposite, SWT.TOP);
		sdmConnectionTabFolder.setLayoutData(new GridData(GridData.FILL_BOTH));

		// Connection Properties Composite
		Composite sdmConnectionComposite1 = new Composite(sdmConnectionTabFolder, SWT.NONE);
		//connectionComposite.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_CYAN));
		sdmConnectionComposite1.setLayout(new GridLayout());
		
		TabItem sutConnectionItem1 = new TabItem(sdmConnectionTabFolder, SWT.NONE);
		sutConnectionItem1.setText("Manual Settings");
		sutConnectionItem1.setControl(sdmConnectionComposite1);
		
		// Connect To
		ThreePanelTitleComposite sdmConnectToComposite = new ThreePanelTitleComposite(sdmConnectionComposite1, "Connect To :");
		sdmConnectToText = new Text(sdmConnectToComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.BORDER);
		sdmConnectToText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		sdmConnectToText.setToolTipText(CONNECTTO_TOOLTIP);

		// Protocol
		ThreePanelTitleComposite sdmProtocolComposite = new ThreePanelTitleComposite(sdmConnectionComposite1, "Protocol :");
		sdmProtocolCombo = new Combo(sdmProtocolComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.DROP_DOWN | SWT.READ_ONLY | SWT.BORDER);
		sdmProtocolCombo.setItems(protocols);
		sdmProtocolCombo.setToolTipText(PROTOCOL_TOOLTIP);
		sdmProtocolCombo.addSelectionListener(mySelectionListener);

		/* Connection Type
		ThreePanelTitleComposite sdmConnectionTypeComposite = new ThreePanelTitleComposite(sdmConnectionComposite, "Connection Type :");
		sdmConnectionTypeCombo = new Combo(sdmConnectionTypeComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.DROP_DOWN | SWT.READ_ONLY | SWT.BORDER);
		sdmConnectionTypeCombo.setItems(sdmConnectionTypes);
		sdmConnectionTypeCombo.setToolTipText(CONNECTTYPE_TOOLTIP);
		*/
				
		// Server Installation Directory
		ThreePanelTitleComposite sdmServerInstallationComposite = new ThreePanelTitleComposite(sdmConnectionComposite1, "Scapa Install Location :");
		sdmServerInstallationText = new Text(sdmServerInstallationComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.BORDER);
		sdmServerInstallationText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		sdmServerInstallationText.setToolTipText(SCAPAINSTALL_TOOLTIP);
		
		// Screen Resolution
		ThreePanelTitleComposite sdmScreenResolutionComposite = new ThreePanelTitleComposite(sdmConnectionComposite1, "Screen Resolution:");
		sdmResolutionWidget = new ResolutionWidget(sdmScreenResolutionComposite.getComposite(ThreePanelTitleComposite.MIDDLE));
		
		// Username
		ThreePanelTitleComposite sdmUsernameComposite = new ThreePanelTitleComposite(sdmConnectionComposite1, "Username :");
		sdmUsernameText = new Text(sdmUsernameComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.BORDER);
		sdmUsernameText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		sdmUsernameText.setToolTipText(USERNAME_TOOLTIP);
		
		// Password
		ThreePanelTitleComposite sdmPasswordComposite = new ThreePanelTitleComposite(sdmConnectionComposite1, "Password :");
		sdmPasswordText = new Text(sdmPasswordComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.BORDER);
		sdmPasswordText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		sdmPasswordText.setToolTipText(PASSWORD_TOOLTIP);
		sdmPasswordText.setEchoChar('*');
		
		// Domain
		ThreePanelTitleComposite sdmDomainComposite = new ThreePanelTitleComposite(sdmConnectionComposite1, "Domain :");
		sdmDomainText = new Text(sdmDomainComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.BORDER);
		sdmDomainText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		sdmDomainText.setToolTipText(DOMAIN_TOOLTIP);

		// Extra Keystrokes
		ThreePanelTitleComposite sdmExtraKeystrokesComposite = new ThreePanelTitleComposite(sdmConnectionComposite1, "Use Extra Keystrokes :");
		sdmExtraKeystrokesCheckBox = new Button(sdmExtraKeystrokesComposite.getComposite(ThreePanelTitleComposite.LEFT), SWT.CHECK);
		sdmExtraKeystrokesCheckBox.addSelectionListener(mySelectionListener);
		sdmExtraKeystrokesCheckBox.setToolTipText(USINGEXTRAKEYSTROKES_TOOLTIP );
		
		sdmExtraKeystrokesText = new Text(sdmExtraKeystrokesComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.BORDER);
		sdmExtraKeystrokesText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		sdmExtraKeystrokesText.setToolTipText(EXTRAKEYSTROKES_TOOLTIP );
		
		// Keystrokes Delay
		ThreePanelTitleComposite sdmKeystrokesDelayComposite = new ThreePanelTitleComposite(sdmConnectionComposite1, "Extra Keystrokes Delay :");
		sdmKeystrokesDelayText = new Text(sdmKeystrokesDelayComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.BORDER);
		sdmKeystrokesDelayText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		sdmKeystrokesDelayText.setToolTipText(KEYSTROKESDELAY_TOOLTIP);
		sdmKeystrokesDelayText.addVerifyListener(verifyListener);
		sdmKeystrokesDelayText.addModifyListener(modifyListener);
		
		// Manual Client
		ThreePanelTitleComposite sdmManualClientComposite = new ThreePanelTitleComposite(sdmConnectionComposite1, "Use Manual Client :");
		sdmManualClientCheckBox = new Button(sdmManualClientComposite.getComposite(ThreePanelTitleComposite.LEFT), SWT.CHECK);
		sdmManualClientCheckBox.addSelectionListener(mySelectionListener);
		sdmManualClientCheckBox.setToolTipText(MANUALCLIENT_TOOLTIP );
		
		sdmManualClientText = new Text(sdmManualClientComposite.getComposite(ThreePanelTitleComposite.MIDDLE), SWT.BORDER);
		sdmManualClientText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		sdmManualClientText.setToolTipText(MANUALCLIENT_TOOLTIP );

		sdmManualClientButton = new Button(sdmManualClientComposite.getComposite(ThreePanelTitleComposite.RIGHT), SWT.PUSH);
		sdmManualClientButton.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_END));
		sdmManualClientButton.setText("...");
		sdmManualClientButton.addSelectionListener(mySelectionListener);
		
		addSDMConnectionFileTab(sdmConnectionTabFolder, "Connection File");
		
		// Control Composite
		Composite sdmControlComposite = new Composite(sdmConnectionComposite, SWT.NONE);
		sdmControlComposite.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_END));
		sdmControlComposite.setLayout(new GridLayout());
		((GridLayout)sdmControlComposite.getLayout()).marginHeight = 0;
		((GridLayout)sdmControlComposite.getLayout()).marginWidth = 0;
		
		// TestConnection
		sdmVerifyButton = new Button(sdmControlComposite, SWT.PUSH);		
		sdmVerifyButton.setText("Test Connection");
		sdmVerifyButton.setToolTipText(VERIFY_TOOLTIP);
		sdmVerifyButton.addSelectionListener(mySelectionListener);
	}

	void addSDMSourceTab(TabFolder folder, String title)
	{
		Composite sourceFilesComposite = new Composite(folder, SWT.NONE);
		sourceFilesComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
		sourceFilesComposite.setLayout(new GridLayout());
		
		TabItem sdmSourceFilesItem = new TabItem(folder, SWT.NONE);
		sdmSourceFilesItem.setText(title);
		sdmSourceFilesItem.setControl(sourceFilesComposite);

		Composite editorComposite = new Composite(sourceFilesComposite, SWT.NONE);
		editorComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		editorComposite.setLayout(new GridLayout(3, false));
		
		Label editorLabel = new Label(editorComposite, SWT.NONE);
		editorLabel.setText("Script Editor Executable");

		scriptEditorText = new Text(editorComposite, SWT.BORDER);
		scriptEditorText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		specifyScriptEditorButton = new Button(editorComposite, SWT.PUSH);
		specifyScriptEditorButton.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_END));
		specifyScriptEditorButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_BROWSE));
		specifyScriptEditorButton.addSelectionListener(mySelectionListener);
		
		
		Group sourceFilesGroup = new Group(sourceFilesComposite, SWT.NONE);
		sourceFilesGroup.setLayoutData(new GridData(GridData.FILL_BOTH));
		sourceFilesGroup.setLayout(new GridLayout(2, false));
		sourceFilesGroup.setText("Script Source File(s)");
		
		sourceFilesTable = new SourceFilesTable(sourceFilesGroup);
		sourceFilesTable.setLayoutData(new GridData(GridData.FILL_BOTH));
		sourceFilesTable.getViewer().addSelectionChangedListener(new TableSelectionChangedListener());
		sourceFilesTable.getViewer().getControl().addFocusListener(new SourceFilesTableFocusListener());
		
		Composite sourceFilesButtonsComposite = new Composite(sourceFilesGroup, SWT.NONE);
		sourceFilesButtonsComposite.setLayoutData(new GridData(GridData.VERTICAL_ALIGN_BEGINNING | GridData.HORIZONTAL_ALIGN_FILL));
		sourceFilesButtonsComposite.setLayout(new GridLayout());
		
		addSourceFileButton = new Button(sourceFilesButtonsComposite, SWT.PUSH);
		addSourceFileButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_ADD));
		addSourceFileButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		addSourceFileButton.addSelectionListener(mySelectionListener);
		
		removeSourceFileButton = new Button(sourceFilesButtonsComposite, SWT.PUSH);
		removeSourceFileButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_REMOVE));
		removeSourceFileButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		removeSourceFileButton.setEnabled(false);
		removeSourceFileButton.addSelectionListener(mySelectionListener);

		editSourceFileButton = new Button(sourceFilesButtonsComposite, SWT.PUSH);
		editSourceFileButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_EDIT));
		editSourceFileButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		editSourceFileButton.setEnabled(false);
		editSourceFileButton.addSelectionListener(mySelectionListener);

	}

	public void okPressed()
	{
		try
		{
			retrieve();
			super.okPressed();
		}
		catch (ThinClientTaskCreatorException e)
		{
			MessageDialog.openConfirm(getShell(), "Problem Creating TestComponent", "Could not create a valid TestComponent.\n" + e.getMessage());
		}
	}
	
	public void display()
	{
		connectionFileCheckBox.setSelection(task.isUsingClientObject());
		connectionFileText.setText(task.getClientObjectPath());
		setConnectionFileCheckBoxDependencies();
		
		connectToText.setText(task.getConnectionName());
			
		protocolCombo.select(protocolCombo.indexOf(task.getProtocolType()));
		
		connectionTypeCombo.select((new Integer(task.getConnectionType())).intValue());
		
		serverInstallationText.setText(task.getScapaPath());
		
		String [] res = new String[2];
		res[0] = task.getHRes();
		res[1] = task.getVRes();
		resolutionWidget.setResolution(res);
		
		usernameText.setText(task.getUser());
		passwordText.setText(task.getPassword());
		domainText.setText(task.getDomainName());
		
		extraKeystrokesCheckBox.setSelection(task.isUsingKeystrokes());
		extraKeystrokesText.setText(task.getExtraKeystrokes());
		keystrokesDelayText.setText(task.getKeystrokesDelay());
		setExtraKeystrokesCheckBoxDependencies();

		manualClientText.setText(task.getManualClient());
		manualClientCheckBox.setSelection(!(manualClientText.getText().compareTo("") == 0));
	
		setManualClientCheckBoxDependencies();
		
		//////////////////////////////////////////////////////////////////////////////////////////////
		
		scapaLoopCheckBox.setSelection(task.isScapaLoop());
		scapaLoopCheckBox.setEnabled(!task.isOldStyle());
		scapaFunctionsCheckBox.setSelection(task.isScapaCalls());
		scapaFunctionsCheckBox.setEnabled(!task.isOldStyle());
		persistentSessionCheckBox.setSelection(!task.isTransientLogin());
		persistentSessionCheckBox.setEnabled(!task.isOldStyle());
		setScapaLoopCheckBoxDependencies();
		
		loginReuseCheckBox.setSelection(task.isGeneralisedUsers());
		//loginsFileCheckBox.setSelection(task.isUsingSessionGeneralisationFile());
		//loginsFileText.setText(task.getSessionGeneralisationFile());
		loginDelayText.setText(task.getLoginDelay());
		
		defaultLoginsFile = task.getSessionGeneralisationFile();
		
		generaliseUsernameButton.setSelection(task.isUsernameGeneralised());
		generalisePasswordButton.setSelection(task.isPasswordGeneralised() && task.isUsernameGeneralised());
		generaliseExtraKeystrokesButton.setSelection(task.isExtraKeystrokesGeneralised() && task.isUsernameGeneralised() && task.isUsingKeystrokes());

		String [] usernames = task.getRuntimeUsernames();
		String [] passwords = task.getRuntimePasswords();
		String [] extraKeystrokes = task.getRuntimeExtraKeystrokes();

		for (int i=0; i<usernames.length; i++)
		{
			String [] login = new String [3];
			
			login[0] = usernames[i];
			
			login[1] = "";
			if (i < passwords.length) 
				login[1] = passwords[i];

			login[2] = "";
			if (i < extraKeystrokes.length) 
				login[2] = extraKeystrokes[i];
			
			logins.add(login); 
		}
		
		setGeneralisationOptionsCheckBoxDependencies();
		
		setLoginsFileCheckBoxDependencies();
		
		
		updateCombos(task.getExecutablePath(), task.getScriptPath(), task.getInitializePath());
		
		recoveryConfigFileText.setText(task.getRecoveryConfigFile());
		setProtocolComboDependencies();  //called last as affects other dependencies

		//////////////////////////////////////////////////////////////////////////////////////////////
		//	populate SDM properties	
		sdmConnectionFileCheckBox.setSelection(task.isSDMUsingClientObject());
		sdmConnectionFileText.setText(task.getSDMClientObjectPath());
		
		sdmConnectToText.setText(task.getSDMConnectTo());
		
		sdmProtocolCombo.select(sdmProtocolCombo.indexOf(task.getSDMProtocol()));
		
		sdmServerInstallationText.setText(task.getSDMServerInstallation());
		
		String [] sdmRes = new String[2];
		sdmRes[0] = task.getSDMHRes();
		sdmRes[1] = task.getSDMVRes();
		sdmResolutionWidget.setResolution(sdmRes);
		
		sdmUsernameText.setText(task.getSDMUsername());
		sdmPasswordText.setText(task.getSDMPassword());
		sdmDomainText.setText(task.getSDMDomain());
		
		sdmExtraKeystrokesCheckBox.setSelection(task.isSDMUsingExtraKeystrokes());
		sdmExtraKeystrokesText.setText(task.getSDMExtraKeystrokes());
		sdmKeystrokesDelayText.setText(task.getSDMKeystrokesDelay());
		
		sdmManualClientCheckBox.setSelection(task.isUsingSDMManualClient());
 		sdmManualClientText.setText(task.getSDMManualClient());

		scriptEditorText.setText(task.getSDMScriptEditorPath());
		scriptEditorDefaultPath = task.getSDMScriptEditorDefaultPath();
		
		String [] scriptEditingWorkspacePaths = task.getSDMWorkspacePathsArray();
		String [] scriptEditingSDMPaths = task.getSDMSDMPathsArray();
		String [] scriptEditingPrimaryPaths = task.getSDMPrimaryPaths();
		
		for (int i=0; i<scriptEditingWorkspacePaths.length; i++)
		{
			String [] source = new String [3];
			
			source[1] = scriptEditingWorkspacePaths[i];
			
			source[2] = "";
			if (i < scriptEditingSDMPaths.length)
				source[2] = scriptEditingSDMPaths[i];
			
			source[0] = "false";
			if (i < scriptEditingSDMPaths.length)
				source[0] = scriptEditingPrimaryPaths[i];
			
			sourceFilePaths.add(source); 
		}
		sourceFilesTable.getViewer().refresh();

		setSdmExtraKeystrokesCheckBoxDependencies();
		setSdmManualClientCheckBoxDependencies();
		setSdmConnectionFileCheckBoxDependencies();		
		setSdmProtocolComboDependencies();  //called last as affects other dependencies
		
		//////////////////////////////////////////////////////////////////////////////////////////////
		
		transferFileManager.readTask(task);
		fileTransferWidget.display();
		
		for (int i=0; i<task.getSupportFilePaths().length; i++)
		{
			additionalFilesList.add(task.getSupportFilePaths()[i]);
		}		
	}
	
	public void retrieve() throws ThinClientTaskCreatorException
	{
		int selectedIndex;
				
		task.setUsingClientObject(connectionFileCheckBox.getSelection());			
		task.setClientObjectPath(connectionFileText.getText());
		task.setConnectionName(connectToText.getText());
		
		task.setProtocolType(protocolCombo.getItem(protocolCombo.getSelectionIndex()));
		task.setConnectionType("" + connectionTypeCombo.getSelectionIndex());
		task.setScapaPath(serverInstallationText.getText());

		String [] res = resolutionWidget.getResolution();
		task.setHRes(res[0]);
		task.setVRes(res[1]);
		
		task.setUser(usernameText.getText());
		task.setPassword(passwordText.getText());
		task.setDomainName(domainText.getText());
		task.setUsingKeystrokes(extraKeystrokesCheckBox.getSelection());
		task.setExtraKeystrokes(extraKeystrokesText.getText());
		task.setKeystrokesDelay(keystrokesDelayText.getText());
		task.setUsingManualClient(manualClientCheckBox.getSelection());
		task.setManualClient(manualClientText.getText());
		
		//////////////////////////////////////////////////////////////////////////////////////////////////////////

		task.setScapaLoop(scapaLoopCheckBox.getSelection());
		task.setScapaCalls(scapaFunctionsCheckBox.getSelection());
		task.setTransientLogin(!persistentSessionCheckBox.getSelection());
	
		task.setGeneralisedUsers(loginReuseCheckBox.getSelection());
		//task.setUsingSessionGeneralisationFile(loginsFileCheckBox.getSelection());
		//task.setSessionGeneralisationFile(loginsFileText.getText());
		task.setLoginDelay(loginDelayText.getText());
		
		task.setSessionGeneralisationFile(defaultLoginsFile);

		task.setUsernameGeneralised(generaliseUsernameButton.getSelection());
		task.setPasswordGeneralised(generalisePasswordButton.getSelection());
		task.setExtraKeystrokesGeneralised(generaliseExtraKeystrokesButton.getSelection());

		String [] usernames = new String[logins.size()];
		String [] passwords = new String[logins.size()];
		String [] extraKeystrokes = new String[logins.size()];
		for (int i=0; i<logins.size(); i++)
		{
			usernames[i] = ((String [])logins.get(i))[0];
			passwords[i] = ((String [])logins.get(i))[1];
			extraKeystrokes[i] = ((String [])logins.get(i))[2];
		}
		task.setRuntimeUsernames(usernames);
		task.setRuntimePasswords(passwords);
		task.setRuntimeExtraKeystrokes(extraKeystrokes);
		
		transferFileManager.writeTask(task);
		
		task.setSupportFilePaths(additionalFilesList.getItems());
		
		task.setExecutablePath(executeCombo.getText());
		task.setScriptPath(scriptCombo.getText());
		task.setInitializePath(initializationCombo.getText());
		
		task.setRecoveryConfigFile(recoveryConfigFileText.getText());

		// SDM Connection Properties /////////////////////////////////////////////////////////////
		task.setSDMUsingClientObject(sdmConnectionFileCheckBox.getSelection());
		task.setSDMClientObjectPath(sdmConnectionFileText.getText());
		
		task.setSDMConnectTo(sdmConnectToText.getText());
		
		task.setSDMProtocol(sdmProtocolCombo.getItem(sdmProtocolCombo.getSelectionIndex()));
		
		task.setSDMServerInstallation(sdmServerInstallationText.getText());
		
		String [] editingRes = sdmResolutionWidget.getResolution();
		task.setSDMHRes(editingRes[0]);
		task.setSDMVRes(editingRes[1]);

		task.setSDMUsername(sdmUsernameText.getText());
		task.setSDMPassword(sdmPasswordText.getText());
		task.setSDMDomain(sdmDomainText.getText());
		
		task.setSDMUsingExtraKeystrokes(sdmExtraKeystrokesCheckBox.getSelection());
		task.setSDMExtraKeystrokes(sdmExtraKeystrokesText.getText());
		task.setSDMKeystrokesDelay(sdmKeystrokesDelayText.getText());

		task.setUsingSDMManualClient(sdmManualClientCheckBox.getSelection());
		task.setSDMManualClient(sdmManualClientText.getText());

		// SDM Editor and Source File Properties ////////////////////////////////////////////////
		task.setSDMScriptEditorPath(scriptEditorText.getText());
		
		task.setSDMScriptEditorDefaultPath(scriptEditorDefaultPath); 
		
		String [] workspacePaths = new String[sourceFilePaths.size()];
		String [] sdmPaths = new String[workspacePaths.length];
		String [] primaryPaths = new String[workspacePaths.length];
		
		for(int i=0; i<workspacePaths.length; i++)
		{
			primaryPaths[i] = ((String[])sourceFilePaths.get(i))[0];
			workspacePaths[i] = ((String[])sourceFilePaths.get(i))[1];
			sdmPaths[i] = ((String[])sourceFilePaths.get(i))[2];
		}
		
		task.setSDMWorkspacePathsArray(workspacePaths);
		task.setSDMSDMPathsArray(sdmPaths);
		task.setSDMPrimaryPaths(primaryPaths);
	}
	
	private void setConnectionFileCheckBoxDependencies()
	{
		boolean bSelected = connectionFileCheckBox.getSelection();
		connectionFileText.setEnabled(bSelected);
		connectionFileButton.setEnabled(bSelected);
		connectionFileContentButton.setEnabled(bSelected);
	}
	
	private void setSdmConnectionFileCheckBoxDependencies()
	{
		boolean bSelected = sdmConnectionFileCheckBox.getSelection();
		sdmConnectionFileText.setEnabled(bSelected);
		sdmConnectionFileButton.setEnabled(bSelected);
		sdmConnectionContentButton.setEnabled(bSelected);
	}
	
	private void setProtocolComboDependencies()
	{
		String prot = protocolCombo.getItem(protocolCombo.getSelectionIndex());
		
		boolean noServer = prot.equals("none"); 
		
		executeButton.setImage(TestEditorImageManager.INSTANCE.getImage(noServer ? TestEditorImageManager.IMG_BROWSE : TestEditorImageManager.IMG_REMOTE_BROWSE));
		scriptButton.setImage(TestEditorImageManager.INSTANCE.getImage(noServer ? TestEditorImageManager.IMG_BROWSE : TestEditorImageManager.IMG_REMOTE_BROWSE));
		initializationButton.setImage(TestEditorImageManager.INSTANCE.getImage(noServer ? TestEditorImageManager.IMG_BROWSE : TestEditorImageManager.IMG_REMOTE_BROWSE));
		
		if (noServer)
		{
		    setConnectionPropertiesEnabled(false);
			persistentSessionCheckBox.setSelection(true);
			manualClientCheckBox.setEnabled(false);
		}
		else
		{	
		    manualClientCheckBox.setEnabled(true);
		    
			if(manualClientCheckBox.getSelection())
			{
			    setConnectionPropertiesEnabled(false);
				connectionFileCheckBox.setEnabled(true);
				verifyButton.setEnabled(true);
				setConnectionFileCheckBoxDependencies();
			}
			else
			{
				setConnectionPropertiesEnabled(true);
				
				if (prot.equals("RDP"))
				{
					connectionTypeCombo.setEnabled(false);
					connectionTypeCombo.select(0);  //select session
				}
				else
					connectionTypeCombo.setEnabled(true);
			}
		}
	    setManualClientCheckBoxDependencies();
	}
	
	private void setSdmProtocolComboDependencies()
	{
	    String prot = sdmProtocolCombo.getItem(sdmProtocolCombo.getSelectionIndex());
	    
	    if (prot.equals("none"))
		{
			setSdmConnectionPropertiesEnabled(false);
			sdmManualClientCheckBox.setEnabled(false);
		}
	    else
	    {
	        sdmManualClientCheckBox.setEnabled(true);
	        
	        if(sdmManualClientCheckBox.getSelection())
			{
			    setSdmConnectionPropertiesEnabled(false);
				sdmConnectionFileCheckBox.setEnabled(true);
				sdmVerifyButton.setEnabled(true);
				setSdmConnectionFileCheckBoxDependencies();
			}
	        else
	        {
	            setSdmConnectionPropertiesEnabled(true);	        
	        }
	    }
        setSdmManualClientCheckBoxDependencies();
	}	
	
	private void setExtraKeystrokesCheckBoxDependencies()
	{
		boolean bSelected = extraKeystrokesCheckBox.getSelection();
		extraKeystrokesText.setEnabled(bSelected);
		keystrokesDelayText.setEnabled(bSelected);
		
		if (!bSelected)
		{
			generaliseExtraKeystrokesButton.setSelection(false);
			setGeneralisationOptionsCheckBoxDependencies();
		}
	}
	
	private void setSdmExtraKeystrokesCheckBoxDependencies()
	{
		boolean bSelected = sdmExtraKeystrokesCheckBox.getSelection();
		sdmExtraKeystrokesText.setEnabled(bSelected);
		sdmKeystrokesDelayText.setEnabled(bSelected);
	}
	
	private void setManualClientCheckBoxDependencies()
	{
	    if ( manualClientCheckBox.getEnabled() && manualClientCheckBox.getSelection())
	    {
			manualClientText.setEnabled(true);
			manualClientButton.setEnabled(true);

		    setConnectionPropertiesEnabled(false);
		    protocolCombo.setEnabled(false);
		    verifyButton.setEnabled(true);
		    
			connectionFileCheckBox.setEnabled(true);
			setConnectionFileCheckBoxDependencies();
			
			extraKeystrokesCheckBox.setEnabled(true);
			setExtraKeystrokesCheckBoxDependencies();
		}
	    else
	    {
			manualClientText.setEnabled(false);
			manualClientButton.setEnabled(false);
	    }
	}
	
	private void setSdmManualClientCheckBoxDependencies()
	{
	    if ( sdmManualClientCheckBox.getEnabled() && sdmManualClientCheckBox.getSelection())
	    {
	        sdmManualClientText.setEnabled(true);
	        sdmManualClientButton.setEnabled(true);
	        
		    setSdmConnectionPropertiesEnabled(false);
		    sdmVerifyButton.setEnabled(true);
		    
		    sdmConnectionFileCheckBox.setEnabled(true);
			setSdmConnectionFileCheckBoxDependencies(); 
			
			sdmExtraKeystrokesCheckBox.setEnabled(true);
			setSdmExtraKeystrokesCheckBoxDependencies();
	    }
	    else
	    {
	        sdmManualClientText.setEnabled(false); 
	        sdmManualClientButton.setEnabled(false); 
	    }
	}
	
	private void setScapaLoopCheckBoxDependencies()
	{
		boolean loopSelected = scapaLoopCheckBox.getSelection();
	
		if (loopSelected)
		{
			scapaFunctionsCheckBox.setSelection(loopSelected);
			persistentSessionCheckBox.setSelection(loopSelected);
		}
		
		scapaFunctionsCheckBox.setEnabled(!loopSelected);
		persistentSessionCheckBox.setEnabled(!loopSelected && !(newUIProtocols[protocolCombo.getSelectionIndex()].equals("none")));				
	}
	
	
	private void setLoginsFileCheckBoxDependencies()
	{
		//boolean bSelected = loginsFileCheckBox.getSelection();
		//loginsFileText.setEnabled(bSelected);
		//loginsFileButton.setEnabled(bSelected);
	}	
	
	public void setGeneralisationOptionsCheckBoxDependencies()
	{
		if (generalisePasswordButton.getSelection() || generaliseExtraKeystrokesButton.getSelection())
		{
			generaliseUsernameButton.setEnabled(false);
			generaliseUsernameButton.setSelection(true);
		}
		else
		{
			generaliseUsernameButton.setEnabled(true);
		}
		
		if (loginsTableDisposableComposite != null) loginsTableDisposableComposite.dispose();
		
		loginsTableDisposableComposite = new Composite(loginsTableComposite, SWT.NONE);
		loginsTableDisposableComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
		loginsTableDisposableComposite.setLayout(new GridLayout());
		((GridLayout)loginsTableDisposableComposite.getLayout()).marginHeight = 0;
		((GridLayout)loginsTableDisposableComposite.getLayout()).marginWidth = 0;
		
		loginsTable = new LoginsTable(loginsTableDisposableComposite);
		loginsTable.setLayoutData(new GridData(GridData.FILL_BOTH));
		loginsTable.getViewer().addSelectionChangedListener(new TableSelectionChangedListener());
		loginsTable.getViewer().getControl().addFocusListener(new LoginsTableFocusListener());
		
		loginsTableComposite.layout(true);
		
		addLoginButton.setEnabled(loginsTable.getViewer().getTable().isEnabled());
		loginsFileButton.setEnabled(addLoginButton.isEnabled());
	}
	
	private void setConnectionPropertiesEnabled(boolean bEnable)
	{
		connectionFileCheckBox.setEnabled(bEnable);
		connectToText.setEnabled(bEnable);
		connectionTypeCombo.setEnabled(bEnable);
		serverInstallationText.setEnabled(bEnable);	
		resolutionWidget.setEnabled(bEnable);
		
		usernameText.setEnabled(bEnable);
		passwordText.setEnabled(bEnable);
		domainText.setEnabled(bEnable);
		extraKeystrokesCheckBox.setEnabled(bEnable);
		verifyButton.setEnabled(bEnable);
		
		loginReuseCheckBox.setEnabled(bEnable);
		//loginsFileCheckBox.setEnabled(bEnable);
		loginDelayText.setEnabled(bEnable);
		
		setScapaLoopCheckBoxDependencies();

		if (bEnable)
		{
			setConnectionFileCheckBoxDependencies();
			setExtraKeystrokesCheckBoxDependencies();
			setLoginsFileCheckBoxDependencies();
		}
		else
		{
			connectionFileText.setEnabled(bEnable);
			connectionFileButton.setEnabled(bEnable);
			connectionFileContentButton.setEnabled(bEnable);
			
			extraKeystrokesText.setEnabled(bEnable);
			keystrokesDelayText.setEnabled(bEnable);
			
			//loginsFileText.setEnabled(bEnable);
			//loginsFileButton.setEnabled(bEnable);
		}
	}
	
	private void setSdmConnectionPropertiesEnabled(boolean bEnable)
	{
		specifyScriptEditorButton.setImage(TestEditorImageManager.INSTANCE.getImage(bEnable ? TestEditorImageManager.IMG_REMOTE_BROWSE : TestEditorImageManager.IMG_BROWSE));
		
		sdmConnectionFileCheckBox.setEnabled(bEnable);
		sdmConnectToText.setEnabled(bEnable);
		//sdmConnectionTypeCombo.setEnabled(bEnable);
		sdmServerInstallationText.setEnabled(bEnable);	
		sdmResolutionWidget.setEnabled(bEnable);
		
		sdmUsernameText.setEnabled(bEnable);
		sdmPasswordText.setEnabled(bEnable);
		sdmDomainText.setEnabled(bEnable);
		sdmExtraKeystrokesCheckBox.setEnabled(bEnable);
		
		sdmVerifyButton.setEnabled(bEnable);

		if (bEnable)
		{
			setSdmConnectionFileCheckBoxDependencies();
			setSdmExtraKeystrokesCheckBoxDependencies();
		}
		else
		{
			sdmConnectionFileText.setEnabled(bEnable);
			sdmConnectionFileButton.setEnabled(bEnable);
			sdmConnectionContentButton.setEnabled(bEnable);
			
			sdmExtraKeystrokesText.setEnabled(bEnable);
			sdmKeystrokesDelayText.setEnabled(bEnable);					
		}
		
		sourceFilesTable.showSDM(bEnable);
	}
	
	private void updateCombos(String exe, String scr, String ini)
	{	
		executeCombo.removeAll();
		scriptCombo.removeAll();
		initializationCombo.removeAll();
		
		executeCombo.setItems(transferFileManager.getRemotePaths());
		scriptCombo.setItems(transferFileManager.getRemotePaths());
		initializationCombo.setItems(transferFileManager.getRemotePaths());

		executeCombo.setText(exe);
		scriptCombo.setText(scr);
		initializationCombo.setText(ini);
	}
	
	public boolean isLocked(String file)
	{
		if (file.equals(executeCombo.getText())) return true;
		
		if (file.equals(scriptCombo.getText())) return true;
		
		if (file.equals(initializationCombo.getText())) return true;
		
		for (int i=0; i<additionalFilesList.getItemCount(); i++)
		{
			if (file.equals(additionalFilesList.getItem(i))) return true;
		}
		return false;
	}
	
	private void getManualClient(Text manualClient)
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
	        if (file.toLowerCase().endsWith(".exe"))
	        {
			    manualClient.setText("\"" + file + "\" <ConnectionFile>");
		        
		        if (file.endsWith("RemoteView.exe"))
			    {
		            manualClient.append(" /p:\"metagent.exe\" /a:\"RDP <SessionTimeout>\"");
			    }
	        }
	        else
	        {
			    manualClient.setText("\"" + file + "\"");
	        }
		}
	}
	
	private void verifyConnection(String type) 
	{
		String[] args = new String[STARTUP_ARGS_COUNT];
		for (int i=0; i<args.length;i++) 
			args[i] = "_";

		if(type.toString().compareTo("SUT")== 0)
			setSUTConnectionArgs(args);
		else
			setSDMConnectionArgs(args);
		
		args[DELAY] = "5000"; //allows time for desktop to start before quit
		args[FUNCTION] = "verify"; //allows time for desktop to start before quit
		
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
				MessageDialog.openInformation(getShell(), "Test Connection", "Failed to connect to server. Command:[" + wrapperProcess.getArgsString() + "] exited with non-zero return code: " + wrapperProcess.getReturnCode());
				return;
	    	}
		} 
	    catch (ScapaProcessException e) 
		{		
	    	//debug msg (error msg produced by wrapper)
			MessageDialog.openInformation(getShell(), "Test Connection", "Failed to connect to server "+e);
			return;
		}	    
		MessageDialog.openInformation(getShell(), "Test Connection", "Connection Succeeded");
	}

	private void specifyFiles() 
	{
		//set the startup arguments
		String[] args = new String[STARTUP_ARGS_COUNT + 3];
		for (int i=0; i<args.length;i++) 
			args[i] = "_";

		setSUTConnectionArgs(args);
		
		String scriptName = task.getTestComponentName();
		args[INITIAL_PROG] = args[SERVER_INSTALL] +
		 "\\applications\\com.scapatech.generic.thinclient\\server\\bin\\config.exe " +
		 "\\\"" + scriptName + "\\\"" + " SetScript";

		Vector files = getSpecifiedFiles(args, scriptName);
		
		if (files.isEmpty())
			return;
	
	    updateRequiredFiles(files);
	    return;
	}
	
	private void updateRequiredFiles (Vector specifiedFiles) 
	{
		int size = executeCombo.getItemCount();            
		boolean addSupportedFiles = false;

		String exe = "";
		String scr = "";
		String ini = "";

		Vector suppFiles = new Vector ();
		for (int i=0 ; i<specifiedFiles.size() ; i++) 
		{      	 
			String filePath = ((String) specifiedFiles.elementAt(i)).trim();
			if (filePath.length()==0)
				filePath = "";
			
			switch(i)
			{
				case 0:
					exe = filePath.trim();
					break;
				case 1:
					scr = filePath.trim();
					break;
				case 2:
					ini = filePath.trim();
					break;
				default:
					addSupportedFiles = true;
					suppFiles.add(filePath.trim());
			}
				
			if (filePath.trim().length()!=0) 
			{
				transferFileManager.addFile(filePath.trim());
			} 
		}

		updateCombos(exe, scr, ini);

		if (addSupportedFiles) 
		{
			int suppFilesNumber = additionalFilesList.getItemCount();
			Vector saveModel = new Vector ();      
			
			for (int i=0; i<suppFilesNumber; i++)
				saveModel.add(additionalFilesList.getItem(i));

			for (int i=0 ; i<suppFiles.size(); i++) 
			{
				String value = (String)suppFiles.elementAt(i);
				if (!saveModel.contains(value))
					additionalFilesList.add(value);
			}
		}  
	}
	
	private void setSUTConnectionArgs(String[] args)
	{
		String runApp = "applications\\com.scapatech.generic.thinclient\\ThinRunner.exe";
		args[INTERFACE] =  "\"" + Utilities.stdPath(runApp) + "\"";	

		if (connectionFileCheckBox.getSelection())
	   		args [CLIENT_OBJECT] = connectionFileText.getText().trim().replaceAll("\"", "\\\\\"");
		else
			args[CLIENT_OBJECT] = "";
	   	
		args[PROTOCOL] = protocolCombo.getItem(protocolCombo.getSelectionIndex());		
		args[USERNAME] = usernameText.getText().trim();
		args[PASSWORD] = passwordText.getText().trim();
		args[ADDRESS] = connectToText.getText().trim();
		args[CONNECTION_TYPE] = "" + connectionTypeCombo.getSelectionIndex(); 
		args[DOMAIN] = domainText.getText().trim();
		
		if (extraKeystrokesCheckBox.getSelection())
	   		args [KEYSTROKES] = extraKeystrokesText.getText().trim();
	   	else
	   		args [KEYSTROKES] = "";
		
   		args [KEY_DELAY] = keystrokesDelayText.getText().trim();
		String [] res = resolutionWidget.getResolution();
		args[H_RES] = "" + res[0];
		args[V_RES] = "" + res[1];
		args[SERVER_INSTALL] = serverInstallationText.getText().trim();
				
		args[INITIAL_PROG] = "";
		args[DELAY] = loginDelayText.getText().trim();
		
		if (manualClientCheckBox.getSelection())
		    args[MANUAL_CLIENT] =  "\"" + manualClientText.getText().trim().replaceAll("\"", "\\\\\"") + "\"";;
	}

	private void setSDMConnectionArgs(String[] args)
	{
		String runApp = "applications\\com.scapatech.generic.thinclient\\ThinRunner.exe";
		args[INTERFACE] =  "\"" + Utilities.stdPath(runApp) + "\"";	

		if (sdmConnectionFileCheckBox.getSelection())
	   		args [CLIENT_OBJECT] = sdmConnectionFileText.getText().trim().replaceAll("\"", "\\\\\"");
		else
			args[CLIENT_OBJECT] = "";
	   	
		args[PROTOCOL] = sdmProtocolCombo.getItem(sdmProtocolCombo.getSelectionIndex());		
		args[USERNAME] = sdmUsernameText.getText().trim();
		args[PASSWORD] = sdmPasswordText.getText().trim();
		args[ADDRESS] = sdmConnectToText.getText().trim();
		args[CONNECTION_TYPE] = "0";// + sdmConnectionTypeCombo.getSelectionIndex(); 
		args[DOMAIN] = sdmDomainText.getText().trim();
		
		if (sdmExtraKeystrokesCheckBox.getSelection())
	   		args [KEYSTROKES] = sdmExtraKeystrokesText.getText().trim();
	   	else
	   		args [KEYSTROKES] = "";
		
   		args [KEY_DELAY] = sdmKeystrokesDelayText.getText().trim();
		String [] res = sdmResolutionWidget.getResolution();
		args[H_RES] = "" + res[0];
		args[V_RES] = "" + res[1];
		args[SERVER_INSTALL] = sdmServerInstallationText.getText().trim();
				
		args[INITIAL_PROG] = "";
		args[DELAY] = "1000";
		
		if (sdmManualClientCheckBox.getSelection())
		    args[MANUAL_CLIENT] =  "\"" + sdmManualClientText.getText().trim().replaceAll("\"", "\\\\\"") + "\"";
	}	
	
	private void removeSupportingFile()
	{
		//remove selected supporting file
		int select = additionalFilesList.getSelectionIndex();
		if (select != -1)
		{
			additionalFilesList.remove(select);
		}
	}

	private void addSupportingFiles()
	{
		String prot = protocolCombo.getItem(protocolCombo.getSelectionIndex());
		(new SupportingFilesDialog(getShell(), prot.equals("none"))).open();
	}
	
	private void addSourceFile()
	{
		System.out.println("firing in : \n\t" + scriptEditorDefaultPath);
		
		String protocol = sdmProtocolCombo.getItem(sdmProtocolCombo.getSelectionIndex());
		
		AddSourceFileDialog dialog = new AddSourceFileDialog(getShell(), sourceFilePaths, scriptEditorDefaultPath, protocol.equals("none"));
		dialog.open();
		
		if (dialog.getReturnCode() == AddSourceFileDialog.OK)
		{
			String [] result = dialog.getResult();
			
			if (sourceFilePaths.size() == 0) result[0] = "true";
				
			sourceFilePaths.add(dialog.getResult());
			
			sourceFilesTable.getViewer().refresh(true);
			
			scriptEditorDefaultPath = dialog.getDefaultSDMPath();
			
			System.out.println("got new default : \n\t" + scriptEditorDefaultPath);
		}
	}
	
	private void removeSourceFile()
	{
		ISelection selection = sourceFilesTable.getViewer().getSelection();
		
		if (selection.isEmpty())
		{
			MessageDialog.openError(getShell(), "Cannot Remove Source File", "No Source File is currently selected");
		}
		else
		{
			if (selection instanceof IStructuredSelection)
			{
				Object obj = ((IStructuredSelection)selection).getFirstElement();
			
				if (obj != null)
				{
					if (obj instanceof String [])
					{
						int index = sourceFilePaths.indexOf(obj);
						
						if (index >= 0)
						{
							sourceFilePaths.remove(obj);
							
							String primary = ((String[])obj)[0];
							
							sourceFilesTable.getViewer().refresh(true);
							
							while (index >= sourceFilePaths.size()) index--;
							
							if (index >= 0)
							{
								String [] newSelected = (String [])sourceFilePaths.get(index);
								
								if (primary.equals("true"));
								newSelected[0] = "true";
								sourceFilesTable.getViewer().setSelection(new StructuredSelection(newSelected));
								sourceFilesTable.getViewer().getControl().forceFocus();
							}
						}
					}
				}
			}
		}
	}
	
	private void editSourceFile()
	{
		ISelection selection = sourceFilesTable.getViewer().getSelection();
		
		if (selection.isEmpty())
		{
			MessageDialog.openError(getShell(), "Cannot Remove Source File", "No Source File is currently selected");
		}
		else
		{
			if (selection instanceof IStructuredSelection)
			{
				Object obj = ((IStructuredSelection)selection).getFirstElement();
			
				if (obj != null)
				{
					if (obj instanceof String [])
					{
						String [] sourceFile = (String [])obj;
						
						int index = sourceFilePaths.indexOf(sourceFile);
						
						if (index >= 0)
						{
							String protocol = sdmProtocolCombo.getItem(sdmProtocolCombo.getSelectionIndex());
							
							AddSourceFileDialog dialog = new AddSourceFileDialog(getShell(), sourceFilePaths, scriptEditorDefaultPath, protocol.equals("none"), sourceFilePaths.indexOf(sourceFile));
							dialog.open();
							
							if (dialog.getReturnCode() == AddSourceFileDialog.OK)
							{
								sourceFilePaths.set(index, dialog.getResult());

								sourceFilesTable.getViewer().refresh(true);
								
								scriptEditorDefaultPath = dialog.getDefaultSDMPath();
								
								System.out.println("got new default : \n\t" + scriptEditorDefaultPath);
							}
						}
					}
				}
			}
		}
	}
	
	private void getConnectionFile(String type, boolean content)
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
		fileDialog.setFilterPath(Utilities.stdPath(userFilesDir));
			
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
					if(type.toString().compareTo("SUT")== 0)
						connectionFileText.setText(resultString);
					else
						sdmConnectionFileText.setText(resultString);
				}
				catch (Exception e) 
				{
					MessageDialog.openError(getShell(), "Open File Error", "Could not read file : \n\"" + fileName + "\"\n\n" + e.getClass().getName() + "\n" + e.getMessage());
				}
			}
			else
			{
				// Push content to apporopriate text field
				if(type.toString().compareTo("SUT")== 0)
					connectionFileText.setText(fileName);
				else
					sdmConnectionFileText.setText(fileName);
			}
		}
	}
	
	private void getLoginFile()
	{
		ArrayList parameters = new ArrayList();

		try
		{
			TEMDeclareSection declare = new TEMDeclareSection(null);
			TEMParameter usernameParameter = new TEMParameter(declare, "Username");
			TEMParameter passwordParameter = new TEMParameter(declare, "Password");
			TEMParameter extraKeystrokesParameter = new TEMParameter(declare, "Extra_Keystrokes");
			
			usernameParameter.setVariant(0, "");
			passwordParameter.setVariant(0, "");
			extraKeystrokesParameter.setVariant(0, "");
			
			for (int i=0; i<logins.size(); i++)
			{
				usernameParameter.addVariant(new TEMVariant(usernameParameter, ((String [])logins.get(i))[0]));
				passwordParameter.addVariant(new TEMVariant(passwordParameter, ((String [])logins.get(i))[1]));
				extraKeystrokesParameter.addVariant(new TEMVariant(extraKeystrokesParameter, ((String [])logins.get(i))[2]));
			}
			
			parameters.add(usernameParameter);
			if (generalisePasswordButton.getSelection())
				parameters.add(passwordParameter);
			if (generaliseExtraKeystrokesButton.getSelection())
				parameters.add(extraKeystrokesParameter);
			
			ImportLoginsWizard wiz = new ImportLoginsWizard(parameters, defaultLoginsFile);
			ImportLoginsWizardDialog wizDialog = new ImportLoginsWizardDialog(getShell(), wiz);
			wizDialog.open();
			wizDialog.disposeCursor();
			
			if (wizDialog.getReturnCode() == ImportLoginsWizardDialog.OK)
			{
				defaultLoginsFile = wiz.getDefaultLoginsFile();
				
				logins.clear();
				
				int usernameCount = usernameParameter.getVariants().size();
				int passwordCount = passwordParameter.getVariants().size();
				int extraKeystrokesCount = extraKeystrokesParameter.getVariants().size();
				
				for (int i=1; i<usernameCount; i++)
				{
					String[] login = new String[3];
					
					if (i<usernameCount)
						login[0] = ((TEMVariant)usernameParameter.getVariants().get(i)).getValue();
					else 
						login[0] = "";
					
					if (i<passwordCount)
						login[1] = ((TEMVariant)passwordParameter.getVariants().get(i)).getValue();
					else 
						login[1] = "";
					
					if (i<extraKeystrokesCount)
						login[2] = ((TEMVariant)extraKeystrokesParameter.getVariants().get(i)).getValue();
					else 
						login[2] = "";

					logins.add(login);
				}
				
				setWaitCursor(true);
				loginsTable.getViewer().refresh(true);
				setWaitCursor(false);
			}
		}
		catch (TEMInvalidTestException e)
		{
			System.out.println(e);
		}
	}
	
	private void getExecuteFile()
	{
		String prot = protocolCombo.getItem(protocolCombo.getSelectionIndex());
		if (!prot.equals("none"))
		{
			specifyFiles();
			return;
		}
		
		FileDialog fileDialog = new FileDialog(getShell(), SWT.OPEN);
		fileDialog.setText("Specify Executable File");
		
		String[] extString = new String[2];
		extString[0] = "*.exe";
		extString[1] = "*.*";
		fileDialog.setFilterExtensions(extString);
		fileDialog.setFilterPath("c:\\program files\\"); 
					
		String file = fileDialog.open();

		if ( file != null )
		{	
			transferFileManager.addFile(file);
			updateCombos(file, scriptCombo.getText(), initializationCombo.getText());
		}
	}
	
	private void getScriptFile()
	{
		String prot = protocolCombo.getItem(protocolCombo.getSelectionIndex());
		if (!prot.equals("none"))
		{
			specifyFiles();
			return;
		}
		
		FileDialog fileDialog = new FileDialog(getShell(), SWT.OPEN);
		fileDialog.setText("Specify Script file");
		
		String[] extString = new String[5];
		extString[0] = "*.rob";
		extString[1] = "*.pc6";
		extString[2] = "*.wbt";
		extString[3] = "*.bat";
		extString[4] = "*.*";
		
		fileDialog.setFilterExtensions(extString);
		fileDialog.setFilterPath(Utilities.stdPath(userFilesDir));
			
		String file = fileDialog.open();

		if ( file != null )
		{
			transferFileManager.addFile(file);
			updateCombos(executeCombo.getText(), file, initializationCombo.getText());
		}
	}
	
	private void getInitializationFile()
	{
		String prot = protocolCombo.getItem(protocolCombo.getSelectionIndex());
		if (!prot.equals("none"))
		{
			specifyFiles();
			return;
		}
		
		FileDialog fileDialog = new FileDialog(getShell(), SWT.OPEN);
		fileDialog.setText("Specify Initialization File");
		
		String[] extString = new String[3];
		extString[0] = "*.bat";
		extString[1] = "*.exe";
		extString[2] = "*.*";
		fileDialog.setFilterExtensions(extString);
		fileDialog.setFilterPath(Utilities.stdPath(userFilesDir));
			
		String file = fileDialog.open();

		if ( file != null )
		{
			transferFileManager.addFile(file);
			updateCombos(executeCombo.getText(), scriptCombo.getText(), file);
		}	
	}
		
	private void setRecoveryConfigFile(boolean content)
	{
		FileDialog fileDialog = new FileDialog(getShell(), SWT.OPEN);
		fileDialog.setText("Specify Recovery Configuration File");
		
		String[] extString = new String[2];
		extString[0] = "*.cfg";
		extString[1] = "*.*";
		fileDialog.setFilterExtensions(extString);
		fileDialog.setFilterPath(Utilities.stdPath(userFilesDir));
			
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
					
					recoveryConfigFileText.setText(writer.getBuffer().toString());
				}
				catch (Exception e) 
				{
					MessageDialog.openError(getShell(), "Open File Error", "Could not read file : \n\"" + file + "\"\n\n" + e.getClass().getName() + "\n" + e.getMessage());
				}
			}
			else
			{
				recoveryConfigFileText.setText(file);
			}
		}
	}
	
	private void setDefaultRecoverySettings()
	{
		recoveryConfigFileText.setText(ThinClientTaskCreator.defaultRecoverySettings);
	}

	private void getScriptEditor()
	{
		String prot = sdmProtocolCombo.getItem(sdmProtocolCombo.getSelectionIndex());
		if (!prot.equals("none"))
		{
			String[] args = new String[STARTUP_ARGS_COUNT + 3]; 
			String scriptName = "tmp";
			
			for (int i=0; i<args.length;i++) 
				args[i] = "_";

			setSDMConnectionArgs(args);
			args[INITIAL_PROG] = args[SERVER_INSTALL] +	"\\applications\\com.scapatech.generic.thinclient\\server\\bin\\config.exe "
			+ scriptName + " SetFiles";	//initial program to run

			Vector files = getSpecifiedFiles(args, scriptName);

			if (files.size() == 0)
				return;
			
			if (files.size() != 1)
			{
				MessageDialog.openWarning(getShell(), "Script Editor", "More than one file specified, selecting last file specified");
			}	
			
			scriptEditorText.setText(files.lastElement().toString());
			return;
		}
		
		FileDialog fileDialog = new FileDialog(getShell(), SWT.OPEN);
		fileDialog.setText("Specify Script Editor");
		
		String[] extString = new String[2];
		extString[0] = "*.exe";
		extString[1] = "*.*";
		fileDialog.setFilterExtensions(extString);
		fileDialog.setFilterPath(Utilities.stdPath("..\\..\\..\\..\\..\\"));
			
		String file = fileDialog.open();

		if ( file != null )
		{
			scriptEditorText.setText(file);
		}	
	}
	
	private Vector getSpecifiedFiles(String[] args, String scriptName) 
	{
		Vector specifiedFiles = new Vector();
	
		//String filetoparse = Utilities.stdPath("projects\\" + scriptName + ".txt");
		
		String tmpdir = Utilities.getProperty("java.io.tmpdir");
		String filetoparse = tmpdir + ((tmpdir.endsWith("\\") || tmpdir.endsWith("/")) ? "" : "\\") + scriptName + ".txt";
		
		args[FUNCTION] = "pull"; 
		args[FILE_COUNT] = "1";				//the config file
		args[DELAY] = "-1";					//tells metagent to wait for the app to end
		args[CONNECTION_TYPE] = "-1";		//connect type -1, does not launch desktop 		
		args[INITIAL_FILE] = args[SERVER_INSTALL] + 
			"\\applications\\com.scapatech.generic.thinclient\\server\\scriptconfig\\" + scriptName + ".txt";
		args[INITIAL_FILE+1] = filetoparse; //local
		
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
	    		//	MessageDialog.openInformation(getShell(), "Specify Files Error", "Failed to connect to server");
	    		return specifiedFiles;
	    	}
		} 
	    catch (ScapaProcessException e) 
		{		
			//MessageDialog.openInformation(getShell(), "Specify Files Error", "Failed to connect to server "+e);
			return specifiedFiles;
		}	 

	    try
		{										 			
	    	FileInputStream fin = new FileInputStream(filetoparse);
	    	BufferedReader bin = new BufferedReader(new InputStreamReader(fin));
						
	    	String newline = bin.readLine();
	    	while(newline != null) 	
	    	{	
	    		System.out.println(newline);
    			specifiedFiles.add(newline.trim());   			
	    		newline = bin.readLine();				
	    	}
	    	fin.close();
	    	bin.close();

	    	File fooFile = new File (filetoparse);
	    	fooFile.delete();	
		} 
	    catch (Exception e) 
		{
	    	MessageDialog.openError(getShell(), "Specify Files Error", "Could not retrieve file references\n"+ e);
		}
	    return specifiedFiles;
	}
	
	private void editScript()
	{
		String local_file = "";
		String remote_file = "";
		
		if (scriptEditorText.getText().toString().compareTo("") == 0)
	    {
			MessageDialog.openError(getShell(), "Edit Script", "Script Editor not specified");
			return;
	    }
		
		boolean foundPrimary = false;
		for (int i=0; i<sourceFilePaths.size(); i++)
		{
			String[] sourceFilePath = (String [])sourceFilePaths.get(i);
			
			if (sourceFilePath[0].compareTo("true")==0)
			{
				local_file = sourceFilePath[1];
				remote_file = sourceFilePath[2];
				foundPrimary = true;
			}		   
		}
		
		if (!foundPrimary)
		{
			MessageDialog.openError(getShell(), "Edit Script", "Primary script file not specified");
			return;	
		}
		
		if (local_file.length() == 0)
		{
			MessageDialog.openError(getShell(), "Edit Script", "Primary script source file not specified");
			return;
		}
				
		local_file = ResourcesPlugin.getWorkspace().getRoot().getLocation() + local_file;
		System.out.println(local_file);
		
		String prot = sdmProtocolCombo.getItem(sdmProtocolCombo.getSelectionIndex());
		if (!prot.equals("none"))
		{
			if (remote_file.length() == 0)
		    {
				MessageDialog.openError(getShell(), "Edit Script", "Primary script, remote destination not specified");
				return;
		    }
			
			editRemoteScript(remote_file);
			return;
		}
		
		String[] args = new String[2];
		args[0] = scriptEditorText.getText().toString();
		args[1] = local_file;
		
	   	ScapaProcess wrapperProcess = new ScapaProcess(args); 	    
	    try 
		{			
	    	wrapperProcess.run(ScapaProcess.SYNC_MODE_EXIT);			
	    	int i = wrapperProcess.getReturnCode();			
	    	//if (i!=0)
				//MessageDialog.openInformation(getShell(), "Edit Script", "Scripting tool returned an error");
		} 
	    catch (ScapaProcessException e) 
		{		
			//MessageDialog.openInformation(getShell(), "Edit Script", "Failed to run scripting tool");
		}
	}
	
	private void editRemoteScript(String script)
	{
		boolean hasFailed;
		int argcount;	
		argcount = STARTUP_ARGS_COUNT + 3 + (sourceFilePaths.size() * 2);

		String[] args = new String[argcount];
		for (int i=0; i<args.length;i++) 
			args[i] = "_";

		setSDMConnectionArgs(args);
		args[FUNCTION] = "editremotescript";
		args[FILE_COUNT] = "" + sourceFilePaths.size();
		args[INITIAL_FILE] = "" + scriptEditorText.getText();
		args[INITIAL_FILE + 1] = "" + script;
		
		int offset = INITIAL_FILE + 2;
		for (int i=0; i<sourceFilePaths.size(); i++)
		{
			String[] sourceFilePath = (String [])sourceFilePaths.get(i);
			
			if (sourceFilePath[1].length() != 0 && sourceFilePath[2].length() != 0)
			{
				args[offset++] = sourceFilePath[2];//remote
				args[offset++] = ResourcesPlugin.getWorkspace().getRoot().getLocation() + sourceFilePath[1];//local
			}
		}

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
	    		//MessageDialog.openInformation(getShell(), "Edit Script", "Failed to connect to server");
	    		return;
	    	}
		} 
	    catch (ScapaProcessException e) 
		{		
			//MessageDialog.openInformation(getShell(), "Edit Script", "Failed to connect to server "+e);
			return;
		}	    
	}
	
	class ResolutionWidget extends Composite
	{
		Combo resolutionCombo;
		Text hResText;
		Text vResText;
		
		public ResolutionWidget(Composite parent)
		{
			super(parent, SWT.NONE);
			ResolutionWidgetSelectionListener myResolutionListener = new ResolutionWidgetSelectionListener();
			
			setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			setLayout(new GridLayout(2, false));
			((GridLayout)getLayout()).marginHeight = 0;			
			((GridLayout)getLayout()).marginWidth = 0;
			
			//setBackground(Display.getDefault().getSystemColor(SWT.COLOR_YELLOW));			
			
			resolutionCombo = new Combo(this, SWT.DROP_DOWN | SWT.READ_ONLY | SWT.BORDER);
			resolutionCombo.setItems(resolutions);
			resolutionCombo.setToolTipText(RESOLUTION_TOOLTIP);
			resolutionCombo.addSelectionListener(myResolutionListener);			
			
			Composite otherComposite = new Composite(this, SWT.NONE);
			//otherComposite.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_MAGENTA));
			otherComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			otherComposite.setLayout(new GridLayout(4, false));
			((GridLayout)otherComposite.getLayout()).marginHeight = 0;			
			((GridLayout)otherComposite.getLayout()).marginWidth = 0;
			
			Label hResLabel = new Label(otherComposite, SWT.NONE);
			hResLabel.setText("HRes :");
			hResLabel.setAlignment(SWT.RIGHT);
			
			hResText = new Text(otherComposite, SWT.BORDER);
			hResText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			hResText.setToolTipText(HRES_TOOLTIP);
			
			Label vResLabel = new Label(otherComposite, SWT.NONE);
			vResLabel.setText("VRes :");
			vResLabel.setAlignment(SWT.RIGHT);
			
			vResText = new Text(otherComposite, SWT.BORDER);
			vResText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			vResText.setToolTipText(VRES_TOOLTIP);
		}
		
		public String [] getResolution()
		{
			String [] res = new String[2];

			int index = resolutionCombo.getSelectionIndex();
			if (index == resOtherIdx)
			{
				res[0] = hResText.getText();
				res[1] = vResText.getText();
			}
			else
			{
				res[0] = resolutionDetails[index][0];
				res[1] = resolutionDetails[index][1];
			}
			return res;
		}
		
		public void setResolution(String [] res)
		{
			int hIndex = resOtherIdx;
			int vIndex = resOtherIdx;
			int comboIndex = resOtherIdx;
			
			for (int i=0 ; i<resolutionDetails.length ; i++) 
			{
				if (res[0].equals(resolutionDetails[i][0]))
				{
					hIndex = i;
				}
				if (res[1].equals(resolutionDetails[i][1]))
				{
					vIndex = i;
				}
			}
			
			if ((hIndex == resOtherIdx || vIndex == resOtherIdx) || (hIndex != vIndex))
			{
				resolutionDetails[resOtherIdx][0] = res[0];
				resolutionDetails[resOtherIdx][1] = res[1];
			}
			else
			{
				comboIndex = hIndex;
			}
			
			displayResolution(comboIndex);
		}
		
		public void setEnabled(boolean bEnabled)
		{
			resolutionCombo.setEnabled(bEnabled);
			if (bEnabled)
				displayResolution(resolutionCombo.getSelectionIndex());
			else
			{
				hResText.setEnabled(false);
				vResText.setEnabled(false);
			}
		}
		
		private void displayResolution(int index)
		{
			if (index == resOtherIdx)
			{
				hResText.setText(resolutionDetails[index][0]);
				vResText.setText(resolutionDetails[index][1]);
			}

			resolutionCombo.select(index);
			
			hResText.setEnabled(index == resOtherIdx);
			hResText.setEditable(index == resOtherIdx);
			vResText.setEnabled(index == resOtherIdx);
			vResText.setEditable(index == resOtherIdx);		
		}	
		
		class ResolutionWidgetSelectionListener extends SelectionAdapter
		{
			public void widgetSelected(SelectionEvent e)
			{
				//System.out.println("resolution combo selected");
				displayResolution(resolutionCombo.getSelectionIndex());	
			}
		}
	}
	
	class ThinClientTaskProcessorDialogSelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			Object source = e.getSource();
			
			if (source == connectionFileCheckBox)
			{
				setConnectionFileCheckBoxDependencies();
			}
			else if (source == connectionFileButton)
			{
				getConnectionFile("SUT", false);
			}
			else if (source == connectionFileContentButton)
			{
				getConnectionFile("SUT", true);
			}
			else if (source == protocolCombo)
			{
				setProtocolComboDependencies();
			}
			else if (source == extraKeystrokesCheckBox)
			{
				setExtraKeystrokesCheckBoxDependencies();
			}
			else if (source == manualClientCheckBox)
			{
				if(!manualClientCheckBox.getSelection())
				{
				    protocolCombo.setEnabled(true);
				    setProtocolComboDependencies();		    
				}
				setManualClientCheckBoxDependencies();
			}
			else if (source == manualClientButton)
			{
			    getManualClient(manualClientText);
			}
			else if (source == verifyButton)
			{
				verifyConnection("SUT");
			}
			else if (source == specifyFilesButton)
			{
				specifyFiles();
			}
			else if (source == addButton)
			{
				addSupportingFiles();
			}
			else if (source == removeButton)
			{
				removeSupportingFile();
			}
			else if (source == scapaLoopCheckBox)
			{
				setScapaLoopCheckBoxDependencies();
			}
			/*
			else if (source == loginsFileCheckBox)
			{
				setLoginsFileCheckBoxDependencies();
			}
			*/
			else if (source == generaliseUsernameButton)
			{
				setGeneralisationOptionsCheckBoxDependencies();
			}
			else if (source == generalisePasswordButton)
			{
				setGeneralisationOptionsCheckBoxDependencies();
			}
			else if (source == generaliseExtraKeystrokesButton)
			{
				setGeneralisationOptionsCheckBoxDependencies();
				
				if (generaliseExtraKeystrokesButton.getSelection())
				{
					if (!extraKeystrokesCheckBox.getSelection())
					{
						extraKeystrokesCheckBox.setSelection(true);
						setExtraKeystrokesCheckBoxDependencies();
					}
				}
			}
			else if (source == addLoginButton)
			{
				LoginDialog dialog = new LoginDialog(getShell());
				dialog.open();
				
				if (dialog.getReturnCode() == LoginDialog.OK)
				{
					logins.add(dialog.getLogin());

					loginsTable.getViewer().refresh();
				}
			}
			else if (source == insertLoginButton)
			{
				LoginDialog dialog = new LoginDialog(getShell());
				dialog.open();
				
				if (dialog.getReturnCode() == LoginDialog.OK)
				{
					IStructuredSelection selection = (IStructuredSelection)loginsTable.getViewer().getSelection();
					
					if (!selection.isEmpty())
					{
						Object object = selection.getFirstElement();
						
						int index = logins.indexOf(object);
						
						if (index != -1)
						{
							logins.add(index, dialog.getLogin());

							loginsTable.getViewer().refresh();
						}
					}
				}
			}
			else if (source == removeLoginButton)
			{
				IStructuredSelection selection = (IStructuredSelection)loginsTable.getViewer().getSelection();
				
				if (!selection.isEmpty())
				{
					int index = 0;
					
					Iterator iterator = selection.iterator();
					while (iterator.hasNext())
					{
						Object object = iterator.next();
						
						index = logins.indexOf(object);
						
						if (index >=0)
						{
							logins.remove(object);
						}
					}
					
					loginsTable.getViewer().refresh();
					
					while (index >= logins.size()) index--;
					
					if (index >= 0)
					{
						String [] newSelected = (String [])logins.get(index);
						
						loginsTable.getViewer().setSelection(new StructuredSelection(newSelected));
						loginsTable.getViewer().getControl().forceFocus();
					}
					
					/*
					Object object = selection.getFirstElement();
					
					int index = logins.indexOf(object);
					
					if (index >= 0)
					{
						logins.remove(object);
						loginsTable.getViewer().refresh();
						
						while (index >= logins.size()) index--;
						
						if (index >= 0)
						{
							String [] newSelected = (String [])logins.get(index);
							
							loginsTable.getViewer().setSelection(new StructuredSelection(newSelected));
							loginsTable.getViewer().getControl().forceFocus();
						}
					}
					*/
				}
			}
			else if (source == loginsFileButton)
			{
				getLoginFile();				
			}
			else if (source == executeButton)
			{
				getExecuteFile();				
			}			
			else if (source == scriptButton)
			{
				getScriptFile();				
			}			
			else if (source == initializationButton)
			{
				getInitializationFile();				
			}
			else if (source == recoveryConfigFileContentButton)
			{
			    setRecoveryConfigFile(true);				
			}
			else if (source == recoveryConfigFileFileButton)
			{
			    setRecoveryConfigFile(false);				
			}
			else if (source == recoveryConfigDefaultButton)
			{
			    setDefaultRecoverySettings();
			}
			else if (source == sdmConnectionFileCheckBox)
			{
				setSdmConnectionFileCheckBoxDependencies();
			}
			else if (source == sdmConnectionFileButton)
			{
				getConnectionFile("SDM", false);
			}
			else if (source == sdmConnectionContentButton)
			{
				getConnectionFile("SDM", true);
			}
			else if (source == sdmProtocolCombo)
			{
				setSdmProtocolComboDependencies();
			}
			else if (source == sdmExtraKeystrokesCheckBox)
			{
				setSdmExtraKeystrokesCheckBoxDependencies();
			}
			else if (source == sdmManualClientCheckBox)
			{
				if(!sdmManualClientCheckBox.getSelection())
				{
				    setSdmProtocolComboDependencies();		    
				}
		    
				setSdmManualClientCheckBoxDependencies();
			}
			else if (source == sdmManualClientButton)
			{
			    getManualClient(sdmManualClientText);
			}
			else if (source == sdmVerifyButton)
			{
				System.out.println("sdmVerifyButton");
				verifyConnection("SDM");
			}
			else if (source == addSourceFileButton)
			{
				addSourceFile();
			}			
			else if (source == removeSourceFileButton)
			{
				removeSourceFile();
			}			
			else if (source == editScriptButton)
			{
				editScript();
			}
			else if (source == specifyScriptEditorButton)
			{
				getScriptEditor();
			}
			else if (source == editSourceFileButton)
			{
				editSourceFile();
			}
			else
			{		
				System.out.print("Listener could not find widget");
				System.out.println(source);
			}
		}
	}
	
	class LoginDialog extends Dialog
	{
		String [] login;
		
		Text usernameText;
		Text passwordText;
		Text extraKeystrokesText;
		
		public LoginDialog(Shell shell)
		{
			super(shell);
		}
		
		public Control createDialogArea(Composite parent)
		{
			getShell().setText("New Login Variant");
			
			Composite mainComposite = new Composite(parent, SWT.NONE);
			mainComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
			mainComposite.setLayout(new GridLayout(2, false));
			
			Label usernameLabel = new Label(mainComposite, SWT.NONE);
			usernameLabel.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_END));
			usernameLabel.setText("Username :");
			
			usernameText = new Text(mainComposite, SWT.BORDER);
			usernameText.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_FILL));
			((GridData)usernameText.getLayoutData()).widthHint = 120;
			
			if (generalisePasswordButton.getSelection())
			{
				Label passwordLabel = new Label(mainComposite, SWT.NONE);
				passwordLabel.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_END));
				passwordLabel.setText("Password :");
				
				passwordText = new Text(mainComposite, SWT.BORDER);
				passwordText.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_FILL));
				passwordText.setEchoChar('*');
			}
			
			if (generaliseExtraKeystrokesButton.getSelection())
			{
				Label extraKeystrokesLabel = new Label(mainComposite, SWT.NONE);
				extraKeystrokesLabel.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_END));
				extraKeystrokesLabel.setText("Extra Keystrokes :");
				
				extraKeystrokesText = new Text(mainComposite, SWT.BORDER);
				extraKeystrokesText.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_FILL));
			}
			
			return mainComposite;
		}
		
		public void okPressed()
		{
			if (usernameText.getText().trim().equals(""))
			{
				MessageDialog.openError(getShell(), "Invalid Login", "Username cannot be blank");
				usernameText.forceFocus();
			}
			else
			{
				String username = usernameText.getText();
				
				String password = "";
				if (passwordText != null) password = passwordText.getText();
				
				String extraKeystrokes = "";
				if (extraKeystrokesText != null) extraKeystrokes = extraKeystrokesText.getText();
				
				login = new String[]{username, password, extraKeystrokes};
				super.okPressed();
			}
		}
		
		public String [] getLogin()
		{
			return login;
		}
	}
	
	class FileComboFocusListener extends FocusAdapter
	{
		public void focusLost(FocusEvent event)
		{
			Object src = event.getSource();
			
			if (src instanceof Combo)
			{
				transferFileManager.addTransferFile(((Combo)src).getText());
				
				updateCombos(executeCombo.getText(), scriptCombo.getText(), initializationCombo.getText());
			
				//System.out.println(((Combo)src).getText() + "\n" + event + "\n focus : " + ((Combo)src).isFocusControl());
			}
		}
	}

	class FileComboModifyListener implements ModifyListener
	{
		public void modifyText(ModifyEvent event)
		{
			Object src = event.getSource();
			
			if (src instanceof Combo)
			{
				System.out.println(((Combo)src).getText() + "\n" + event + "\n focus : " + ((Combo)src).isFocusControl());
			}
		}
	}
	
	class SupportingFilesDialog extends Dialog
	{
		List filesList;
		Text addFileText;
		Button	additionalFilesButton;
		boolean bVal;
		public SupportingFilesDialog(Shell shell, boolean bValue)
		{
			super(shell);	
			setShellStyle(super.getShellStyle() | SWT.RESIZE);
			this.bVal = bValue;
		}
		
		public Control createDialogArea(Composite parent)
		{
			getShell().setText("Add Supporting files");
			
			SupportingFilesDialogSelectionListener supportFilesSelectionListener = new SupportingFilesDialogSelectionListener();
			
			Composite composite = new Composite(parent, SWT.NONE);
			composite.setLayout(new GridLayout());
			composite.setLayoutData(new GridData(GridData.FILL_BOTH));
			
			Label selectFilesLabel= new Label(composite, SWT.NONE);
			selectFilesLabel.setText("Select Files(s) :");
			
			filesList = new List(composite, SWT.MULTI|SWT.BORDER|SWT.V_SCROLL|SWT.H_SCROLL);
			filesList.setLayoutData(new GridData(GridData.FILL_BOTH));
			filesList.setItems(transferFileManager.getRemotePaths());
			filesList.addSelectionListener(supportFilesSelectionListener);
			
			Label addFileLabel = new Label(composite, SWT.NONE);
			addFileLabel.setText("Add New File :");
			
			Composite addComposite = new Composite(composite, SWT.NONE);
			addComposite.setLayout(new GridLayout(2, false));
			addComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			GridData gridData = new GridData();
	 		gridData.horizontalAlignment = GridData.FILL;
	 		gridData.grabExcessHorizontalSpace = true;
	 		
	 		
			addFileText = new Text(addComposite, SWT.BORDER);
			addFileText.setLayoutData(gridData);
			
			additionalFilesButton = new Button(addComposite, SWT.PUSH);
			additionalFilesButton.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_END));
			additionalFilesButton.setText("...");
			additionalFilesButton.addSelectionListener(supportFilesSelectionListener);
			additionalFilesButton.setVisible(bVal);
			
			return composite;
		}
	
		public void okPressed()
		{
			try
			{
				retrieveSupportingFiles();
				super.okPressed();
			}
			catch (ThinClientTaskCreatorException e)
			{
				MessageDialog.openConfirm(getShell(), "Problem Retrieving Additionl Files", "Could not retieve Additional Files\n" + e.getMessage());
			}
		}	
		
		public void retrieveSupportingFiles() throws ThinClientTaskCreatorException
		{
			String[] selection = filesList.getSelection();
			int noSelectedFiles = filesList.getSelectionCount();
			
			for (int i=0; i<noSelectedFiles; i++)
			{
				System.out.println(selection[i]);
				
				boolean found = false;
				int fileno = 0;
				int noAdditionlFiles = additionalFilesList.getItemCount();
				
				while (!found && fileno < noAdditionlFiles)
				{
					if (selection[i].compareTo(additionalFilesList.getItem(fileno))==0)
						found = true;

					fileno ++;
				}

				if (!found)
					additionalFilesList.add(selection[i]);
			}
			
			//add text field if not already in list 
			if (addFileText.getText().compareTo("") != 0)
			{
				transferFileManager.addFile(addFileText.getText());
				
				boolean found = false;
				int fileno = 0;
				int noAdditionlFiles = additionalFilesList.getItemCount();
							
				while (!found && fileno < noAdditionlFiles)
				{
					if (addFileText.getText().compareTo(additionalFilesList.getItem(fileno))==0)
						found = true;

					fileno ++;
				}

				if (!found)
					additionalFilesList.add(addFileText.getText());
			}	
			
			updateCombos(executeCombo.getText(), scriptCombo.getText(), initializationCombo.getText());
		}
		
		public void updateAddFileText()
		{
			int select = filesList.getSelectionIndex();
			
			if (filesList.getSelectionCount() == 1)
			{
				//if only one selection update text
				String[] selection = filesList.getSelection();
				addFileText.setText(selection[0].toString());
			}	
		}
		
		class SupportingFilesDialogSelectionListener extends SelectionAdapter
		{
			public void widgetSelected(SelectionEvent e)
			{
				Object source = e.getSource();
				if(source==additionalFilesButton)
				{
					FileDialog fileDialog = new FileDialog(getShell(), SWT.OPEN);
					fileDialog.setText("Specify Supporting File");
					
					String[] extString = new String[2];
					extString[0] = "*.txt";
					extString[1] = "*.*";
					fileDialog.setFilterExtensions(extString);
					fileDialog.setFilterPath(Utilities.stdPath(userFilesDir));
					
					
					String file = fileDialog.open();
					
					if(file!=null)
					{
						addFileText.setText(file);
					}					
				}
				else
				{
					//existing file selected, update text field
					updateAddFileText();
				}
				
			}
		}
	}

	class SourceFilesTable extends LegacyTableAdapter
	{
		public static final int PRIMARY_COLUMN = 0;
		public static final int LOCAL_COLUMN = 1;
		public static final int REMOTE_COLUMN = 2;
		
		boolean showSDM = true;
		
	    public SourceFilesTable(Composite parent)
	    {
	        super(parent);
	        
	        setColumnNames(new String[]{"Primary", "Path in local Workspace", "Path on SDM"});
			setColumnTypes(new int[]{BOOLEAN, TEXT, TEXT});
			autoSizeOnContents = new boolean[]{false, true, true};
			columnExpands = new boolean[]{false, true, true};

	    	configure();
	    	
	    	enablePopupMenu();
	    }
	    
		public void fillContributionManager(IContributionManager manager)
		{
			manager.add(new ExportToCSVAction(this));
		}
	    
	    public void showSDM(boolean b)
	    {
	    	showSDM = b;
	    	viewer.refresh(true);
	    }
	    
		public Object[] getElements(Object inputObject)
		{
			System.out.println("Elements " + sourceFilePaths.size());
			return sourceFilePaths.toArray();
		}
		
		public String getColumnText(Object element, int column)
		{
			if (element instanceof String[])
			{
				if (((String[])element).length == 3)
				{
					switch (column)
					{
						case PRIMARY_COLUMN:
							return "";
							
						case LOCAL_COLUMN:
							return ((String[])element)[LOCAL_COLUMN];
							
						case REMOTE_COLUMN:
							return showSDM ? ((String[])element)[REMOTE_COLUMN] : "n/a";
					}
				}
			}
			
			return super.getColumnText(element, column);
		}
		
		public Image getColumnImage(Object element, int column)
		{
			if (element instanceof String[])
			{
				if (((String[])element).length == 3)
				{
					if (column == PRIMARY_COLUMN)
						return TestEditorImageManager.INSTANCE.getImage(((new Boolean(((String[])element)[column])).booleanValue()) ? TestEditorImageManager.IMG_RADIO_ON : TestEditorImageManager.IMG_RADIO_OFF);
				}
			}
			
			return super.getColumnImage(element, column);
		}
		
		public Object getValue(Object element, String property)
		{
			if (element instanceof String[])
			{
				if (((String[])element).length == 3)
				{
					if (getColumn(property) == PRIMARY_COLUMN)
						return new Boolean(((String[])element)[0]);
				}
			}
			
			return super.getValue(element, property);
		}
		
		public void valueChanged(Object element, int column, String newValue)
		{
			if (element instanceof String[])
			{
				if (((String[])element).length == 3)
				{
					if (column == LOCAL_COLUMN || column == REMOTE_COLUMN)
					{
						((String[])element)[column] = newValue;
					}
				}
			}
		}

		public void valueChanged(Object element, int column, Boolean newValue)
		{
			if (element instanceof String[])
			{
				if (((String[])element).length == 3)
				{
					if (column == PRIMARY_COLUMN)
					{
						((String[])element)[column] = newValue.toString();
						
						if (newValue.booleanValue())
						{
							for (int i=0; i<sourceFilePaths.size(); i++)
							{
								String [] sourceFilePath = (String [])sourceFilePaths.get(i);
								
								if (sourceFilePath != element)
								{
									sourceFilePath[0] = "false";
								}
							}
						}
						
						boolean allFalse = true;
						
						for (int i=0; i<sourceFilePaths.size(); i++)
						{
							if ((new Boolean(((String [])sourceFilePaths.get(i))[0])).booleanValue())
							{
								allFalse = false;
								break;
							}
						}
						
						if (allFalse) ((String[])element)[column] = "true";
						
						viewer.refresh(true);
					}
				}
			}
		}
		
		public boolean canModify(Object element, String property) 
		{
			int column = getColumn(property);
			
			if (column == LOCAL_COLUMN || column == REMOTE_COLUMN)
			{
				((TextCellEditor)viewer.getCellEditors()[column]).getControl().addFocusListener(new SourceFilesTableFocusListener());
				
				if (column == REMOTE_COLUMN && !showSDM) return false;
			}

			return super.canModify(element, property);
		}

	}
	
	class LoginsTable extends LegacyTableAdapter
	{
		public static final int INDEX_COLUMN = 0;
		public static final int USERNAME_COLUMN = 1;
		public static final int THIRD_COLUMN = 2;
		public static final int FOURTH_COLUMN = 3;
		
	    public LoginsTable(Composite parent)
	    {
	        super(parent, SWT.FULL_SELECTION | SWT.MULTI);
	        
	        if (generaliseUsernameButton.getSelection())
	        {
		        if (generalisePasswordButton.getSelection() && generaliseExtraKeystrokesButton.getSelection())
		        {
			        setColumnNames(new String[]{"Login", "Username", "Password", "Extra Keystrokes"});
					setColumnTypes(new int[]{LABEL, TEXT, TEXT, TEXT});
					autoSizeOnContents = new boolean[]{false, true, true, true};
					columnExpands = new boolean[]{false, true, true, true};
		        }
		        else if (generalisePasswordButton.getSelection())
		        {
			        setColumnNames(new String[]{"Login", "Username", "Password"});
					setColumnTypes(new int[]{LABEL, TEXT, TEXT});
					autoSizeOnContents = new boolean[]{false, true, true};
					columnExpands = new boolean[]{false, true, true};
		        }
		        else if (generaliseExtraKeystrokesButton.getSelection())
		        {
			        setColumnNames(new String[]{"Login", "Username", "Extra Keystrokes"});
					setColumnTypes(new int[]{LABEL, TEXT, TEXT});
					autoSizeOnContents = new boolean[]{false, true, true};
					columnExpands = new boolean[]{false, true, true};
		        }
		        else
		        {
			        setColumnNames(new String[]{"Login", "Username"});
					setColumnTypes(new int[]{LABEL, TEXT});
					autoSizeOnContents = new boolean[]{false, true};
					columnExpands = new boolean[]{false, true};
		        }
	        }
	        else
	        {
		        setColumnNames(new String[]{"Login"});
				setColumnTypes(new int[]{LABEL});
				autoSizeOnContents = new boolean[]{false};
				columnExpands = new boolean[]{false};
				
				getViewer().getTable().setEnabled(false);
	        }

	    	configure();
	    	
	    	enablePopupMenu();
	    }
	    
		public void fillContributionManager(IContributionManager manager)
		{
			manager.add(new ExportToCSVAction(this));
		}
	    
		public Object[] getElements(Object inputObject)
		{
			return logins.toArray();
		}
		
		public String getColumnText(Object element, int column)
		{
			if (element instanceof String[])
			{
				if (((String[])element).length == 3)
				{
					switch (column)
					{
						case INDEX_COLUMN:
							return generaliseUsernameButton.getSelection() ? "" + (logins.indexOf(element) + 1) : "";
							
						case USERNAME_COLUMN:
							return ((String[])element)[0];
							
						case THIRD_COLUMN:
							if (generalisePasswordButton.getSelection())
							{
								String password = ((String[])element)[1];
								String mask = "";
								for (int i=0; i<password.length(); i++)
									mask += "*";
								return mask;
							}
							else
							{
								return ((String[])element)[2];
							}
						case FOURTH_COLUMN:
							return ((String[])element)[2];
					}
				}
			}
			
			return super.getColumnText(element, column);
		}
		
		public Object getValue(Object element, String property)
		{
			return (getColumn(property) == THIRD_COLUMN && generalisePasswordButton.getSelection()) ? ((String[])element)[2] : super.getValue(element, property);
		}
		
		public void valueChanged(Object element, int column, String newValue)
		{
			if (element instanceof String[])
			{
				if (((String[])element).length == 3)
				{
					switch (column)
					{
						case USERNAME_COLUMN:
							((String[])element)[0] = newValue;
							break;
							
						case THIRD_COLUMN:
							((String[])element)[generalisePasswordButton.getSelection() ? 1 : 2] = newValue;
							break;

						case FOURTH_COLUMN:
							((String[])element)[2] = newValue;
							break;
					}
				}
			}
		}
		
		public void configure()
		{
			super.configure();
			
			if (generalisePasswordButton.getSelection())
			{
				((Text)viewer.getCellEditors()[THIRD_COLUMN].getControl()).setEchoChar('*');
			}
		}

		public boolean canModify(Object element, String property) 
		{
			int column = getColumn(property);
			
			if (column == USERNAME_COLUMN || column == THIRD_COLUMN || column == FOURTH_COLUMN)
			{
				((TextCellEditor)viewer.getCellEditors()[column]).getControl().addFocusListener(new LoginsTableFocusListener());
			}

			return super.canModify(element, property);
		}
	}

	class LoginsTableFocusListener extends FocusAdapter
	{
		public void focusLost(FocusEvent event)
		{
			if (!removeLoginButton.isFocusControl() && !insertLoginButton.isFocusControl())
			{
				removeLoginButton.setEnabled(false);
				insertLoginButton.setEnabled(false);
			}
		}
		
		public void focusGained(FocusEvent event)
		{
			removeLoginButton.setEnabled(!loginsTable.getViewer().getSelection().isEmpty());
			insertLoginButton.setEnabled(removeLoginButton.isEnabled());
		}
	}

	class SourceFilesTableFocusListener extends FocusAdapter
	{
		public void focusLost(FocusEvent event)
		{
			if (!removeSourceFileButton.isFocusControl() && !editSourceFileButton.isFocusControl())
			{
				removeSourceFileButton.setEnabled(false);
				editSourceFileButton.setEnabled(false);
			}
		}
		
		public void focusGained(FocusEvent event)
		{
			removeSourceFileButton.setEnabled(!sourceFilesTable.getViewer().getSelection().isEmpty());
			editSourceFileButton.setEnabled(removeSourceFileButton.isEnabled());
		}
	}

	class TableSelectionChangedListener implements ISelectionChangedListener
	{
		public void selectionChanged(SelectionChangedEvent event)
		{
			Object src = event.getSource();
			
			if (src == sourceFilesTable.getViewer())
			{
				removeSourceFileButton.setEnabled(!event.getSelection().isEmpty());
				editSourceFileButton.setEnabled(!event.getSelection().isEmpty());
			}
			else if (src == loginsTable.getViewer())
			{
				removeLoginButton.setEnabled(!event.getSelection().isEmpty());
				insertLoginButton.setEnabled(!event.getSelection().isEmpty());
			}
		}
	}

	public void disposeWaitCursor()
	{
		if (waitCursor != null) waitCursor.dispose();
	}
	
	public void setWaitCursor(boolean wait)
	{
		try
		{
			if (wait && waitCursor == null)
				waitCursor = new Cursor(getShell().getDisplay(), SWT.CURSOR_WAIT);
			
			getDialogArea().setCursor(wait ? waitCursor : null);
		}
		catch (NullPointerException e){}
	}
	
	class ThinClientTaskProcessorDialogNumericVerifyListener implements VerifyListener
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
	
	class ThinClientTaskProcessorDialogModifyListener implements ModifyListener
	{
		public void modifyText(ModifyEvent event)
		{
			Object source = event.getSource();

			if (source instanceof Text)
			{
				String delay = ((Text)source).getText().trim();
				if (delay.length() == 0)
				{
					delay = "0";
				}
				try
				{
					Integer.parseInt(delay);
				}
				catch (Exception e)
				{
					delay = "0";
				}
				if (!delay.equals(((Text)source).getText()))
				{
					((Text)source).setText(delay);
				}
			}
		}
	}
}








