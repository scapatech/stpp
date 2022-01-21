package com.scapatech.testeditor.widgets.testcomponent.scapapapitask.model;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.graphics.Image;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.scapatech.controller.scapa5model.Scapa5TestComponent;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMFileBasedTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.models.testcomponent.taskproperties.DataIntegerProperty;
import com.scapatech.testeditor.models.testcomponent.taskproperties.TaskProperty;
import com.scapatech.testeditor.widgets.testcomponent.toggle.TestComponentMultiWidget;
import com.scapatech.ui.iui.element.IUITreeElement;
import com.scapatech.utils.HexData;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;
import com.scapatech.utils.iui.properties.IUIProperty;

public class SptTestComponent extends Scapa5TestComponent implements IUITreeElement
{
	public static final String POPULATION_SIZE_STDPROP 		= "PopulationSize";
	public static final String SIMULATED_WAIT_TIME_STDPROP	= "SimulatedWaitTime";

	boolean dirty = true;
	
	protected ArrayList<IUIProperty> properties = new ArrayList<IUIProperty>();
	
	int editor = TestComponentMultiWidget.TEMPLATE_EDITOR;
	
	public SptTestComponent(SptTest parent, String name, String description, String task, boolean embedded, String template) throws TEMInvalidTestException
	{
		super(parent, name, description, task, embedded, template);

		initialiseProperties();
	}
	
	public SptTestComponent(SptTest parent, TEMApiCall call) throws TEMInvalidTestException
	{
		super(parent, call);
	}
	
	void initialiseProperties() throws TEMInvalidTestException
	{
		getUIProperties().clear();
		
		//getUIProperties().add(new DataTextProperty("", "", "", "", NAME_STDPROP, new TaskProperty(getData(getCall(TEST_COMPONENT_CREATE_CALL), 3), group.getName(), "Name", "string", null, false, null)));
		//getUIProperties().add(new DataTextProperty("", "", "", "", TASK_STDPROP, new TaskProperty(getData(getCall(TEST_COMPONENT_CREATE_CALL), 4), group.getName(), "Task_File", "string", null, false, null)));
		getUIProperties().add(new DataIntegerProperty("", 1, 1, "", POPULATION_SIZE_STDPROP, new TaskProperty(getData(getCall(TEST_COMPONENT_CONFIGURE_POPULATION_SIZE_CALL), 2), group.getName(), "Population_Size", "int", null, false, null)));
		getUIProperties().add(new DataIntegerProperty("", 10000, 10000, "", SIMULATED_WAIT_TIME_STDPROP, new TaskProperty(getData(getCall(TEST_COMPONENT_CONFIGURE_SIMULATED_WAIT_TIME_CALL), 2), group.getName(), "Simulated_Wait_Time", "int", null, false, null)));
	}
	
	public int getEditor()
	{
		return editor;
	}
	
	public void setEditor(int editor)
	{
		this.editor = editor;
	}
	
	public void putDialogSettings(IDialogSettings dialogSettings)
	{
		setEditor(TestComponentMultiWidget.editorForTagName(dialogSettings.get("editor")));
	}
	
	public void getDialogSettings(IDialogSettings dialogSettings)
	{
		//String key = getUIProperty(NAME_STDPROP).getValueAsString();
		//IDialogSettings section = dialogSettings.addNewSection(key);
		//section.put("editor", TestComponentMultiWidget.editorTagNames[getEditor()]);
		
		dialogSettings.addNewSection(getName()).put("editor", TestComponentMultiWidget.editorTagNames[getEditor()]);
	}
	
	public void markDirty()
	{
		dirty = true;
	}
	
	public void clearDirty()
	{
		dirty = false;
	}
	
	public boolean isDirty()
	{
		return dirty;
	}
	
	/*
	public TestComponent getTestComponent() throws DocumentHelperException, InvalidTestSuiteException
	{
		if (testComponent == null && getUIProperty(TASK_STDPROP).getValueAsString().equals(""))
			getUIProperty(TASK_STDPROP).setValueFromString(((SptTest)getScapaPapiTest()).getTaskOnDemand(getName()));
			
		return super.getTestComponent();
	}
	*/
	
	public void refreshModelFromWidget() throws TEMInvalidTestException, DocumentHelperException, IOException
	{
		if (testComponent != null)
		{
			String xmlString = new DocumentHelper().convertDocumentToStringNoDTD(getTestComponent().getDomElement().getOwnerDocument());
			
			if (embedded)
			{
				setTaskString(HexData.stringToHexString(xmlString));
			}
			else
			{
				if (getTestComponent() instanceof TEMFileBasedTestComponent)
				{
					BufferedWriter writer = new BufferedWriter(new FileWriter(((TEMFileBasedTestComponent)getTestComponent()).getFile()));
					writer.write(xmlString);
					writer.flush();
					writer.close();
				}
			}
		}
	}
	
	/*
	 *	IUITreeElement implementation... 
	 */
	
	public ArrayList<IUIProperty> getUIProperties()
	{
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
		return new IUITreeElement[0];
	}

	public boolean hasChildren() 
	{
		return false;
	}

	public String getName() 
	{
		try
		{
			return super.getName();
		}
		catch (TEMInvalidTestException e)
		{
			return getClass().getSimpleName();
		}
	}

	public String getDescription() 
	{
		return getName() + " [" + hashCode() + "]";
	}

	public Image getImage() 
	{
		return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_COMPONENT);
	}
}
