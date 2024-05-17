package com.scapatech.controller.testeditmodel.testcomponent;

import java.util.ArrayList;
import java.util.Hashtable;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.search.TEMSearchProperty;
import com.scapatech.controller.testeditmodel.search.TEMSearcher;
import com.scapatech.utils.application.Application;
import com.scapatech.utils.document.DocumentHelperException;

public class TEMTestComponentsContainerTest extends TEMTestComponentElement
{
	public static double declareNavigatorMinVisible = 0;
	public static double declareNavigatorMaxVisible = 128;
	
	static Hashtable applications = new Hashtable();
	
	protected ArrayList usecases = new ArrayList();
	Hashtable declareNavigationIndices = new Hashtable();
	
	protected String name;
	protected String description;
	
	protected String workspace;
	
	public TEMTestComponentsContainerTest()
	{
		super(null);
	}
	
	public void setWorkspace(String workspace)
	{
		this.workspace = workspace;
	}
	
	public String getWorkspace()
	{
		return workspace;
	}
	
	public void save()
	{
	}

	public Element getDomElement(Document document) throws DocumentHelperException
	{
		Element element = document.createElement(getDomNodeName());
		
		for (int i=0; i<usecases.size(); i++)
			element.appendChild(((TEMTestComponent)usecases.get(i)).getDomElement(document));
		
		return element;
	}
	
	public void setDomElement(Element element) throws DocumentHelperException
	{
	}
	
	public String getDomNodeName()
	{
		return DOM_TEST_NAME;
	}	
	
	protected String getUniqueName()
	{
		return uniqueName == null ? getName() : uniqueName;
	}

	public String toString()
	{
		return name;
	}
	
	public boolean hasChildren()
	{
		return usecases.size() > 0;
	}
	
	public Object [] getChildren()
	{
		return usecases.toArray();
	}
	
	public TEMTestComponentsContainerTest getTest()
	{
		return this;
	}
	
	public TEMTestComponent getUsecase(String name)
	{
		for (int i=0; i<usecases.size(); i++)
			if (((TEMTestComponent)usecases.get(i)).getName().equals(name))
				return (TEMTestComponent)usecases.get(i); 
		
		return null;
	}

	public String getName()
	{
		return name;
	}
	
	public void setName(String name)
	{
		this.name = name;
	}

	public String getDescription()
	{
		return description;
	}
	
	public void setDescription(String description)
	{
		this.description = description;
	}
	
	public void clear()
	{
		usecases.clear();
	}
	
	public boolean isTestComponentNameUsed(String testComponentName, TEMTestComponent exempt)
	{
		for (int i=0; i<usecases.size(); i++)
			if (usecases.get(i) != exempt)
				if (((TEMTestComponent)usecases.get(i)).getName().equals(testComponentName)) return true;
		
		return false;
	}
	
	public ArrayList getUsecases()
	{
		return usecases;
	}
	
	public void addChild(TEMElement child)
	{
		usecases.add(child);
		setDeclareNavigationIndex((TEMTestComponent)child, 0);
	}
	
	public void insertChild(TEMElement child, TEMElement before)
	{
		usecases.add(usecases.indexOf(before), child);
		setDeclareNavigationIndex((TEMTestComponent)child, 0);
	}
	
	public void removeChild(TEMElement child)
	{
		usecases.remove(child);
	}
	
	public Application getApplication(String name)
	{
		return (Application)applications.get(name);
	}

	public void putApplication(String name) throws TEMInvalidTestException
	{
		try
		{
			synchronized (applications)
			{
				if (applications.get(name) == null)
				{
					Application app = new Application(name);
					
					applications.put(name, app);
					
					String parentConnectorName = app.getParentConnector();
					
					if (parentConnectorName != null)
					{
						putApplication(parentConnectorName);
						
						getApplication(parentConnectorName).override(app);
					}
				}
			}
		}
		catch (Exception ex)
		{
			throw new TEMInvalidTestException("Unexpected exception while constructing " + name + " Application object - " + ex.getClass().getSimpleName() + "(" + ex.getMessage() + ")");
		}
	}
	
	public int getDeclareNavigationIndex(TEMTestComponent usecase)
	{
		try
		{
			return ((Integer)declareNavigationIndices.get(usecase)).intValue();
		}
		catch (Exception e)
		{
			//System.out.println("Warning - No declare navigation index found for TestComponent '" + usecase.getName() + "'. There are currently " + declareNavigationIndices.size() + " declare navigation indices in the cache.");
			//e.printStackTrace();
		}
		
		return 0;
	}
	
	public void setDeclareNavigationIndex(TEMTestComponent usecase, int index)
	{
		if (declareNavigationIndices.contains(usecase))
			removeDeclareNavigationIndex(usecase);
			
		declareNavigationIndices.put(usecase, new Integer(index));
	}
	
