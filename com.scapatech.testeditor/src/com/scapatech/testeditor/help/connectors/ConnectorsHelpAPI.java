package com.scapatech.testeditor.help.connectors;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;
import com.scapatech.utils.application.Application;

public class ConnectorsHelpAPI extends TestEditorHelp
{
	Application application;
	String api;
	boolean showC;
	String deprecated = null;
	boolean noop = false;
	
	public ConnectorsHelpAPI(Help parent, Application application, String api, boolean showC)
	{
		super(parent, Help.CONCEPT_TYPE, api, myImage(application, api, showC));
		
		this.application = application;
		this.api = api;
		this.showC = showC;
		
		deprecated = application.getProcedureDeprecated(api);
		noop = application.isProcedureNoop(api);
	}
	
	private static String myImage(Application application, String api, boolean showC)
	{
		if (showC)
			return application.isProcedureNoop(api) ? TestEditorImageManager.IMG_CPP_ERROR : application.getProcedureDeprecated(api) != null ? TestEditorImageManager.IMG_CPP_WARNING : TestEditorImageManager.IMG_CPP;
		else
			return application.isProcedureNoop(api) ? TestEditorImageManager.IMG_API_ERROR : application.getProcedureDeprecated(api) != null ? TestEditorImageManager.IMG_API_WARNING : TestEditorImageManager.IMG_API;
	}
	
	public String getHelpTitle()
	{
		return api;// + deprecated == null ? "" : " (DEPRECATED)";
	}
	
	/*
	public String getHelpIcon()
	{
		return getHelpSmallIcon();
	}
	
	public String getHelpSmallIcon()
	{
		String icon = TestEditorImageManager.IMG_API;
		
		if (showC && !Application.excludeFromC(api))
			icon = TestEditorImageManager.IMG_CPP;
		else if (deprecated != null)
			icon = TestEditorImageManager.IMG_API_WARNING;
		
		return icon;
	}
	*/

	
	public String getHelpIntro()
	{
		String [] describes = application.getProcedureDescribes(api);
		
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
			
			helpObjects.add(new HelpObject(HelpObject.HTML_TYPE, "<div id=\"header\"><pre>&#9;" + application.getProcedureSignature(api, showC) + "</pre></div>"));
			
			if (deprecated != null)
				helpObjects.add(new HelpObject(HelpObject.HTML_TYPE, application.getProcedureDeprecationHtml(api, deprecated, noop)));

			helpObjects.add(new HelpObject(HelpObject.HTML_TYPE, application.getProcedureDescribesHtml(api, 1)));
			
			helpObjects.add(new HelpObject(HelpObject.HTML_TYPE, application.getProcedureArgsHtml(api, showC)));
			
			if (showC)
				helpObjects.add(new HelpObject(HelpObject.HTML_TYPE, application.getProcedureReturnHtml(api)));
		}
		
		return helpObjects;
	}
}
