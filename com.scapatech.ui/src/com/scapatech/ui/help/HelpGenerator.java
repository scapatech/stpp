package com.scapatech.ui.help;

import java.io.File;
import java.math.BigInteger;
import java.net.URL;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;

import org.eclipse.core.runtime.FileLocator;
import org.eclipse.core.runtime.Platform;
import org.osgi.framework.Bundle;

import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.logger.FileLogger;
import com.scapatech.utils.logger.Logger;

public class HelpGenerator
{
	private static final String DIV1 = "marketecture";
	private static final String TARGET1 = "scapaiframe";
	
	private static final String RELATED_TOPICS_TITLE = "Related Topics";
	private static final String SUB_TOPICS_TITLE = "Sub Topics";
	
	private static final String INDENT_IMAGE = "icons/full/obj/blank_32x1.png";
	private static final String DEFAULT_SMALL_ICON = "icons/full/obj16/atom_16.png";
	
	private static final Object LOCK = new Object();
	
	Calendar calendar = new GregorianCalendar();

	FileLogger logger;
	
	boolean standalone = false;
	
	String targetPlugin = "com.scapatech.console";
	
	String pluginPath;
	File pluginFolder;
	
	File pluginsFolder;
	
	String tocFilePath;
	
	String standaloneFilePath;
	
	HashMap <String, String> helpFilesMap = new HashMap<String, String>();			
	
	public HelpGenerator(boolean standalone) throws Throwable
	{
		this.standalone = standalone;	
	}
	
