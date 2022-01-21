package com.scapatech.ui.help;

import java.util.List;

public class HelpObject 
{
	/**
	 * String type. 
	 * The help object is a string representing a paragraph.
	 */
	public static final int STRING_TYPE = 1;
	
	/**
	 * Image type. 
	 * The help object is a string path to an image.
	 * Path should be relative to implementing plugin directory (DO NOT include plugin version numbers in the path)
	 * Don't need "/" at start of path.
	 */
	public static final int IMAGE_TYPE = 2;
	
	/**
	 * <code>HelpProvider</code> type. 
	 * The help object is an <code>HelpProvider</code> object.
	 */
	public static final int HELP_PROVIDER_TYPE = 3;	
	
	/**
	 * HREF type. 
	 * The string is an HREF link to another document.
	 * Path should be relative to implementing plugin directory (DO NOT include plugin version numbers in the path)
	 * Don't need "/" at start of path.
	 */
	public static final int HREF_TYPE = 4;
	
	public static final int HTML_TYPE = 5;
	
	private int mType = -1;
	private Object mContent = null;
	private String mPluginID = null;
	private List <String> mStaticContent = null;
	
	/**
	 * @param	type			The <code>HelpObject</code> type. 
	 * 							Valid types are 1 (STRING_TYPE), 2 (IMAGE_TYPE),
	 * 							3 (HELP_PROVIDER_TYPE), or 4 (HREF_TYPE).
	 * @param	content			The content object.
	 */
	public HelpObject(int type,
					  Object content)
	{
		mType = type;
		mContent = content;							
	}		
	
	/**
	 * @param	type			The <code>HelpObject</code> type. 
	 * 							Valid types are 1 (STRING_TYPE), 2 (IMAGE_TYPE),
	 * 							3 (HELP_PROVIDER_TYPE), or 4 (HREF_TYPE).
	 * @param	content			The content object.
	 * @param	pluginID		The name of the implementing plugin. 
	 * 							Used to resolve relative paths and include any plugin version string. 
	 * 							This is only needed for 2 (IMAGE_TYPE) and 4 (HREF_TYPE). 
	 * 							Can be null.
	 */
	public HelpObject(int type,
					  Object content,
					  String pluginID)
	{
		this(type,
			 content);
		
		mPluginID = pluginID;
	}
	
	/**
	 * @param	type			The <code>HelpObject</code> type. 
	 * 							Valid types are 1 (STRING_TYPE), 2 (IMAGE_TYPE),
	 * 							3 (HELP_PROVIDER_TYPE), or 4 (HREF_TYPE).
	 * @param	content			The content object.
	 * @param	pluginID		The name of the implementing plugin. 
	 * 							Used to resolve relative paths and include any plugin version string. 
	 * 							This is only needed for 2 (IMAGE_TYPE) and 4 (HREF_TYPE). 
	 * 							Can be null.
	 * @param	staticContent	List of directories/files (relative paths) of static content linked to this <code>HelpObject</code> object.
	 * 							This is only needed for 4 (HREF_TYPE). 
	 * 							Can be null.
	 * 							These directories/files will be copied into when standalone help is generated.
	 */
	public HelpObject(int type,
					  Object content,
					  String pluginID,
					  List <String> staticContent)
	{
		this(type,
			 content,
			 pluginID);
		
		mStaticContent = staticContent;
	}
	
	/**
	 * @return The <code>HelpObject</code> type.
	 */
	public int getHelpType()
	{
		return mType;
	}
	
	/**
	 * @return The content object.
	 */
	public Object getHelpContentObject()
	{
		return mContent;
	}
	
	/**
	 * @return The plugin ID.
	 */
	public String getPluginID()
	{
		return mPluginID;
	}
	
	/**
	 * @return The list of static content.
	 */
	public List <String> getStaticContent()
	{
		return mStaticContent;
	}
}