package com.scapatech.controller.testeditmodel.testcomponent;

import java.io.IOException;
import java.util.ArrayList;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.controller.scapa5model.Scapa5Test;
import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.TEMMismatchedTemplateException;
import com.scapatech.controller.testeditmodel.search.TEMSearchProperty;
import com.scapatech.controller.testeditmodel.search.TEMSearcher;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMDeclareSection;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameterChild;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMSampled;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecute;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteChild;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMWait;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.application.Application;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;

public class TEMTestComponent extends TEMTestComponentElement
{
	public static final String behaviourResourceDocType					= "component";
	public static final String behaviourResourceConfigurationAttribute	= "configuration";
	public static final String behaviourResourceTaskAttribute			= "task";
	
	protected TEMDeclareSection declare;
	protected TEMExecute execute;
	
	protected String name = "Untitled";
	protected String description = "";
	protected String application = "";
	protected String baseVersion = "2.0";
	protected String connectorVersion = "2.0";
	protected int editorHint = 0;
	protected int runtimeHint = 0;
	protected String encryptor = "";
	
	boolean readOnly;
	
	public TEMTestComponent(TEMElement parent)
	{		
		super(parent);
		
		declare = new TEMDeclareSection(this);
		execute = new TEMExecute(this);
	}
	
	public void setDomElement(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		String tmp = element.getAttribute("name");
		if (!Utilities.isBlank(tmp))
			setName(tmp);

		tmp = element.getAttribute("editorHint");
		if (!Utilities.isBlank(tmp))
			try
			{
				setEditorHint(Integer.parseInt(tmp));
			}
			catch (NumberFormatException e)
			{
				throw new TEMInvalidTestException("Invalid 'editorHint' attribute value");
			}

		tmp = element.getAttribute("runtimeHint");
		if (!Utilities.isBlank(tmp))
			try
			{
				setRuntimeHint(Integer.parseInt(tmp));
			}
			catch (NumberFormatException e)
			{
				throw new TEMInvalidTestException("Invalid 'runtimeHint' attribute value");
			}

		setApplicationName(element.getAttribute("application"));
		setBaseVersion(element.getAttribute("baseVersion"));
		setConnectorVersion(element.getAttribute("connectorVersion"));
		setEncryptor(element.getAttribute("encryptor"));
		//setConfiguration(element.getAttribute("configuration"));
		
		NodeList describes = element.getElementsByTagName("describe");
		NodeList declares = element.getElementsByTagName("declare");
		NodeList executes = element.getElementsByTagName("execute");

		if (describes != null && describes.getLength() > 0)
			description = getDomNodeValue((Element)describes.item(0), "");
		
		if (declares != null && declares.getLength() > 0)
			declare = new TEMDeclareSection(this, (Element)declares.item(0));
		else
			declare = new TEMDeclareSection(this);
					 
		if (executes != null && executes.getLength() > 0)
			execute = new TEMExecute(this, (Element)executes.item(0));
		else
			execute = new TEMExecute(this);
	}
	
	public Element getDomElement() throws DocumentHelperException
	{
		return getDomElement((new DocumentHelper()).blankDocument(getDomNodeName()));
	}

	public Element getDomElement(Document document) throws DocumentHelperException
	{
		Element element = document.createElement(getDomNodeName());
		if (document.getDocumentElement().getNodeName().equals(getDomNodeName()))
			element = document.getDocumentElement();
					
		if (!Utilities.isBlank(name))
			element.setAttribute("name", name);
		element.setAttribute("application", application);
		element.setAttribute("baseVersion", baseVersion);
		element.setAttribute("connectorVersion", connectorVersion);
		element.setAttribute("encryptor", encryptor);
		//element.setAttribute("configuration", getConfigurationAsString());
		
		if (editorHint > 0)
			element.setAttribute("editorHint", "" + editorHint);
		
		if (runtimeHint > 0)
			element.setAttribute("runtimeHint", "" + runtimeHint);

		if (!Utilities.isBlank(encryptor))
			element.setAttribute("encryptor", encryptor);
		
		if (!Utilities.isBlank(description))
		{
			Element desc = document.createElement("describe");
			setDomNodeValue(desc, description);
			element.appendChild(desc);
		}
		
		element.appendChild(declare.getDomElement(element.getOwnerDocument()));
		element.appendChild(execute.getDomElement(element.getOwnerDocument()));
		
		return element;
	}
	