	public void generate(IHelp help, String targetPluginName) throws Throwable
	{
		String methodDesc = getClass().getSimpleName() + ".generate(" + help.getHelpTitle() + ")";
		
		Throwable exception = null;
		
		try
		{
			logger = new FileLogger(getClass().getSimpleName());
			logger.setLogLevel(Logger.DEBUG);
		
			logger.log(methodDesc, "Started");
			logger.log(methodDesc, "Standalone:[" + standalone + "]");

			synchronized(LOCK)
			{
				// These properties pertain to the plugin/location where help files will be generated TO, which may
				// differ from the plugin associated with the root help provider (which is where the help is generated FROM).
				
				targetPlugin = targetPluginName == null || targetPluginName.equals("") ? help.getHelpNameOfImplementingPlugin() : targetPluginName;
				
				pluginPath = FileLocator.resolve(Platform.getBundle(targetPlugin).getEntry("")).getPath();

				if (pluginPath != null && pluginPath.length() > 0)
				{
					if(Utilities.isWindows() && pluginPath.startsWith("/"))
						pluginPath = pluginPath.substring(1);
					
					pluginFolder = new File(pluginPath);
					
					String pluginsPath = new File(pluginPath).getParentFile().getPath();
					pluginsFolder = new File(pluginsPath);
					
					tocFilePath = pluginPath + "help/generated_toc/toc.xml";
					
					standaloneFilePath = pluginPath + "stpp_help.html";
	
					logger.log(methodDesc, "Plugins:[" + pluginsPath + "]");
					logger.log(methodDesc, "Plugin:[" + pluginPath + "]");
					logger.log(methodDesc, "TOC:[" + tocFilePath + "]");
					
					if (standalone)
						logger.log(methodDesc, "StandaloneRoot:[" + standaloneFilePath + "]");
					
				}
				else
					throw new Exception(ScapaUIPlugin.getString("HELPGENERATOR_INVALID_PLUGIN_LOCATION", pluginPath));

				Utilities.deleteFile(new File(pluginPath + "help"));	// Delete the old generated help files
				
				String absoluteDoc = buildMap(methodDesc, help, "");
				logger.log(methodDesc, "AbsolutePath:[" + absoluteDoc + "]");
				
				String temp1 = absoluteDoc.substring(absoluteDoc.indexOf(targetPlugin));
				String relativeToEditorPluginDoc = temp1.substring(temp1.indexOf("/")+1);
				logger.log(methodDesc, "RelativePath:[" + relativeToEditorPluginDoc + "]");

				generateHTML(methodDesc, help, true, "", 0, null);
				
				StringBuffer TOCXML = new StringBuffer();
				TOCXML.append("<?xml version=\"1.0\" encoding=\"ISO-8859-1\"?>\r\n");
				TOCXML.append("<?NLS TYPE=\"org.eclipse.help.toc\"?>\r\n");
				TOCXML.append("<toc label=\"");
				TOCXML.append(Utilities.fileSafeName(help.getHelpTitle()));
				TOCXML.append("\">\r\n");
				//TOCXML.append("\t<topic label=\"Wobble\" href=\"");
				//TOCXML.append(relativeToEditorPluginDoc);
				//TOCXML.append("\">\r\n");
				
				StringBuffer treeHtml = null;
				
				if (standalone)
				{		
					treeHtml = new StringBuffer();
					
					treeHtml.append("<html lang=\"en\">\n");
					treeHtml.append("\n");
					treeHtml.append("\t<head>\n");
					treeHtml.append("\t\t<meta charset=\"UTF-8\" />\n");
					treeHtml.append("\t\t<meta http-equiv=\"X-UA-Compatible\" content=\"IE-Edge\" />\n");
					treeHtml.append("\t\t<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\" />\n");
					treeHtml.append("\t\t<title>Scapa Test and Performance Platform</title>\n");
					treeHtml.append("\t\t<link rel=\"stylesheet\" href=\"style.css\" />\n");
					treeHtml.append("\t</head>\n");
					treeHtml.append("\n");
					treeHtml.append("\t<body>\n");
					treeHtml.append("\t\t<div style=\"display:block; width:100%\">\n");
					treeHtml.append("\t\t\t<div style=\"display:inline-block; float:left; width:30%;\">\n");
					treeHtml.append("\t\t\t\t<ul class=\"tree\">\n");
				}
				
				ArrayList <String> subTopics = help.getHelpSubTopics();
				
				if(subTopics != null)
				{	
					String subTopicClassName;
					Class<?> testCls;
					
					for(int i=0; i<subTopics.size(); i++)
					{
						subTopicClassName = subTopics.get(i);
						
						try
						{
							testCls = Class.forName(subTopicClassName);
							
							if(IHelp.class.isAssignableFrom(testCls))
								processHelpProvider(methodDesc, TOCXML, treeHtml, (IHelp)testCls.newInstance(), Utilities.fileSafeName(help.getHelpTitle()), 0);
						}
						catch(Throwable t)
						{
							logger.warning(methodDesc, "TOC - Process Sub-Topic_Class:[" + subTopicClassName + "] Failed", t);
						}
					}
				}
				
				ArrayList <IHelp> subTopicProviders = help.getHelpSubTopicHelpProviders();
				
				if(subTopicProviders != null)
				{
					IHelp hp;
					
					for(int i=0; i<subTopicProviders.size(); i++)
					{
						hp = subTopicProviders.get(i);
						
						try
						{
							processHelpProvider(methodDesc, TOCXML, treeHtml, hp, Utilities.fileSafeName(help.getHelpTitle()), 0);
						}
						catch(Throwable t)
						{
							logger.warning(methodDesc, "TOC - Process Sub-Topic_HelpProvider:[" + hp.getHelpTitle() + "] Failed", t);
						}
					}
				}
				
				TOCXML.append("</toc>\r\n");
				
				if(!standalone)
					Utilities.stringToFile(tocFilePath, TOCXML.toString());
				else if (treeHtml != null)
				{
					treeHtml.append("\t\t\t\t</ul>\n");
					treeHtml.append("\t\t\t</div>\n");
					treeHtml.append("\t\t\t<div style=\"display:inline-block; float:left; width:70%;\">\n");
					treeHtml.append("\t\t\t\t<iframe name=\"displayArea\" width=\"100%\" height=\"100%\"/>\n");
					treeHtml.append("\t\t\t</div>\n");
					treeHtml.append("\t\t</div>\n");
					treeHtml.append("\t</body>\n");
					treeHtml.append("\n");
					treeHtml.append("</html>");
					Utilities.stringToFile(standaloneFilePath, treeHtml);
				}
			}
		}
		catch(Throwable t)
		{
			exception = t;
			logger.error(methodDesc, "Failed", t);
		}
		
		logger.log(methodDesc, "Completed");
		logger.close();
		
		if (exception != null)
			throw exception;
	}
	
