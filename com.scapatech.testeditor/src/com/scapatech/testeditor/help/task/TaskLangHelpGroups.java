package com.scapatech.testeditor.help.task;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class TaskLangHelpGroups extends TestEditorHelp
{
	public TaskLangHelpGroups(TaskLangHelpDeclare parent)
	{
		super(parent, Help.CONCEPT_TYPE, "tasklang_groups", TestEditorImageManager.IMG_GROUP);
	}
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
			
			helpObjects.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, new TestEditorHelp(this, Help.CONCEPT_TYPE, "tasklang_pickers")));
			helpObjects.add(new HelpObject(HelpObject.HTML_TYPE, getPickersTableHtml()));
		}

		return helpObjects;
	}
	
	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		ArrayList<HelpObject> relatives = super.getHelpRelatedTopics();
		relatives.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((TaskLangHelpDeclare)getHelpParent()).getParametersHelp()));
		return relatives;
	}
	
	private String getPickersTableHtml()
	{
		StringBuffer html = new StringBuffer();
		
		html.append("<h3>Picker Types</h3>");
		
		html.append("<table style=\"width:100%;border:0\" border=\"0\">");

		html.append("<tr>");
		html.append("<td width=\"50px\" align=\"right\"><b></b></td>");
		html.append("<td nowrap=\"nowrap\" valign=\"top\" width=\"20%\"><b>" + "none" + "</b></td>");
		html.append("<td width=\"80%\">Pick Sampled value - all simulated-users will use the Parameter's Sampled value on every iteration (no runtime variation).</td>");
		html.append("</tr>");
		
		html.append("<tr>");
		html.append("<td width=\"50px\" align=\"right\"><b></b></td>");
		html.append("<td nowrap=\"nowrap\" valign=\"top\" width=\"20%\"><b>" + "fixed" + "</b></td>");
		html.append("<td width=\"80%\">Pick Variant by fixed index - all simulated-users will pick the same specified row of input data on every iteration (no runtime variation).</td>");
		html.append("</tr>");

		html.append("<tr>");
		html.append("<td width=\"50px\" align=\"right\"><b></b></td>");
		html.append("<td nowrap=\"nowrap\" valign=\"top\" width=\"20%\"><b>" + "index" + "</b></td>");
		html.append("<td width=\"80%\">Pick Variant by user index - each simulated-user will pick the same row (based on their own simulated-user-index) on every iteration (variation with uniqueness and constancy per simulated-user).</td>");
		html.append("</tr>");

		html.append("<tr>");
		html.append("<td width=\"50px\" align=\"right\"><b></b></td>");
		html.append("<td nowrap=\"nowrap\" valign=\"top\" width=\"20%\"><b>" + "uniform" + "</b></td>");
		html.append("<td width=\"80%\">Pick random Variant - each simulated user will freshly select a row of input data at random at the start of each iteration (random variation).</td>");
		html.append("</tr>");

		html.append("<tr>");
		html.append("<td width=\"50px\" align=\"right\"><b></b></td>");
		html.append("<td nowrap=\"nowrap\" valign=\"top\" width=\"20%\"><b>" + "task_sequential" + "</b></td>");
		html.append("<td width=\"80%\">Pick next Variant unused by this user - each simulated-user will effectively step through all the rows of input data, 1 at a time, picking the next row on each iteration until all rows have been picked. Each row of input data will be picked only once by each simulated-user during the course of the test.</td>");
		html.append("</tr>");

		html.append("<tr>");
		html.append("<td width=\"50px\" align=\"right\"><b></b></td>");
		html.append("<td nowrap=\"nowrap\" valign=\"top\" width=\"20%\"><b>" + "test_sequential" + "</b></td>");
		html.append("<td width=\"80%\">Pick next Variant unused by any user - similar to task_sequential except with the additional uniqueness constraint that no two simulated-users within the same group (Task) ever pick the same row. Each row of input data will be picked only once by the group of simulated-users as a whole, during the course of the test.</td>");
		html.append("</tr>");


		html.append("</table>");
		
		return html.toString();
	}
}