	public String getDomNodeName()
	{
		return DOM_TASK_NAME;
	}	
	
	protected String getUniqueName()
	{
		return uniqueName == null ? getName() : uniqueName;
	}
	
	public boolean hasChildren()
	{
		return true;
	}
	
	public Object [] getChildren()
	{
		return new Object[]{declare, execute};
	}
	
	public boolean isEmpty()
	{
		return !declare.hasChildren() && execute.isEmpty();
	}
	
	public Application getConnector() throws TEMInvalidTestException
	{
		if (application != null && application.length() > 0)
		{
			try
			{
				Application connector = getTest().getApplication(application);
				
				if (connector.getParentConnector() != null)
					connector = getTest().getApplication(connector.getParentConnector());
				
				if (connector == null)
					throw new TEMInvalidTestException("Application '" + application + "' not found");
				
				return connector;
			}
			catch (TEMInvalidTestException e)
			{
				try
				{
					return new Application(application);
				}
				catch (Exception ex)
				{
					throw new TEMInvalidTestException("Unexpected exception while constructing " + application + " Application object - " + ex.getClass().getSimpleName() + "(" + ex.getMessage() + ")");
				}
			}
		}
		else
			throw new TEMInvalidTestException("Application property not set");
	}
	
	public Application getPresentationConnector() throws TEMInvalidTestException
	{
		if (application != null && application.length() > 0)
		{
			try
			{
				Application connector = getTest().getApplication(application);
				
				if (connector == null)
					throw new TEMInvalidTestException("Application '" + application + "' not found");
				
				return connector;
			}
			catch (TEMInvalidTestException e)
			{
				try
				{
					return new Application(application);
				}
				catch (Exception ex)
				{
					throw new TEMInvalidTestException("Unexpected exception while constructing " + application + " Application object - " + ex.getClass().getSimpleName() + "(" + ex.getMessage() + ")");
				}
			}
		}
		else
			throw new TEMInvalidTestException("Application property not set");
	}
	
	public String getEncryptor()
	{
		return encryptor;
	}

	public TEMDeclareSection getDeclare() throws TEMInvalidTestException
	{
		return declare;
	}
	
	public TEMExecute getExecute() throws TEMInvalidTestException
	{
		return execute;
	}
	
	public TEMTestComponent getUsecase() throws TEMInvalidTestException
	{
		return this;
	}
	
	public String getName()
	{
		return name;
	}

	public String getDescription()
	{
		return description;
	}
	
	public String getApplicationName() throws TEMInvalidTestException
	{
		return getConnector().getApplicationName();
	}
	
	public String getBaseVersion()
	{
		return baseVersion;
	}
	
	public String getConnectorVersion()
	{
		return connectorVersion;
	}
	
	public boolean isWorkflow() throws TEMInvalidTestException
	{
		if (getApplicationName().equals("com.scapatech.scapapapi"))
		{
			try
			{
				return new Scapa5Test(this).getPlaceholderNames().size() > 0;
			}
			catch (Exception ignore){}
		}
		return false;
	}

	public void setName(String name) throws TEMInvalidTestException
	{
		validateProperty("Name", name);
		
		if (getTest() != null)
			if (getTest().isTestComponentNameUsed(name, this))
				throw new TEMInvalidTestException(getNameUsedMessage(name));
		
		this.name = name;	
	}

	public void setDescription(String description)
	{
		if (description == null)
			this.description = "";
		else 
			this.description = description;
	}
	
	public void setApplicationName(String application) throws TEMInvalidTestException
	{
		getTest().putApplication(application);
		this.application = application;
	}
	
	public void setEncryptor(String encryptor)
	{
		this.encryptor = Utilities.isBlank(encryptor) ? "" : encryptor;
	}
	
	public void setBaseVersion(String baseVersion)
	{
		this.baseVersion = baseVersion;
	}
	
	public void setConnectorVersion(String connectorVersion)
	{
		this.connectorVersion = connectorVersion;
	}
	
	public void setEditorHint(int hint)
	{
		this.editorHint = hint;
	}
	
	public int getEditorHint()
	{
		return editorHint;
	}
	
	public void setRuntimeHint(int hint)
	{
		this.runtimeHint = hint;
	}
	
	public int getRuntimeHint()
	{
		return runtimeHint;
	}

