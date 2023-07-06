package com.scapatech.testeditor.widgets.testcomponent.template;

import java.io.File;
import java.util.ArrayList;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.ModifyEvent;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;

import com.scapatech.controller.SCController;
import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCase;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCasesContainerTest;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHost;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHosts;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMInstanceHost;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMMachineHost;
import com.scapatech.controller.testeditmodel.testcomponent.TEMFileBasedTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentsContainerTest;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameterChild;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMVariant;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.testeditor.models.dirtiable.IEditorFrame;
import com.scapatech.testeditor.widgets.controllers.MessageWidget;
import com.scapatech.testeditor.widgets.taskbench.testcase.editors.IDistributionEditor;
import com.scapatech.testeditor.widgets.testcomponent.complextypes.distribution.ComplexEditorScapaClientHost;
import com.scapatech.testeditor.widgets.testcomponent.complextypes.distribution.ComplexEditorScapaClientHosts;
import com.scapatech.testeditor.widgets.testcomponent.toggle.TestComponentToggleWidget;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.ui.widgets.sections.SectionedItem;
import com.scapatech.ui.widgets.sections.Sections;
import com.scapatech.ui.widgets.verifylisteners.DoubleVerifyListener;
import com.scapatech.ui.widgets.verifylisteners.FloatVerifyListener;
import com.scapatech.ui.widgets.verifylisteners.IntegerVerifyListener;
import com.scapatech.utils.HexData;
import com.scapatech.utils.document.DocumentHelper;

public class TaskTemplateWidget extends Composite implements SelectionListener, ModifyListener
{
	IEditorFrame parentEditor;
	ScapaDialogSettings settings;
	
	Composite ungroupedParametersComposite;
	
	TEMTestComponent testComponent;
	TEMTestComponent template;
	
	ScapaJapiController cntrlr;
	
	ArrayList<TestComponentToggleWidget> dirtyTaskFileControls = new ArrayList<TestComponentToggleWidget>();
	
	public TaskTemplateWidget(Composite parent, IEditorFrame editor, ScapaDialogSettings settings, ScapaJapiController cntrlr)
	{
		super(parent, SWT.NONE);
		
		this.parentEditor = editor;
		
		this.settings = settings;
		
		this.cntrlr = cntrlr;
	
		setLayout(new GridLayout());
	}
	
