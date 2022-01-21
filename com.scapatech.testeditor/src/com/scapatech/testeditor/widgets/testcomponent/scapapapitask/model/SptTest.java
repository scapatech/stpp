package com.scapatech.testeditor.widgets.testcomponent.scapapapitask.model;

import java.io.IOException;
import java.util.ArrayList;

import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.graphics.Image;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.scapatech.controller.scapa5model.Scapa5Test;
import com.scapatech.controller.scapa5model.Scapa5TestComponent;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.japi.ScapaJapi;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.ui.iui.element.IUITreeElement;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;
import com.scapatech.utils.iui.properties.IUIProperty;

public class SptTest extends Scapa5Test implements IUITreeElement
{
	boolean dirty = true;
	
	protected ArrayList<IUIProperty> properties = new ArrayList<IUIProperty>();
	
	public SptTest()
	{
		super();
	}

	public SptTest(TEMTestComponent testComponent) throws TEMInvalidTestException
	{
		super(testComponent);
	}
	
	protected Scapa5TestComponent createComponent(TEMApiCall call) throws TEMInvalidTestException
	{
		return new SptTestComponent(this, call); 
	}
	
	protected Scapa5TestComponent createComponent(String name, String description, String task, boolean embedded, String template) throws TEMInvalidTestException
	{
		return new SptTestComponent(this, name, description, task, embedded, template); 
	}
	
	public ScapaJapiController getScapaAPIController()
	{
		return null;
	}

	public ScapaJapiController connectScapaAPIController() throws TEMInvalidTestException, ScapaJapiException
	{
		return new ScapaJapi().controllerConnect(getControllerHost(), getControllerPort());
	}

	protected boolean openTask() throws TEMInvalidTestException
	{
		super.openTask();
		initialiseProperties();
			
		clearDirty();
		
		return true;
	}
	
	protected void createTask() throws TEMInvalidTestException
	{
		super.createTask();
		initialiseProperties();
	}
	
	protected void initialiseProperties() throws TEMInvalidTestException
	{
		getUIProperties().clear();
		
		//getUIProperties().add(new DataTextProperty("", "localhost", "localhost", "", CONTROLLER_HOST_STDPROP, new TaskProperty(getData(calls.get(CONTROLLER_CONNECT_CALL), 2), null, "Scapa_Controller_Host", "string", null, false, null)));
		//getUIProperties().add(new DataIntegerProperty("", 10232, 10232, "", CONTROLLER_PORT_STDPROP, new TaskProperty(getData(calls.get(CONTROLLER_CONNECT_CALL), 3), null, "Scapa_Controller_Port", "int", null, false, null)));
		
		for (int i=0; i<components.size(); i++)
			((SptTestComponent)getComponent(i)).initialiseProperties();
	}
	
	
	public void putDialogSettings(IDialogSettings dialogSettings)
	{
		IDialogSettings [] sections = dialogSettings.getSections();
		for (int i=0; i<sections.length; i++)
		{
			SptTestComponent modality = (SptTestComponent)getComponent(sections[i].getName());
			
			if (modality != null)
				modality.putDialogSettings(sections[i]);
		}
	}
	
	public void getDialogSettings(IDialogSettings dialogSettings)
	{
		for (int i=0; i<components.size(); i++)
			((SptTestComponent)components.get(i)).getDialogSettings(dialogSettings);
	}
	
	public String getComponentUniqueSettings(String testUniqueId, String componentName)
	{
		return testUniqueId != null ? (testUniqueId + "__SUB_" + componentName) : null;
	}
	
	public void markDirty()
	{
		dirty = true;
		
		for (int i=0; i<components.size(); i++)
			((SptTestComponent)components.get(i)).markDirty();
	}
	
	public void clearDirty()
	{
		dirty = false;
		
		for (int i=0; i<components.size(); i++)
			((SptTestComponent)components.get(i)).clearDirty();
		
	}
	
	public boolean isDirty()
	{
		if (dirty)
			return dirty;
		else
			for (int i=0; i<components.size(); i++)
				if (((SptTestComponent)components.get(i)).isDirty())
					return true;
		
		return dirty;
	}
	
	public void modalityMarkedDirty(SptTestComponent modality)
	{
		// do nothing
	}
	
	public void taskMarkedDirty()
	{
		// do nothing
	}
	
	public String getTaskOnDemand(String name)
	{
		return "";
	}
	
	public void save() throws TEMInvalidTestException, DocumentHelperException, IOException
	{
		for (int i=0; i<components.size(); i++)
			((SptTestComponent)components.get(i)).refreshModelFromWidget();
	}

	/*
	 *	IUITreeElement implementation... 
	 */
	
	public ArrayList<IUIProperty> getUIProperties()
	{
		if (properties == null)
			properties = new ArrayList<IUIProperty>();
		
		return properties;
	}
	
	public IUIProperty getUIProperty(int i)
	{
		return properties.get(i);
	}
	
	public IUIProperty getUIProperty(String id)
	{
		for (int i=0; i<properties.size(); i++)
			if (getUIProperty(i).getAttributeName().equals(id))
				return getUIProperty(i);

		return null;
	}

	public void setDomElement(Element element) throws Exception
	{
		for (int i=0; i<properties.size(); i++)
			getUIProperty(i).retrieveFrom(element);
	}
	
	public Element getDomElement(Document document) throws Exception
	{
		Element element = document.createElement(getDomNodeName());
		
		for (int i=0; i<properties.size(); i++)
			getUIProperty(i).persistTo(element);
		
		return element;
	}
	
	public Element getDomElement() throws Exception
	{
		Document document = new DocumentHelper().blankDocumentNoDTD(getDomNodeName());
		Element element = getDomElement(document);
		document.replaceChild(element, document.getDocumentElement());
		
		return element;
	}

	public String getDomNodeName() 
	{
		return getClass().getName();
	}

	public IUITreeElement getParent()
	{
		return null;
	}

	public IUITreeElement[] getChildren() 
	{
		return components.toArray(new IUITreeElement[components.size()]);
	}

	public boolean hasChildren() 
	{
		return components.size() > 0;
	}

	public String getName() 
	{
		return getClass().getSimpleName();
	}

	public String getDescription() 
	{
		return getName() + " [" + hashCode() + "]";
	}

	public Image getImage() 
	{
		return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_MACRO);
	}
	
	public void renameComponent(SptTestComponent component, String newName) throws TEMInvalidTestException
	{
		component.setName(newName);
	}
}
