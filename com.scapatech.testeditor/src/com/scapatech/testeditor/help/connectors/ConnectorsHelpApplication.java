package com.scapatech.testeditor.help.connectors;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.testeditor.help.platform.STPPHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;
import com.scapatech.ui.help.IHelp;
import com.scapatech.utils.application.Application;
import com.scapatech.utils.application.Category;

public class ConnectorsHelpApplication extends TestEditorHelp
{
	protected Application application;
	IHelp connectorHelp;
	ConnectorsHelpCategory functionsReferenceHelp;
	boolean showC;
	
	public ConnectorsHelpApplication(Help parent, Application application, boolean showC, String imageId)
	{
		super(parent, Help.CONCEPT_TYPE, application.getApplicationName(), imageId);
		
		this.application = application;
		this.showC = showC;
		
		if (application.getParentConnector() == null)
		{
			functionsReferenceHelp = getFunctionsReference(parent, application, showC);
			
			subTopicProviders.add(functionsReferenceHelp);
		}
	}

	public ConnectorsHelpApplication(Help parent, Application application, boolean showC)
	{
		this(parent, application, showC, TestEditorImageManager.IMG_SCAPA_GREY);
	}
	
	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		if (relatedTopicProviders == null)
		{
			relatedTopicProviders = super.getHelpRelatedTopics();
	
			if (application.getParentConnector() != null)
				relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getConnectorsHelp().getConnectorHelp(application.getParentConnector())));
		}

		return relatedTopicProviders;
	}
	
	public static ConnectorsHelpCategory getFunctionsReference(Help parent, Application application, boolean showC)
	{
		Category functionsReferenceCategory = application.getRootCategory();
		
		if (functionsReferenceCategory.getID().equals("") && functionsReferenceCategory.getDescription().equals("") && functionsReferenceCategory.getDescribes().length == 0)
		{
			Object [] kids = functionsReferenceCategory.getChildren();

			if (kids != null && kids.length == 1 && kids[0] instanceof Category)
				functionsReferenceCategory = (Category)kids[0];
		}
		
		String frName = functionsReferenceCategory.getName();
		
		if (frName.equals(""))
			frName = showC ? "Functions Reference" : "Testability API (Functions Reference)";
		else
			frName += " - " + (showC ? "Functions Reference" : "Testability API (Functions Reference)");
		
		return new ConnectorsHelpCategory(parent, application, functionsReferenceCategory, frName, showC);
		
	}
	
	public static ConnectorsHelpApplication getConnectorHelp(Help parent, Application application, boolean showC)
	{
		ConnectorsHelpApplication help = null;
		
		String className = application.getApplicationName() + ".ConnectorHelp";
		
		try
		{
			Class<?> connectorClass = Class.forName(className);
			
			if(ConnectorsHelpApplication.class.isAssignableFrom(connectorClass))
			{
				help = (ConnectorsHelpApplication)connectorClass.getDeclaredConstructor(new Class[]{Help.class, Application.class, boolean.class}).newInstance(parent, application, showC);
			}
		}
		catch (Exception e)
		{
			System.out.println(e.getClass().getSimpleName() + " - " + e.getMessage());
		}
		
		return help;
	}

	/*
	 *  This function provides a general interface whereby the generic help framework can request a particular, known IHelp from a particular ConnectorsHelpApplication.
	 */
	public IHelp getHelp(String [] id)
	{
		return null;
	}
}

