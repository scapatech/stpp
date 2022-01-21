package com.scapatech.testeditor.help.task;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;
import com.scapatech.utils.Utilities;

public class TaskLangHelpAPICallArgsParameterMappings extends TestEditorHelp
{
	public TaskLangHelpAPICallArgsParameterMappings(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "tasklang_api_call_args_params");
	}

	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
			
			helpObjects.add(new HelpObject(HelpObject.HTML_TYPE, getIntentsTableHtml()));
		}
		
		return helpObjects;
	}
	
	private String getIntentsTableHtml()
	{
		StringBuffer html = new StringBuffer();
		
		String[] intents = new String[]{"In", "Out", "InOut"};
		
		for (int i=0; i<intents.length; i++)
		{
			String intent = intents[i];
			String mintent = intent.toLowerCase();
			
			html.append("<h4>" + intent + " Arguments</h4>");
			
			html.append("<table style=\"width:100%;border:0\" border=\"0\">");
			
			/*
			html.append("<tr align=\"left\" style=\"color: blue\">");
			//html.append("<th width=\"60px\"></th>");
			html.append("<th width=\"60px\" nowrap=\"nowrap\" align=\"left\" colspan=\"2\" >Parameter-Mapping</th>");
			html.append("<th nowrap=\"nowrap\" align=\"left\" >Runtime-Data-Flow</th>");
			html.append("</tr>");
			*/
			
			html.append("<tr align=\"left\" style=\"color: blue\">");
			html.append("<th align=\"left\" nowrap=\"nowrap\" colspan=\"2\" >Parameter-Mapping</th>");
			html.append("<th align=\"left\" nowrap=\"nowrap\" >Runtime-Data-Flow</th>");
			html.append("</tr>");
			
			String imagesPath = Utilities.enginePath(Utilities.stdPath("icons/full/core"));
			imagesPath = imagesPath.replaceAll("com.scapatech.hyades.core", "com.scapatech.testeditor");

			html.append("<tr>");
			html.append("<td width=\"20px\" nowrap=\"nowrap\" valign=\"top\" ><img src=\"file:///" + imagesPath + "/" + mintent + ".gif\" /></td>");
			html.append("<td width=\"20%\" nowrap=\"nowrap\" valign=\"top\" ><b>" + TestEditorPlugin.getString("CONCEPT_tasklang_api_call_args_unmapped_NAME") + "</b></td>");
			html.append("<td width=\"80%\">" + TestEditorPlugin.getString("CONCEPT_tasklang_api_call_args_" + mintent + "_INTRODUCTION") + "</td>");
			html.append("</tr>");
			
			html.append("<tr>");
			html.append("<td width=\"20px\" nowrap=\"nowrap\" valign=\"top\" ><img src=\"file:///" + imagesPath + "/" + mintent + "_sampled.gif\" /></td>");
			html.append("<td width=\"20%\" nowrap=\"nowrap\" valign=\"top\" ><b>" + TestEditorPlugin.getString("CONCEPT_tasklang_api_call_args_ungrouped_NAME") + "</b></td>");
			html.append("<td width=\"80%\">" + TestEditorPlugin.getString("CONCEPT_tasklang_api_call_args_" + mintent + "_sampled_INTRODUCTION") + "</td>");
			html.append("</tr>");

			html.append("<tr>");
			html.append("<td width=\"20px\" nowrap=\"nowrap\" valign=\"top\" ><img src=\"file:///" + imagesPath + "/" + mintent + "_parameterised.gif\" /></td>");
			html.append("<td width=\"20%\" nowrap=\"nowrap\" valign=\"top\" ><b>" + TestEditorPlugin.getString("CONCEPT_tasklang_api_call_args_mapped_NAME") + "</b></td>");
			html.append("<td width=\"80%\">" + TestEditorPlugin.getString("CONCEPT_tasklang_api_call_args_" + mintent + "_param_INTRODUCTION") + "</td>");
			html.append("</tr>");

			html.append("</table>");
		}

		return html.toString();
	}
}