	public void setTestComponent(TEMTestComponent testComponent)
	{
		try
		{
			this.testComponent = testComponent;
			
			template = testComponent.extractTemplate();
			
			ArrayList ungroupedParameters = template.getDeclare().getParameters();
			
			if (ungroupedParameters != null && ungroupedParameters.size() > 0)
			{
				ungroupedParametersComposite = new Composite(this, SWT.NONE);
				ungroupedParametersComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
				ungroupedParametersComposite.setLayout(new GridLayout(2, false));
				
				presentParameters(ungroupedParameters, ungroupedParametersComposite);
			}
			
			ArrayList groups = template.getDeclare().getGroups();
			
			if (groups != null && groups.size() > 0)
			{
				boolean sectioned = true;
				
				if (sectioned)
				{
					Sections sections = new Sections(this, getClass().getSimpleName() + "_" + testComponent.getName() + "_Sections");
					sections.setLayoutData(new GridData(GridData.FILL_BOTH));
					
					for (int i=0; i<groups.size(); i++)
					{
						TEMGroup g = (TEMGroup)groups.get(i);
						
						String presentationName = replaceSingleUnderscores(g.getName());
	
						SectionedItem section = new SectionedItem(sections);
						section.setText(presentationName);
						
						Composite composite = new Composite(section.getContent(), SWT.NONE);
						composite.setLayout(new GridLayout(2, false));
						
						presentParameters(g.getParameters(), composite);
					}
					
					sections.itemsAdded();
				}
				else
				{
					for (int i=0; i<groups.size(); i++)
					{
						TEMGroup g = (TEMGroup)groups.get(i);
	
						org.eclipse.swt.widgets.Group groupComposite = new org.eclipse.swt.widgets.Group(this, SWT.NONE);
						groupComposite.setText(replaceSingleUnderscores(g.getName()));
						groupComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
						groupComposite.setLayout(new GridLayout(2, false));
						
						ArrayList parameters = g.getParameters();
						
						if (presentParameters(parameters, groupComposite))
							groupComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
					}
				}
			}
			
			if (getChildren().length == 0)
			{
				MessageWidget msgWidget = new MessageWidget(this);
				msgWidget.setLayoutData(new GridData(GridData.FILL_BOTH));
				
				msgWidget.setMessage(templateInstructions(), MessageWidget.TYPE_INFO);
			}
			
			layout(true);
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}
	
	private boolean presentParameters(ArrayList parameters, Composite parent) throws TEMInvalidTestException
	{
		boolean expands = false;
		
		VariableParametersArrayList vp = new VariableParametersArrayList();
		
		for (int i=0; i<parameters.size(); i++)
		{
			TEMParameter p = (TEMParameter)parameters.get(i);
			
			if (p.isVariedAtRuntime())
				vp.add(p);
			else
			{
				Label label = new Label(parent, SWT.NONE);

				String presentationName = replaceSingleUnderscores(p.getName());
				
				label.setText(presentationName);
				
				if (presentParameter(p, parent))
				{
					label.dispose();
					label = null;

					if (!expands)
						expands = true;
				}
			}
		}
		
		if (vp.size() > 0)
		{
			if (((TEMParameter)parameters.get(0)).getGroup().getPicker() == TEMGroup.FIXED)
			{
				if (vp.size() == 1)
				{
					Label label = new Label(parent, SWT.NONE);
					label.setText(replaceSingleUnderscores(vp.get(0).getName()));
					
					presentVariantChoice(vp.get(0), parent);
				}
				else
				{
					FixedPickerParametersWidget variantsComposite = new FixedPickerParametersWidget(parent, testComponent, vp, parentEditor);
					variantsComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
					((GridData)variantsComposite.getLayoutData()).horizontalSpan = 2;
					
					expands = true;
				}
			}
			else
			{
				VariableParametersWidget variantsComposite = new VariableParametersWidget(parent, testComponent, vp, parentEditor);
				variantsComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
				((GridData)variantsComposite.getLayoutData()).horizontalSpan = 2;
				
				expands = true;
			}
		}
		
		return expands;
	}
	
	private boolean createComplexTypeEditor(TEMParameter parameter, Composite parent)
	{
		boolean created = false;
		
		try
		{
			String type = parameter.getType();
			if (parameter.getConnector().isNewComplexType(type))
			{
				int index = parameter.getVariants().size() == 1 ? 0 : 1;
				String variantValueText = ((TEMParameterChild)parameter.getVariants().get(index)).getValue();
				
				if (type.equals("TEST_COMPONENT_REF"))
				{
					TEMTestComponent testComponent = null;
					
					boolean projectReference = false;
					
					if (variantValueText != null && variantValueText.trim().length() > 0)
					{
						TEMTestComponentsContainerTest tmpTest = new TEMTestComponentsContainerTest();
						
						File f = new File(variantValueText);
						
						if (f.exists())
						{
							try
							{
								testComponent = new TEMFileBasedTestComponent(tmpTest);
								((TEMFileBasedTestComponent)testComponent).setFile(f);
								((TEMFileBasedTestComponent)testComponent).refreshFromFile();
							}
							catch (Exception e)
							{
								testComponent = null;
							}
						}
						
						if (testComponent == null)
						{
							try
							{
								testComponent = new TEMTestComponent(tmpTest);
								
								String resolved = variantValueText;
								
								if (cntrlr != null)
								{
									resolved = SCController.fetchTaskFromProjectComponentRef(variantValueText, cntrlr);
									projectReference = !resolved.equals(variantValueText);
								}

								testComponent.setDomElement(new DocumentHelper().fetchScapaDocFromXMLContainer(resolved, false).getDocumentElement());
							}
							catch(Exception e)
							{
								testComponent = null;
							}
						}
						
						if (testComponent != null)
						{
							testComponent.setName(parameter.getName());
							testComponent.setReadOnly(this.testComponent.isReadOnly() || projectReference);
							tmpTest.addChild(testComponent);
						}
					}
					
					ComplexEditorChangeListener changeListener = new ComplexEditorChangeListener();
					
					TestComponentToggleWidget widget = new TestComponentToggleWidget(parent, changeListener, "Test Component");
					if (!this.testComponent.isReadOnly() && !projectReference && variantValueText.equals(""))
						widget.allowCreation();
					widget.setCreationName(parameter.getName());
					widget.setLayoutData(new GridData(GridData.FILL_BOTH));
					((GridData)widget.getLayoutData()).horizontalSpan = 2;
					
					if (testComponent == null && !variantValueText.equals(""))
						widget.setUnparseableTaskText(variantValueText);
					
					widget.setTestComponent(testComponent, null);
					
					changeListener.setControl(widget);
					widget.setData(parameter);
					
					created = true;
				}
				else if (type.equals("SCAPA_CLIENT_HOSTS"))
				{
					ComplexEditorChangeListener changeListener = new ComplexEditorChangeListener();
					
					ComplexEditorScapaClientHosts widget = new ComplexEditorScapaClientHosts(parent, variantValueText, testComponent.isReadOnly() ? null : changeListener);
					widget.setLayoutData(new GridData(GridData.FILL_BOTH));
					((GridData)widget.getLayoutData()).horizontalSpan = 2;
					
					changeListener.setControl(widget);
					widget.setData(parameter);
					
					created = true;
				}
			}
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		
		return created;
	}
		
	private boolean presentParameter(TEMParameter parameter, Composite parent) throws TEMInvalidTestException
	{
		if (createComplexTypeEditor(parameter, parent))
			return true;
		else
		{			
			String type = parameter.getType();
			type = parameter.getConnector().isNewComplexType(type) ? parameter.getConnector().getComplexBaseType(type) : type;
		
			int index = parameter.getVariants().size() == 1 ? 0 : 1;
			String variantValueText = ((TEMParameterChild)parameter.getVariants().get(index)).getValue();
			
			if (type.equals("boolean"))
			{
				Button button = new Button(parent, SWT.CHECK);
				button.setSelection(Boolean.parseBoolean(variantValueText));
				button.setData(parameter);
				if (testComponent.isReadOnly())
					button.setEnabled(false);
				else
					button.addSelectionListener(this);
			}
			else if (type.equals("object") || type.equals("opaque") || type.equals("block"))
			{
				Label label = new Label(parent, SWT.BORDER);
				label.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
				label.setText(variantValueText);
			}
			else
			{
				Text text = new Text(parent, SWT.BORDER);
				text.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
				text.setText(variantValueText);
				text.setData(parameter);
				if (testComponent.isReadOnly())
					text.setEditable(false);
				else
				{
					if (type.equals("int") || type.equals("short") || type.equals("long"))
						text.addVerifyListener(new IntegerVerifyListener());
					else if (type.equals("float"))
						text.addVerifyListener(new FloatVerifyListener());
					else if (type.equals("double"))
						text.addVerifyListener(new DoubleVerifyListener());
					
					text.addModifyListener(this);
				}
			}
			return false;
		}
	}
	
	private void presentVariantChoice(TEMParameter parameter, Composite parent) throws TEMInvalidTestException
	{
		Combo combo = new Combo(parent, SWT.READ_ONLY);
		
		ArrayList variants = parameter.getVariants();
		String [] comboOptions = new String[variants.size() - 1];
		
		for (int i=0; i<comboOptions.length; i++)
			comboOptions[i] = ((TEMVariant)variants.get(i+1)).getValue();
		
		combo.setItems(comboOptions);
		combo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		combo.setData(parameter);
		
		combo.select(parameter.getGroup().getPickerValue());

		if (testComponent.isReadOnly())
			combo.setEnabled(false);
		else
			combo.addSelectionListener(this);
	}
	
	public void widgetDefaultSelected(SelectionEvent e)
	{
		widgetSelected(e);
	}
	
	public void widgetSelected(SelectionEvent e)
	{		
		Object source = e.getSource();
		
		if (source instanceof Control)
		{
			if (((Control)source).getData() != null && ((Control)source).getData() instanceof TEMParameter)
			{
				TEMParameter p = (TEMParameter)((Control)source).getData();
			
				try
				{
					if (source instanceof Combo)
					{
						p.getGroup().setPickerValue(((Combo)source).getSelectionIndex());
						testComponent.applyGroupTemplate(p.getGroup());
						parentEditor.markDirty();
					}
					else if (source instanceof Button)
					{
						int index = p.getVariants().size() == 1 ? 0 : 1;
						((TEMParameterChild)p.getVariants().get(index)).setValue(String.valueOf( ((Button)source).getSelection()));
						testComponent.applyParameterTemplate(p);
						parentEditor.markDirty();
					}
				}
				catch (Exception x)
				{
					x.printStackTrace();
				}
			}
		}
	}
	
	public void modifyText(ModifyEvent e) 
	{
		Object source = e.getSource();
		
		if (source instanceof Control)
		{
			if (((Control)source).getData() != null && ((Control)source).getData() instanceof TEMParameter)
			{
				TEMParameter p = (TEMParameter)((Control)source).getData();
				
				try
				{
					String type = p.getType();
					type = p.getConnector().isNewComplexType(type) ? p.getConnector().getComplexBaseType(type) : type;

					if (source instanceof Text)
					{
						String newValue = ((Text)source).getText();
						
						try
						{
							if (type.equals("int"))
								Integer.parseInt(newValue);
							else if (type.equals("short"))
								Short.parseShort(newValue);
							else if (type.equals("long"))
								Long.parseLong(newValue);
							else if (type.equals("float"))
								Float.parseFloat(newValue);
							else if (type.equals("double"))
								Double.parseDouble(newValue);
							
							int index = p.getVariants().size() == 1 ? 0 : 1;
							((TEMParameterChild)p.getVariants().get(index)).setValue(newValue);
							
							testComponent.applyParameterTemplate(p);
							parentEditor.markDirty();
						}
						catch (NumberFormatException nfe)
						{
							if (newValue.trim().length() > 0)
								System.out.println(getClass().getName() + " - ignoring invalid " + type + " value:[" + newValue + "]");
						}
						catch (Exception ee)
						{
							ee.printStackTrace();
						}
					}
				}
				catch (TEMInvalidTestException x)
				{
					x.printStackTrace();
				}
			}
		}
	}
	
	public void save()
	{
		try
		{
			testComponent.applyTemplate(template);
			
			for (int i=0; i<dirtyTaskFileControls.size(); i++)
			{
				TestComponentToggleWidget control = dirtyTaskFileControls.get(i);
				
				TEMTestComponent tc = control.getTestComponent();
				
				if (tc instanceof TEMFileBasedTestComponent)
					((TEMFileBasedTestComponent)tc).save();
			}
			dirtyTaskFileControls.clear();
		}
		catch (Exception e)
		{
			MessageDialog.openError(getShell(), "Save '" + testComponent.getName() + "' Failed", e.getClass().getName() + "\n" + e.getMessage());
		} 
	}
	
	
	public static String replaceSingleUnderscores(String input)
	{
		char [] chars = input.toCharArray();
		
		for (int i=0; i<chars.length; i++)
			if (i>0 && i<chars.length - 2)
				if (chars[i] == '_' && input.charAt(i-1) != '_' && input.charAt(i+1) != '_')
					chars[i] = ' ';
					
		return new String(chars);
	}
	
	class ComplexEditorChangeListener implements IEditorFrame, IDistributionEditor
	{
		Control control;
		
		public void setControl(Control control)
		{
			this.control = control;
		}
		
		public void markDirty() 
		{
			if (control != null)
			{
				if (control.getData() != null && control.getData() instanceof TEMParameter)
				{
					TEMParameter p = (TEMParameter)control.getData();
					
					try
					{
						String type = p.getType();
						
						String newValue = null;

						if (type.equals("TEST_COMPONENT_REF") && control instanceof TestComponentToggleWidget)
						{
							TEMTestComponent tc = ((TestComponentToggleWidget)control).getTestComponent();
							
							if (tc != null)
							{
								if (tc instanceof TEMFileBasedTestComponent)
								{
									newValue = ((TEMFileBasedTestComponent)tc).getFile().getPath();
									
									if (!dirtyTaskFileControls.contains(control))
										dirtyTaskFileControls.add((TestComponentToggleWidget)control);
								}
								else
								{
									newValue = HexData.stringToHexString(new DocumentHelper().convertDocumentToStringNoDTD(tc.getDomElement().getOwnerDocument()));
								}
							}
						}
						else if (type.equals("SCAPA_CLIENT_HOSTS") && control instanceof ComplexEditorScapaClientHosts)
						{
							newValue = ((ComplexEditorScapaClientHosts)control).getHostsString();
						}
						
						if (newValue != null)
						{
							int index = p.getVariants().size() == 1 ? 0 : 1;
							((TEMParameterChild)p.getVariants().get(index)).setValue(newValue);

							testComponent.applyParameterTemplate(p);
							parentEditor.markDirty();
						}
					}
					catch (Exception x)
					{
						x.printStackTrace();
					}
				}
			}
		}
	
		public void clearDirty() 
		{
		}
	
		public boolean isDirty() 
		{
			return false;
		}

		public void hostNameUpdated()
		{
		}

		public void refreshTree(TEMElement element) 
		{
		}
		
		public void updateFrame(String selectedTypeLabel, String selectionDescription)
		{
			if (parentEditor != null)
				parentEditor.updateFrame(selectedTypeLabel, selectionDescription);
		}

		public void updateCommand(String commandId)
		{
			if (parentEditor != null)
				parentEditor.updateCommand(commandId);
		}
	}
	
	String templateInstructions()
	{
		StringBuffer instructions = new StringBuffer("No Template user-interface could be generated from the Component '" + testComponent.getName() + "'.\n\nNo eligible Parameters found." );
		
		instructions.append("\n\n\nA Template user-interface is generated from those Parameters declared in the Component that satisfy the following criteria...");
		instructions.append("\n\n1. Must be used - the Parameter must be used, as an argument to an API Call, somewhere in one of the Component's Procedures.");
		instructions.append("\n\n2. Must be an input - the first use of the Parameter, within the Procedures Section, must be as an 'In' argument to its API Call.");
		instructions.append("\n\n3. Must be visible - the Parameter name must NOT start with the string 'P_'.");
		
		return instructions.toString();
	}
}
