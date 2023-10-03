package com.scapatech.testeditor.widgets.controllers.runwidget.filters.components;

import java.util.ArrayList;

import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.SCException;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.Reports;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTree;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeComponent;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeElement;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeScript;
import com.scapatech.utils.logger.LogStack;

public class ComponentsCheckTree extends IdsCheckTree
{
	public ComponentsCheckTree(Composite parent, RunWidget runWidget)
	{
		super(parent, runWidget, true, true);
		
		getTreeViewer().getTree().setHeaderVisible(true);
	}

	public String getQueryName()
	{
		return "Components";
	}
	
	public String getColumnToolTipText(int columnIndex)
	{
		switch (columnIndex)
		{
			case 0:
				return "Components - A Test comprises one or more independent Components, each of which comprises a pool of simulated test-users (Agents) that share a common test-behaviour (Task)";
			default:
				return null;
		}
	}

	public IdsCheckTreeElement createModel(LogStack logStack) throws SCException
	{
		return new ComponentsModel(logStack);
	}
	
	public int getComponentsCount()
	{
		return element != null && element instanceof ComponentsModel ? ((ComponentsModel)element).getChildren().length : 0;
	}

	public int getAgentsCount()
	{
		return element != null && element instanceof ComponentsModel ? ((ComponentsModel)element).getAgentsCount() : 0;
	}

	public int [] getCheckedComponentIds()
	{
		if (element != null && element instanceof ComponentsModel)
			return ((ComponentsModel)element).getCheckedComponentIds();
		else
			return new int[0];
	}

	public int [] getCheckedScriptIds()
	{
		if (element != null && element instanceof ComponentsModel)
			return ((ComponentsModel)element).getCheckedScriptIds();
		else
			return new int[0];
	}

	public String getSQL(LogStack logStack) 
	{
		logStack.startMethod(this, "getSQL()");
		StringBuffer sql = new StringBuffer();
		
		int [] mainSectionTypes = parentRunWidget.getFilters().getFilterSectionTypeIds(true);
		
		if (mainSectionTypes.length > 0 && getCtmRun().helper.namedScriptsSupported(logStack))
		{
			sql.append("SELECT\n");
			sql.append("\tSections.ComponentId,\n");
			sql.append("\tSections.SectionId,\n");
			sql.append("\tSections.SectionTypeId AS TypeId,\n");
			sql.append("\tParents.SectionTypeId AS ParentTypeId,\n");
			sql.append("\tComponents.Population\n");	// Population must be the last column in result-set
			sql.append("FROM\n");
			sql.append("\tSections\n");
			sql.append("\tJOIN SectionTypesLookup USING (SectionTypeId)\n");
			sql.append("\tJOIN Components USING (ComponentId)\n");
			sql.append("\tJOIN Runs USING (RunId)\n");
			sql.append("\tLEFT JOIN Sections AS Parents ON Sections.ParentSectionId = Parents.SectionId\n");
			sql.append("WHERE\n");
			sql.append("\tRuns.RunGuid=" + getRunGuid() + "\n");
			sql.append("\tAND\n");
			sql.append("\t(\n");
			sql.append("\t\tSectionTypesLookup.Name='Main Loop'\n");
			sql.append("\t\tOR\n");
			sql.append("\t\tSectionTypesLookup.Name='Script'\n");
			sql.append("\t)\n");
			sql.append("\tAND\n");
			sql.append("\t(\n");
			sql.append("\t\tParentTypeId IS NULL\n");
			sql.append("\t\tOR\n");
			sql.append("\t\tParentTypeId IN (" + Reports.serialiseFilters(mainSectionTypes) + ")\n");
			sql.append("\t)\n");
			sql.append("ORDER BY\n");
			sql.append("\tSections.ComponentId,\n\tSections.SectionId");
		}
		else
		{
			sql.append("SELECT\n");
			sql.append("\tComponentId,\n");
			sql.append("\tPopulation\n");	// Population must be the last column in result-set
			sql.append("FROM\n");
			sql.append("\tComponents\n");
			sql.append("\tJOIN Runs USING (RunId)\n");
			sql.append("WHERE\n");
			sql.append("\tRuns.RunGuid=" + getRunGuid() + "\n");
			sql.append("ORDER BY\n");
			sql.append("\tComponentId");
		}
		
		logStack.finishMethod();

		return sql.toString();
	}
	
	public void updateUI(LogStack logStack, boolean refreshData, boolean automatic) throws ScapaJapiException, SCException
	{
		getTreeViewer().getTree().setBackground(parentRunWidget.getTestController() == null ? TestEditorPlugin.SCAPA_DISABLED_BACKGROUND : TestEditorPlugin.SCAPA_ENABLED_BACKGROUND);
		
		super.updateUI(logStack, refreshData, automatic);
	}
	
	protected String getResultSetStructureString() throws SCException
	{
		StringBuffer structure = new StringBuffer();
		
		int row = 0;
		int rowCount = resultSet.getRowCount();
		int colCount = resultSet.getColumnCount();
		
		while(row < rowCount)
		{
			for (int i=0; i<colCount; i++)
				structure.append(resultSet.getCellAsIntWithDefault(row, i, 0));
			
			row++;
		}
		
		return structure.toString();
	}
	
