package com.scapatech.testeditor.widgets.testcomponent.toggle;

import java.io.File;
import java.util.ArrayList;

import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.jface.wizard.WizardDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;

import com.scapatech.actions.ThinClient.model.ThinClientTask;
import com.scapatech.actions.ThinClient.taskui.ThinClientTaskUI;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMFileBasedTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentsContainerTest;
import com.scapatech.japi.ScapaJapi;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.models.dirtiable.IDirtiable;
import com.scapatech.testeditor.models.dirtiable.IEdit;
import com.scapatech.testeditor.models.dirtiable.IEditProvider;
import com.scapatech.testeditor.models.dirtiable.IEditorFrame;
import com.scapatech.testeditor.widgets.controllers.MessageWidget;
import com.scapatech.testeditor.widgets.controllers.model.element.ITestComponentWrapper;
import com.scapatech.testeditor.widgets.taskbench.TaskBenchWidget;
import com.scapatech.testeditor.widgets.testcomponent.scapapapitask.SptTestWidget;
import com.scapatech.testeditor.widgets.testcomponent.scapapapitask.model.SptTest;
import com.scapatech.testeditor.widgets.testcomponent.scapapapitask.model.SptTestComponent;
import com.scapatech.testeditor.widgets.testcomponent.scapapapitask.wizard.NewTestComponentWizard;
import com.scapatech.testeditor.widgets.testcomponent.template.TaskTemplateWidget;
import com.scapatech.testeditor.widgets.testcomponent.template_tree.TemplatisedTestComponentWidget;
import com.scapatech.ui.widgets.dialogsettings.IDialogSettingsProvider;
import com.scapatech.ui.widgets.dialogsettings.NullDialogSettings;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.utils.HexData;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;

public class TestComponentMultiWidget extends Composite implements IDialogSettingsProvider, IEditProvider, IEditorFrame
{
	// The default Component-Hint value is 0, which always means 'everything on', i.e all possible task editors should be available/visible.
	// Specific task editors can be turned off by using a boolean OR operation to combine their specific 'OFF' key values
	// E.g. to turn off the TEXT and WIZARD editors, the Component's Hint value would be  (HINT_TEXT_EDITOR_OFF | HINT_WIZ_EDITOR_OFF) = (0x00000001 | 0x00000100) = 0x00000101 = 273
	public static final int HINT_TEXT_EDITOR_OFF	= 0x000F;	// Text (or XML) Editor
	public static final int HINT_TASK_EDITOR_OFF	= 0x00F0;	// Generic Task GUI
	public static final int HINT_WIZ_EDITOR_OFF		= 0x0F00;	// Wizard GUI aka Template GUI
	public static final int HINT_APP_EDITOR_OFF		= 0xF000;	// Application-Connector specific Editor.
	
	// The remaining values in the HINT_APP_EDITOR_OFF 'column' (i.e. 0x2000, 0x3000,...0xF000) are used to supply 
	// the connector-specific editor with its own simple, connector-specific hint value. The values are decremented by one and
	// combined with the zero value to create a contiguous set of indexed options from 0 to 14, i.e. 15 possible values, which 
	// the connector-specific editor may interpret however it wants.

	// Currently only the ThinClient connector makes use of this connector-specific hint and interprets the hint value thusly...
	// 0 - Show all VDI options, i.e. backwards compatible with the editor, before the hint existed.
	// 1 - Show minimal set of VDI options, hides those VDI options which are not for public consumption, or are deprecated.
	// 2 - Show minimal VDI only, like 1, but hides any ThickClient options 
	// 3 - ThickClient mode only.
	// 4 - Custom  mode only.
	// 5 - MRD (Microsoft Remote Desktop) mode only.
	// 6 - XAP (Citrix Virtual Apps) mode only.
	// 7 - XDT (Citrix Virtual Apps and Desktops) mode only.
	// 8 - HZN (VMWare Horizon View) mode only.
	// 9...E - Unused. Effect will be same as 0.
	