	private void processHelpProvider(String methodDesc, StringBuffer tocXml, StringBuffer treeHtml, IHelp help, String category, int indentCount) throws Throwable	
	{
		methodDesc += ".processHelpProvider('" + help.getHelpTitle() + "')";

		StringBuffer relativeFileName = new StringBuffer("help/generated_" + (standalone?"standalone":"html") + "/");			
		if(!Utilities.isBlank(category))
			relativeFileName.append(category + "/");
		relativeFileName.append(Utilities.fileSafeName(help.getHelpTitle()) + ".xhtml");
		logger.log(methodDesc, "RelativeHelpFile:[" + relativeFileName + "]");
		
		ArrayList <String> subTopics = help.getHelpSubTopics();
		ArrayList <IHelp> subTopicProviders = help.getHelpSubTopicHelpProviders();
		
		String indentTabs = Utilities.indent("", indentCount + 1);
		String treeIndentTabs = Utilities.indent("", (indentCount * 3) + 5);
		
		tocXml.append(indentTabs + "<topic label=\"" + Utilities.fileSafeName(help.getHelpTitle()) + "\" href=\"" + relativeFileName + "\"");
		
		if ((subTopics == null || subTopics.size() == 0) && (subTopicProviders == null || subTopicProviders.size() == 0))
		{
			// No children
			
			tocXml.append(" />\r\n");
			
			//treeHtml.append(treeIndentTabs + "<li>" + Utilities.fileSafeName(help.getHelpTitle()) + "</li>\n");
			
			if (treeHtml != null)
				treeHtml.append(treeIndentTabs + "<li><a href=\"" + relativeFileName + "\" target=\"displayArea\">" + Utilities.fileSafeName(help.getHelpTitle()) + "</a></li>\n");
		}
		else
		{
			tocXml.append(">\r\n");
			
			StringBuffer newCategory = new StringBuffer();
			if(!Utilities.isBlank(category))
				newCategory.append(category + "/");
			newCategory.append(Utilities.fileSafeName(help.getHelpTitle()));
			
			if (treeHtml != null)
			{
				treeHtml.append(treeIndentTabs + "<li>\n");
				treeHtml.append(treeIndentTabs + "\t<details><summary>" + Utilities.fileSafeName(help.getHelpTitle()) + "</summary>\n");
				treeHtml.append(treeIndentTabs + "\t\t<ul>\n");
			}

			if(subTopics != null)
			{	
				String subTopic;
				
				for(int i=0; i<subTopics.size(); i++)
				{
					subTopic = subTopics.get(i);
					
					try
					{
						Class<?> testCls = Class.forName(subTopic);
						
						if(IHelp.class.isAssignableFrom(testCls))
							processHelpProvider(methodDesc, tocXml, treeHtml, (IHelp)testCls.newInstance(), newCategory.toString(), indentCount + 1);
					}
					catch(Throwable t)
					{
						logger.error(methodDesc, "Failed on Sub-Topic_Class:[" + subTopic + "]", t);
					}
				}
			}
			
			if(subTopicProviders != null)
			{
				IHelp subTopicProvider;
				
				for(int a=0; a<subTopicProviders.size(); a++)
				{
					subTopicProvider = subTopicProviders.get(a);
					
					try
					{
						processHelpProvider(methodDesc, tocXml, treeHtml, subTopicProvider, newCategory.toString(), indentCount + 1);
					}
					catch(Throwable t)
					{
						logger.error(methodDesc, "Failed on Sub-Topic_HelpProvider:[" + subTopicProvider.getHelpTitle() + "]", t);
					}
				}
			}
			
			tocXml.append(indentTabs + "</topic>\r\n");
			
			if (treeHtml != null)
			{
				treeHtml.append(treeIndentTabs + "\t\t</ul>\n");
				treeHtml.append(treeIndentTabs + "\t</details>\n");
				treeHtml.append(treeIndentTabs + "</li>\n");
			}
		}
		
		generateHTML(methodDesc, help, true, category, 0, null);			
	}
	
	private void generateRelatedKidHTML(String methodDesc, String category, IHelp parentHelp, IHelp kidHelp, StringBuffer relatedHTML, String indent) throws Throwable
	{
		methodDesc += ".generateRelatedChildHTML('" + kidHelp.getHelpTitle() + "')";
		
		StringBuffer kidFileURL = new StringBuffer();							
		
		//kidFileURL.append(Utilities.encodeURLPath(Utilities.fileSafeName(parentHelp.getHelpTitle())));
		kidFileURL.append(Utilities.fileSafeName(parentHelp.getHelpTitle()));
		kidFileURL.append("/");
		//kidFileURL.append(Utilities.encodeURLPath(Utilities.fileSafeName(kidHelp.getHelpTitle())));
		kidFileURL.append(Utilities.fileSafeName(kidHelp.getHelpTitle()));
		kidFileURL.append(".xhtml");
		
		logger.log(methodDesc, "HelpFile:[" + kidFileURL + "]");
		
		File absoluteParentFile = new File(helpFilesMap.get(getDigest(category, parentHelp))).getParentFile();
		
		relatedHTML.append(indent);
		
		String icon = kidHelp.getHelpSmallIcon();
		if (icon != null)
		{
			icon = getRelativePath2(methodDesc, "Icon", kidHelp.getHelpNameOfImplementingPlugin(), icon, absoluteParentFile);
			relatedHTML.append("<img src=\"" + icon + "\" alt=\"" + icon + "\"/>\r\n");
		}
		relatedHTML.append("<a href=\"" + kidFileURL + "\"");
		if(standalone)
			relatedHTML.append(" target=\"" + TARGET1 + "\"");
		relatedHTML.append("><b>" + kidHelp.getHelpTitle().trim() + "</b></a>\r\n<br/>\r\n");
		
		String intro = kidHelp.getHelpIntro();
		if (intro != null && !intro.equals(""))
			relatedHTML.append(indent + intro.trim() + "\r\n<br/>\r\n");
		
		relatedHTML.append("<br/>\r\n");
	}	
	