	public void removeDeclareNavigationIndex(TEMTestComponent usecase)
	{
		declareNavigationIndices.remove(usecase);
	}
	
	public String getUniqueTestComponentName(String name)
	{
		while (isTestComponentNameUsed(name, null))
			name = UNIQUENESS_PREFIX + name;
		return name;
	}
	
	public void paste_usecase(Element element,String name,String description) throws DocumentHelperException, TEMInvalidTestException	
	{
		/*
		TestEditorPlugin.DBG.info("Attempting to paste into Usecase '" + getName() +"'");
		ScapaTreeSection section = model.getSection();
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
				MessageDialog.openError(section.getShell(), TestEditorPlugin.getString("GENERIC_OPEN_ERROR_CANT_ADD_TEST_COMP"), TestEditorPlugin.getString("GENERIC_OPEN_ERROR_CANT_ADD_TEST_COMP1")+"\n\n" + e.getClass().getName() + "\n" + e.getMessage());
				TestEditorPlugin.DBG.error("Could not add the TestComponent to this TestSuite - " + e.getMessage());
				TestEditorPlugin.DBG.logVisibleError(e);
				section.setWaitCursor(false);
//				setDisplayCursor(null);			
				return;				
			}			
			
			TPFTestComponent newTestComponent = Common_TestprofileFactory.eINSTANCE.createTPFTestComponent();			
			//newTestComponent.setType(TestEditorPlugin.SCAPA_TESTCASE_DESC);
			String newName = getUniqueTestComponentName(name);
			newTestComponent.setName(newName);
			newTestComponent.setDescription(description);
			testSuite.getTestComponents().add(newTestComponent);
			
			TPFBehavior behavior = Common_TestprofileFactory.eINSTANCE.createTPFBehavior();
			behavior.setResource(resource);
			newTestComponent.getBehaviors().add(behavior);

			TestComponent usecase = new TestComponent(this, newTestComponent);			
			addChild(usecase);			
		}
		else
		{
			//throw new InvalidTestSuiteException(TestEditorPlugin.getString("TEST_INVL_TEST_EXCP_ELEMENT_CANT_CONTAIN")+" " + element.getNodeName() + TestEditorPlugin.getString("GENERIC_INVL_TEST_EXCP_ELEMENT"));
			throw new InvalidTestSuiteException(TestEditorPlugin.getString("TEST_INVL_TEST_EXCP_ELEMENT_CANT_CONTAIN", element.getNodeName()));
		}
		*/
	}
	
	public void search(TEMSearcher searcher) throws TEMInvalidTestException
	{
		Object [] searchArray = new Object[2 + usecases.size()];
		
		searchArray[0] = new TEMSearchProperty(this, "name", getName()); 
		searchArray[1] = new TEMSearchProperty(this, "description", getDescription());

		for (int i=0; i<usecases.size(); i++)
			searchArray[i + 2] = usecases.get(i);
		
		searcher.search(searchArray);
	}
	
/*	public void paste_usecase(Element element,String name,String description) throws DocumentHelperException, InvalidTestSuiteException
	{
		TestEditorPlugin.DBG.info("Attempting to paste into TestSuite '" + getName() +"'");

		if (element.getNodeName().equals(DOM_TASK_NAME))
		{
			TPFTestComponent newTestComponent = Common_TestprofileFactory.eINSTANCE.createTPFTestComponent();
			newTestComponent.setName(getUniqueTestComponentName(name));			
			newTestComponent.setDescription(description);
			//newTestComponent.setType(TestEditorPlugin.SCAPA_TESTCASE_DESC);			

			Usecase usecase = new Usecase(this);			
			usecase.setDescription(description);
			usecase.setName(getUniqueTestComponentName(name));			
			usecase.setDomElement(element);

			
			TPFBehavior behavior = Common_TestprofileFactory.eINSTANCE.createTPFBehavior();
			DocumentHelper dochelp = new DocumentHelper();
			String resource = dochelp.convertDocumentToString(element.getOwnerDocument());
			behavior.setResource(resource);
			newTestComponent.getBehaviors().add(behavior);

			
			usecase.testComponent = newTestComponent;			
			addChild(usecase);
			testSuite.getTestComponents().add(newTestComponent);
			try
			{
				((ScapaTestSuiteEditorExtension)((ScapaBehaviourForm)this.model.getSection().getEditorForm()).getBaseEditorExtension()).getTestSuiteForm().relayout();
			}
			catch (NullPointerException e)
			{
				TestEditorPlugin.DBG.warning("Empty Usecase Lists.");
			}

									
		}
		else
		{
			throw new InvalidTestSuiteException("'TestSuite' element cannot contain '" + element.getNodeName() + "' element");
		}
	}*/

	
}