	// For example, to view only the ThinClient task editor and, within that, only the MRD editor...
	// 1. Increment the desired connector-specific code by 1, so MRD code = 5 becomes 6 (note its a hex-digit, so 9 would become A).
	// 2. Position this value in the HINT_APP_EDITOR_OFF 'column', i.e. 6 becomes 0x00006000
	// 3. Logically OR this with the unwanted other editor's OFF key values, i.e. (0x00006000 | 0x00000100 | 0x00000010 | 0x00000001) = 0x00006111 =  24849
	/*
	public static final int HINT_VDI_ALL		= 0x00000000;
	public static final int HINT_VDI_NONE		= 0x00010000;
	public static final int HINT_VDI_CUST		= 0x00020000;
	public static final int HINT_VDI_MRD		= 0x00030000;
	public static final int HINT_VDI_XAP		= 0x00040000;
	public static final int HINT_VDI_XDT		= 0x00050000;
	public static final int HINT_VDI_HZN		= 0x00060000;
	*/

	public static final int TEXT_EDITOR = 0;
	public static final int XML_EDITOR = 1;
	public static final int BASE_EDITOR = 2;
	public static final int TEMPLATE_TREE_EDITOR = 3;
	public static final int TEMPLATE_EDITOR = 4;
	public static final int THINCLIENT_EDITOR = 5;
	public static final int TESTBENCH_EDITOR = 6;
	
	public static final String [] editorNames = new String[]{	TestEditorPlugin.getString("TASK_TEXT_EDITOR_NAME"),
																TestEditorPlugin.getString("TASK_XML_EDITOR_NAME"),
																TestEditorPlugin.getString("TASK_GENERIC_EDITOR_NAME"),
																TestEditorPlugin.getString("TASK_TEMPLATE_TREE_EDITOR_NAME"),
																TestEditorPlugin.getString("TASK_TEMPLATE_EDITOR_NAME"),
																TestEditorPlugin.getString("TASK_VDI_EDITOR_NAME"),
																TestEditorPlugin.getString("TASK_TESTBENCH_EDITOR_NAME")};
	
	public static final String [] editorDescriptions = new String[]{	"Edit the TestComponent's underlying XML with a simple text editor",
																		"Edit the TestComponent's underlying XML with an XML text editor",
																		"Edit the TestComponent with a generic graphical tool",
																		"Edit the TestComponent with a tree-based graphical 'template' tool that is generated from the TestComponent",
																		"Edit the TestComponent with a graphical 'template' tool that is generated from the TestComponent",
																		"Edit the TestComponent with a graphical tool for generic Virtual Desktop Infrastructures",
																		"Edit the TestComponent with a graphical tool for generic Scapa tests"};

	public static final String [] editorTagNames = new String[]{"text",
																"xml",
																"taskbench",
																"tree_template",
																"template",
																"vdi",
																"testbench"};
	
	public static final String [] editorImageNames = new String[]{	TestEditorImageManager.IMG_XML,
																	TestEditorImageManager.IMG_XML,
																	TestEditorImageManager.IMG_COMPONENT,
																	TestEditorImageManager.IMG_DUPLICATE,
																	TestEditorImageManager.IMG_DUPLICATE,
																	TestEditorImageManager.IMG_SCRIPT,
																	TestEditorImageManager.IMG_LASSIE};
		
	IEditorFrame parentEditor;
	TEMTestComponent testComponent;
	ITestComponentWrapper ctmTestComponentWrapper;
	Control control;
	
	ScapaDialogSettings settings;
	String uniqueSettingsId;
	
	ScapaJapiController cntrlr;
	
	int editorID = BASE_EDITOR;
	
	String creationName;
	TestComponentCreationListener creationListener;
	
	String unparseableAsTask;
	