	private String processHelpObject(String methodDesc, HelpObject ho, File toDir) throws Throwable
	{
		File absLink = getAbsoluteFile(methodDesc, ho.getPluginID(), ho.getHelpContentObject().toString());
		
		File linkCopy = new File(toDir, absLink.getName());
		
		Utilities.copyFile(absLink, linkCopy);																
		
		if(ho.getStaticContent() != null)
			copyStaticContent(methodDesc, ho, toDir);
		
		return absLink.getName();
	}
	
	private String generateHTML(String methodDesc, IHelp help, boolean writeToFile, String category, int indentCount, File relativeToFile) throws Throwable
	{
		methodDesc += ".generateHTML(" + help.getHelpTitle() + ")";
		
		File absoluteHelpFile = new File(getAbsHelpFileName(methodDesc, help, category));
		
		File f = relativeToFile == null ? absoluteHelpFile : relativeToFile;
		
		logger.log(methodDesc, "HelpFile:[" + f.getPath() + "]");
		
		StringBuffer indent = new StringBuffer();
		if (indentCount > 1)
		{
			String blankIcon = getRelativePath2(methodDesc, "BlankIcon", ScapaUIPlugin.getPluginId(), INDENT_IMAGE, f.getParentFile());
			
			for(int a=1; a<indentCount; a++)
				indent.append("<img src=\"" + blankIcon + "\" alt=\"" + blankIcon + "\"/>\r\n");				  
		}
		
		StringBuffer relatedHTML = new StringBuffer();
		
		ArrayList <String> subTopics = help.getHelpSubTopics();
		if(subTopics != null)
		{					
			String subTopic;
			
			for(int i=0; i<subTopics.size(); i++)
			{
				subTopic = subTopics.get(i);
				
				Class<?> testCls = Class.forName(subTopic);
				
				if(IHelp.class.isAssignableFrom(testCls))
				{										
					IHelp kidHelp = (IHelp)testCls.newInstance();
											
					generateRelatedKidHTML(methodDesc, category, help, kidHelp, relatedHTML, indent.toString());																	
				}
			}
		}
		
		ArrayList <IHelp> subTopicProviders = help.getHelpSubTopicHelpProviders();
		if(subTopicProviders != null)
		{
			IHelp hp;
			
			for(int i=0; i<subTopicProviders.size(); i++)
			{
				hp = subTopicProviders.get(i);
				generateRelatedKidHTML(methodDesc, category, help, hp, relatedHTML, indent.toString());														
			}
		}
		
		if(relatedHTML.length() > 0)
		{
			String title = SUB_TOPICS_TITLE;
			
			if(help.getHelpSubTopicsTitle() != null && help.getHelpSubTopicsTitle().length() > 0)
				title = help.getHelpSubTopicsTitle().trim();
			
			relatedHTML.insert(0, indent + "<b style=\"color:gray\">" + DocumentHelper.escapeUnicode(title, true) + "</b>\r\n<br/><br/>\r\n");
		}
		
		ArrayList <HelpObject> relatedTopics = help.getHelpRelatedTopics();
		if(relatedTopics != null && relatedTopics.size() > 0)
		{			
			StringBuffer relatedTopicsHtml = new StringBuffer();
			String tmpMethodDesc = methodDesc;
			
			for(int i=0; i<relatedTopics.size(); i++)
			{
				HelpObject helpObj = relatedTopics.get(i);
				
				if(helpObj.getHelpType() == HelpObject.HELP_PROVIDER_TYPE)
				{								
					IHelp relatedHelp = (IHelp)helpObj.getHelpContentObject();
					
					if (relatedHelp != null)
					{
						tmpMethodDesc = methodDesc + "_Related-Topic:[" + relatedHelp.getHelpTitle() + "] (HelpProvider)";
						
						String relatedAbsoluteHelpFileName = new File(getAbsHelpFileName(tmpMethodDesc, relatedHelp, relatedHelp.getHelpCategory())).getCanonicalPath();
						String temp1 = relatedAbsoluteHelpFileName.substring(relatedAbsoluteHelpFileName.indexOf(targetPlugin));
						String relatedRelativeHelpFileName = temp1.substring(temp1.indexOf("\\")+1);
						
						logger.verbose(tmpMethodDesc, "AbsolutePath:[" + relatedAbsoluteHelpFileName + "]");
						
						//String relativeHelpFileName = getRelativePath(methodDesc, relatedHelp.getHelpNameOfImplementingPlugin().trim(), relatedRelativeHelpFileName, f.getParentFile());
						String relativeHelpFileName = getRelativePath(methodDesc, targetPlugin, relatedRelativeHelpFileName, f.getParentFile());
						
						logger.log(tmpMethodDesc, "RelativePath:[" + relativeHelpFileName + "]");
						
						
						relatedTopicsHtml.append(indent);
						
						String icon = relatedHelp.getHelpSmallIcon();
						if (icon != null)
						{
							icon = getRelativePath2(tmpMethodDesc, "Icon", relatedHelp.getHelpNameOfImplementingPlugin(), icon, f.getParentFile());
							relatedTopicsHtml.append("<img src=\"" + icon + "\" alt=\"" + icon + "\" />\r\n");
						}
						relatedTopicsHtml.append("<a href=\"" + relativeHelpFileName + "\"");					   
						if(standalone)
						   relatedTopicsHtml.append(" target=\"" + TARGET1 + "\"");
						relatedTopicsHtml.append("><b>" + DocumentHelper.escapeUnicode(relatedHelp.getHelpTitle().trim(), true) + "</b></a>\r\n<br/>\r\n");
						
						String intro = relatedHelp.getHelpIntro();
						if (intro != null && !intro.equals(""))
							relatedTopicsHtml.append(indent + intro.trim() + "<br/><br/>\r\n");
					}
					else
						logger.warning(tmpMethodDesc, "Related-Topic #" + i + " is null ???");
				}
				else if(helpObj.getHelpType() == HelpObject.HREF_TYPE)
				{								
					tmpMethodDesc = methodDesc + "_Related-Topic (HREF)";
					
					String link = null;					
					if(standalone)
						link = processHelpObject(tmpMethodDesc, helpObj, absoluteHelpFile.getParentFile());																			
					else
						link = getRelativePath(tmpMethodDesc, helpObj.getPluginID(), helpObj.getHelpContentObject().toString(), f.getParentFile());
					logger.log(tmpMethodDesc, "Link:[" + link + "]");
					
					String icon = getRelativePath2(tmpMethodDesc, "Icon", ScapaUIPlugin.getPluginId(), DEFAULT_SMALL_ICON, f.getParentFile());
					
					relatedTopicsHtml.append(indent + "<img src=\"" + icon + "\" alt=\"" + icon + "\"/>\r\n");
					relatedTopicsHtml.append("<a href=\"" + link + "\"");					   
					if(standalone)
					   relatedTopicsHtml.append(" target=\"" + TARGET1 + "\"");
					relatedTopicsHtml.append("><b>Related Topic " + i + "</b></a>\r\n<br/>\r\n");
					relatedTopicsHtml.append(indent + "Related Topic " + i + "<br/>\r\n");
				}
				else
					logger.warning(methodDesc, ScapaUIPlugin.getString("HELPGENERATOR_INVALID_TYPE", new String[]{String.valueOf(HelpObject.HELP_PROVIDER_TYPE), "HELP_PROVIDER_TYPE", String.valueOf(HelpObject.HREF_TYPE), "HREF_TYPE"}));
			}
			
			if(relatedTopicsHtml.length() > 0)
			{
				String title = RELATED_TOPICS_TITLE;
				
				if(help.getHelpRelatedTopicsTitle() != null && help.getHelpRelatedTopicsTitle().length() > 0)
					title = help.getHelpRelatedTopicsTitle().trim();
				
				relatedTopicsHtml.insert(0, indent + "<b style=\"color:gray\">" + title + "</b>\r\n<br/><br/>\r\n");

				relatedHTML.append(relatedTopicsHtml);
			}
		}					
		
		StringBuffer html = new StringBuffer();
		
		html.append("<?xml version=\"1.0\" encoding=\"ISO-8859-1\"?>\r\n");
		html.append("<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Transitional//EN\"\r\n");
		html.append("\"http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd\">\r\n")	;	
		html.append("<html xmlns=\"http://www.w3.org/1999/xhtml\">\r\n");
		html.append("<head>\r\n")		;
		html.append("<meta name=\"copyright\" content=\"Copyright (c) Scapa Technologies Ltd. " + calendar.get(Calendar.YEAR) + ".\"/>\r\n")			;				
		html.append("<title>" + help.getHelpTitle().trim() + "</title>\r\n");
		html.append("</head>\r\n")		;
		html.append("<body>\r\n");
		
		/*
		IHelp tmpParent = help.getHelpParent();
		if (tmpParent != null)
		{
			html.append("<div class=\"help_breadcrumbs\">");

			StringBuffer tmp = new StringBuffer();
			StringBuffer up = new StringBuffer();
			
			while(tmpParent != null)
			{
				up.append("../");
				
				tmp.insert(0, "<a href=\"" + up.toString() + (tmpParent.getHelpParent() == null ? "../../../../nav/0" : (tmpParent.getHelpTitle() + ".xhtml")) + "\">" + tmpParent.getHelpTitle() + "</a> > ");
				
				tmpParent = tmpParent.getHelpParent();
			}
			
			html.append(tmp.toString());
			html.append("</div><br/>");
		}
		*/
		
		if(standalone && help.isWebsiteVisibleContent())
			html.append("<div class=\"" + DIV1 + "\">\r\n");
	
		String icon = help.getHelpIcon();
		
		if (icon != null)
			icon = getRelativePath2(methodDesc, "HelpIcon", help.getHelpNameOfImplementingPlugin(), icon, f.getParentFile());

		StringBuffer body = new StringBuffer();						
		body.append(indent);
		
		if (icon != null)
			body.append("<img align=\"top\" src=\"" + icon + "\" alt=\"" + icon + "\"/>\r\n");

		String headerLevel = "h" + (indentCount+1);
		body.append("<" + headerLevel + " style=\"display:inline;\">" + help.getHelpTitle().trim() + "</" + headerLevel + ">\r\n<br/><br/>\r\n");

		boolean textProvided = false;
		
		ArrayList <HelpObject> content = help.getHelpHelpObjects();
		
		String intro = help.getHelpIntro();
		
		if (intro != null && !intro.equals(""))
			body.append(indent + "<b style=\"color:darkblue\">" + DocumentHelper.escapeUnicode(help.getHelpIntro().trim(), true) + "</b>\r\n<br/><br/>\r\n");
		
		//body.append("<br/>\r\n");
		
		/*
		if(content != null)
			for(int a=0; a<content.size() && !textProvided; a++)
				textProvided = content.get(a).getHelpType() == HelpObject.STRING_TYPE;
		
		if (textProvided)
			body.append(indent + "<b style=\"color:red\">" + help.getHelpIntro().trim() + "</b>\r\n<br/><br/>\r\n");
		else
			body.append(indent + help.getHelpIntro().trim() + "\r\n<br/><br/>\r\n");
		*/
		
		if(content != null)
		{		
			HelpObject helpObject;
			
			for(int a=0; a<content.size(); a++)
			{
				helpObject = content.get(a);
				
				if(helpObject.getHelpType() == HelpObject.STRING_TYPE)
				{
					body.append(indent + DocumentHelper.escapeUnicode(helpObject.getHelpContentObject().toString(), true) + "<br/><br/>\r\n");
				}
				else if(helpObject.getHelpType() == HelpObject.IMAGE_TYPE)
				{
					String helpObjectIcon = getRelativePath2(methodDesc, "HelpObjectIcon", helpObject.getPluginID(), helpObject.getHelpContentObject().toString(), f.getParentFile());

					body.append(indent);
					body.append("<img src=\"" + helpObjectIcon + "\" alt=\"" + helpObjectIcon + "\"/>\r\n<br/><br/>\r\n");
				}
				else if(helpObject.getHelpType() == HelpObject.HELP_PROVIDER_TYPE)
				{									
					String helpObjectHtml = generateHTML(methodDesc, ((IHelp)helpObject.getHelpContentObject()), false, category, (indentCount+1), f);
					
					body.append(helpObjectHtml + "<br/>\r\n");
				}
				else if(helpObject.getHelpType() == HelpObject.HREF_TYPE)
				{
					String link = null;										
					
					if(standalone)
						link = processHelpObject(methodDesc, helpObject, absoluteHelpFile.getParentFile());
					else
						link = getRelativePath(methodDesc, helpObject.getPluginID(), helpObject.getHelpContentObject().toString(), f.getParentFile());
					
					body.append(indent + "<a href=\"" + link + "\"");
					if(standalone)
						body.append(" target=\"" + TARGET1 + "\"");
					body.append("><b>" + link + "</b></a>\r\n<br/><br/>\r\n");						
				}
				else if (helpObject.getHelpType() == HelpObject.HTML_TYPE)
				{
					body.append(indent + helpObject.getHelpContentObject().toString() + "\r\n");
				}
				else
					logger.error(methodDesc, ScapaUIPlugin.getString("HELPGENERATOR_UNKNOWN_TYPE", new String[]{String.valueOf(helpObject.getHelpType()), String.valueOf(HelpObject.STRING_TYPE), "STRING_TYPE", String.valueOf(HelpObject.IMAGE_TYPE), "IMAGE_TYPE", String.valueOf(HelpObject.HELP_PROVIDER_TYPE), "HELP_PROVIDER_TYPE", String.valueOf(HelpObject.HREF_TYPE), "HREF_TYPE"}));
			}
		}
		
		body.append(relatedHTML);			
		
		html.append(body);
		
		if(standalone && help.isWebsiteVisibleContent())
			html.append("</div>\r\n");
		
		html.append("</body>\r\n");		
		html.append("</html>\r\n");
		
		if(writeToFile)
		{
			Utilities.stringToFile(absoluteHelpFile, html);
			logger.verbose(methodDesc, "Wrote html to HelpFile:[" + absoluteHelpFile.getPath() + "]");
		}
		
		return body.toString();
	}
	
