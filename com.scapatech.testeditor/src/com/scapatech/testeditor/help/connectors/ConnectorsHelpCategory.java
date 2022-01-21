package com.scapatech.testeditor.help.connectors;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;
import com.scapatech.utils.application.Application;
import com.scapatech.utils.application.Category;

public class ConnectorsHelpCategory extends TestEditorHelp
{
	Application application;
	Category category;
	boolean showC;
	String name;
	
	public ConnectorsHelpCategory(Help parent, Application application, Category category, boolean showC)
	{
		this(parent, application, category, category.getName(), showC);
	}
	
	public ConnectorsHelpCategory(Help parent, Application application, Category category, String name, boolean showC)
	{
		super(parent, Help.CONCEPT_TYPE, name, category.isNoop() ? TestEditorImageManager.IMG_FOLDER_ERROR : category.isDeprecated() ? TestEditorImageManager.IMG_FOLDER_WARNING : TestEditorImageManager.IMG_FOLDER);
		
		this.name = name;
		this.application = application;
		this.category = category;
		this.showC = showC;
		
		Object [] kids = category.getChildren();
		
		if (kids != null && kids.length > 0)
		{
			for (int i=0; i<kids.length; i++)
			{
				if (kids[i] instanceof Category)
					subTopicProviders.add(new ConnectorsHelpCategory(this, application, (Category)kids[i], showC));
				else if (kids[i] instanceof String)
					subTopicProviders.add(new ConnectorsHelpAPI(this, application, (String)kids[i], showC));
			}
		}
		else
		{
			iconId = TestEditorImageManager.IMG_INFO;
			smallIconId = iconId; 
		}
	}

	public String getHelpTitle()
	{
		return name == null ? category.getName() : name;
	}
	
	public String getHelpIntro()
	{
		String [] describes = category.getDescribes();
		
		if (describes != null && describes.length > 0)
			return describes[0];
		else
			return null;
	}

	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
			
			if (category.isDeprecated())
			{
				String deprecated = category.getDeprecated();

				if (deprecated != null)
				{
					if (category.isNoop())
						helpObjects.add(new HelpObject(HelpObject.HTML_TYPE, "<p><b style=\"color:red\">NB: All API calls in this section are un-supported (they will fail if invoked)." + (deprecated.equals("") ? "" : ("<br>" + deprecated)) + "</b></p>"));
					else
						helpObjects.add(new HelpObject(HelpObject.HTML_TYPE, "<p><b style=\"color:darkorange\">NB: All API calls in this section are deprecated. " + (deprecated.equals("") ? "" : ("<br>" + deprecated)) + "</b></p>"));
				}
			}

			String [] describes = category.getDescribes();
			
			if (describes != null)
				for (int i=1; i<describes.length; i++)
					helpObjects.add(new HelpObject(HelpObject.STRING_TYPE, describes[i]));
		}
		
		return helpObjects;
	}
}