	public TestComponentMultiWidget(Composite parent, IEditorFrame editor)
	{
		super(parent, SWT.NONE);
		setBackground(Display.getDefault().getSystemColor(SWT.COLOR_WIDGET_NORMAL_SHADOW));
		setLayout(new FillLayout());
		
		parentEditor = editor;
	}
	
	public void setTestComponent(TEMTestComponent testComponent, String uniqueSettingsId, ScapaJapiController cntrlr)
	{
		this.testComponent = testComponent;
		this.uniqueSettingsId = uniqueSettingsId;
		this.cntrlr = cntrlr;
		
		settings = null;
		getSettings().open();
		
		updateUI();
	}
	
	public void setUnparseableTaskText(String txt)
	{
		this.unparseableAsTask = txt;
	}
	
	public void setCtmTask(ScapaJapiController cntrlr, ITestComponentWrapper testComponentWrapper) throws DocumentHelperException, TEMInvalidTestException, ScapaJapiException
	{
		ctmTestComponentWrapper = testComponentWrapper;
		
		setTestComponent(ctmTestComponentWrapper.getTestComponent(cntrlr), ctmTestComponentWrapper.getUniqueSettingsId(), cntrlr);
	}
	
	public void setCreationName(String name)
	{
		this.creationName = name;
	}
	
	public void setTestComponentCreationListener(TestComponentCreationListener listener)
	{
		this.creationListener = listener;
	}
	
	public void setEditor(int editor)
	{
		this.editorID = editor;
		updateUI();
	}
	
	public int getEditor()
	{
		return editorID;
	}
	
	public void setBestEditor(int [] editorIDs)
	{
		chooseBestEditor();

		if (editorIDs != null && editorIDs.length > 0)
		{
			boolean bestEditorHidden = true;
			
			for (int i=0; i<editorIDs.length && bestEditorHidden; i++)
				bestEditorHidden = editorID == editorIDs[i];
			
			if (bestEditorHidden)
				editorID = editorIDs[0];
		}
		
		updateUI();
	}
	
	public static int editorForTagName(String tagName)
	{
		for (int i=0; i<editorTagNames.length; i++)
			if (editorTagNames[i].equalsIgnoreCase(tagName))
				return i;
		return BASE_EDITOR;
	}
	
	public static int editorSettingsForTagName(String tagName)
	{
		for (int i=0; i<editorTagNames.length; i++)
			if (editorTagNames[i].equalsIgnoreCase(tagName))
				return i;
		return BASE_EDITOR;
	}

	private void updateUI()
	{
		removeControl();
		
		try
		{
			if (testComponent == null)
			{
				control = new CreationWidget(this, creationListener != null);
			}
			else
			{
				String editorSettingsUniqueId = uniqueSettingsId == null ? null : (uniqueSettingsId + "\\EDITOR_" + editorTagNames[editorID]);
				
				switch(editorID)
				{
					case TEXT_EDITOR:
						control = new Text(this, SWT.H_SCROLL | SWT.V_SCROLL | SWT.BORDER | SWT.MULTI);
						if (testComponent != null)
						{
							((Text)control).setText(new DocumentHelper().convertDocumentToString(testComponent.getDomElement().getOwnerDocument()));
							((Text)control).setEditable(!testComponent.isReadOnly());
						}
						break;

					case XML_EDITOR:
						control = new Text(this, SWT.H_SCROLL | SWT.V_SCROLL | SWT.BORDER | SWT.MULTI);
						if (testComponent != null)
						{
							((Text)control).setText(new DocumentHelper().convertDocumentToString(testComponent.getDomElement().getOwnerDocument()));
							((Text)control).setEditable(!testComponent.isReadOnly());
						}
						break;

					case BASE_EDITOR:
						control = new TaskBenchWidget(this, this);
						control.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_WIDGET_BACKGROUND));
						((TaskBenchWidget)control).setTestComponent(testComponent, editorSettingsUniqueId);
						((TaskBenchWidget)control).setController(cntrlr);
						break;

					case TEMPLATE_TREE_EDITOR:
						control = new TemplatisedTestComponentWidget(this);
						control.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_WIDGET_BACKGROUND));
						((TemplatisedTestComponentWidget)control).setTestComponent(testComponent);
						break;

