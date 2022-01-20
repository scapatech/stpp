package com.scapatech.generic.ThinClient.gui;

import java.util.ArrayList;
import java.util.Hashtable;

import com.scapatech.actions.ThinClient.model.ThinClientTask;
import com.scapatech.actions.ThinClient.model.VDI;
import com.scapatech.actions.ThinClient.model.VDIS;
import com.scapatech.actions.ThinClient.model.properties.AbsentCallTaskProperty;
import com.scapatech.actions.ThinClient.model.properties.RCTaskProperty;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.generic.ThinClient.ThinClientHelp;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.models.testcomponent.taskproperties.ITaskProperty;
import com.scapatech.testeditor.models.testcomponent.taskproperties.TaskProperty;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.application.Application;
import com.scapatech.utils.application.Category;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.iui.properties.IUIProperty;
import com.scapatech.utils.iui.properties.UIEnumerationProperty;

public class ThinClientGUIHelpPropertiesSection extends ThinClientHelp
{
	String sectionName;
	ArrayList<IUIProperty> properties;
	
	VDI vdi;
	Hashtable<String, IUIProperty> mask;
	
	public ThinClientGUIHelpPropertiesSection(Help parent, String sectionName, ArrayList<IUIProperty> properties, VDI vdi, Hashtable<String, IUIProperty> mask)
	{
		super(parent, Help.CONCEPT_TYPE, "gui_props_" + Utilities.cleanForSea(sectionName).toLowerCase());
		
		this.sectionName = sectionName;
		this.properties = properties;
		this.vdi = vdi;
		this.mask = mask;
	}
	
	public String getHelpTitle()
	{
		if (vdi != null)
			return vdi.getAttributeValue() + " " + super.getHelpTitle();
		
		return super.getHelpTitle();
	}
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
			