	private String buildMap(String methodDesc, IHelp help, String category) throws Throwable
	{
		methodDesc += ".buildMap(" + help.getHelpTitle() + ")";
		
		// Construct absolute help-file path
		StringBuffer absoluteFileName = new StringBuffer();		
		absoluteFileName.append(pluginPath);
		absoluteFileName.append("help/");
		absoluteFileName.append("generated_" + (standalone ? "standalone" : "html") + "/");
		if(category != null && category.length() > 0)
			absoluteFileName.append(category + "/");
		absoluteFileName.append(Utilities.fileSafeName(help.getHelpTitle()) + ".xhtml");
		
		String absoluteString = absoluteFileName.toString();

		// Create an empty help file (we'll overwrite it later with actual content, but for now we just need the file to exist so that relative reference paths can be worked out later via the Eclipse api). 
		Utilities.stringToFile(absoluteString, "");
		
		// Generate key
		String key = getDigest(category, help);
		
		// Add it to the map
		helpFilesMap.put(key, absoluteString);
		
		logger.debug(methodDesc, "Created empty File:[" + absoluteString + "], mapped to Key:[" + key + "]");
		
		StringBuffer newCategory = new StringBuffer();
		
		if(category != null && category.length() > 0)
			newCategory.append(category + "/");
		newCategory.append(Utilities.fileSafeName(help.getHelpTitle()));
		
		// Handle sub-topic classes
		ArrayList<String> subTopics = help.getHelpSubTopics();
		if(subTopics != null)
		{		
			String subTopic;
			
			for(int i=0; i<subTopics.size(); i++)
			{
				subTopic = subTopics.get(i);
				
				try
				{
					Class<?> testCls = Class.forName(subTopic);
					
					if(IHelp.class.isAssignableFrom(testCls))
						buildMap(methodDesc, (IHelp)testCls.newInstance(), newCategory.toString());						
				}
				catch(Throwable t)
				{
					logger.error(methodDesc, "Failed on Sub-Topic_Class:[" + subTopic + "]", t);
				}
			}
		}
		
		// Handle sub-topic-providers
		ArrayList<IHelp> subsProviders = help.getHelpSubTopicHelpProviders();
		if(subsProviders != null)
		{
			IHelp subProvider;
			
			for(int i=0; i<subsProviders.size(); i++)
			{
				subProvider = subsProviders.get(i);
				try
				{
					buildMap(methodDesc, subProvider, newCategory.toString());
				}
				catch(Throwable t)
				{
					logger.error(methodDesc, "Failed on Sub-Topic_HelpProvider:[" + subProvider.getHelpTitle() + "]", t);
				}
			}
		}
		
		return absoluteString;
	}
	
