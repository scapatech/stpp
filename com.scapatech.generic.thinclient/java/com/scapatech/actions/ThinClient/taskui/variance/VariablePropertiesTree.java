package com.scapatech.actions.ThinClient.taskui.variance;

import java.util.ArrayList;

import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.ui.ISharedImages;
import org.eclipse.ui.PlatformUI;

import com.scapatech.actions.ThinClient.model.ThinClientTask;
import com.scapatech.testeditor.models.testcomponent.taskproperties.ITaskProperty;
import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.widgets.treeble.TreeAdapter;
import com.scapatech.ui.widgets.treeble.TreebleColumn;
import com.scapatech.utils.iui.element.UIElementAdapter;
import com.scapatech.utils.iui.properties.IUIProperty;

public class VariablePropertiesTree extends TreeAdapter
{
	ThinClientTask task;
	ITaskProperty result = null;
	
	public VariablePropertiesTree(Composite parent, ThinClientTask task, String uniqueSettingsId) 
	{
		super(parent, false, uniqueSettingsId);
		
		this.task = task;
		
		getTreeViewer().getTree().setHeaderVisible(false); 
		getTreeViewer().getTree().setLinesVisible(false);

		getSettings().open();
		configure();
		
		setResult();
	}

	public Object[] getElements(Object inputObject) 
	{
		if (task == null)
			return new Object[0];

		ArrayList<Section> sections = new ArrayList<Section>();
		
		
		sections.add(new Section(ThinClientTask.SECTION_NAMES[ThinClientTask.LOGIN_SECTION]));
		sections.add(new Section(ThinClientTask.SECTION_NAMES[ThinClientTask.CLIENT_SECTION]));
		
		/*
		Section loginContainer = new Section("Login");
		loginContainer.children.add(new Section(ThinClientTask.SECTION_NAMES[ThinClientTask.LOGIN_USER_SECTION]));
		loginContainer.children.add(new Section(ThinClientTask.SECTION_NAMES[ThinClientTask.CONNECTION_FILE_SECTION]));
		
		Section clientContainer = new Section("Client");
		clientContainer.children.add(new Section(ThinClientTask.SECTION_NAMES[ThinClientTask.CLIENT_LAUNCH_SECTION]));
		clientContainer.children.add(new Section(ThinClientTask.SECTION_NAMES[ThinClientTask.CLIENT_ADVANCED_SECTION]));
		*/
		
		Section sessionContainer = new Section("Session");
		sessionContainer.children.add(new Section(ThinClientTask.SECTION_NAMES[ThinClientTask.SESSION_STARTUP_SECTION]));
		sessionContainer.children.add(new Section(ThinClientTask.SECTION_NAMES[ThinClientTask.SESSION_RECOVERY_SECTION]));
		
		Section scriptContainer = new Section("Script");
		scriptContainer.children.add(new Section(ThinClientTask.SECTION_NAMES[ThinClientTask.SCRIPT_LAUNCH_SECTION]));
		scriptContainer.children.add(new Section(ThinClientTask.SECTION_NAMES[ThinClientTask.SCRIPT_RECOVERY_SECTION]));
		
		//sections.add(loginContainer);
		//sections.add(clientContainer);
		sections.add(sessionContainer);
		sections.add(scriptContainer);
		
		sections.add(new Section(ThinClientTask.SECTION_NAMES[ThinClientTask.ADVANCED_SECTION]));
		
		
		/*
		sections.add(new Section(ThinClientTask.SECTION_NAMES[ThinClientTask.LOGIN_USER_SECTION]));
		Section sessionClientContainer = new Section("Session Client");
		sessionClientContainer.children.add(new Section(ThinClientTask.SECTION_NAMES[ThinClientTask.CLIENT_LAUNCH_SECTION]));
		sessionClientContainer.children.add(new Section(ThinClientTask.SECTION_NAMES[ThinClientTask.CLIENT_ADVANCED_SECTION]));
		sessionClientContainer.children.add(new Section(ThinClientTask.SECTION_NAMES[ThinClientTask.CONNECTION_FILE_SECTION]));
		sessionClientContainer.children.add(new Section(ThinClientTask.SECTION_NAMES[ThinClientTask.SESSION_CONNECT_SECTION]));
		sessionClientContainer.children.add(new Section(ThinClientTask.SECTION_NAMES[ThinClientTask.SESSION_INITIALISATION_SECTION]));
		sessionClientContainer.children.add(new Section(ThinClientTask.SECTION_NAMES[ThinClientTask.SESSION_RECOVERY_SECTION]));
		sections.add(sessionClientContainer);
		sections.add(new Section(ThinClientTask.SECTION_NAMES[ThinClientTask.SCRIPT_FILES_SECTION]));
		sections.add(new Section(ThinClientTask.SECTION_NAMES[ThinClientTask.SCRIPT_RECOVERY_SECTION]));
		sections.add(new Section(ThinClientTask.SECTION_NAMES[ThinClientTask.ADVANCED_SECTION]));
		*/
		
		ArrayList<IUIProperty> candidateProps = task.getParameterisableProperties();
		
		for (int i=0; i<candidateProps.size(); i++)
		{
			int section = task.getSection(candidateProps.get(i).getAttributeName());
			
			String name = ThinClientTask.SECTION_NAMES[section];
			
			Section sect = new Section(name);
			
			if (sections.indexOf(sect) >= 0)
				sect = sections.get(sections.indexOf(sect));
			else
			{
				boolean found = false;
				
				for (int j=0; j<sections.size() && !found; j++)
					if (sections.get(j).children.indexOf(sect) >= 0)
					{
						sect = sections.get(j).children.get(sections.get(j).children.indexOf(sect));
						found = true;
					}
				
				if (!found)
					sections.add(sect);
			}
			/*
			else if (sessionClientContainer.children.indexOf(sect) >= 0)
				sect = sessionClientContainer.children.get(sessionClientContainer.children.indexOf(sect));
			else
				sections.add(sect);
			*/
			
			sect.getUIProperties().add(candidateProps.get(i));
		}
		
		int i=0;
		while (i < sections.size())
		{
			//if (sections.get(i).getUIProperties().size() == 0 && sections.get(i).children.size() == 0)
			if (!sectionContainsProperties(sections.get(i)))
				sections.remove(i);
			else
				i++;
		}
		
		return sections.toArray();
	}
	