	public void clear()
	{
		declare.clear();
		execute.clear();
	}
	
	public String getUniqueTestComponenetName(String name)
	{	
		return ((TEMTestComponentsContainerTest)parent).getUniqueTestComponentName(name);	
	}
	
	public String getInvokersConfigFilePath() 
	{
		return null;
	}
	
	public void setInvokersConfigFile(String path){}
	
	public void paste_usecase(Element element,String name,String description) throws DocumentHelperException, TEMInvalidTestException	
	{
		/*
		TestEditorPlugin.DBG.info("Attempting to paste into Usecase '" + getName() +"'");
		ScapaTreeSection section = ((TestComponentsContainerTest)parent).model.getSection();
		if (element.getNodeName().equals(DOM_TASK_NAME))
		{
			if (!MessageDialog.openConfirm(section.getShell(),TestEditorPlugin.getString("GENERIC_SPECIFY_TASK"),TestEditorPlugin.getString("GENERIC_CANT_REFERE_SAME_TASK")))
				return;
				
			section.setWaitCursor(true);
			
			DocumentHelper dochelp = new DocumentHelper();
			String oldResource = dochelp.convertDocumentToString(element.getOwnerDocument());

			PasteTestComponentWizard wiz = new PasteTestComponentWizard(section);
			WizardDialog dialog = new WizardDialog(section.getShell(),wiz);
			
			if (dialog.open()==Window.CANCEL)
			{
				section.setWaitCursor(false);
				return;
			}

			String filename = wiz.getTaskPath();
			String resource;
			
			try
			{
			//	Display d = getShell().getDisplay();
			//	waitCursor = new Cursor(d, SWT.CURSOR_WAIT);
			//			setDisplayCursor(waitCursor);
				resource = wiz.getResource(oldResource);
			}
			catch (InvalidTestSuiteException e)
			{
				//MessageDialog.openError(section.getShell(), TestEditorPlugin.getString("GENERIC_OPEN_ERROR_CANT_ADD_TEST_COMP"),TestEditorPlugin.getString("GENERIC_OPEN_ERROR_CANT_ADD_TEST_COMP1")+"\n\n" + e.getClass().getName() + "\n" + e.getMessage());
				MessageDialog.openError(section.getShell(), TestEditorPlugin.getString("GENERIC_OPEN_ERROR_CANT_ADD_TEST_COMP"),TestEditorPlugin.getString("GENERIC_OPEN_ERROR_CANT_ADD_TEST_COMP1")+"\n\n" + e.getClass().getName() + "\n" + e.getMessage());
				TestEditorPlugin.DBG.error("Could not add the TestComponent to this TestSuite - " + e.getMessage());
				TestEditorPlugin.DBG.logVisibleError(e);
				section.setWaitCursor(false);
//				setDisplayCursor(null);			
				return;				
			}			
			
			TPFTestComponent newTestComponent = Common_TestprofileFactory.eINSTANCE.createTPFTestComponent();			
			//newTestComponent.setType(TestEditorPlugin.SCAPA_TESTCASE_DESC);
			String newName = getTest().getUniqueTestComponentName(name);
			newTestComponent.setName(newName);
			newTestComponent.setDescription(description);
			
			int placementIndex = getTest().getUsecases().indexOf(this);
			((HyadesTestComponentsContainerTest)getTest()).getTestSuite().getTestComponents().add(placementIndex, newTestComponent);
			
			TPFBehavior behavior = Common_TestprofileFactory.eINSTANCE.createTPFBehavior();
			behavior.setResource(resource);
			newTestComponent.getBehaviors().add(behavior);

			TestComponent usecase = new HyadesTestComponent(getParent(), newTestComponent);			
			getTest().insertChild(usecase, this);			
		}
		else
		{
			throw new InvalidTestSuiteException(TestEditorPlugin.getString("TESTCOMPONENT_INVL_TEST_EXCP_TEST_CANT_CONTAIN")+" " + element.getNodeName() + TestEditorPlugin.getString("TESTCOMPONENT_INVL_TEST_EXCP_ELEMENT"));
		}
		*/
	}
	