	class ComponentsModel extends IdsCheckTreeElement
	{
		public ComponentsModel(LogStack logStack) throws SCException
		{
			super(null, 0);
			
			open(logStack, 0);
		}

		public int open(LogStack logStack, int row) throws SCException
		{
			logStack.startMethod(this, "open()");
			
			if (resultSet != null)
			{
				Component element;
			
				//resultSet.debug("Components");
			
				while (row < resultSet.getRowCount())
				{
					element = new Component(this);
					
					row = element.open(logStack, row);
					
					children.add(element);
				}
			}
			
			logStack.finishMethod();
			
			return row;
		}
		
		public CtmRun getRun()
		{
			return parentRunWidget.getRun();
		}
		
		public int getAgentsCount()
		{
			int agentsCount = 0;
			
			for (int i=0; i<children.size(); i++)
				agentsCount += ((Component)children.get(i)).population;
			
			return agentsCount;
		}
		
		public int [] getCheckedComponentIds()
		{
			ArrayList<Integer> checkedComponentIds = new ArrayList<Integer>();
			IdsCheckTreeElement child;
			
			for (int i=0; i<children.size(); i++)
			{
				child = (IdsCheckTreeElement)children.get(i);
				
				if (child instanceof Component)
					if (child.isChecked() && child.isFiltered())
						checkedComponentIds.add(new Integer((int)child.getId()));
			}
			
			int [] result = new int[checkedComponentIds.size()];
			for (int i=0; i<result.length; i++)
				result[i] = checkedComponentIds.get(i).intValue();
			
			return result;
		}
		
		public int [] getCheckedScriptIds()
		{
			ArrayList<Integer> checkedSectionIds = new ArrayList<Integer>();
			IdsCheckTreeElement child;
			
			for (int i=0; i<children.size(); i++)
			{
				child = (IdsCheckTreeElement)children.get(i);
				
				if (child instanceof Component)
					if (child.isChecked() && child.isFiltered())
						((Component)child).getCheckedScriptIds(checkedSectionIds);
			}
			
			int [] result = new int[checkedSectionIds.size()];
			for (int i=0; i<result.length; i++)
				result[i] = checkedSectionIds.get(i).intValue();
			
			return result;
		}
	}
	
	class Component extends IdsCheckTreeComponent
	{
		int population = 1;
		
		public Component(IdsCheckTreeElement parent)
		{
			super(parent, 0);
			checked = true;
		}

		public boolean isTargetIdType()
		{
			return false;
		}
		
		public int open(LogStack logStack, int row) throws SCException
		{
			Script script = null;

			id = resultSet.getCellAsInt(row, idColumn);
			
			if (resultSet.getColumnCount() > 1)
				population = resultSet.getCellAsInt(row, resultSet.getColumnCount() - 1);
			
			row++;
			
			if (getCtmRun().helper.namedScriptsSupported(logStack) && resultSet.getColumnCount() == 5)
			{
				while (row < resultSet.getRowCount() && resultSet.getCellAsInt(row, idColumn) == id)
				{
					String name = getCtmRun().helper.getSectionName(logStack, resultSet.getCellAsInt(row, idColumn+1));
				
					script = null;

					// A single Script node in this tree represent up to to 3 different Scripts (if commonly named Scripts exist in all 3 of the main sections).
					for (int i=0; i<children.size() && script == null; i++)
						if (((Script)children.get(i)).present(logStack, 0).equals(name))
							script = (Script)children.get(i);
					
					if (script == null)
						children.add(script = new Script(this));

					row = script.open(logStack, row);
				}
			}
			
			return row;
		}
		
		public void getCheckedScriptIds(ArrayList<Integer> checkedScriptIds)
		{
			IdsCheckTreeElement child;
			
			for (int i=0; i<children.size(); i++)
			{
				child = (IdsCheckTreeElement)children.get(i);
				
				if (child instanceof Script)
					if (child.isChecked() && child.isFiltered())
						((Script)child).getCheckedScriptIds(checkedScriptIds);
			}
		}
		
		public String present(LogStack logStack, int column)
		{
			return column == 0 ? "" + population + " x " + getRun().helper.getComponentName(logStack, (int)id) : "";
		}
	}
	
	class Script extends IdsCheckTreeScript
	{
		ArrayList<Long> otherIds = new ArrayList<Long>();
		
		public Script(IdsCheckTreeElement parent)
		{
			super(parent, 1);
			checked = true;
		}

		public int open(LogStack logStack, int row) throws SCException
		{
			Long newBoy = new Long(resultSet.getCellAsLong(row, idColumn));
			
			if (id <= 0)
				id = newBoy.longValue();
			else if (!otherIds.contains(newBoy))
				otherIds.add(newBoy);
			
			return row + 1;
		}		
		
		public void getCheckedScriptIds(ArrayList<Integer> checkedScriptIds)
		{
			checkedScriptIds.add(new Integer((int)getId()));
			
			for (int i=0; i<otherIds.size(); i++)
				checkedScriptIds.add(new Integer(otherIds.get(i).intValue()));
		}
	}
}