			helpObjects.add(new HelpObject(HelpObject.HTML_TYPE, getPropertiesTableHtml(properties, mask, vdi)));
		}
		
		return helpObjects;
	}
	
	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		if (relatedTopicProviders == null)
		{
			relatedTopicProviders = super.getHelpRelatedTopics();
			
			if (mask != null)
				relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, getConnectorRootHelp().getGUIHelp().getSectionHelp(sectionName)));
		}
		
		return relatedTopicProviders;
	}
	
	public static String getPropertiesTableHtml(ArrayList<IUIProperty> properties, Hashtable<String, IUIProperty> mask, VDI vdi)
	{
		StringBuffer html = new StringBuffer();
		
		IUIProperty property = null;
		IUIProperty propertyMask = null;
		String propertyId = null;
		String propertyName = null;
		String propertyDesc = null;
		String propertyValue = null;
		String propertyValueDesc = null;
		String mapping = null;
		
		boolean propertiesShown = false;
		
		ArrayList<String> hiddenProperties = new ArrayList<String>();
		
		html.append("<table style=\"width:100%;border:0\" border=\"0\">");
		
		for (int i=0; i<properties.size(); i++)
		{
			property = properties.get(i);
			propertyId = property.getAttributeName();
			propertyName = property.getName();
			propertyDesc = property.getDescription();
			propertyValue = property.getValueObject().toString();
			propertyValueDesc = property.getValueAsString();	// Usually the same as propertyValue (but not for enumerations).
			if (mask != null)
				propertyMask = mask.get(propertyId);
			
			mapping = null;
			
			if (mask == null || (propertyMask != null && propertyMask.getVisible()))
			{
				propertiesShown = true;
				
				if (propertyMask != null)
				{
					if (!propertyMask.getName().equals(""))
					{
						propertyName = propertyMask.getName();
						
						if (!propertyName.equals(property.getName()))
							propertyName = property.getName() + " renamed '" + propertyName + "'";
					}

					if (!propertyMask.getDescription().equals(""))
						propertyDesc = propertyMask.getDescription();
					
					if (propertyMask.getDefaultValueObject() != null)
						propertyValue = propertyMask.getDefaultValueObject().toString();
				}
				
				html.append("<tr>");
				html.append("<td nowrap=\"nowrap\" colspan=\"6\"><b>" + propertyName + "</b></td>");
				html.append("</tr>");
				
				html.append("<tr>");
				html.append("<td/><td/><td/>");	// Indent - 3 empty columns
				html.append("<td colspan=\"3\" style=\"color:darkblue\" >" + propertyDesc + "</td>");
				html.append("</tr>");
				
				if (mask == null || true)
				{
					if (property instanceof ITaskProperty)
					{
						TaskProperty taskProperty = ((ITaskProperty)property).getTaskProperty();
						
						String [] describes = null;	// The list of describes we want to add to the help.
						int startIndex = 0;			// The index, into that list, at which we want to start.

						TEMData taskData = taskProperty.getData();
						
						if (taskData == null || propertyId.equals(ThinClientTask.SCRIPT_INSTRUMENTED_STDPROP))
						{
							// Document the ThinClient GUI property entirely from plugin.properties (there is no corresponding element in the application.xml).
							
							String providerDescriptionId = "CONCEPT_" + THINCLIENT + "_gui_props_" + propertyId + "_DESCRIPTION";
							ArrayList<String> descs = new ArrayList<String>();
							String helpObjectId = providerDescriptionId;
							String helpObject = TestEditorPlugin.getString(helpObjectId);
							int j=1;

							while(!helpObject.equals(helpObjectId))
							{
								descs.add(helpObject);
								
								helpObjectId = providerDescriptionId + "_" + j++;
								
								helpObject = TestEditorPlugin.getString(helpObjectId);
							}
							
							describes = descs.toArray(new String[descs.size()]);
							startIndex = 0;
							
							if (taskData != null && taskData.getParent() != null && taskData.getParent() instanceof TEMApiCall)
							{
								TEMApiCall api = (TEMApiCall)taskData.getParent();
								int argIndex = api.getDatas().indexOf(taskData);
								
								if (argIndex >= 0)
									mapping = api.getProcedure() + " - Arg: " + argIndex + " (" + taskData.getDescription() + ")";
							}
						}
						else if (taskData != null)
						{
							try
							{
								Application connector = taskData.getConnector();
								
								if (connector != null)
								{
									if (taskProperty instanceof AbsentCallTaskProperty)
									{
										// Document the ThinClient GUI property from its corresponding api call argument in the application.xml (despite the fact that the api call doesn't actually exist in the Task).
										
										String missingProcedureName = ((AbsentCallTaskProperty)taskProperty).getProcedureName();
										int missingArgIndex = ((AbsentCallTaskProperty)taskProperty).getArgIndex();
										
										describes = connector.getProcedureArgDescribes(missingProcedureName, missingArgIndex);
										startIndex = 2; // For api call args, the first arg is always(?) the argument name, and the second is the introduction (already dealt with)
										
										mapping = missingProcedureName + " - Arg: " + missingArgIndex + " (" + connector.getArgumentDescription(missingProcedureName, missingArgIndex) + ")";
									}
									else if (taskProperty instanceof RCTaskProperty)
									{
										// Document the ThinClient GUI property from its corresponding recovery-configuration property in the application.xml, which is actually a <category> element.
										
										Category propCat = connector.getRootCategory().getCategory("thinclientRecConfProp_" + property.getAttributeName());
										
										if (propCat != null)
										{
											// There are a few standard <describe> lines which (should) appear first in all recovery config properties descriptions (in the application.xml)
											// We want to skip those here since they're either provided by the wider help generation context, or are Examples concerned
											// with manually editing the recovery-configuration; a technicality we want to hide in this context (which is the ThinClient Task Editor).
											describes = propCat.getDescribes();
											startIndex = 4;
											while (describes[startIndex].startsWith("Example"))
												startIndex++;
										}
										
										mapping = "Recovery Configuration Property: " + propertyName;
									}
									else
									{
										if (taskData.getParent() != null && taskData.getParent() instanceof TEMApiCall)
										{
											TEMApiCall api = (TEMApiCall)taskData.getParent();
											int argIndex = api.getDatas().indexOf(taskData);
											
											if (argIndex >= 0)
											{
												// Document the ThinClient GUI property from its corresponding api call argument in the application.xml
												
												String procedureName = api.getProcedure();
												
												// First; a naughty little hack for ThinClientStartupEx - to use the same arg names and descriptions as from ThinClientStartup (apart from the 2 extra-keytrokes args).
												if (procedureName.equals(ThinClientTask.STARTUPEX_CALL))
												{
													if (argIndex < 7 || argIndex > 8)
													{
														procedureName = ThinClientTask.STARTUP_CALL;
														
														if (argIndex > 8)
															argIndex -=2;
													}
												}
												
												describes = connector.getProcedureArgDescribes(procedureName, argIndex);
												startIndex = 2; // For api call args, the first arg is always(?) the argument name, and the second is the introduction (already dealt with)
												
												mapping = procedureName + " - Arg: " + argIndex + " (" + taskData.getDescription() + ")";
											}
										}
									}
								}
							}
							catch (TEMInvalidTestException e)
							{
								e.printStackTrace();
							}
						}
						
						if (describes != null)
						{
							for (int j=startIndex; j<describes.length; j++)
							{
								html.append("<tr>");
								html.append("<td/><td/><td/>");	// Indent - 3 empty columns
								html.append("<td colspan=\"3\" >" + DocumentHelper.escapeUnicode(describes[j], true) + "</td>");
								html.append("</tr>");
							}
						}
					}
				}
	
				html.append("<tr>");
				html.append("<td/><td/><td/>");	// Indent - 3 empty columns
				html.append("<td nowrap=\"nowrap\" valign=\"top\" width=\"150px\" style=\"color:blue\">Type:</td>");
				html.append("<td colspan=\"2\" width=\"100%\">" + property.getTypeDescription() + "</td>");
				html.append("</tr>");
	
				html.append("<tr>");
				html.append("<td/><td/><td/>");	// Indent - 3 empty columns
				html.append("<td nowrap=\"nowrap\" valign=\"top\" width=\"150px\" style=\"color:blue\">Default:</td>");
				html.append("<td colspan=\"2\" width=\"100%\">" + getValidHtmlString(propertyValueDesc) + "</td>");
				html.append("</tr>");
				
				if (mapping != null)
				{
					html.append("<tr>");
					html.append("<td/><td/><td/>");	// Indent - 3 empty columns
					html.append("<td nowrap=\"nowrap\" valign=\"top\" width=\"150px\" style=\"color:blue\">Maps To:</td>");
					html.append("<td colspan=\"2\" width=\"100%\">" + getValidHtmlString(mapping) + "</td>");
					html.append("</tr>");
				}
				
				if (mask == null && vdi == null)
				{
					StringBuffer ignored = new StringBuffer();
					ArrayList<String> overriders = new ArrayList<String>();
					
					VDI [] vdis = VDIS.allVDIs;
					
					boolean startedIgnoreList = false;
					boolean startedCustomList = false;
					
					for (int j=0; j<vdis.length; j++)
					{
						IUIProperty msk = vdis[j].getMasks().getUIProperty(propertyId);
						
						if (msk != null)
						{
							if (vdis[j].isPropertyIgnored(msk.getAttributeName()))
							{
								ignored.append((startedIgnoreList?", " : "") + vdis[j].getName());
								
								startedIgnoreList = true;
							}
							else
							{
								if (!msk.getName().equals("") || !msk.getDescription().equals("") || !msk.getDefaultValueAsString().equals(propertyValue) || !msk.getVisible())
								{
									String mskValueDesc = msk.getDefaultValueAsString();
									
									if (property instanceof UIEnumerationProperty)
									{
										try
										{
											int index = Integer.parseInt(mskValueDesc);
											if (mskValueDesc.equals("" + index))
												mskValueDesc = ((UIEnumerationProperty)property).getOptionStrings()[index];
										}
										catch (Exception ignore){}
									}
									
									StringBuffer buf = new StringBuffer();
									
									buf.append("<tr><td/></tr>");	// Create a wee gap  - 1 empty row
									
									buf.append("<tr>");
									buf.append("<td/><td/><td/>");	// Indent - 3 empty columns
									if (startedCustomList)
										buf.append("<td/>");
									else
										buf.append("<td nowrap=\"nowrap\" valign=\"top\" width=\"150px\" style=\"color:blue\">Customised By:</td>");
									buf.append("<td colspan=\"2\" width=\"100%\" style=\"color:darkblue\"><b>" + DocumentHelper.escapeUnicode(vdis[j].getName(), true) + "</b></td>");
									buf.append("</tr>");
									
									if (!msk.getName().equals(""))
									{
										buf.append("<tr>");
										buf.append("<td/><td/><td/><td/>");	// Indent - 4 empty columns
										buf.append("<td nowrap=\"nowrap\" valign=\"top\" width=\"150px\" style=\"color:blue\">Renamed:</td>");
										buf.append("<td width=\"100%\"><b>" + DocumentHelper.escapeUnicode(msk.getName(), true) + "</b></td>");
										buf.append("</tr>");
									}
									
									if (!msk.getVisible())
									{
										buf.append("<tr>");
										buf.append("<td/><td/><td/><td/>");	// Indent - 4 empty columns
										buf.append("<td nowrap=\"nowrap\" valign=\"top\" width=\"150px\" style=\"color:blue\">New Value:</td>");
										buf.append("<td width=\"100%\">" + getValidHtmlString(mskValueDesc) + "</td>");
										buf.append("</tr>");
									
									}
									else if (!msk.getDefaultValueAsString().equals(propertyValue))
									{
										buf.append("<tr>");
										buf.append("<td/><td/><td/><td/>");	// Indent - 4 empty columns
										buf.append("<td nowrap=\"nowrap\" valign=\"top\" width=\"150px\" style=\"color:blue\">New Default:</td>");
										buf.append("<td width=\"100%\">" + getValidHtmlString(mskValueDesc) + "</td>");
										buf.append("</tr>");
									}
									
									if (!msk.getDescription().equals(""))
									{
										buf.append("<tr>");
										buf.append("<td/><td/><td/><td/>");	// Indent - 4 empty columns
										buf.append("<td colspan=\"2\" width=\"100%\" style=\"color:darkblue\">" + DocumentHelper.escapeUnicode(msk.getDescription(), true) + "</td>");
										buf.append("</tr>");
	
									}

									overriders.add(buf.toString());
									
									startedCustomList = true;
								}
							}
						}
					}
					
					if (startedCustomList)
					{
						for (int j=0; j<overriders.size(); j++)
							html.append(overriders.get(j));
					}
					
					if (startedIgnoreList)
					{
						html.append("<tr><td/></tr>");	// Create a wee gap  - 1 empty row
						
						html.append("<tr>");
						html.append("<td/><td/><td/>");	// Indent - 3 empty columns
						html.append("<td nowrap=\"nowrap\" valign=\"top\" width=\"150px\" style=\"color:blue\">Not Applicable To:</td>");
						html.append("<td colspan=\"2\" width=\"100%\" style=\"color:darkgray\"><b>" + ignored.toString() + "</b></td>");
						html.append("</tr>");
					}
				}
				

				
				html.append("<tr><td/></tr><tr><td/></tr><tr><td/></tr>");	// Create a gap between properties - 3 empty rows
			}
			else if (propertyMask != null && !propertyMask.getVisible())
				hiddenProperties.add(propertyName);
		}
		
		html.append("</table>");
		
		if (hiddenProperties.size() > 0)
		{
			html.append("<h3>Hidden Properties</h3>");
			html.append("The following properties, in this section, are effectively hidden by the " + vdi.getAttributeValue() + " Configuration Template either because they are not relevant to " + vdi.getName() + ", or because their new default value is a private, non-editable part of the " + vdi.getAttributeValue() + " Configuration.<br/><br/>");
			for (int i=0; i<hiddenProperties.size(); i++)
				html.append("<b>" + hiddenProperties.get(i) + "</b><br/>");
			html.append("<br/>Any other properties in this section are un-affected by the " + vdi.getAttributeValue() + " Configuration Template.<br/><br/>");
		}
		
		
		if (mask != null && propertiesShown)
		{
			html.insert(0, "The following properties, in this section, are overridden by the " + vdi.getAttributeValue() + " Configuration Template. They may be assigned new presentation names and/or descriptions, but more importantly they are assigned new default values. It is principly these default values that configure the ThinClient Task for " + vdi.getName() + ".<br/><br/>");
			html.insert(0, "<h3>Overriden Properties</h3>");
		}
		
		return html.toString();
	}
	
	private static String getValidHtmlString(String input)
	{
		return DocumentHelper.escapeUnicode(input == null ? "<null>" : (input.equals("") ? "<empty_string>" : input), true);
	}
}
