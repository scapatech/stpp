package com.scapatech.collator.http_1_1;

import javax.net.ssl.HandshakeCompletedEvent;
import javax.net.ssl.HandshakeCompletedListener;

import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.properties.HTTPPropertyManager;

/**
 *	Display information about ssl sessions.
 *
 *	@author		Steven McGovern.
 *	@version	3.0, 11/18/03
 */
public final class SSLHandshakeEventHandler
								implements HandshakeCompletedListener
{
	private int m_id = -1;
	private int m_type = -1;
	private String m_msg = "";//$NON-NLS-1$

	private PropertyManager m_property_manager = null;

	private boolean m_debug = false;
	private boolean m_debug_errors = false;

	public static final int m_CLIENT_TO_CAPTURE_PROXY = 1;
	public static final int m_CAPTURE_PROXY_TO_SERVER = 2;

	private HttpHelper m_helper = null;

	private KeyBoss m_key_boss = null;


	/**
	 *	Constructor.
	 *
	 *	@param id							The connection id.
	 *	@param type							The type of secure connection.
	 *	@param msg							A message.
	 *	@throws HttpCollatorException		Error.
	 */
	public SSLHandshakeEventHandler(int id, int type, String msg, boolean run_in_eclipse)throws HttpCollatorException
	{
		this.m_id = id;
		this.m_type = type;
		this.m_msg = msg;

		this.m_helper = new HttpHelper(run_in_eclipse);

		openPropertiesFile();

	}//constructor.


	/**
	 *	Constructor.
	 *
	 *	@param id							The connection id.
	 *	@param type							The type of secure connection.
	 *	@param msg							A message.
	 *	@param key_boss						The key boss object used by the ssl server thread.
	 *	@throws HttpCollatorException		Error.
	 */
	public SSLHandshakeEventHandler(int id, int type, String msg, KeyBoss key_boss, boolean run_in_eclipse)throws HttpCollatorException
	{
		this(id, type, msg, run_in_eclipse);

		this.m_key_boss = key_boss;

	}//constructor.


	/**
	 *	The ssl handshake is complete.
	 *
	 *	@param hce		The event.
	 */
	public final void handshakeCompleted(HandshakeCompletedEvent hce)
	{
		if(this.m_key_boss != null)
		{
			//once the handshake has completed the lock that was set before the
			//handshake was started, needs to be removed.
			this.m_key_boss.removeLock();
		}//if.

		if(this.m_debug)
		{
			this.m_helper.toScreen("\n**************************************\n"//$NON-NLS-1$
								+"ID("//$NON-NLS-1$
								+this.m_id
								+"): "//$NON-NLS-1$
								+this.m_msg
								+" "+TestEditorPlugin.getString("SSL_HANSH_EVT_HANDLER_CIPHER_SUITE")+" \""//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
								+hce.getCipherSuite()
								+"\"\n"//$NON-NLS-1$
								+"**************************************\n\n");//$NON-NLS-1$
		}//if.

	}//function.


	/**
	 *	Open and process the properties file.
	 *
	 *	@throws HttpCollatorException		Error!
	 */
	private final void openPropertiesFile()throws HttpCollatorException
	{
		this.m_property_manager = new PropertyManager();

		//	DEBUG_PROPERTIES

		//	DEBUG
		//	DEBUG_ERRORS

		boolean debug_properties = false;
		String debug_properties_str = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.DEBUG_PROPERTIES);//$NON-NLS-1$ //$NON-NLS-2$
		if(debug_properties_str != null)
		{
			if(debug_properties_str.equalsIgnoreCase("ON"))//$NON-NLS-1$
			{
				debug_properties = true;

				this.m_helper.toScreen("DEBUG_PROPERTIES=\""+debug_properties_str+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
			}//if.
		}//if.

		String debug = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.DEBUG);//$NON-NLS-1$ //$NON-NLS-2$
		String debug_errors = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.DEBUG_ERRORS);//$NON-NLS-1$ //$NON-NLS-2$

		if(debug != null)
		{
			if(debug.equalsIgnoreCase("ON"))//$NON-NLS-1$
			{
				this.m_debug = true;

				this.m_helper.toScreen("DEBUG=\""+debug+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
			}//if.
		}//if.

		if(debug_errors != null)
		{
			if(debug_errors.equalsIgnoreCase("ON"))//$NON-NLS-1$
			{
				this.m_debug_errors = true;

				this.m_helper.toScreen("DEBUG_ERRORS=\""+debug_errors+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
			}//if.
		}//if.

	}//function.


}//class.