	private String getAbsHelpFileName(String methodDesc, IHelp help, String parent) throws Throwable
	{
		String result = helpFilesMap.get(getDigest(parent, help));		
		
		if(result == null)
			result = buildMap(methodDesc, help, parent);
		
		return result;
	}

	private String getUpToEclipseHome(File dir) throws Throwable
	{
		StringBuffer up = new StringBuffer();		
		File temp1 = dir;
		
		while(temp1 != null && !temp1.equals(pluginsFolder))
		{					
			up.append("../");
			temp1 = temp1.getParentFile();
		}
		
		return up.toString();
	}

	private String getUpToPluginHome(Bundle plugin, File dir) throws Throwable
	{
		StringBuffer up = new StringBuffer();		

		String pluginName = plugin.getSymbolicName();
		String pluginVersion = plugin.getVersion().toString();
		
		String folderName = dir.getName();
		
		while(!(folderName.equals(pluginName) || folderName.equals(pluginName + "_" + pluginVersion)))
		{					
			up.append("../");
			dir = dir.getParentFile();
			
			if (dir == null)
				return null;
			else
				folderName = dir.getName();
		}
		
		return up.toString();
	}
	
	private String getRelativePath2(String methodDesc, String fileDesc, String toPluginId, String toFilePath, File fromFileParent) throws Throwable
	{
		String result;
		
		toPluginId = toPluginId.trim();
		toFilePath = toFilePath.trim();
		
		if(standalone)
		{
			File iconFile = getAbsoluteFile(methodDesc, toPluginId, toFilePath);
			File iconFileCopy = new File(fromFileParent, iconFile.getName());
			result = specialCopy(methodDesc, iconFile, iconFileCopy);																																																			
		}
		else
			result = getRelativePath(methodDesc, toPluginId, toFilePath, fromFileParent);
		
		logger.log(methodDesc, fileDesc + ":[" + result + "]");

		return result;
	}

