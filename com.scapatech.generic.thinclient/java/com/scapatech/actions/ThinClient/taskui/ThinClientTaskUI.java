package com.scapatech.actions.ThinClient.taskui;

import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabItem;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Label;

import com.scapatech.actions.ThinClient.model.ThinClientTask;
import com.scapatech.actions.ThinClient.model.properties.ConnectionTypeTaskProperty;
import com.scapatech.actions.ThinClient.taskui.properties.DataBigTextPropertyEditor;
import com.scapatech.actions.ThinClient.taskui.properties.ListTextPropertyEditor;
import com.scapatech.actions.ThinClient.taskui.properties.PropertiesTable;
import com.scapatech.actions.ThinClient.taskui.variance.VariantsUIDialog;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.models.dirtiable.DirtiableImpl;
import com.scapatech.testeditor.models.testcomponent.taskproperties.DataTextProperty;
import com.scapatech.testeditor.models.testcomponent.taskproperties.ITaskProperty;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.TitlePanel;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.DeclareDisplayer;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.DeclareNavigator;
import com.scapatech.ui.widgets.PersistedSashForm;
import com.scapatech.ui.widgets.PersistedTabFolder;
import com.scapatech.ui.widgets.dialogsettings.IDialogSettingsProvider;
import com.scapatech.ui.widgets.dialogsettings.NullDialogSettings;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.ui.widgets.iui.UICheckPropertyEditor;
import com.scapatech.ui.widgets.sections.SectionedItem;
import com.scapatech.ui.widgets.sections.Sections;
import com.scapatech.utils.iui.element.UIElementAdapter;
import com.scapatech.utils.iui.properties.IUIProperty;
import com.scapatech.utils.iui.properties.UICheckProperty;

public class ThinClientTaskUI extends Composite implements IDialogSettingsProvider, DeclareDisplayer
{
	static final String SHOW_VARIANCE = "show_variance";
	
	ScapaDialogSettings settings;
	
	boolean showVariance = true;
	
	ThinClientTask task;
	String uniqueSettingsId;
	
	PersistedTabFolder sessionTabber, scriptTabber;
	Combo vdiCombo;
	PropertiesTable [] tables;
	Composite declareComposite;
	DeclareNavigator declareNavigator;
	Button editVariantsButton;
	
	TaskUICheckPropertyEditor persistentSessionEditor, instrumentedScriptEditor, loopedScriptEditor, useExtraKeystrokesEditor;
	
	DataBigTextPropertyEditor clientPathEditor, preLaunchPathEditor, connectionFileEditor, initialisationFileEditor, finalisationFileEditor, scriptExecutableEditor, scriptArgumentsEditor, scriptRecoveryCommandEditor, recoveryConfigEditor;
	
	ListTextPropertyEditor scriptSupportFilesEditor, scriptListEditor; 
	
	TaskUISelectionListener selectionListener = new TaskUISelectionListener();
	