	public void search(TEMSearcher searcher) throws TEMInvalidTestException
	{
		Object [] searchArray = new Object[4];
		
		searchArray[0] = new TEMSearchProperty(this, "name", getName()); 
		searchArray[1] = new TEMSearchProperty(this, "description", getDescription());
		searchArray[2] = declare;
		searchArray[3] = execute;

		searcher.search(searchArray);
	}

	
	public void equivalenceProcess(ArrayList types) throws TEMInvalidTestException
	{
		for (int i=0; i<execute.getAllChildren().size(); i++)
		{
			TEMExecuteChild child = (TEMExecuteChild)execute.getAllChildren().get(i);
			
			if (child instanceof TEMApiCall)
				((TEMApiCall)child).equivalenceProcess(types);
		}
	}
	
	public void getUniqueValues(String type, ArrayList uniqueValues)
	{
		for (int i=0; i<execute.getAllChildren().size(); i++)
		{
			TEMExecuteChild child = (TEMExecuteChild)execute.getAllChildren().get(i);
			
			if (child instanceof TEMApiCall)
				((TEMApiCall)child).getUniqueValues(type, uniqueValues);
		}
	}
	
	public void parameterise(String value) throws TEMInvalidTestException
	{
		for (int i=0; i<execute.getAllChildren().size(); i++)
		{
			TEMExecuteChild child = (TEMExecuteChild)execute.getAllChildren().get(i);
			
			if (child instanceof TEMApiCall)
				((TEMApiCall)child).parameterise(value);
		}
	}
	
	public boolean isReadOnly()
	{
		return readOnly;
	}
	
	public void setReadOnly(boolean readOnly)
	{
		this.readOnly = readOnly;
	}
	
	public void save() throws IOException, TEMInvalidTestException, DocumentHelperException
	{
		// Do nothing. This base class has no file reference. This method should never be called, except on sub-classes which do have file references.
	}
	
	public TEMTestComponent extractTemplate() throws TEMInvalidTestException, DocumentHelperException
	{
		TEMTestComponentsContainerTest test = new TEMTestComponentsContainerTest();
		test.setName("<testcomponenttemplate_containertest_stub>");
		
		TEMTestComponent template = new TEMTestComponent(test);
		test.addChild(template);
		template.setName(getName());
		template.setDescription(getDescription());
		template.setApplicationName(getApplicationName());

		ArrayList<TEMParameter> outParameters = new ArrayList<TEMParameter>();
		
		ArrayList executeKids = getExecute().getAllChildren();
		
		for (int i=0; i<executeKids.size(); i++)
		{
			TEMExecuteChild kid = (TEMExecuteChild)executeKids.get(i);
			
			if (kid instanceof TEMApiCall)
			{
				TEMApiCall call = (TEMApiCall)kid;
				
				ArrayList datas = call.getDatas();
				
				for (int j=0; j<datas.size(); j++)
				{
					TEMData data = (TEMData)datas.get(j);
					
					if (data.getIn() != null && data.getIn().getStringFragments().size() > 0)
					{
						for (int k=0; k<data.getIn().getStringFragments().size(); k++)
						{
							TEMParameter parameter = data.getIn().getStringFragment(k).getParameter();
							
							if (checkParameter(parameter, template, outParameters))
								copyParameter(parameter, template);
						}
					}
					else
					{
						TEMParameter parameter = data.getParameter();
						
						if (checkParameter(parameter, template, outParameters))
						{
							if (data.getOut() != null)
							{
								outParameters.add(parameter);
							}
							else
							{
								String [][] callDatas = getConnector().getCallData(call.getProcedure());

								if (j >= callDatas[0].length || callDatas[3][j].equals("in"))
									copyParameter(parameter, template);
								else
									outParameters.add(parameter);
							}
							
						}
					}
				}
			}
			else if (kid instanceof TEMWait)
			{
				TEMWait wait = (TEMWait)kid;
				
				TEMParameter parameter = wait.getParameter();
				
				if (checkParameter(parameter, template, outParameters))
					copyParameter(parameter, template);
			}
		}
		
		return template;
	}
	
	private boolean checkParameter(TEMParameter parameter, TEMTestComponent template, ArrayList<TEMParameter> outParameters) throws TEMInvalidTestException
	{
		if (parameter == null)
			return false;
		else if (parameter.getSampledIntent() == TEMSampled.OUT)
			return false;
		else if (parameter.getName().startsWith("P_"))
			return false;
		else if (template.getDeclare().getParameter(parameter.getName()) != null)
			return false;
		else if (outParameters.contains(parameter))
			return false;
		else 
			return true;
	}
	