	boolean sectionContainsProperties(Section section)
	{
		boolean result = false;
		if (section.getUIProperties().size() > 0)
			result = true;
		
		for (int i=0; i<section.children.size() && !result; i++)
		{
			try
			{
				result = sectionContainsProperties((Section)section.children.get(i));
			}
			catch (ClassCastException e){}
		}
		
		return result;
	}

	public Object[] getChildren(Object arg0) 
	{
		try
		{
			if (((Section)arg0).getUIProperties().size() > 0)
				return ((Section)arg0).getUIProperties().toArray();
			else if (((Section)arg0).children.size() > 0)
				return ((Section)arg0).children.toArray();
		}
		catch (Exception e){}
		
		return new Object[0];
	}

	public Object getParent(Object arg0) 
	{
		return null;
	}

	public boolean hasChildren(Object arg0) 
	{
		try
		{
			return ((Section)arg0).getUIProperties().size() > 0 || ((Section)arg0).children.size() > 0;
		}
		catch (Exception e){}
		return false;
	}

	public TreebleColumn [] getColumns()
	{
		return new TreebleColumn []{
	    	new TreebleColumn(ScapaUIPlugin.getString("NAME"), TreebleColumn.EXPAND_AUTO, true)};
	}
	

	public String getStringValue(Object element, int column)
	{
		try
		{
			if (element instanceof Section)
				return ((Section)element).name;
			else if (element instanceof IUIProperty)
				return ((IUIProperty)element).getName();
		}
		catch (Exception e){}

		return super.getStringValue(element, column);
	}
	
	public Image getColumnImage(Object element, int column)
	{
		try
		{
			if (element instanceof Section)
				return PlatformUI.getWorkbench().getSharedImages().getImage(ISharedImages.IMG_OBJ_FOLDER);
			else if (element instanceof IUIProperty)
				return ((ITaskProperty)element).getTaskProperty().getImage();
		}
		catch (Exception e){}
		
		return super.getColumnImage(element, column);
	}
	
	
	class Section extends UIElementAdapter
	{
		String name;
		
		ArrayList<Section> children = new ArrayList<Section>();
		
		public Section(String name)
		{
			this.name = name;
		}
		
		public boolean equals(Object section)
		{
			return section instanceof Section && ((Section)section).name.equals(name);
		}
	}
	
	public ITaskProperty getResult()
	{
		return result;
	}

	public void selectionChanged(SelectionChangedEvent evt)
	{
		super.selectionChanged(evt);
		
		setResult();
	}
	
	void setResult()
	{
		result = null;
		
		Object selected = getSelectedObject();
		
		if (selected instanceof ITaskProperty)
			if (!((ITaskProperty)selected).getTaskProperty().isFragmented() && !((ITaskProperty)selected).getTaskProperty().isGeneralised())
				result = (ITaskProperty)selected;
	}
}