	public ThinClientTaskUI(Composite parent, ThinClientTask tct, String uniqueSettingsId) throws TEMInvalidTestException
	{
		super(parent, SWT.NONE);
		
		Composite spacer = null;
		
		task = tct;
		this.uniqueSettingsId = (uniqueSettingsId += "\\" + getClass().getSimpleName());
		
		settings = new ScapaDialogSettings(this, uniqueSettingsId);
		
		getSettings().open();
		
		setLayout(new GridLayout());
		((GridLayout)getLayout()).marginWidth = 0;
		((GridLayout)getLayout()).marginHeight = 0;
		((GridLayout)getLayout()).verticalSpacing = 0;
		
		String[] vdiNames = task.getVDINames();
		
		if (vdiNames.length > 1)
		{
			vdiCombo = new Combo(new TitlePanel(this, "Session Type:"), SWT.DROP_DOWN | SWT.READ_ONLY | SWT.BORDER);
			vdiCombo.setItems(vdiNames);
			vdiCombo.select(task.getVDI());
			if (task.isReadOnly())
				vdiCombo.setEnabled(false);
			else
				vdiCombo.addSelectionListener(selectionListener);
		}
		else if (vdiNames.length == 1)
		{
			TitlePanel tp = new TitlePanel(this, "Session Type ");
			Label label = new Label(tp, SWT.NONE);			
			label.setText(vdiNames[0]);
			tp.getLabel().setForeground(Display.getDefault().getSystemColor(SWT.COLOR_DARK_GRAY));
		}
		
		spacer = new Composite(this, SWT.NONE);
		spacer.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		spacer.setLayout(new GridLayout(2, false));
		((GridLayout)spacer.getLayout()).horizontalSpacing = 20;

		persistentSessionEditor = new TaskUICheckPropertyEditor(spacer);
		
		if (!task.isReadOnly())
			((Button)persistentSessionEditor.getWidget()).addSelectionListener(selectionListener);

		Composite scriptFunctionsSpacer = new Composite(spacer, SWT.NONE);
		scriptFunctionsSpacer.setLayout(new GridLayout(2, false));
		((GridLayout)scriptFunctionsSpacer.getLayout()).marginWidth = 0;
		((GridLayout)scriptFunctionsSpacer.getLayout()).marginHeight = 0;

		instrumentedScriptEditor = new TaskUICheckPropertyEditor(scriptFunctionsSpacer);
		loopedScriptEditor = new TaskUICheckPropertyEditor(scriptFunctionsSpacer);
		if (!task.isReadOnly())
		{
			((Button)instrumentedScriptEditor.getWidget()).addSelectionListener(selectionListener);
			((Button)loopedScriptEditor.getWidget()).addSelectionListener(selectionListener);
		}
		
		CTabItem tabItem = null;		
		
		Sections sections = new Sections(this, uniqueSettingsId);
		sections.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		SectionedItem login = new SectionedItem(sections);
		login.setText("Login");
		
		SectionedItem client = new SectionedItem(sections);
		client.setText("Client");
		
		SectionedItem session = new SectionedItem(sections);
		session.setText("Session");

		SectionedItem script = new SectionedItem(sections);
		script.setText("Script");
		
		SectionedItem recoveryConfig = null;
		if (!task.recoveryConfigOk())
		{
			recoveryConfig = new SectionedItem(sections);
			recoveryConfig.setText("Recovery Config");
		}

		sections.itemsAdded();

		tables = new PropertiesTable[ThinClientTask.SECTIONS];

		// Login
		PersistedSashForm loginSash = new PersistedSashForm(login.getContent(), SWT.VERTICAL, uniqueSettingsId == null ? null : (uniqueSettingsId + "\\Login"), new int[]{65,35});
		tables[ThinClientTask.LOGIN_SECTION] = new PropertiesTable(this, loginSash.getSashForm(), ThinClientTask.LOGIN_SECTION);
		spacer = new Composite(loginSash.getSashForm(), SWT.NONE);
		spacer.setLayout(new GridLayout());
		((GridLayout)spacer.getLayout()).marginWidth = 0;
		((GridLayout)spacer.getLayout()).marginHeight = 0;
		((GridLayout)spacer.getLayout()).marginBottom = 3;
		connectionFileEditor = new DataBigTextPropertyEditor(this, spacer, true);
		connectionFileEditor.setLayoutData(new GridData(GridData.FILL_BOTH));

		
		// Client
		PersistedSashForm clientSash = new PersistedSashForm(client.getContent(), SWT.VERTICAL, uniqueSettingsId == null ? null : (uniqueSettingsId + "\\Client"), new int[]{25,25,50});
		preLaunchPathEditor = new DataBigTextPropertyEditor(this, clientSash.getSashForm(), true);
		clientPathEditor = new DataBigTextPropertyEditor(this, clientSash.getSashForm(), true);
		//tables[ThinClientTask.CLIENT_ADVANCED_SECTION] = new PropertiesTable(this, clientAdvanced.getContent(), ThinClientTask.CLIENT_ADVANCED_SECTION);
		tables[ThinClientTask.CLIENT_SECTION] = new PropertiesTable(this, clientSash.getSashForm(), ThinClientTask.CLIENT_SECTION);
		
		
		// Session

		/*
		Composite sessionWidget = new Composite(session.getContent(), SWT.NONE);
		sessionWidget.setLayout(new GridLayout());
		//((GridLayout)scriptFunctionsSpacer.getLayout()).marginWidth = 5;
		//((GridLayout)scriptFunctionsSpacer.getLayout()).marginHeight = 0;

		persistentSessionEditor = new TaskUICheckPropertyEditor(sessionWidget);
		if (!task.isReadOnly())
			((Button)persistentSessionEditor.getWidget()).addSelectionListener(selectionListener);

		sessionTabber = new PersistedTabFolder(sessionWidget, SWT.TOP, uniqueSettingsId == null ? null : (uniqueSettingsId + "\\Session"));
		sessionTabber.setLayoutData(new GridData(GridData.FILL_BOTH));
		*/
		
		sessionTabber = new PersistedTabFolder(session.getContent(), SWT.TOP, uniqueSettingsId == null ? null : (uniqueSettingsId + "\\Session"));
		
		tabItem = new CTabItem(sessionTabber.getTabFolder(), SWT.NONE);
		tabItem.setText("Startup");
		PersistedSashForm sessionStartupSash = new PersistedSashForm(sessionTabber.getTabFolder(), SWT.VERTICAL, uniqueSettingsId == null ? null : (uniqueSettingsId + "\\Session\\Startup"), new int[]{60,40});
		Composite sessionStartupComposite = new Composite(sessionStartupSash.getSashForm(), SWT.NONE);
		sessionStartupComposite.setLayout(new GridLayout());
		((GridLayout)sessionStartupComposite.getLayout()).marginWidth = 0;
		((GridLayout)sessionStartupComposite.getLayout()).marginHeight = 0;
		spacer = new Composite(sessionStartupComposite, SWT.NONE);
		spacer.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		spacer.setLayout(new GridLayout());
		((GridLayout)spacer.getLayout()).marginHeight = 0;
		((GridLayout)spacer.getLayout()).marginTop = 3;
		
		useExtraKeystrokesEditor = new TaskUICheckPropertyEditor(spacer);
		useExtraKeystrokesEditor.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		((Button)useExtraKeystrokesEditor.getWidget()).addSelectionListener(selectionListener);
		tables[ThinClientTask.SESSION_STARTUP_SECTION] = new PropertiesTable(this, sessionStartupComposite, ThinClientTask.SESSION_STARTUP_SECTION);
		tables[ThinClientTask.SESSION_STARTUP_SECTION].setLayoutData(new GridData(GridData.FILL_BOTH));
		if (task.getScriptCallName().equals(ThinClientTask.SCRIPT_CALL) || task.getInitializeCallName().equals(ThinClientTask.SESSIONSTART_CALL))
			initialisationFileEditor = new DataBigTextPropertyEditor(this, sessionStartupSash.getSashForm(), true);
		sessionStartupSash.setDisabledAutoResizeControl(sessionStartupComposite);
		sessionStartupSash.sashesAdded();
		tabItem.setControl(sessionStartupSash);

		tabItem = new CTabItem(sessionTabber.getTabFolder(), SWT.NONE);
		tabItem.setText("Recovery");
		if (task.getInitializeCallName().equals(ThinClientTask.SESSIONSTART_CALL))
		{
			PersistedSashForm sessionRecoverySash = new PersistedSashForm(sessionTabber.getTabFolder(), SWT.VERTICAL, uniqueSettingsId == null ? null : (uniqueSettingsId + "\\Session\\Recovery"), new int[]{60,40});
			tables[ThinClientTask.SESSION_RECOVERY_SECTION] = new PropertiesTable(this, sessionRecoverySash.getSashForm(), ThinClientTask.SESSION_RECOVERY_SECTION);
			finalisationFileEditor = new DataBigTextPropertyEditor(this, sessionRecoverySash.getSashForm(), true);
			sessionRecoverySash.setDisabledAutoResizeControl(tables[ThinClientTask.SESSION_RECOVERY_SECTION]);
			sessionRecoverySash.sashesAdded();
			tabItem.setControl(sessionRecoverySash);
		}
		else
		{
			tables[ThinClientTask.SESSION_RECOVERY_SECTION] = new PropertiesTable(this, sessionTabber.getTabFolder(), ThinClientTask.SESSION_RECOVERY_SECTION);
			tabItem.setControl(tables[ThinClientTask.SESSION_RECOVERY_SECTION]);
		}
		
		sessionTabber.tabsAdded();

		// Script
		
		/*
		Composite scriptWidget = new Composite(script.getContent(), SWT.NONE);
		scriptWidget.setLayout(new GridLayout(2, false));
		//((GridLayout)scriptFunctionsSpacer.getLayout()).marginWidth = 5;
		//((GridLayout)scriptFunctionsSpacer.getLayout()).marginHeight = 0;

		instrumentedScriptEditor = new TaskUICheckPropertyEditor(scriptWidget);
		loopedScriptEditor = new TaskUICheckPropertyEditor(scriptWidget);
		if (!task.isReadOnly())
		{
			((Button)instrumentedScriptEditor.getWidget()).addSelectionListener(selectionListener);
			((Button)loopedScriptEditor.getWidget()).addSelectionListener(selectionListener);
		}

		scriptTabber = new PersistedTabFolder(scriptWidget, SWT.TOP, uniqueSettingsId == null ? null : (uniqueSettingsId + "\\Script"));
		scriptTabber.setLayoutData(new GridData(GridData.FILL_BOTH));
		((GridData)scriptTabber.getLayoutData()).horizontalSpan = 2;
		*/
		
		scriptTabber = new PersistedTabFolder(script.getContent(), SWT.TOP, uniqueSettingsId == null ? null : (uniqueSettingsId + "\\Script"));		
		
		tabItem = new CTabItem(scriptTabber.getTabFolder(), SWT.NONE);
		tabItem.setText("Launch");
		
		
		
		PersistedSashForm scriptExecutableSash = new PersistedSashForm(scriptTabber.getTabFolder(), SWT.VERTICAL, uniqueSettingsId == null ? null : (uniqueSettingsId + "\\Script\\Executable"), new int[]{32,32,36});

		if (task.getScriptCallName().equals(ThinClientTask.SCRIPT_CALL))
		{
			scriptExecutableEditor = new DataBigTextPropertyEditor(this, scriptExecutableSash.getSashForm(), true);
			scriptArgumentsEditor = new DataBigTextPropertyEditor(this, scriptExecutableSash.getSashForm(), true);
		}
		else
			scriptListEditor = new ScriptListEditor(scriptExecutableSash.getSashForm());
		
		scriptSupportFilesEditor = new ListTextPropertyEditor(this, scriptExecutableSash.getSashForm(), ";", false, false);
		scriptExecutableSash.setDisabledAutoResizeControl(scriptSupportFilesEditor);
		scriptExecutableSash.sashesAdded();
		tabItem.setControl(scriptExecutableSash);

		tabItem = new CTabItem(scriptTabber.getTabFolder(), SWT.NONE);
		tabItem.setText("Recovery");
		PersistedSashForm scriptRecoverySash = new PersistedSashForm(scriptTabber.getTabFolder(), SWT.VERTICAL, uniqueSettingsId == null ? null : (uniqueSettingsId + "\\Script\\Recovery"), new int[]{70, 30});
		tables[ThinClientTask.SCRIPT_RECOVERY_SECTION] = new PropertiesTable(this, scriptRecoverySash.getSashForm(), ThinClientTask.SCRIPT_RECOVERY_SECTION);
		scriptRecoveryCommandEditor = new DataBigTextPropertyEditor(this, scriptRecoverySash.getSashForm(), true);
		tabItem.setControl(scriptRecoverySash);
		
		scriptTabber.tabsAdded();
		
		if (!task.recoveryConfigOk() && recoveryConfig != null)
			recoveryConfigEditor = new DataBigTextPropertyEditor(this, recoveryConfig.getContent(), true);
		
		
		// Declare Navigator
		declareComposite = new Composite(this, SWT.NONE);
		declareComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		declareComposite.setLayout(new GridLayout(2, false));
		((GridLayout)declareComposite.getLayout()).marginWidth = 0;
		((GridLayout)declareComposite.getLayout()).marginHeight = 0;
		
		setShowVariance(showVariance);
		
		loginSash.setDisabledAutoResizeControl(tables[ThinClientTask.LOGIN_SECTION]);
		loginSash.sashesAdded();
		
		clientSash.setDisabledAutoResizeControl(tables[ThinClientTask.CLIENT_SECTION]);
		clientSash.sashesAdded();
		
		scriptRecoverySash.setDisabledAutoResizeControl(tables[ThinClientTask.SCRIPT_RECOVERY_SECTION]);
		scriptRecoverySash.sashesAdded();
		
		
		refreshVDI();
		
		try
		{
			((ConnectionTypeTaskProperty)((ITaskProperty)tct.getUIProperty(ThinClientTask.SCAPA_SERVER_TYPE_STDPROP)).getTaskProperty()).setTaskUI(this);
		}
		catch (Exception e)
		{
			System.err.println("Failed to configure SCAPA_SERVER_TYPE_STDPROP to update UI in response to value changes.");
			e.printStackTrace();
		}
	}
	