					case TEMPLATE_EDITOR:
						control = new TaskTemplateWidget(this, this, getSettings(), cntrlr);
						control.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_WIDGET_BACKGROUND));
						((TaskTemplateWidget)control).setTestComponent(testComponent);
						break;

					case THINCLIENT_EDITOR:
						ThinClientTask tct = new ThinClientTask(testComponent, getEditorHint() >> 12, cntrlr);
						tct.setDirtiable(this);
						control = new ThinClientTaskUI(this, tct, editorSettingsUniqueId);
						control.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_WIDGET_BACKGROUND));
						break;

					case TESTBENCH_EDITOR:
					
						control = new SptTestWidget(this, this);
						((SptTestWidget)control).setScapaPAPITask(new SptTest(testComponent), editorSettingsUniqueId);

						/*
						if (ctmTestComponentWrapper != null && ctmTestComponentWrapper instanceof CtmElement)
						{
							control = new SptTestWidget(this, parentEditor);
							((SptTestWidget)control).setScapaPAPITask(new CtmTestCaseSptTest((CtmElement)ctmTestComponentWrapper, testComponent), editorSettingsUniqueId);
						}
						else
						{
							control = new SptTestWidget(this, this);
							((SptTestWidget)control).setScapaPAPITask(new SptTest(testComponent), editorSettingsUniqueId);
						}
						*/
						break;

					default:
						removeControl();
						
						control = new MessageWidget(this);
						((MessageWidget)control).setMessage("Unrecognised TestComponent Editor ID:" + editorID, MessageWidget.TYPE_ERROR);
						
						break;
				}
			}
		}
		catch (Exception e)
		{
			removeControl();
			
			control = new MessageWidget(this);
			((MessageWidget)control).setMessage(e.getClass().getSimpleName() + "\n" + e.getMessage(), MessageWidget.TYPE_ERROR);
		}
		
		layout(true);
	}
	
	private void removeControl()
	{
		if (control != null)
		{
			control.dispose();
			control = null;
		}
	}
	
	class CreationWidget extends Composite
	{
		Button creationButton;
		
		public CreationWidget(Composite parent, boolean enabled)
		{
			super(parent, SWT.NONE);
			
			setLayout(new GridLayout());
			setBackground(parent.getBackground());
			
			if (unparseableAsTask != null)
			{
				Label label = new Label(this, SWT.WRAP);
				label.setBackground(getBackground());
				//label.setBackground(new Color(getShell().getDisplay(), new RGB(21, 213, 102)));
				label.setLayoutData(new GridData(GridData.FILL_BOTH));
				label.setText(unparseableAsTask);
			}
			else
			{
				Composite spacer = new Composite(this, SWT.NONE);
				spacer.setBackground(getBackground());
				spacer.setLayout(new FillLayout());
				spacer.setLayoutData(new GridData(GridData.FILL_BOTH));
				((GridData)spacer.getLayoutData()).minimumHeight = 1;
				
				Label label = new Label(this, SWT.CENTER);
				label.setBackground(getBackground());
				label.setText("No Component Specified.");
				label.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			
				creationButton = new Button(this, SWT.PUSH);
				creationButton.setBackground(getBackground());
				creationButton.setText("Create Component");
				creationButton.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_CENTER));
				
				if (enabled)
					creationButton.addSelectionListener(new CreationWidgetSelectionListener());
				else
					creationButton.setEnabled(false);
				
				spacer = new Composite(this, SWT.NONE);
				spacer.setBackground(getBackground());
				spacer.setLayoutData(new GridData(GridData.FILL_BOTH));
			}
		}
		
		class CreationWidgetSelectionListener extends SelectionAdapter
		{
			public void widgetSelected(SelectionEvent evt)
			{
				if (creationButton != null && evt.getSource() == creationButton)
				{
					ScapaJapiController controller = null;
					
					try
					{
						controller = new ScapaJapi().controllerConnect("localhost", SCProtocol.SC_DEFAULT_PORT);
					}
					catch (ScapaJapiException e){}
					
					NewTestComponentWizard wizard = new NewTestComponentWizard(controller);
					wizard.setCreationName(creationName);
					WizardDialog dialog = new WizardDialog(getShell(), wizard);
					dialog.open();

					if (dialog.getReturnCode() == WizardDialog.OK)
					{
						String name = wizard.getTestComponentName();
						String desc = wizard.getTestComponentDesc();
						String task = wizard.getTestComponent();

						boolean embedded = wizard.getEmbedded();
						
						String str = SptTestComponent.getTaskFilePropertyValue(task, embedded);
						
						try
						{
							TEMTestComponentsContainerTest tmpTest = new TEMTestComponentsContainerTest();
							
							if (!embedded)
							{
								File f = new File(str);
								
								if (f.exists())
								{
									try
									{
										testComponent = new TEMFileBasedTestComponent(tmpTest);
										((TEMFileBasedTestComponent)testComponent).setFile(f);
										((TEMFileBasedTestComponent)testComponent).refreshFromFile();
									}
									catch (DocumentHelperException e){}
								}
							}
							
							if (testComponent == null)
							{
								testComponent = new TEMTestComponent(tmpTest);
								testComponent.setDomElement(new DocumentHelper().fetchScapaDocFromXMLContainer(HexData.hexStringToString(str), false).getDocumentElement());
								
								embedded = true;
							}
							
							testComponent.setName(name);
							testComponent.setDescription(desc);
							
							tmpTest.addChild(testComponent);
							
							chooseBestEditor();
							
							updateUI();
							
							if (parentEditor != null)
								parentEditor.markDirty();
							
							creationListener.testComponentCreated();
						}
						catch (Exception e)
						{
							e.printStackTrace();
						}
					}
					
					if (controller != null)
					{
						try
						{
							controller.disconnect();
						}
						catch (Exception e)
						{
							e.printStackTrace();
						}
					}
				}
			}
		}
	}
	
	public static int [] getValidEditorIDs(TEMTestComponent testComponent, int hint)
	{
		ArrayList<Integer> ids = new ArrayList<Integer>();

		if ((hint & HINT_WIZ_EDITOR_OFF) != HINT_WIZ_EDITOR_OFF)
			ids.add(new Integer(TEMPLATE_EDITOR));
		
		if (testComponent == null)
		{
			ids.add(new Integer(TESTBENCH_EDITOR));
			ids.add(new Integer(THINCLIENT_EDITOR));
		}
		else
		{
			try
			{
				if ((hint & HINT_APP_EDITOR_OFF) != HINT_APP_EDITOR_OFF)
				{
					if (testComponent.getApplicationName().equalsIgnoreCase(TestEditorPlugin.THINCLIENT_CONNECTOR))
						ids.add(new Integer(THINCLIENT_EDITOR));
					//else if (testComponent.getApplicationName().equalsIgnoreCase(TestEditorPlugin.SCAPAAPI_CONNECTOR))
					//	ids.add(new Integer(TESTBENCH_EDITOR));
				}
			}
			catch (TEMInvalidTestException e){}
		}
		
		if ((hint & HINT_TASK_EDITOR_OFF) != HINT_TASK_EDITOR_OFF)
			ids.add(new Integer(BASE_EDITOR));
		
		if ((hint & HINT_TEXT_EDITOR_OFF) != HINT_TEXT_EDITOR_OFF)
			ids.add(new Integer(TEXT_EDITOR));
		
		if (ids.size() == 0)
			ids.add(new Integer(BASE_EDITOR));
		
		int [] idsArray = new int[ids.size()];
		for (int i=0; i<idsArray.length; i++)
			idsArray[i] = ids.get(i).intValue();
		
		return idsArray;
	}
	
	public void save()
	{
		if (control != null)
		{
			if (control instanceof SptTestWidget)
				((SptTestWidget)control).save();
			else if (control instanceof TaskTemplateWidget)
				((TaskTemplateWidget)control).save();
		}
	}
	
	public ScapaDialogSettings getSettings()
	{
		return settings == null ? settings = (uniqueSettingsId == null ? new NullDialogSettings() : new ScapaDialogSettings(this, uniqueSettingsId + "\\" + getClass().getSimpleName())) : settings;
	}
	
	public void putDialogSettings(IDialogSettings settings) 
	{
		String editor = settings.get("editor");
		
		if (editor != null && editor.trim().length() > 0)
			editorID = editorForTagName(editor);
		else
			chooseBestEditor();
	}

	public void getDialogSettings(IDialogSettings settings) 
	{
		settings.put("editor", editorTagNames[editorID]);
	}
	
	private void chooseBestEditor()
	{
		if (testComponent != null)
		{
			boolean chosen = false;
			
			/*if (!testComponent.isEmpty())		// We don't really want to choose the template editor as default/best editor just because the task happens to be capable of generating a Template UI.
			{
				try
				{
					TEMTestComponent template = testComponent.extractTemplate();
					
					if (!template.isEmpty())
					{
						editorID = TEMPLATE_EDITOR;
						chosen = true;
					}
				}
				catch(Exception e){}
			}*/
			
			if (!chosen)
			{
				try
				{
					if  (testComponent.getApplicationName().equalsIgnoreCase(TestEditorPlugin.THINCLIENT_CONNECTOR))
						editorID = THINCLIENT_EDITOR;
					//else if (testComponent.getApplicationName().equalsIgnoreCase(TestEditorPlugin.SCAPAAPI_CONNECTOR))
					//	editorID = TESTBENCH_EDITOR;
					else
						editorID = BASE_EDITOR;
				}
				catch (TEMInvalidTestException e)
				{
					editorID = BASE_EDITOR;
				}
			}
		}
	}

	public IEdit getIEditor()
	{
		if (control != null)
		{
			if (control instanceof IEdit)
				return (IEdit)control;
			else if (control instanceof IEditProvider)
				return ((IEditProvider)control).getIEditor();
		}
		return null;
	}
	
	int getEditorHint()
	{
		return testComponent != null ? testComponent.getEditorHint() : 0;
		//return ctmTestComponentWrapper != null ? ctmTestComponentWrapper.getHint() : 0;
	}

	public void markDirty() 
	{
		try
		{
			((IDirtiable)ctmTestComponentWrapper).markDirty();
		}
		catch (Throwable ignore){}
		
		try
		{
			parentEditor.markDirty();
		}
		catch (Throwable ignore){}
	}

	public void clearDirty() 
	{
		try
		{
			((IDirtiable)ctmTestComponentWrapper).clearDirty();
		}
		catch (Throwable ignore){}
		
		try
		{
			parentEditor.clearDirty();
		}
		catch (Throwable ignore){}
	}

	public boolean isDirty() 
	{
		try
		{
			return ((IDirtiable)ctmTestComponentWrapper).isDirty();
		}
		catch (Throwable ignore){}
		return false;
	}

	public void updateFrame(String selectedTypeLabel, String selectedDescription)
	{
		try
		{
			parentEditor.updateFrame(selectedTypeLabel, selectedDescription);
		}
		catch (Throwable ignore){}
	}
	
	public void updateCommand(String commandId)
	{
		try
		{
			parentEditor.updateCommand(commandId);
		}
		catch (Throwable ignore){}
	}
	
	public void iUIUpdate()
	{
		if (ctmTestComponentWrapper.isModified())
		{
			updateUI();
		}
	}
	
	public void dispose()
	{
		removeControl();
		super.dispose();
	}
}
