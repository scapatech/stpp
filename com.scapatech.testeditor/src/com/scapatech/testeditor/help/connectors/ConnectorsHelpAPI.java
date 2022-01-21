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
			{
				if (noop)
					helpObjects.add(new HelpObject(HelpObject.HTML_TYPE, "<p><b style=\"color:red\">" + "NB: This call is no longer supported. " + (deprecated.equals("") ? "It will fail if invoked.": deprecated) + "</b></p>"));
				else
					helpObjects.add(new HelpObject(HelpObject.HTML_TYPE, "<p><b style=\"color:darkorange\">" + "NB: This call is deprecated. " + deprecated + "</b></p>"));
			}
			
			String [] describes = application.getProcedureDescribes(api);
			
			if (describes != null)
				for (int i=1; i<describes.length; i++)
					helpObjects.add(new HelpObject(HelpObject.STRING_TYPE, describes[i]));
			
			helpObjects.add(new HelpObject(HelpObject.HTML_TYPE, application.getProcedureArgsHtml(api, showC)));
		}
		
		return helpObjects;
	}
}