	class TaskUICheckPropertyEditor extends UICheckPropertyEditor
	{
		public TaskUICheckPropertyEditor(Composite parent) 
		{
			super(parent);
		}
		
		public void widgetSelected(SelectionEvent arg0) 
		{
			boolean doit = true;
			
			//if (this == loopedScriptEditor && getWidgetSelection() && !task.getPersistentSession())
			//	doit = MessageDialog.openConfirm(getShell(), getUIProperty().getName(), "NB: Persistent Session is implicit when Scapa Loop is specified.\n\nComponent will be automatically re-configured for Persistent Session if you continue.");
			
			if (doit)
			{
				super.widgetSelected(arg0);
				
				try
				{
					((ITaskProperty)getUIProperty()).getTaskProperty().markDirty();
				}
				catch (Throwable t)
				{
					t.printStackTrace();
				}
			}
		}
	}
	
	void refreshVDI()
	{
		/*
		 * Show or hide certain properties in the GUI depending on the values of certain other properties.
		 * Note: don't apply to any properties that are hidden by a mask.
		 */
		
		boolean persistentSession = ((UICheckProperty)task.getUIProperty(ThinClientTask.PERSISTENT_SESSION_STDPROP)).getValue();
		boolean loopedScript = ((UICheckProperty)task.getUIProperty(ThinClientTask.SCRIPT_LOOPED_STDPROP)).getValue();
		boolean instrumentedScript = ((UICheckProperty)task.getUIProperty(ThinClientTask.SCRIPT_INSTRUMENTED_STDPROP)).getValue();
		
		UIElementAdapter masks = task.getMasks();
		
		IUIProperty p;
		
		boolean enabled;
		
		if (masks == null || (p = masks.getUIProperty(ThinClientTask.MAX_RECONNECT_RCPROP)) == null || p.getVisible())
			if ((p = task.getUIProperty(ThinClientTask.MAX_RECONNECT_RCPROP)) != null)
				p.setVisible(persistentSession);

		if (masks == null || (p = masks.getUIProperty(ThinClientTask.SESSION_RECONNECTABLE_RCPROP)) == null || p.getVisible())
			if ((p = task.getUIProperty(ThinClientTask.SESSION_RECONNECTABLE_RCPROP)) != null)
				p.setVisible(persistentSession);
		
		if (masks == null || (p = masks.getUIProperty(ThinClientTask.RECONNECT_DELAY_RCPROP)) == null || p.getVisible())
			if ((p = task.getUIProperty(ThinClientTask.RECONNECT_DELAY_RCPROP)) != null)
				p.setVisible(persistentSession);

		if (masks == null || (p = masks.getUIProperty(ThinClientTask.SCRIPT_SCAPAAUTOBEGINLOOP_TIMEOUT_RCPROP)) == null || p.getVisible())
			if ((p = task.getUIProperty(ThinClientTask.SCRIPT_SCAPAAUTOBEGINLOOP_TIMEOUT_RCPROP)) != null)
				p.setVisible(loopedScript);
		
		if (masks == null || (p = masks.getUIProperty(ThinClientTask.SCRIPT_SCAPAFINISH_TIMEOUT_RCPROP)) == null || p.getVisible())
			if ((p = task.getUIProperty(ThinClientTask.SCRIPT_SCAPAFINISH_TIMEOUT_RCPROP)) != null)
				p.setVisible(loopedScript);

		/*
		if (masks == null || (p = masks.getUIProperty(ThinClientTask.MAX_SCRIPT_ATTEMPT_RCPROP)) == null || p.getVisible())
			if ((p = task.getUIProperty(ThinClientTask.MAX_SCRIPT_ATTEMPT_RCPROP)) != null)
				p.setVisible(loopedScript);
		*/

		if (masks == null || (p = masks.getUIProperty(ThinClientTask.SCRIPT_SCAPASTART_TIMEOUT_RCPROP)) == null || p.getVisible())
			if ((p = task.getUIProperty(ThinClientTask.SCRIPT_SCAPASTART_TIMEOUT_RCPROP)) != null)
				p.setVisible(instrumentedScript);
		
		if (masks == null || (p = masks.getUIProperty(ThinClientTask.SCRIPT_TIMEOUT_RCPROP)) == null || p.getVisible())
			if ((p = task.getUIProperty(ThinClientTask.SCRIPT_TIMEOUT_RCPROP)) != null)
				p.setVisible(instrumentedScript);
		
		if (masks == null || (p = masks.getUIProperty(ThinClientTask.SCRIPT_SHUTDOWN_TIMEOUT_RCPROP)) == null || p.getVisible())
			if ((p = task.getUIProperty(ThinClientTask.SCRIPT_SHUTDOWN_TIMEOUT_RCPROP)) != null)
				p.setVisible(instrumentedScript);
		
		for (int i=0; i<tables.length; i++)
			if (tables[i] != null)
				tables[i].setUIElement(task);
		
		p = task.getUIProperty(ThinClientTask.PERSISTENT_SESSION_STDPROP);
		persistentSessionEditor.setUIProperty(p);
		persistentSessionEditor.setEnabled(enabled = (!task.isReadOnly() && p.getVisible() && !task.getLoopedScript()));
		if (!enabled && task.getLoopedScript())
			persistentSessionEditor.setToolTipText("Persistent Session is implicit when Script contains a Scapa Loop");
		else
			persistentSessionEditor.setToolTipText(p.getDescription());
		
		p = task.getUIProperty(ThinClientTask.SCRIPT_INSTRUMENTED_STDPROP);
		instrumentedScriptEditor.setUIProperty(p);
		instrumentedScriptEditor.setEnabled(enabled = (!task.isReadOnly() && !task.getLoopedScript()));
		if (!enabled && task.getLoopedScript())
			instrumentedScriptEditor.setToolTipText("Scapa Functions are implicit when Script contains a Scapa Loop");
		else
			instrumentedScriptEditor.setToolTipText(p.getDescription());
		if (task.getIsScriptList())
			instrumentedScriptEditor.setText("Scripts Contain Scapa Functions");
		else
			instrumentedScriptEditor.setText(p.getName());
		instrumentedScriptEditor.layout(true);
			
		p = task.getUIProperty(ThinClientTask.SCRIPT_LOOPED_STDPROP);
		loopedScriptEditor.setUIProperty(p);
		loopedScriptEditor.setText("Scapa Loop");
		loopedScriptEditor.setEnabled(enabled = (!task.isReadOnly() && (!task.getIsScriptList() || task.getLoopedScript())));
		if (!enabled && task.getIsScriptList())
			loopedScriptEditor.setToolTipText("Non-Looping Scripts are implicit when Script List contains more than 1 Script.");
		else
			loopedScriptEditor.setToolTipText(p.getDescription());
		loopedScriptEditor.layout(true);
		
		clientPathEditor.setDataTextProperty((DataTextProperty)task.getUIProperty(ThinClientTask.MANUAL_STDPROP));
		//clientPathEditor.setEnabled(!task.isReadOnly());
		
		preLaunchPathEditor.setDataTextProperty((DataTextProperty)task.getUIProperty(ThinClientTask.PRECONNECT_STDPROP));
		//preLaunchPathEditor.setEnabled(!task.isReadOnly());
		
		connectionFileEditor.setDataTextProperty((DataTextProperty)task.getUIProperty(ThinClientTask.CONNECTION_FILE_STDPROP));
		//connectionFileEditor.setEnabled(!task.isReadOnly());
		
		useExtraKeystrokesEditor.setUIProperty(task.getUIProperty(ThinClientTask.USE_EXTRA_KEYSTROKES_STDPROP));
		useExtraKeystrokesEditor.setEnabled(!task.isReadOnly() && task.getUIProperty(ThinClientTask.USE_EXTRA_KEYSTROKES_STDPROP).getVisible());
		
		if (initialisationFileEditor != null)
		{
			initialisationFileEditor.setDataTextProperty((DataTextProperty)task.getUIProperty(ThinClientTask.SESSION_INITIALISATION_STDPROP));
			//initialisationFileEditor.setEnabled(!task.isReadOnly());
		}
		
		if (finalisationFileEditor != null)
		{
			finalisationFileEditor.setDataTextProperty((DataTextProperty)task.getUIProperty(ThinClientTask.SESSION_FINALISATION_STDPROP));
			//finalisationFileEditor.setEnabled(!task.isReadOnly());
		}
		
		if (scriptExecutableEditor != null)
		{
			scriptExecutableEditor.setDataTextProperty((DataTextProperty)task.getUIProperty(ThinClientTask.SCRIPT_EXECUTABLE_STDPROP));
			//scriptExecutableEditor.setEnabled(!task.isReadOnly());
		}
		else if (scriptListEditor != null)
		{
			scriptListEditor.setDataTextProperty((DataTextProperty)task.getUIProperty(ThinClientTask.SCRIPT_EXECUTABLE_STDPROP));
			//scriptListEditor.setEnabled(!task.isReadOnly());
		}
		
		if (scriptArgumentsEditor != null)
		{
			scriptArgumentsEditor.setDataTextProperty((DataTextProperty)task.getUIProperty(ThinClientTask.SCRIPT_ARGUMENTS_STDPROP));
			//scriptArgumentsEditor.setEnabled(!task.isReadOnly());
		}
		
		scriptSupportFilesEditor.setDataTextProperty((DataTextProperty)task.getUIProperty(ThinClientTask.SCRIPT_GENERALISATION_STDPROP));
		//scriptSupportFilesEditor.setEnabled(!task.isReadOnly());
		
		if (task.recoveryConfigOk())
		{
			scriptRecoveryCommandEditor.setDataTextProperty((DataTextProperty)task.getUIProperty(ThinClientTask.RECOVERY_SCRIPT_RCPROP));
			//scriptRecoveryCommandEditor.setEnabled(!task.isReadOnly());
		}
		else
		{
			recoveryConfigEditor.setDataTextProperty((DataTextProperty)task.getUIProperty(ThinClientTask.RECOVERY_FILE_STDPROP));
			//recoveryConfigEditor.setEnabled(!task.isReadOnly());
		}
		
		layout(true);
	}
	
	
	void createDeclareNavigator(Composite parent) throws TEMInvalidTestException
	{
		declareNavigator = new DeclareNavigator(task.getTC(), new TitlePanel(parent, TestEditorPlugin.getString("GENERIC_TITLE_PANEL_VARIANTINDEX") + ":"), this);
		declareNavigator.setZoomable(false);
		declareNavigator.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		declareNavigator.getParent().setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		editVariantsButton = new Button(declareComposite, SWT.PUSH);
		editVariantsButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_DECLARE));
		
		editVariantsButton.addSelectionListener(selectionListener);
		
		layout(true);
		
		configureDeclareNavigator();
	}
	
	public void configureDeclareNavigator()
	{
		declareNavigator.setVariantCount(task.getMaxVariantCount(null, true) - 1);
	}
	
	void destroyDeclareNavigator()
	{
		if (declareNavigator != null)
		{
			Composite parent = declareNavigator.getParent();
			
			declareNavigator.dispose();
			declareNavigator = null;
			
			parent.dispose();
			parent = null;
		}

		if (editVariantsButton != null)
		{
			editVariantsButton.dispose();
			editVariantsButton = null;
		}
		
		layout(true);
	}
	
	
	public void setShowVariance(boolean sv) throws TEMInvalidTestException
	{
		showVariance = sv;
		
		if(showVariance)
		{
			if (declareNavigator == null)
				createDeclareNavigator(declareComposite);
		}
		else
			destroyDeclareNavigator();
		
		getSettings().save();
	}
	
	public boolean getShowVariance()
	{
		return showVariance;
	}
	
	public void displayParameter()
	{
		for (int i=0; i<tables.length; i++)
			if (tables[i] != null)
				tables[i].refresh();
		
		clientPathEditor.displayParameter();
		preLaunchPathEditor.displayParameter();
		connectionFileEditor.displayParameter();
		
		if (initialisationFileEditor != null)
			initialisationFileEditor.displayParameter();
		
		if (finalisationFileEditor != null)
			finalisationFileEditor.displayParameter();
		
		if (scriptExecutableEditor != null)
			scriptExecutableEditor.displayParameter();
		else if (scriptListEditor != null)
			scriptListEditor.displayParameter();
		
		if (scriptArgumentsEditor != null)
			scriptArgumentsEditor.displayParameter();
		
		scriptSupportFilesEditor.displayParameter();
		
		if (task.recoveryConfigOk())
			scriptRecoveryCommandEditor.displayParameter();
		else
			recoveryConfigEditor.displayParameter();
	}
	
	public void connectionTypeUpdated()
	{
		tables[ThinClientTask.LOGIN_SECTION].refresh(task.getUIProperty(ThinClientTask.SCAPA_SERVER_STDPROP), false);
	}
	
	protected ScapaDialogSettings getSettings()
	{
		return settings == null ? (settings = new NullDialogSettings()) : settings;
	}

	public void putDialogSettings(IDialogSettings settings)
	{
		showVariance = ScapaDialogSettings.getBoolean(settings, SHOW_VARIANCE, showVariance);
	}

	public void getDialogSettings(IDialogSettings settings)
	{
		settings.put(SHOW_VARIANCE, showVariance);
	}
	
	class TaskUISelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			try
			{
				Object o = e.getSource();
				
				if (vdiCombo != null && o == vdiCombo)
				{
					try
					{
						task.setVDI(vdiCombo.getSelectionIndex());
					
						refreshVDI();
						
						//task.markDirty();
					}
					catch (TEMInvalidTestException ex)
					{
						vdiCombo.select(task.getVDI());
						
						MessageDialog.openError(getShell(), getShell().getText(), ex.getMessage());
					}
				}
				else if (o == persistentSessionEditor.getWidget())
					refreshVDI();
				else if (o == loopedScriptEditor.getWidget())
					refreshVDI();
				else if (o == instrumentedScriptEditor.getWidget())
					refreshVDI();
				else if (o == editVariantsButton)
					editVariants();
				else if (o == useExtraKeystrokesEditor.getWidget())
					refreshVDI();
			}
			catch (Exception ex)
			{
				MessageDialog.openError(getShell(), "Error", e.getClass() + "\n" + ex.getMessage());
				ex.printStackTrace();
			}
		}
	}
	
	void editVariants() throws Exception
	{
		TEMTestComponent tmpTC = task.getTC().duplicate();
		tmpTC.setReadOnly(task.isReadOnly());
		
		tmpTC.getTest().setDeclareNavigationIndex(tmpTC, tmpTC.getTest().getDeclareNavigationIndex((TEMTestComponent)task.getTC()));
		
		DirtiableImpl dirtiable = new DirtiableImpl();
		
		ThinClientTask tmp = new ThinClientTask(tmpTC, task.getController());
		tmp.setDirtiable(dirtiable);
		
		VariantsUIDialog dialog = new VariantsUIDialog(getShell(), tmp, uniqueSettingsId == null ? null : (uniqueSettingsId + "__" + VariantsUIDialog.class.getSimpleName()));
		dialog.open();
		
		if (dialog.getReturnCode() == VariantsUIDialog.OK)
		{
			if  (dirtiable.isDirty())
			{
				task.getTC().setDomElement(tmp.getTC().getDomElement());
				task.initialise(task.getController());
				
				refreshVDI();
				
				configureDeclareNavigator();
				
				task.markDirty();
			}
		}
		
		tmpTC.getTest().removeDeclareNavigationIndex(tmpTC);
	}
	
	class ScriptListEditor extends ListTextPropertyEditor
	{
		public ScriptListEditor(Composite parent)
		{
			super(ThinClientTaskUI.this, parent, ThinClientTask.SCRIPTLIST_DELIM, true, true);
		}
		
		protected void itemCountChanged(int oldCount, int newCount)
		{
			if (newCount > 1)
			{
				UICheckProperty p = (UICheckProperty)task.getUIProperty(ThinClientTask.SCRIPT_LOOPED_STDPROP);
				
				if (p.getValue())
					p.setValue(false);
				
				if (oldCount <= 1)
					refreshVDI();
			}
			else
			{
				if (oldCount > 1)
					refreshVDI();
			}
		}
	}
	
	public ThinClientTask thinClientTask()
	{
		return task;
	}
}