	private void copyParameter(TEMParameter parameter, TEMTestComponent testComponent) throws TEMInvalidTestException, DocumentHelperException
	{
		TEMGroup group = parameter.getGroup();
		
		if (group == null)
		{
			TEMParameter newParameter = new TEMParameter(testComponent.getDeclare(), parameter.getDomElement());
			testComponent.getDeclare().addParameter(newParameter);
		}
		else
		{
			TEMGroup templateGroup = testComponent.getDeclare().getGroup(group.getName());
			
			if (templateGroup == null)
			{
				templateGroup = new TEMGroup(testComponent.getDeclare(), group.getDomElement());
				testComponent.getDeclare().addGroup(templateGroup);
			}
			
			TEMParameter newParameter = new TEMParameter(templateGroup, parameter.getDomElement());
			templateGroup.addParameter(newParameter);
		}
	}
	
	public void applyTemplate(TEMTestComponent template) throws TEMInvalidTestException, TEMMismatchedTemplateException
	{
		ArrayList params = template.getDeclare().getParameters();
		
		for (int i=0; i<params.size(); i++)
			applyParameterTemplate((TEMParameter)params.get(i));
		
		ArrayList groups = template.getDeclare().getGroups();
		
		for (int i=0; i<groups.size(); i++)
			applyGroupTemplate((TEMGroup)groups.get(i));
	}
	
	public void applyParameterTemplate(TEMParameter templateParameter) throws TEMInvalidTestException, TEMMismatchedTemplateException
	{
		TEMParameter p = getDeclare().getParameter(templateParameter.getName());
		
		if (p != null)
		{
			p.clearVariants();
			p.addEmptyVariants(templateParameter.getVariants().size() - 1);
			
			for (int i=0; i<templateParameter.getVariants().size(); i++)
				((TEMParameterChild)p.getVariants().get(i)).setValue(((TEMParameterChild)templateParameter.getVariants().get(i)).getValue());
		}
		else
			throw new TEMMismatchedTemplateException("Parameter '" + templateParameter.getName() + "' not found in TestComponent");
	}

	public void applyGroupTemplate(TEMGroup templateGroup) throws TEMInvalidTestException, TEMMismatchedTemplateException
	{
		TEMGroup g = getDeclare().getGroup(templateGroup.getName());
		
		if (g != null)
		{
			if (g.getPicker() == TEMGroup.FIXED)
				g.setPickerValue(templateGroup.getPickerValue());
			else
			{
				ArrayList params = templateGroup.getParameters();
				
				for (int i=0; i<params.size(); i++)
					applyParameterTemplate((TEMParameter)params.get(i));
			}
		}
		else
			throw new TEMMismatchedTemplateException("Group '" + templateGroup.getName() + "' not found in TestComponent");
	}
	
	public TEMTestComponent duplicate() throws TEMInvalidTestException, DocumentHelperException
	{
		TEMTestComponent clone = createTask(null);
		clone.setDomElement(getDomElement());
		return clone;
	}
	
	public static TEMTestComponent constructFromTask(String task) throws TEMInvalidTestException, DocumentHelperException
	{
		TEMTestComponent testComponent = createTask(null);
		testComponent.setDomElement(new DocumentHelper().fetchScapaDocFromXMLContainer(task, false).getDocumentElement());
		return testComponent;
	}

	public static TEMTestComponent constructFromTask(String task, String name) throws TEMInvalidTestException, DocumentHelperException
	{
		TEMTestComponent testComponent = createTask(name);
		testComponent.setDomElement(new DocumentHelper().fetchScapaDocFromXMLContainer(task, false).getDocumentElement());
		return testComponent;
	}
	
    public static TEMTestComponent emptyTask(String connector, String name) throws TEMInvalidTestException
    {
		TEMTestComponent testComponent = createTask(name);
		testComponent.setApplicationName(connector);
		return testComponent;
    }
    
    private static TEMTestComponent createTask(String name) throws TEMInvalidTestException
    {
		TEMTestComponentsContainerTest test = new TEMTestComponentsContainerTest();
		if (name != null)
			test.setName(name + "_ContainerTest");
		else
			test.setName("ContainerTest");
		TEMTestComponent testComponent = new TEMTestComponent(test);
		test.addChild(testComponent);
		
		if (name != null)
			testComponent.setName(name);
		
		return testComponent;
    }
}