	private String getRelativePath(String methodDesc, String pluginID, String pathRelativeToPlugin, File dirInsidePlugin) throws Throwable
	{
		methodDesc += ".getRelativePath__From:[" + dirInsidePlugin.getPath() + "]_To:[" + pluginID + "/" + pathRelativeToPlugin + "])";
		
		String result = null;
		
		Bundle bundle = Platform.getBundle(pluginID);

		String up = getUpToPluginHome(bundle, dirInsidePlugin);
		
		if (up != null)		// The 'from' location and 'to' location are in the same plugin
			result = up + pathRelativeToPlugin;
		else
		{
			URL absURL = bundle.getEntry(pathRelativeToPlugin);
			
			if (absURL != null)
			{	
				String absString = FileLocator.resolve(absURL).getPath();
				
				if(Utilities.isWindows() && absString.startsWith("/"))
					absString = absString.substring(1);
				 
				up = getUpToEclipseHome(dirInsidePlugin);				
				String relativeString1 = absString.substring(absString.indexOf(pluginID));
				
				if (!standalone)
				{
					String versionedPlugin = bundle.getSymbolicName() + "_" + bundle.getVersion().toString();
					if (relativeString1.startsWith(versionedPlugin))
						relativeString1 = bundle.getSymbolicName() + relativeString1.substring(versionedPlugin.length());	// For some reason we have to remove the plugin version numbers from relative paths (otherwise they won't work in Eclipse Help) ???
				}
				
				result = up + relativeString1;
			}
			else
				throw new Exception("File:[" + pathRelativeToPlugin + "] not found in Plugin:[" + pluginID + "]");
		}

		logger.verbose(methodDesc, "Result:[" + result + "]");
		return result;
	}
	
