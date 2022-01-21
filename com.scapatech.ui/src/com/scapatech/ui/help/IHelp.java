package com.scapatech.ui.help;

import java.util.ArrayList;

public interface IHelp 
{
	public IHelp getHelpParent();
	
	public String getHelpCategory();
	
	/**
	 * @return Boolean to determine if content should be visible on website.
	 */
	public boolean isWebsiteVisibleContent();
	
	/**
	 * @return The title. 
	 * 		   Cannot be null.
	 */
	public String getHelpTitle();		
	
	/**
	 * @return The icon.
	 * 		   Cannot be null.
	 * 		   Path should be relative to implementing plugin directory (no version numbers required).
	 * 		   Don't need "/" at start of path. 		   
	 */
	public String getHelpIcon();
	
	/**
	 * @return The smaller version of the icon.
	 *  	   Cannot be null.
	 * 		   Path should be relative to implementing plugin directory (no version numbers required).
	 * 		   Don't need "/" at start of path.
	 */
	public String getHelpSmallIcon();
	
	/**
	 * @return The introduction. 
	 * 		   Cannot be null.
	 */
	public String getHelpIntro();	
	
	/**
	 * @return The name of the plugin the Java class that implements this interface is in. 
	 * 		   Cannot be null.
	 */
	public String getHelpNameOfImplementingPlugin();
	
	/**
	 * @return The list of related topics as instances of <code>HelpObject</code>.
	 * 		   These will be added as links to the bottom of the generated document 
	 * 		   along with links to immediate child help providers.
	 * 		   See <code>HelpObject</code> for description of different types (only
	 * 		   types 3 (HELP_PROVIDER_TYPE) and 4 (HREF_TYPE) are valid in this context). 
	 * 		   Can be null.
	 */
	public ArrayList <HelpObject> getHelpRelatedTopics();
	
	/**
	 * @return The list of Java class names that implement the <code>HelpProvider</code> interface. 
	 * 		   Each will be created using the empty constructor. 
	 * 		   These will appear as sub-topics. 
	 * 		   Can be null.
	 */
	public ArrayList <String> getHelpSubTopics();
	
	/**
	 * @return The list of Java objects that implement the <code>HelpProvider</code> interface. 
	 * 		   These will appear as sub-topics. 
	 * 		   Can be null.
	 */
	public ArrayList <IHelp> getHelpSubTopicHelpProviders();
		
	/**
	 * @return The list of <code>HelpContent</code> objects that will make up the generated document. 
	 * 		   Can be null. 
	 * 		   This will be used to create the document contents.
	 */
	public ArrayList <HelpObject> getHelpHelpObjects();
	
	/**
	 * @return The name to use as the related topics title. 
	 * 		   Default is "Related Topics".
	 * 		   Can be null.
	 */
	public String getHelpRelatedTopicsTitle();
	
	/**
	 * @return The name to use as the sub-topics title. 
	 * 		   Default is "Sub Topics".
	 * 		   Can be null.
	 */
	public String getHelpSubTopicsTitle();
}