	private File getAbsoluteFile(String methodDesc, String pluginID, String pathRelativeToPlugin) throws Throwable
	{
		methodDesc += ".getAbsoluteFile(" + pluginID + " '" + pathRelativeToPlugin + "')";
		
		URL absURL = Platform.getBundle(pluginID).getEntry(pathRelativeToPlugin);
		
		if (absURL != null)
		{
			String absPath = FileLocator.resolve(absURL).getPath();
		
			if(Utilities.isWindows() && absPath.startsWith("/"))
				absPath = absPath.substring(1);
			
			logger.log(methodDesc, "Result:[" + absPath + "]");
			
			return new File(absPath);
		}
		else
			throw new Exception("File:[" + pathRelativeToPlugin + "] not found in Plugin:[" + pluginID + "]");
	}
	
	private String getDigest(String category, IHelp help) throws Throwable
	{
		String SEP = "***";
		
		StringBuffer id = new StringBuffer();
		
		id.append(category == null ? "" : category);
		id.append(SEP);
		id.append(help.getClass().getName());
		id.append(SEP);
		id.append(help.getHelpTitle());
		id.append(SEP);
		//id.append(help.getHelpIcon());
		//id.append(SEP);
		//id.append(help.getHelpSmallIcon());
		//id.append(SEP);
		
		String intro = help.getHelpIntro();
		if (intro != null && !intro.equals(""))
		{
			id.append(intro);
			id.append(SEP);
		}
		id.append(help.getHelpNameOfImplementingPlugin());
		
		String s = id.toString();
		
		MessageDigest md = MessageDigest.getInstance("MD5");
		md.update(s.getBytes(), 0, s.length());
		
		return new BigInteger(1, md.digest()).toString(16);
	}
	
	private void copyStaticContent(String methodDesc, HelpObject helpObj, File toDir) throws Throwable
	{
		List <String> files = helpObj.getStaticContent();
		
		if(files != null)
		{
			for(int a=0; a<files.size(); a++)
			{
				File absFile = getAbsoluteFile(methodDesc, helpObj.getPluginID(), files.get(a));
				
				if(absFile.isFile())
				{
					File fileNew = new File(toDir, absFile.getName());
					
					Utilities.copyFile(absFile, fileNew);
				}
				else if(absFile.isDirectory())
				{
					File dirNew = new File(toDir, absFile.getName());
					
					Utilities.copyDir(absFile, dirNew);
				}
			}
		}
	}
	
	private String specialCopy(String methodDesc, File f1, File f2) throws Throwable
	{
		String name = f1.getName();
		
		if(!f2.exists())
		{
			Utilities.copyFile(f1, f2);
			
			logger.debug(methodDesc, "Copied:[" + f1.getPath() + "] To:[" + f2.getPath() + "]");
		}
		else if(!Utilities.compareFiles(f1, f2))
		{
			File newFile = null;
			
			do
			{
				name = Utilities.generateID() + f1.getName();
				
				newFile = new File(f2.getParentFile(), name);
			}
			while(newFile.exists());
			
			Utilities.copyFile(f1, newFile);
			
			logger.debug(methodDesc, "Copied:[" + f1.getPath() + "] To:[" + newFile.getPath() + "]");
		}
		
		return name;
	}
}