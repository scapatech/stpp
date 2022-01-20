package com.scapatech.web.mediator;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.Socket;
import java.net.SocketException;
import java.net.URL;
import java.net.UnknownHostException;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.Provider;
import java.security.SecureRandom;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateExpiredException;
import java.security.cert.CertificateFactory;
import java.security.cert.CertificateNotYetValidException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.X509TrustManager;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

import com.scapatech.testeditor.properties.WebPropertyManager;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.logger.BaseFormattedLogger;
import com.scapatech.utils.logger.Logger;
import com.scapatech.utils.swing.ScapaImageIcon;
import com.scapatech.web.collator.WebCollatorException;
import com.scapatech.web.collator.proxy.KeyBoss;
import com.scapatech.web.collator.proxy.PropertyManager;
import com.scapatech.web.collator.proxy.TempTrustManager;
import com.scapatech.web.collator.proxy.WebHelperCertificates;
import com.scapatech.web.collator.proxy.WebHelperIO;
import com.scapatech.web.collator.proxy.WebHelperSecurityProviders;
import com.scapatech.web.collator.proxy.WebProxyServer;


/**
 *	This object will handle certificate management.
 */
public final class CertificateBossFrame extends JFrame
{	
	private static final long serialVersionUID = -7015223864629610037L;

	Logger logger = new BaseFormattedLogger();
	
	private Component m_parent = null;
			
	private JButton m_add_button = null;
	private JButton m_delete_button = null;
	private JButton m_gen_certs_button = null;
	
	private JScrollPane m_scroll = null;
	
	private JList m_list = null;
	private CertificateListModel m_list_model = null;
	
	private Image m_scapa_image = null;
	private Image m_cert_image = null;
	private Icon m_cert_icon = null;
	private Image m_inv_cert_image = null;
	private Icon m_inv_cert_icon = null;
	private Image m_key_image = null;
	private Icon m_key_icon = null;
	private Image m_inv_key_image = null;
	private Icon m_inv_key_icon = null;
	
	private PropertyManager m_property_manager = null;		
			
	private String m_key_store_file = "";//$NON-NLS-1$
	private String m_key_store_pwd = "";//$NON-NLS-1$
	private String m_key_store_type = "";//$NON-NLS-1$
	
	private boolean m_debug = false;
	private boolean m_debug_errors = false;
	
	private String m_root_alias = "";//$NON-NLS-1$
	
	private KeyBoss m_key_boss = null;	
	
	private WebHelperCertificates m_helper = null;
	private WebHelperSecurityProviders m_helper_secprov = null;
	
	private boolean m_forward_to_proxy = false;	
	private String m_forward_to_host_name = "";//$NON-NLS-1$	
	private int m_forward_to_port_number = -1;
	private String m_client_version = "";//$NON-NLS-1$
	private String m_server_cipher = "";//$NON-NLS-1$
	private String m_secure_algorithm2 = "";//$NON-NLS-1$
	
	private Provider[] m_original_providers = null;
	
	private String		m_s1 = null;
	private String		m_s2 = null;
	private String		m_s3 = null;
	private String		m_s4 = null;
	
	private String		m_s6 = null;
	private String		m_s7 = null;
	private String		m_s8 = null;
	private String		m_s9 = null;
	private String		m_s10 = null;	
	private String		m_s11 = null;
	private String		m_s12 = null;
	private String		m_s13 = null;
	private String		m_s14 = null;
	private String		m_s15 = null;
	private String		m_s16 = null;
	private String		m_s17 = null;
	private String		m_s18 = null;
	private String		m_s19 = null;
	private String		m_s20 = null;
	private String		m_s21 = null;
	private String		m_s22 = null;
	private String		m_s23 = null;
	private String		m_s24 = null;
	
	private String		m_s26 = null;
	private String		m_s27 = null;
	private String		m_s28 = null;
	private String		m_s29 = null;
	private String		m_s30 = null;
	private String		m_s31 = null;
	private String		m_s32 = null;
	private String		m_s33 = null;
	private String		m_s34 = null;
	private String		m_s35 = null;
	private String		m_s36 = null;
	private String		m_s37 = null;
	private String		m_s38 = null;
	private String		m_s39 = null;
	private String		m_s40 = null;
	
	public static final String		m_S1	 = "CERTIFICATE_BOSS_FRAME_ERR_MSG_GENER_CERT";//$NON-NLS-1$
	public static final String		m_S2	 = "CERTIFICATE_BOSS_FRAME_ERR_MSG_GENER_CERT1";//$NON-NLS-1$
	public static final String		m_S3	 = "CERTIFICATE_BOSS_FRAME_ERR_MSG";//$NON-NLS-1$
	public static final String		m_S4	 = "CERTIFICATE_BOSS_FRAME_MSG_DIAL_ZERO_CERT";//$NON-NLS-1$
	
	public static final String		m_S6	 = "CERTIFICATE_BOSS_FRAME_MSG_DIAL_ALIAS";//$NON-NLS-1$
	public static final String		m_S7	 = "CERTIFICATE_BOSS_FRAME_MSG_DIAL_DEL_CERT";//$NON-NLS-1$
	public static final String		m_S8	 = "CERTIFICATE_BOSS_FRAME_MSG_DIAL_DEL";//$NON-NLS-1$
	public static final String		m_S9	 = "CERTIFICATE_BOSS_FRAME_MSG_CERTS";//$NON-NLS-1$
	public static final String		m_S10	 = "CERTIFICATE_BOSS_FRAME_MSG_DIAL_DEL_CERTS";//$NON-NLS-1$
	public static final String		m_S11	 = "CERTIFICATE_BOSS_FRAME_OBJ_FROM";//$NON-NLS-1$
	public static final String		m_S12	 = "CERTIFICATE_BOSS_FRAME_OBJ_ADD_CERT";//$NON-NLS-1$
	public static final String		m_S13	 = "CERTIFICATE_BOSS_FRAME_INFO_1";//$NON-NLS-1$
	public static final String		m_S14	 = "CERTIFICATE_BOSS_FRAME_OBJ_KEY_STOR_TYPE";//$NON-NLS-1$
	public static final String		m_S15	 = "CERTIFICATE_BOSS_FRAME_LABEL_STORE_PASS";//$NON-NLS-1$
	public static final String		m_S16	 = "CERTIFICATE_BOSS_FRAME_MSG_DIAL_ZERO_ENTRY";//$NON-NLS-1$
	public static final String		m_S17	 = "CERTIFICATE_BOSS_FRAME_ERR_MSG_ADD_CERT_KEY";//$NON-NLS-1$
	public static final String		m_S18	 = "CERTIFICATE_BOSS_FRAME_INP_DIAL_ENTER_HOST";//$NON-NLS-1$
	public static final String		m_S19	 = "CERTIFICATE_BOSS_FRAME_ERR_MSG_CANT_GET_SERVER";//$NON-NLS-1$
	public static final String		m_S20	 = "CERTIFICATE_BOSS_FRAME_HELPER_USE_SEC_ALGOR";//$NON-NLS-1$
	public static final String		m_S21	 = "CERTIFICATE_BOSS_FRAME_ERR_MSG_NO_SEC_ALGOR";//$NON-NLS-1$
	public static final String		m_S22	 = "CERTIFICATE_BOSS_FRAME_ERR_MSG_CREATE_SSL";//$NON-NLS-1$
	public static final String		m_S23	 = "CERTIFICATE_BOSS_FRAME_ERR_MSG_CREATE_TUNEL";//$NON-NLS-1$
	public static final String		m_S24	 = "CERTIFICATE_BOSS_FRAME_ERR_MSG_AUTH_REQUIRED";//$NON-NLS-1$
	
	public static final String		m_S26	 = "CERTIFICATE_BOSS_FRAME_HELPER_CANT_ENABLE_SERV";//$NON-NLS-1$
	public static final String		m_S27	 = "CERTIFICATE_BOSS_FRAME_INFO_2";//$NON-NLS-1$
	public static final String		m_S28	 = "CERTIFICATE_BOSS_FRAME_ENTER_UNIQ_ALIAS";//$NON-NLS-1$
	public static final String		m_S29	 = "CERTIFICATE_BOSS_FRAME_ALIAS_NOT_UNIQ";//$NON-NLS-1$
	public static final String		m_S30	 = "CERTIFICATE_BOSS_FRAME_ADD_CERT_ERR";//$NON-NLS-1$
	public static final String		m_S31	 = "CERTIFICATE_BOSS_FRAME_CANT_START_FAKE";//$NON-NLS-1$
	public static final String		m_S32	 = "CERTIFICATE_BOSS_FRAME_BUTTON_ADD";//$NON-NLS-1$
	public static final String		m_S33	 = "CERTIFICATE_BOSS_FRAME_TIP_TXT_ADD_CERT";//$NON-NLS-1$
	public static final String		m_S34	 = "CERTIFICATE_BOSS_FRAME_BUTTON_DELETE";//$NON-NLS-1$
	public static final String		m_S35	 = "CERTIFICATE_BOSS_FRAME_TIP_TXT_DEL_CERT_KEY";//$NON-NLS-1$
	public static final String		m_S36	 = "CERTIFICATE_BOSS_FRAME_BUTTON_GENERATE";//$NON-NLS-1$
	public static final String		m_S37	 = "CERTIFICATE_BOSS_FRAME_TIP_TXT_GEN_CERT_KEY";//$NON-NLS-1$
	public static final String		m_S38	 = "CERTIFICATE_BOSS_FRAME_ERR_MSG_ALIAS_NULL";//$NON-NLS-1$
	public static final String		m_S39	 = "CERTIFICATE_BOSS_FRAME_ERR_MSG_ALIAS_UNIQUE";//$NON-NLS-1$
	public static final String		m_S40	 = "CERTIFICATE_BOSS_FRAME_ERR_MSG_ALIAS_NOT_FOUND";//$NON-NLS-1$
	
	private boolean		m_read_temp_file = false;
	
	/**
	 *	Constructor.
	 *
	 *	@throws WebCollatorException		Error.
	 */
	public CertificateBossFrame()throws WebCollatorException
	{
		super();				
		
		this.m_helper = new WebHelperCertificates(null);
		
		this.m_helper_secprov = new WebHelperSecurityProviders(null);
		
		this.m_key_boss = new KeyBoss(logger, null);
		
		this.m_original_providers = m_helper_secprov.checkSecurityProviders();
										
		openPropertiesFile();			
		setLookAndFeel();
		createListModel();
		initFrame();					
		initListeners();									
							
	}//constructor.
	
	public CertificateBossFrame(boolean read_temp_file)throws WebCollatorException
	{		
		m_read_temp_file = read_temp_file;
		
		initStrings();
				
		m_helper = new WebHelperCertificates(null);	
		m_helper_secprov = new WebHelperSecurityProviders(null);
		m_key_boss = new KeyBoss(logger, null);		
		m_original_providers = m_helper_secprov.checkSecurityProviders();										
		openPropertiesFile();			
		setLookAndFeel();
		createListModel();
		initFrame();					
		initListeners();
	}
	
	private final void initStrings()throws WebCollatorException
	{
		try
		{
			if(m_read_temp_file)
			{
				File file = new File(Utilities.stdPath("applications\\" + WebHelperCertificates.CONNECTOR_NAME + "\\http_strings.temp"));//$NON-NLS-1$
				BufferedReader br = new BufferedReader(new FileReader(file));
				
				String line = br.readLine();
				m_s1 = line.substring((line.indexOf('=')+1), line.length());				
				
				line = br.readLine();
				m_s2 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s3 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s4 = line.substring((line.indexOf('=')+1), line.length());								
				
				line = br.readLine();
				m_s6 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s7 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s8 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s9 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s10 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s11 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s12 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s13 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s14 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s15 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s16 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s17 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s18 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s19 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s20 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s21 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s22 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s23 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s24 = line.substring((line.indexOf('=')+1), line.length());							
				
				line = br.readLine();
				m_s26 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s27 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s28 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s29 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s30 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s31 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s32 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s33 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s34 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s35 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s36 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s37 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s38 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s39 = line.substring((line.indexOf('=')+1), line.length());
				
				line = br.readLine();
				m_s40 = line.substring((line.indexOf('=')+1), line.length());
				
				br.close();
			}
			else
			{
				m_s1 = WebMediatorPresentationStrings.get(m_S1);
				m_s2 = WebMediatorPresentationStrings.get(m_S2);
				m_s3 = WebMediatorPresentationStrings.get(m_S3);
				m_s4 = WebMediatorPresentationStrings.get(m_S4);
								
				m_s6 = WebMediatorPresentationStrings.get(m_S6);
				m_s7 = WebMediatorPresentationStrings.get(m_S7);
				m_s8 = WebMediatorPresentationStrings.get(m_S8);
				m_s9 = WebMediatorPresentationStrings.get(m_S9);
				m_s10 = WebMediatorPresentationStrings.get(m_S10);
				m_s11 = WebMediatorPresentationStrings.get(m_S11);
				m_s12 = WebMediatorPresentationStrings.get(m_S12);
				m_s13 = WebMediatorPresentationStrings.get(m_S13);
				m_s14 = WebMediatorPresentationStrings.get(m_S14);
				m_s15 = WebMediatorPresentationStrings.get(m_S15);
				m_s16 = WebMediatorPresentationStrings.get(m_S16);
				m_s17 = WebMediatorPresentationStrings.get(m_S17);
				m_s18 = WebMediatorPresentationStrings.get(m_S18);
				m_s19 = WebMediatorPresentationStrings.get(m_S19);
				m_s20 = WebMediatorPresentationStrings.get(m_S20);
				m_s21 = WebMediatorPresentationStrings.get(m_S21);
				m_s22 = WebMediatorPresentationStrings.get(m_S22);
				m_s23 = WebMediatorPresentationStrings.get(m_S23);
				m_s24 = WebMediatorPresentationStrings.get(m_S24);
				
				m_s26 = WebMediatorPresentationStrings.get(m_S26);
				m_s27 = WebMediatorPresentationStrings.get(m_S27);
				m_s28 = WebMediatorPresentationStrings.get(m_S28);
				m_s29 = WebMediatorPresentationStrings.get(m_S29);
				m_s30 = WebMediatorPresentationStrings.get(m_S30);
				m_s31 = WebMediatorPresentationStrings.get(m_S31);
				m_s32 = WebMediatorPresentationStrings.get(m_S32);
				m_s33 = WebMediatorPresentationStrings.get(m_S33);
				m_s34 = WebMediatorPresentationStrings.get(m_S34);
				m_s35 = WebMediatorPresentationStrings.get(m_S35);
				m_s36 = WebMediatorPresentationStrings.get(m_S36);
				m_s37 = WebMediatorPresentationStrings.get(m_S37);
				m_s38 = WebMediatorPresentationStrings.get(m_S38);
				m_s39 = WebMediatorPresentationStrings.get(m_S39);
				m_s40 = WebMediatorPresentationStrings.get(m_S40);
			}
		}
		catch(Throwable thr)
		{
			if(thr instanceof WebCollatorException)
			{
				throw ((WebCollatorException)thr);
			}
			else
			{
				throw (new WebCollatorException(thr));
			}
		}
	}
	
	
	/**
	 *	Restore the original security providers.
	 *
	 *	@throws WebCollatorException		Error.
	 */
	public final void restoreProviders()throws WebCollatorException
	{
		m_helper_secprov.restoreSecurityProviders(m_original_providers);
	}
	
	
	/**
	 *	Open the properties and set the required data.
	 *
	 *	@throws WebCollatorException		Error.
	 */
	private final void openPropertiesFile()throws WebCollatorException
	{			
		this.m_property_manager = new PropertyManager();
				
		//	DEBUG_PROPERTIES
						
		//	DEBUG
		//	DEBUG_ERRORS
				
		//	KEYSTORE
		//	KEYSTORE_PASSWORD
		//	KEYSTORE_TYPE
		
		//	KEYSTORE_ROOT_ALIAS
		
		//	TARGET_PROXY_HOST
		//	TARGET_PROXY_PORT
		
		//	CLIENT_HTTP_VERSION
		
		//	SECURE_CIPHER_SUITE_SERVER
		
		//	SECURE_ALGORITHM_2						
		
		boolean debug_properties = false;
		String debug_properties_str = this.m_property_manager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.DEBUG_PROPERTIES);//$NON-NLS-1$ //$NON-NLS-2$
		if(debug_properties_str != null)
		{
			if(debug_properties_str.equalsIgnoreCase("ON"))//$NON-NLS-1$
			{
				debug_properties = true;
				
				WebProxyServer.toScreen("DEBUG_PROPERTIES=\""+debug_properties_str+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$//$NON-NLS-3$
			}//if.
		}//if.
		
		String debug = this.m_property_manager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.DEBUG);//$NON-NLS-1$ //$NON-NLS-2$
		String debug_errors = this.m_property_manager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.DEBUG_ERRORS);//$NON-NLS-1$ //$NON-NLS-2$				
		
		if(debug != null)
		{
			if(debug.equalsIgnoreCase("ON"))//$NON-NLS-1$
			{
				this.m_debug = true;
				
				WebProxyServer.toScreen("DEBUG=\""+debug+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$	//$NON-NLS-3$											
			}//if.
		}//if.
		
		if(debug_errors != null)
		{
			if(debug_errors.equalsIgnoreCase("ON"))//$NON-NLS-1$
			{
				this.m_debug_errors = true;						
				
				WebProxyServer.toScreen("DEBUG_ERRORS=\""+debug_errors+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
			}//if.				
		}//if.
		
		this.m_key_store_file = WebHelperCertificates.m_DEFAULT_KEYSTORE;
		String temp_a = this.m_property_manager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.KEYSTORE);//$NON-NLS-1$ //$NON-NLS-2$
		if(temp_a != null)
		{			
			this.m_key_store_file = temp_a;
		}//if.
		
		this.m_key_store_pwd = WebHelperCertificates.m_DEFAULT_KEYSTORE_PASSWORD;
		String temp_b = this.m_property_manager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.KEYSTORE_PASSWORD);//$NON-NLS-1$ //$NON-NLS-2$
		if(temp_b != null)
		{
			this.m_key_store_pwd = temp_b;
		}//if.
		
		this.m_key_store_type = WebHelperCertificates.m_DEFAULT_KEYSTORE_TYPE;
		String temp_c = this.m_property_manager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.KEYSTORE_TYPE);//$NON-NLS-1$ //$NON-NLS-2$
		if(temp_c != null)
		{
			this.m_key_store_type = temp_c;
		}//if.
		
		this.m_root_alias = WebHelperCertificates.m_DEFAULT_KEYSTORE_ROOT_ALIAS;
		String temp_c2 = this.m_property_manager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.KEYSTORE_ROOT_ALIAS);//$NON-NLS-1$ //$NON-NLS-2$
		if(temp_c2 != null)
		{
			this.m_root_alias = temp_c2;
		}//if.
		
		String host_name = "";//$NON-NLS-1$
		String temp_d = this.m_property_manager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.TARGET_PROXY_HOST);//$NON-NLS-1$ //$NON-NLS-2$			
		if(temp_d != null)
		{
			host_name = temp_d;
		}//if.
		
		String port_number = "";//$NON-NLS-1$
		String temp_e = this.m_property_manager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.TARGET_PROXY_PORT);//$NON-NLS-1$ //$NON-NLS-2$									
		if(temp_e != null)
		{
			port_number = temp_e;
		}//if.
																										
		String client_version = WebProxyServer.m_DEFAULT_CLIENT_HTTP_VERSION;
		String temp_f = this.m_property_manager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.CLIENT_HTTP_VERSION);//$NON-NLS-1$ //$NON-NLS-2$
		if(temp_f != null)
		{
			client_version = temp_f;
		}//if.
		
		String server_cipher = this.m_property_manager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.SECURE_CIPHER_SUITE_SERVER);//$NON-NLS-1$ //$NON-NLS-2$
		if(server_cipher != null)
		{
			this.m_server_cipher = server_cipher;
		}//if.
		
		this.m_secure_algorithm2 = WebHelperCertificates.m_DEFAULT_SECURE_ALGORITHM;
		String temp_sec_alg = this.m_property_manager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.SECURE_ALGORITHM_2);//$NON-NLS-1$ //$NON-NLS-2$				
		if(temp_sec_alg != null)
		{
			this.m_secure_algorithm2 = temp_sec_alg;
		}//if.
		
		if(	!host_name.equalsIgnoreCase("")//$NON-NLS-1$
			&&
		  	!port_number.equalsIgnoreCase("")//$NON-NLS-1$
		  )
		{			
			this.m_forward_to_proxy = true;
			this.m_forward_to_host_name = host_name;
			this.m_forward_to_port_number = Integer.parseInt(port_number);
			this.m_client_version = client_version;
		}//if.
		
		if(debug_properties)
		{												
			WebProxyServer.toScreen("KEYSTORE=\""+this.m_key_store_file+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
			WebProxyServer.toScreen("KEYSTORE_PASSWORD=\""+this.m_key_store_pwd+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$			
			WebProxyServer.toScreen("KEYSTORE_TYPE=\""+this.m_key_store_type+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$									
			
			WebProxyServer.toScreen("KEYSTORE_ROOT_ALIAS=\""+this.m_root_alias+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
			
			WebProxyServer.toScreen("TARGET_PROXY_HOST=\""+this.m_forward_to_host_name+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
			WebProxyServer.toScreen("TARGET_PROXY_PORT=\""+this.m_forward_to_port_number+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
			
			WebProxyServer.toScreen("CLIENT_HTTP_VERSION=\""+this.m_client_version+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
			
			WebProxyServer.toScreen("SECURE_CIPHER_SUITE_SERVER=\""+this.m_server_cipher+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
			
			WebProxyServer.toScreen("SECURE_ALGORITHM_2=\""+this.m_secure_algorithm2+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$//$NON-NLS-3$						
		}//if.		
		
	}//function.		
	
	
	/**
	 *	Create the list model that the list is based on.
	 *
	 *	@throws WebCollatorException		Error.
	 */
	private final void createListModel()throws WebCollatorException
	{
		try
		{
			//load the key store.
			KeyStore key_store = this.m_helper.getKeyStore(this.m_key_store_file,
														this.m_key_store_type,
														this.m_key_store_pwd);
			Enumeration enumeration = key_store.aliases();
			
			//load all the alias entries and store in list.
			this.m_list_model = new CertificateListModel();		
			if(enumeration != null)
			{
				while(enumeration.hasMoreElements())
				{					
					String alias = (String)enumeration.nextElement();										
					
					this.m_list_model.addAlias(alias);
				}//while.
			}//if.						
		}		
		catch(KeyStoreException kse)
		{
			throw (new WebCollatorException(kse));
		}//try/catch.
		
	}//function.
	
	
	/**
	 *	The main function.
	 */
	public final static void main(String[] args)
	{		 		
		try
		{
			boolean booly = false;
			
			if(args != null)
			{
				if(args.length == 1)
				{
					booly = new Boolean(args[0]).booleanValue();																				
				}
			}
									
			final CertificateBossFrame frame = new CertificateBossFrame(booly);						
			
			Dimension frame_dime = frame.getSize();
			
			Dimension screen_dime = Toolkit.getDefaultToolkit().getScreenSize();	        			
			
			frame.setLocation((screen_dime.width / 2)-(frame_dime.width / 2),
							  (screen_dime.height / 2)-(frame_dime.height / 2));
			
			//window event handler.
			frame.addWindowListener(new WindowAdapter()
				{
					/**
					 *	@param we		The window event.
					 */
					public final void windowClosing(WindowEvent we)
					{
						try
						{
							//restore the original security providers.
							frame.restoreProviders();														
						}
						catch(Throwable thr)
						{
						}//try/catch.
						
						System.exit(0);
					}//inner function.												
					
					
				}//anonymous inner class.
			);
			
			frame.setVisible(true);
		}
		catch(Throwable thr)
		{
			thr.printStackTrace();						
			
		}//try/catch.
	}//main.
	
	
	/**
	 *	Initialize the listeners.
	 */
	private final void initListeners()
	{								
		//add certificate button handler.
		this.m_add_button.addActionListener(new ActionListener()
			{
				/**
				 *	@param ae		The action event.
				 */
				public final void actionPerformed(ActionEvent ae)
				{
					addCertificateEventHandler();
				}//inner function.
				
				
			}//anonymous inner class.
		);
		
		//delete certificate button handler.
		this.m_delete_button.addActionListener(new ActionListener()
			{
				/**
				 *	@param ae		The action event.
				 */
				public final void actionPerformed(ActionEvent ae)
				{
					deleteCertificateEventHandler();
				}//inner function.
				
				
			}//anonymous inner class.
		);
		
		//generate certificates handler.
		this.m_gen_certs_button.addActionListener(new ActionListener()
			{
				/**
				 *	@param ae		The action event.
				 */
				public final void actionPerformed(ActionEvent ae)
				{
					generateCertificateEventHandler();
				}//inner function.
				
				
			}//anonymous inner class.
		);
		
		//list element handler.
		this.m_list.addMouseListener(new MouseAdapter()
			{
				/**
				 *	@param meve		The mouse event.
				 */
				public final void mouseClicked(MouseEvent meve)
				{
					if(((int)meve.getClickCount()) == ((int)2))
					{
						showCertificateEventHandler();
					}//if.
				}//inner function.
				
				
			}//anonymous inner class.
		);		
		
	}//function.
	
	
	/**
	 *	Handles the show certificate event.
	 */
	private final void showCertificateEventHandler()
	{
		try
		{
			int index = this.m_list.getSelectedIndex();
			if(((int)index) == ((int)-1))
			{
				return;
			}//if.
			
			String alias = (String)this.m_list_model.getElementAt(index);
			
			Certificate cert = this.m_helper.getKeyStore(
														this.m_key_store_file,
														this.m_key_store_type,
														this.m_key_store_pwd).getCertificate(alias);
			
			CertificateViewer cert_viewer = new CertificateViewer(alias, cert);
			cert_viewer.setVisible(true);
		}
		catch(WebCollatorException hce)
		{
			if(this.m_debug_errors)
			{
				hce.printStackTrace();
			}//if.
		}
		catch(KeyStoreException kse)
		{
			if(this.m_debug_errors)
			{
				kse.printStackTrace();
			}//if.
		}//try/catch.
		
	}//function.
	
	
	/**
	 *	Handles the generate certificate button event.
	 */
	private final void generateCertificateEventHandler()
	{		
		String methodDesc = getClass().getSimpleName() + "::generateCertificateEventHandler";
		try
		{
			//do a check for the root keyEntry.
			boolean root_generated = this.m_key_boss.checkForRoot();			
			if(root_generated)
			{
				//a root keyEntry was generated so need to update the view.
				this.m_list_model.addAlias(this.m_root_alias);
				this.m_list.repaint();
			}//if.
						
			//iterate across all the aliases in the key store.
			//create a list of all the trusted certificate entries.
			//check if a 'fake' keyEntry has been created for each of these
			//and generate one if required.
			//export the certificate for each of these.
			ArrayList trust_certs = new ArrayList();
			KeyStore key_store = this.m_helper.getKeyStore(this.m_key_store_file,
														this.m_key_store_type,
														this.m_key_store_pwd);
														
			//get a list of the "trustedCertEntry" aliases.
			Enumeration aliases = key_store.aliases();
			while(aliases.hasMoreElements())
			{
				String alias = (String)aliases.nextElement();
				
				if(key_store.isCertificateEntry(alias))
				{
					if(!trust_certs.contains(alias))
					{
						trust_certs.add(alias);
					}//if.
				}//if.
			}//while.
			
			//append "_fake_" to the aliases in "trust_certs" and
			//search for all "keyEntry" aliases.
			ArrayList gen_fakes = new ArrayList();			
			for(int a=0; a<trust_certs.size(); ++a)
			{
				String alias = (String)trust_certs.get(a);
				String fake_alias = "_fake_" + alias;//$NON-NLS-1$
				
				if(!key_store.containsAlias(fake_alias))
				{					
					if(!gen_fakes.contains(alias))
					{
						gen_fakes.add(alias);
					}//if.
				}
				else
				{
					//make sure it is a "keyEntry".
					if(!key_store.isKeyEntry(fake_alias))
					{
						//a "trustedCertEntry" has been added to the
						//key store with "_fake_" at the start of the alias.
						//this should not be allowed.
						//String err_msg = "Error generating certificate. Trusted certificate entry\n"
						//				+"\""+fake_alias+"\" should not have \"_fake_\" at start of alias.";												
							
						StringBuffer err_msg = new StringBuffer();
						err_msg.append(m_s1);
						err_msg.append("\n \"");//$NON-NLS-1$
						err_msg.append(fake_alias);
						err_msg.append("\" ");//$NON-NLS-1$
						err_msg.append(m_s2);												
						throw (new WebCollatorException(err_msg.toString()));
					}//if.
				}//if/else.
			}//for.
			
			//generate required 'fake' "keyEntry" entries in key store.
			for(int a=0; a<gen_fakes.size(); ++a)
			{
				String alias = (String)gen_fakes.get(a);
				String fake_alias = "_fake_"+alias;//$NON-NLS-1$
				
				X509Certificate cert = (X509Certificate)key_store.getCertificate(alias);
											
				this.m_helper.generateFakeKeyEntry(methodDesc,
												logger,
												cert,
												this.m_key_store_file,
												this.m_key_store_type,
												this.m_key_store_pwd,
												null);
												
				this.m_list_model.addAlias(fake_alias);
				this.m_list.repaint();
			}//for.
			
			//AA .cer is used to generate certificate - should already be done above
			/*
			//export the public certificates for each 'fake' "keyEntry".
			for(int a=0; (((int)a)<((int)trust_certs.size())); ++a)
			{
				String alias = (String)trust_certs.get(a);
				String fake_alias = "_fake_"+alias;//$NON-NLS-1$	
				
				this.m_helper.exportCertificate(methodDesc,
												logger,
												fake_alias,
												this.m_key_store_file,
												this.m_key_store_type,
												this.m_key_store_pwd);
			}//for.
			*/
		}
		catch(WebCollatorException hce)
		{	
			displayErrorMessage(hce.getMessage());
							
			if(this.m_debug_errors)
			{
				hce.printStackTrace();
			}//if.
		}
		catch(KeyStoreException kse)
		{
			displayErrorMessage(kse.getMessage());
			
			if(this.m_debug_errors)
			{
				kse.printStackTrace();
			}//if.
		}
		catch(Throwable thr)
		{
			displayErrorMessage(thr.getClass().getName()+"\n:"+thr.getMessage());//$NON-NLS-1$
			
			if(this.m_debug_errors)
			{
				thr.printStackTrace();
			}//if.
			
		}//try/catch.
		
	}//function.
	
	
	/**
	 *	Display an error message.
	 *
	 *	@param err_msg		The error message to display.
	 */
	private final void displayErrorMessage(String err_msg)
	{
		try
		{
			JOptionPane.showMessageDialog(this.m_parent,
										  err_msg,										  
										  m_s3,
										  JOptionPane.ERROR_MESSAGE);
		}
		catch(Throwable thr)
		{
		}//try/catch.
		
	}//function.
	
	
	/**
	 *	Handles the delete certificate button event.	 	 
	 */
	private final void deleteCertificateEventHandler()
	{	
		try
		{	
			//check that there are certificates to delete.
			Object[] choices = this.m_list_model.getAliasArray();		
			if(((int)choices.length) == ((int)0))
			{
				//zero certificates in key store. just return.
				JOptionPane.showMessageDialog(this.m_parent,
											  m_s4,											  
											  m_s7,											  
											  JOptionPane.INFORMATION_MESSAGE);
				return;
			}//if.
			
			//this list will store all the aliases to be deleted.
			ArrayList delete_aliases = new ArrayList();
			
			//if nothing is selected in the list then prompt the user
			//to select at least 1.
			int current_selection = this.m_list.getSelectedIndex();
			int confirm_opt = -1;
			if(((int)current_selection) == ((int)-1))
			{
				//nothing is selected in the list so set to first element.
				current_selection = 0;
				
				Object alias_obj = JOptionPane.showInputDialog(
												this.m_parent,												
												m_s6,												
												m_s7,
												JOptionPane.PLAIN_MESSAGE, 
												null,
												choices, 
												choices[current_selection]);
				if(alias_obj == null)
				{
					return;
				}//if.
				
				confirm_opt = JOptionPane.YES_OPTION;
				
				delete_aliases.add((String)alias_obj);								
			}
			else
			{
				//1 or more elements are selected in the list.
				int[] selections = this.m_list.getSelectedIndices();								
				
				confirm_opt = JOptionPane.showConfirmDialog(this.m_parent,											  
											  (new StringBuffer().append(m_s8).append(" ").append(selections.length).append(" ").append(m_s9).toString()),//$NON-NLS-1$ //$NON-NLS-2$											  
											  m_s10,
											  JOptionPane.YES_NO_OPTION,
											  JOptionPane.WARNING_MESSAGE);
											  
				if(((int)confirm_opt) == ((int)JOptionPane.YES_OPTION))
				{
					for(int a=0; (((int)a)<((int)selections.length)); ++a)
					{
						delete_aliases.add(choices[selections[a]]);
					}//for.
				}//if.
																
			}//if/else.
									
			//delete all the selected aliases.
			for(int a=0; (((int)a)<((int)delete_aliases.size())); ++a)
			{													
				String alias = (String)delete_aliases.get(a);
			
				//delete the entry.						
				this.m_helper.deleteKeyStoreEntry( alias,
												this.m_key_store_file,
												this.m_key_store_type,
												this.m_key_store_pwd);
										
				//delete from alias list and update the view.
				this.m_list_model.deleteAlias(alias);
			}//for.
			
			if(((int)confirm_opt) == ((int)JOptionPane.YES_OPTION))
			{
				this.m_list.repaint();						
			}//if.
		}
		catch(WebCollatorException hce)
		{
			displayErrorMessage(hce.getMessage());
			
			if(this.m_debug_errors)
			{
				hce.printStackTrace();
			}//if.
		}
		catch(Throwable thr)
		{
			displayErrorMessage(thr.getClass().getName()+"\n:"+thr.getMessage());//$NON-NLS-1$
			
			if(this.m_debug_errors)
			{
				thr.printStackTrace();
			}//if.
			
		}//try/catch.
						
	}//function.
	
						
	/**
	 *	Handles the add certificate button event.	 	 
	 */
	private final void addCertificateEventHandler()
	{
		try
		{
			Object[] choices = {"URL (via HTTPS)",//$NON-NLS-1$
								"File System",//$NON-NLS-1$
								"Key Store"};//$NON-NLS-1$
									
			Object selection = JOptionPane.showInputDialog(
											this.m_parent,
											m_s11,											
											m_s12,											
											JOptionPane.PLAIN_MESSAGE, 
											null,
											choices, 
											choices[0]);
			if(selection == null)
			{
				return;
			}//if.
			
			if(((String)selection).equalsIgnoreCase((String)choices[0]))
			{	
				addCertificateFromURL();				
			}
			else if(((String)selection).equals((String)choices[1]))
			{
				addCertificateFromFile();				
			}
			else if(((String)selection).equals((String)choices[2]))
			{
				addCertificateFromKeyStore();
			}//if/else.												
		}
		catch(WebCollatorException hce)
		{						
			displayErrorMessage(hce.getMessage());
							
			if(this.m_debug_errors)
			{
				hce.printStackTrace();
			}//if.
		}
		catch(Throwable thr)
		{
			displayErrorMessage(thr.getClass().getName()+"\n:"+thr.getMessage());//$NON-NLS-1$
			
			if(this.m_debug_errors)
			{
				thr.printStackTrace();
			}//if.
			
		}//try/catch.
	
	}//function.
	
	
	/**
	 *	Adds a certificate stored in a key store file.
	 *
	 *	@throws WebCollatorException		Error.
	 */
	private final void addCertificateFromKeyStore()throws WebCollatorException
	{
		try
		{
			//get the key store file.
			String path = Utilities.stdPath("applications\\" + WebHelperCertificates.CONNECTOR_NAME);
			File file = new File(path);
			
			JFileChooser file_chooser = new JFileChooser(file);
			file_chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
			file_chooser.setFileFilter(new javax.swing.filechooser.FileFilter()
				{
					/**
					 *	@param file		Accept this file type.
					 *	@return rtn 	Yes or no.
					 */
					public final boolean accept(File file)
					{
						boolean rtn = false;
						
						try
						{
							if(file.isDirectory())
							{
								rtn = true;
								return (rtn);
							}//if.
							
							String file_name = file.getName();
							file_name = file_name.toLowerCase();
							
							if(file_name.endsWith(".jks")//$NON-NLS-1$
								||
							   file_name.endsWith(".p12"))//$NON-NLS-1$
							{
								rtn = true;
								return (rtn);
							}//if.
						}
						catch(Throwable thr)
						{
							displayErrorMessage(thr.getMessage());
							
							if(m_debug_errors)
							{	
								thr.printStackTrace();
							}//if.
						}//try/catch.
						
						rtn = false;
						return (rtn);
						
					}//inner function.
					
					
					/**
					 *	@return rtn		A description of this filter.
					 */
					public final String getDescription()
					{
						String rtn = m_s13;
						
						return (rtn);
						
					}//inner function.
					
					
				}//anonymous inner class.
			);
			
			int rtn_val = file_chooser.showOpenDialog((Component)this.m_parent);			
			if(((int)rtn_val) == ((int)JFileChooser.APPROVE_OPTION))						
			{
				File key_store_file = file_chooser.getSelectedFile();
				
				if(key_store_file == null)
				{
					return;
				}//if.								
				
				//get the type of the key store.
				Object[] choices = {"JKS",//$NON-NLS-1$ 
									"PKCS12"};//$NON-NLS-1$
				
				String file_name = key_store_file.getName();
				file_name = file_name.toLowerCase();
				
				int init_val = 0;
				
				if(file_name.endsWith(".p12"))//$NON-NLS-1$
				{
					init_val = 1;
				}
				else
				{
					init_val = 0;
				}//if/else.								
										
				Object selection = JOptionPane.showInputDialog(
												this.m_parent,												
												m_s14,												
												m_s12,
												JOptionPane.PLAIN_MESSAGE,
												null,
												choices, 
												choices[init_val]);
				if(selection == null)
				{
					return;
				}//if.
				
				String the_type = (String)selection;
				
				//get the password for the key store.
				JPasswordField passy = new JPasswordField();
				JLabel labely = new JLabel(m_s15);				
				JPanel panely = new JPanel();
				panely.setLayout(new GridLayout(2,1));
				panely.add(labely);
				panely.add(passy);		
				JOptionPane paney = new JOptionPane(panely,
													JOptionPane.PLAIN_MESSAGE,
													JOptionPane.OK_CANCEL_OPTION);				
				JDialog dialogy = paney.createDialog(this.m_parent, m_s12);
				dialogy.show();

				Object valy = paney.getValue();
				if(valy == null)
				{					
					return;
				}
				else
				{
					if(valy instanceof Integer)
					{
						int int_val = ((Integer)valy).intValue();
						
						if(((int)int_val) == ((int)JOptionPane.CANCEL_OPTION))
						{							
							return;
						}//if.
					}//if.
				}//if.
				
				char[] pswd_chars = passy.getPassword();				
				if(pswd_chars == null)
				{
					return;
				}//if.								
							
				String the_pswd = new String(pswd_chars);							
												
				//open the named key store.
				KeyStore key_store = this.m_helper.getKeyStore(key_store_file,
															the_type,
															the_pswd);
				
				//place all the aliases in a list.
				Enumeration enumeration = key_store.aliases();
				ArrayList alias_list = new ArrayList();
				if(enumeration != null)
				{
					while(enumeration.hasMoreElements())
					{
						String temp_alias = (String)enumeration.nextElement();
						alias_list.add(temp_alias);
					}//while.
				}//if.
				
				if(((int)alias_list.size()) == ((int)0))
				{
					//no entries in the key store.
					JOptionPane.showMessageDialog(this.m_parent,													  												  
												  m_s16,
												  m_s12,												  
												  JOptionPane.ERROR_MESSAGE);
					
					return;
				}//if.
				
				//select which alias to add to key store.
				Object[] alias_names = new Object[alias_list.size()];
				for(int a=0; (((int)a)<((int)alias_list.size())); ++a)
				{
					alias_names[a] = alias_list.get(a);
				}//for.
				
				Object add_obj = JOptionPane.showInputDialog(
											this.m_parent,
                                   			m_s6,                                   			
                                   			m_s12,                                   			
                                   			JOptionPane.PLAIN_MESSAGE,
                                   			null,
                                   			alias_names,
                                   			alias_names[0]);
				if(add_obj == null)
				{
					return;
				}//if.
				
				//get the certificate.
				Certificate cert = key_store.getCertificate((String)add_obj);
				if(cert == null)
				{					
					String err_msg = m_s17;
					throw (new WebCollatorException(err_msg));
				}//if.
				
				//store the certificate.
				storeCertificate(cert);
				
			}//if.						
		}
		catch(KeyStoreException kse)
		{
			throw (new WebCollatorException(kse));
		}//try/catch.
		
	}//function.
	
	
	/**
	 *	Adds a certificate stored in a file.
	 *
	 *	@throws WebCollatorException		Error.
	 */
	private final void addCertificateFromURL()throws WebCollatorException
	{
		//get the host/port name.
		String hosty = JOptionPane.showInputDialog(this.m_parent,
												  m_s18,												  
												  m_s12,												  
										  		  JOptionPane.PLAIN_MESSAGE);
		if(hosty == null)
		{
			return;
		}//if.
		
		if(hosty.equalsIgnoreCase(""))//$NON-NLS-1$
		{
			return;
		}//if.
		
		try
		{
			if(hosty.startsWith("http://"))//$NON-NLS-1$
			{
				//drop the first bit.
				hosty = hosty.substring((hosty.indexOf("http://")+("http://".length())),//$NON-NLS-1$ //$NON-NLS-2$
										hosty.length());
			}//if.
			
			if(hosty.startsWith("https://"))//$NON-NLS-1$
			{
				//drop the first bit.
				hosty = hosty.substring((hosty.indexOf("https://")+("https://".length())),//$NON-NLS-1$ //$NON-NLS-2$
										hosty.length());
			}//if.
			
			if(((int)hosty.indexOf(":")) == ((int)-1))//$NON-NLS-1$
			{
				//append the default ":443" to hosty.
				hosty += ":443";//$NON-NLS-1$
			}//if.		
						
			URL url = new URL(("http://"+hosty));//$NON-NLS-1$			
			String host = url.getHost();
			int port = url.getPort();
			
			TempTrustManager temp_trust = new TempTrustManager(null);
			
			SSLSocket ssl_socket = openSecureConnection(host, port, temp_trust);																														
			
			Certificate server_cert = temp_trust.getServerCertificate();
				
			ssl_socket.close();
			
			if(server_cert == null)
			{				
				String err_msg = m_s19;
				throw (new WebCollatorException(err_msg));
			}//if.						
			
			//get the alias to store the certificate in the keystore.
			storeCertificate(server_cert);
		}				
		catch(MalformedURLException murle)
		{
			throw (new WebCollatorException(murle));
		}
		catch(IOException ioe)
		{
			throw (new WebCollatorException(ioe));
		}//try/catch.
		
	}//function.
	
	
	/**
	 *	Open secure connection.
	 *
	 *	@param host							The host.
	 *	@param port							The port.
	 *	@param temp_trust					The trust manager.
	 *	@throws WebCollatorException		Error.
	 */
	private final SSLSocket openSecureConnection(String host, 
												 int port, 
												 X509TrustManager temp_trust)
													throws WebCollatorException
	{
		String methodDesc = getClass().getSimpleName() + ".openSecureConnection";
		
		SSLSocket ssl_socket = null;
		
		try
		{							
			SSLContext ssl_context = null;
			
			try
			{ 						   								
				ssl_context = SSLContext.getInstance(this.m_secure_algorithm2);
				
				if(this.m_debug)
				{				
					WebProxyServer.toScreen((new StringBuffer().append(m_s20).append(" \"").append(m_secure_algorithm2).append("\"\n").toString()));//$NON-NLS-1$ //$NON-NLS-2$																					  
				}//if.
			}
			catch(NoSuchAlgorithmException nsae)
			{
				//try to use one of the default algorithms.
				String[] algs = new String[]{"TLS", "TLSv1", "SSL", "SSLv3"};//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$
				
				for(int a=0; ((int)a) < ((int)algs.length); ++a)
				{
					try
					{
						ssl_context = SSLContext.getInstance(algs[a]);	
						
						if(this.m_debug)
						{
							WebProxyServer.toScreen(new StringBuffer().append(m_s20).append(" \"").append(algs[a]).append("\"\n").toString());//$NON-NLS-1$ //$NON-NLS-2$							
						}//if.
						
						//it worked. just break.
						break;
					}
					catch(NoSuchAlgorithmException nsae2)
					{
						if( ((int)a+1) == ((int)algs.length) )
						{
							//if this point is reached then the named secure algorithm and
							//the deafult ones have not worked.							
							String err_msg = m_s21;
							throw (new WebCollatorException(err_msg));
						}//if.
						
					}//try/catch.										
														
				}//for.
				
			}//try/catch.
			
			X509TrustManager[] trust_managers
						= new X509TrustManager[] {temp_trust}; 
			
			ssl_context.init(null, trust_managers, (new SecureRandom()));			 			
			
			SSLSocketFactory ssl_socket_factory = ssl_context.getSocketFactory();
							
			if(this.m_forward_to_proxy)
			{
				//need to go via the named HTTP proxy.
								
				//create a ssl tunnel.
				
				//open a socket to the forward to proxy.
				Socket to_proxy_socket = new Socket(this.m_forward_to_host_name,
													this.m_forward_to_port_number);
				
				to_proxy_socket.setSoTimeout(0);
													
				//send a request for a ssl tunnel.
				String ssl_tunnel_request = "CONNECT "+host+":"+port+" HTTP/"+this.m_client_version+"\r\n"//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$
										  + "Proxy-Connection: Keep-Alive\r\n"//$NON-NLS-1$
								  		  + "Connection: Keep-Alive\r\n"//$NON-NLS-1$
										  + "\r\n";//$NON-NLS-1$				
										  
				WebHelperIO.writeStringToSocket(logger, methodDesc, to_proxy_socket, ssl_tunnel_request, "RealProxy (" + WebHelperIO.describeSocketConnection(to_proxy_socket) + ")");
				
				//check the response from the forward to proxy.
				StringBuffer response = new StringBuffer("");//$NON-NLS-1$
				InputStream in_stream = to_proxy_socket.getInputStream();
	
				int read_byte = -1;
				for(;;)
				{
					try
					{
						Thread.sleep(1);
					}
					catch(InterruptedException ie)
					{
						if(this.m_debug_errors)
						{
							ie.printStackTrace();
						}//if.
					}//try/catch.
					
					//read a byte from the response input stream.
					response.append((char)in_stream.read());					
					
					//once the blank line is read there shouldn't be anymore bytes to read.
					if( (response.toString().endsWith("\r\n\r\n"))//$NON-NLS-1$
						||
						(response.toString().endsWith("\n\n"))//$NON-NLS-1$
						||
						(response.toString().endsWith("\r\n\n"))//$NON-NLS-1$
						||
						(response.toString().endsWith("\n\r\n")))//$NON-NLS-1$
					{
						//blank line read.						
						
						//if there are bytes on the respone input stream still,
						//read them.
						int ava = in_stream.available();
						for(int a=0; (((int)a)<((int)ava)); ++a)
						{
							response.append((char)in_stream.read());
						}//for.
						
						//just break.
						break;
					}//if.
				}//for.
				
				String resp = response.toString();
				
				if(resp.length() == 0)
				{					
					String err_msg = m_s22;
					throw (new WebCollatorException(err_msg));
				}//if.
				
				String temp_resp = resp.toLowerCase();
				
				//check for the "200" status code.
				int a = temp_resp.indexOf(' ')+1;
				while( ((char)temp_resp.charAt(a)) == ((char)' ') )
				{
					++a;
				}//while.
				String p2str = temp_resp.substring(a, temp_resp.length());
				String status = p2str.substring(0, p2str.indexOf(' '));
				
				if(status.equalsIgnoreCase("407"))//$NON-NLS-1$
				{
					//the HTTP proxy requires authentication.
					//since this is a stand-alone application there
					//is no "client" to ask for credentials.
					//this is handled during a runtime capture anyway.
					//just throw an exception.
					
					if(this.m_debug_errors)
					{
						WebProxyServer.toScreen("\n\n["//$NON-NLS-1$
											+ssl_tunnel_request
											+"]\n["//$NON-NLS-1$
											+response.toString()
											+"]\n\n");//$NON-NLS-1$
					}//if.
					
					String err_msg = (new StringBuffer()).append(m_s23).append(" \n\"").append(m_forward_to_host_name).append(":").append(m_forward_to_port_number).append("\".").append(m_s24).toString();//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$										
					throw (new WebCollatorException(err_msg));
				}//if.
				
				if(!status.equalsIgnoreCase("200"))//$NON-NLS-1$
				{
					//ssl tunnel request was refused by the proxy.					
					
					if(this.m_debug_errors)
					{
						WebProxyServer.toScreen("\n\n["//$NON-NLS-1$
											+ssl_tunnel_request
											+"]\n["//$NON-NLS-1$
											+response.toString()
											+"]\n\n");//$NON-NLS-1$
					}//if.
					
					String err_msg = (new StringBuffer()).append(m_s23).append(" \n\"").append(m_forward_to_host_name).append(":").append(m_forward_to_port_number).append("\".").toString();//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$										
					throw (new WebCollatorException(err_msg));
				}//if/else.
												
				//overlay the tunnel socket with SSL.								
				ssl_socket = (SSLSocket)ssl_socket_factory.createSocket(
												to_proxy_socket, 
												host, 
												port, 
												true);												
			}
			else
			{
				//go direct to the HTTP server.
				
				//this will allow a connection to be made to any secure server
				//to download it's certificate.
							 			 				
				//get the server's certificate chain.			               
				ssl_socket = (SSLSocket)ssl_socket_factory.createSocket(host,port);
			}//if/else.
			
			if(!this.m_server_cipher.equalsIgnoreCase(""))//$NON-NLS-1$
			{
				//try to set the cipher suite used communicating with the server.
				try
				{
					ssl_socket.setEnabledCipherSuites(new String[]{this.m_server_cipher});
				}
				catch(IllegalArgumentException iae)
				{
					if(this.m_debug_errors)
					{
						WebProxyServer.toScreen(new StringBuffer().append("\n**************************************\n").append(m_s26).append(" \"").append(m_server_cipher).append("\".\n**************************************\n\n").toString());//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
					}//if.
				}//try/catch.
			}//if.
			
			ssl_socket.setSoTimeout(0);
			ssl_socket.startHandshake();
		}
		catch(KeyManagementException kme)
		{
			throw (new WebCollatorException(kme));
		}
		catch(UnknownHostException uhe)
		{
			throw (new WebCollatorException(uhe));
		}
		catch(SocketException se)
		{
			throw (new WebCollatorException(se));
		}
		catch(IOException ioe)
		{
			throw (new WebCollatorException(ioe));
		}//try/catch.
		
		return (ssl_socket);
			
	}//function.
	
	
	/**
	 *	Adds a certificate stored in a file.
	 *
	 *	@throws WebCollatorException		Error.
	 */
	private final void addCertificateFromFile()throws WebCollatorException
	{
		//add certificate from file.
		try
		{										
			//get the path to the certificate.
			String path = Utilities.stdPath(
								"applications\\" + WebHelperCertificates.CONNECTOR_NAME + "\\certificates");//$NON-NLS-1$
			File file = new File(path);
			
			JFileChooser file_chooser = new JFileChooser(file);
			file_chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
			file_chooser.setFileFilter(new javax.swing.filechooser.FileFilter()
				{
					/**
					 *	@param file		Accept this file type.
					 *	@return rtn 	Yes or no.
					 */
					public final boolean accept(File file)
					{
						boolean rtn = false;
						
						try
						{
							if(file.isDirectory())
							{
								rtn = true;
								return (rtn);
							}//if.
							
							String file_name = file.getName();
							file_name = file_name.toLowerCase();
							
							if(file_name.endsWith(".cer"))//$NON-NLS-1$
							{
								rtn = true;
								return (rtn);
							}//if.
						}
						catch(Throwable thr)
						{
							displayErrorMessage(thr.getMessage());
							
							if(m_debug_errors)
							{	
								thr.printStackTrace();
							}//if.
						}//try/catch.
						
						rtn = false;
						return (rtn);
						
					}//inner function.
					
					
					/**
					 *	@return rtn		A description of this filter.
					 */
					public final String getDescription()
					{
						String rtn = m_s27;
						
						return (rtn);
						
					}//inner function.
					
					
				}//anonymous inner class.
			);
			
			int rtn_val = file_chooser.showOpenDialog((Component)this.m_parent);			
			if(((int)rtn_val) == ((int)JFileChooser.APPROVE_OPTION))						
			{
				File cert_file = file_chooser.getSelectedFile();
				
				if(cert_file == null)
				{
					return;
				}//if.
				
				//open a stream to the file and load in the certificate.
				FileInputStream in_stream = new FileInputStream(cert_file);
				CertificateFactory cert_fact = CertificateFactory.getInstance("X.509");//$NON-NLS-1$
				Certificate store_cert = cert_fact.generateCertificate(in_stream);												 				
				
				//get the alias to store the certificate in the keystore.
				storeCertificate(store_cert);
			}//if.
		}		
		catch(CertificateException ce)
		{
			throw (new WebCollatorException(ce));
		}						
		catch(FileNotFoundException fnfe)
		{
			throw (new WebCollatorException(fnfe));
		}
		catch(IOException ioe)
		{
			throw (new WebCollatorException(ioe));
		}//try/catch.
						
	}//try/catch.		
	
	
	/**
	 *	Stores the supplied certificate in the key store under an alias
	 *	selected by the user.
	 *
	 *	@throws WebCollatorException		Error.
	 */
	private final void storeCertificate(Certificate cert)throws WebCollatorException
	{				
		String methodDesc = getClass().getSimpleName() + "::storeCertificate";
		
		String alias = "";//$NON-NLS-1$
		boolean is_alias_unique = false;
		do
		{
			String default_cert_name = this.m_helper.getSubjectCN((X509Certificate)cert);							
			
			JOptionPane opty = new JOptionPane(										
										m_s28,
										JOptionPane.PLAIN_MESSAGE,
										JOptionPane.OK_CANCEL_OPTION);
			opty.setWantsInput(true);
			opty.setInitialSelectionValue(default_cert_name);			
			JDialog dialogy = opty.createDialog(this.m_parent, m_s12);
			dialogy.setModal(true);
			dialogy.show();								
							
			Object alias_obj = opty.getInputValue();																				
			if(alias_obj == null)
			{										
				return;
			}//if.
			
			Object inty_obj = opty.getValue();				
			if(inty_obj == null)
			{
				return;
			}//if.
			
			Integer inty = (Integer)inty_obj;								
			if(((int)inty.intValue()) == ((int)JOptionPane.CANCEL_OPTION))
			{									
				return;
			}//if.
			
			alias = (String)alias_obj;																
			alias = alias.toLowerCase();			
			
			is_alias_unique = this.m_list_model.isUniqueAlias(alias);			
			if(!is_alias_unique)
			{
				//alias is not unique.
				JOptionPane.showMessageDialog(this.m_parent,													  
											  m_s29,
											  m_s30,
											  JOptionPane.ERROR_MESSAGE);
			}//if.
			
			if(alias.startsWith("_fake_"))//$NON-NLS-1$
			{
				is_alias_unique = false;
				
				JOptionPane.showMessageDialog(this.m_parent,													  
											  m_s31,
											  m_s30,
											  JOptionPane.ERROR_MESSAGE);
			}//if.
		}
		while(!is_alias_unique);//do/while.
		
		//store the certificate in the keystore.									
		this.m_helper.addKeyStoreEntry(methodDesc, logger, cert, alias, this.m_key_store_file, this.m_key_store_type, this.m_key_store_pwd);
								
		//add to alias list and update the view.
		this.m_list_model.addAlias(alias);
		this.m_list.repaint();								
				
	}//function.
	
	
	/**
	 *	Sets the look and feel.
	 */
	private final void setLookAndFeel()
	{
		//set the look and feel.
		try
		{
			String look = UIManager.getSystemLookAndFeelClassName();
			UIManager.setLookAndFeel(look);
		}
		catch(UnsupportedLookAndFeelException ulafe)
		{
			displayErrorMessage(ulafe.getMessage());
			
			if(this.m_debug_errors)
			{
				ulafe.printStackTrace();
			}//if.
		}
		catch(IllegalAccessException iae)
		{
			displayErrorMessage(iae.getMessage());
			
			if(this.m_debug_errors)
			{
				iae.printStackTrace();
			}//if.
		}
		catch(InstantiationException ie)
		{
			displayErrorMessage(ie.getMessage());
			
			if(this.m_debug_errors)			
			{
				ie.printStackTrace();
			}//if.
		}
		catch(ClassNotFoundException cnfe)
		{
			displayErrorMessage(cnfe.getMessage());
			
			if(this.m_debug_errors)
			{
				cnfe.printStackTrace();
			}//if.
		}//try/catch.
		
	}//function.
	
	
	/**
	 *	Returns the short file name from a long file name.
	 *
	 *	@param file		The long file name.
	 *	@return	rtn		The short file name.
	 */
	private final String getShortFileName(String file)
	{
		String rtn = "";//$NON-NLS-1$
		
		try
		{
			char temp_char = '0';
			
			int a = file.length();
			if(((int)a) == ((int)0))
			{
				rtn = "";//$NON-NLS-1$
				return (rtn);
			}//if.						
			
			do	
			{				
				--a;				
				if((((int)a) == ((int)-1)))
				{
					break;
				}//if.								
				
				temp_char = file.charAt(a);
				
				if(((char)'\\') != ((char)temp_char) 
				&& (((char)'/') != ((char)temp_char)))
				{								
					rtn = "" + temp_char + rtn;//$NON-NLS-1$												
				}//if.
			}
			while( ((char)'\\') != ((char)temp_char) 
				&& (((char)'/') != ((char)temp_char)));//do/while. 
			
			return (rtn);
		}
		catch(IndexOutOfBoundsException ioobe)
		{
			displayErrorMessage(ioobe.getMessage());
			
			if(this.m_debug_errors)
			{
				ioobe.printStackTrace();
			}//if.
		}//try/catch.		
		
		rtn = "";//$NON-NLS-1$
		return (rtn);
		
	}//function.
	
	
	/**
	 *	Initialize the frame.
	 */
	private final void initFrame()
	{	
		this.m_parent = (Component)this;
		
		String short_name = getShortFileName(this.m_key_store_file);
		setTitle("CertificateBoss: "+short_name);//$NON-NLS-1$
				
		this.m_scapa_image = (new ScapaImageIcon(Utilities.stdPath("icons\\full\\scapa\\logo_16.gif")).getImage());//$NON-NLS-1$
		setIconImage(this.m_scapa_image);
		
		JPanel main_panel = new JPanel();		
		this.m_add_button = new JButton(m_s32);		
		this.m_add_button.setToolTipText(m_s33);		
		this.m_delete_button = new JButton(m_s34);		
		this.m_delete_button.setToolTipText(m_s35);		
		this.m_gen_certs_button = new JButton(m_s36);		
		this.m_gen_certs_button.setToolTipText(m_s37);
		this.m_list = new JList(this.m_list_model);
		this.m_list.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
		
		this.m_cert_image = 			
			(new ScapaImageIcon(
				Utilities.stdPath(
					"applications\\" + WebHelperCertificates.CONNECTOR_NAME + "\\certificate.gif")).getImage());//$NON-NLS-1$
		this.m_cert_icon = new ImageIcon(this.m_cert_image);
		
		this.m_inv_cert_image = 			
			(new ScapaImageIcon(
				Utilities.stdPath(
					"applications\\" + WebHelperCertificates.CONNECTOR_NAME + "\\invalid_certificate.gif")).getImage());//$NON-NLS-1$
		this.m_inv_cert_icon = new ImageIcon(this.m_inv_cert_image);
		
		this.m_key_image = 			
			(new ScapaImageIcon(
				Utilities.stdPath(
					"applications\\" + WebHelperCertificates.CONNECTOR_NAME + "\\key.gif")).getImage());//$NON-NLS-1$
		this.m_key_icon = new ImageIcon(this.m_key_image);
		
		this.m_inv_key_image = 			
			(new ScapaImageIcon(
				Utilities.stdPath(
					"applications\\" + WebHelperCertificates.CONNECTOR_NAME + "\\invalid_key.gif")).getImage());//$NON-NLS-1$
		this.m_inv_key_icon = new ImageIcon(this.m_inv_key_image);
		
		this.m_list.setCellRenderer(new CertificateListCellRenderer());
		
		this.m_scroll = new JScrollPane(this.m_list);
		
		setSize(new Dimension(350,350));
		
		setResizable(false);
				
		setContentPane(main_panel);
		
		GridBagLayout grid_bag = new GridBagLayout();		
		
		main_panel.setLayout(grid_bag);
		
		this.m_scroll.setPreferredSize(new Dimension(100, 250));
		GridBagConstraints con1 = new GridBagConstraints();		
		con1.fill = GridBagConstraints.HORIZONTAL;
		con1.weightx = 1.0;				
		con1.gridwidth = GridBagConstraints.REMAINDER;
		grid_bag.setConstraints(this.m_scroll, con1);
		main_panel.add(this.m_scroll);												
		
		this.m_add_button.setPreferredSize(new Dimension(85, 30));
		this.m_delete_button.setPreferredSize(new Dimension(85, 30));				
		this.m_gen_certs_button.setPreferredSize(new Dimension(85, 30));
		
		GridBagConstraints con2 = new GridBagConstraints();
		con2.fill = GridBagConstraints.NONE;
		con2.weightx = 1.0;
		con2.weighty = 1.0;
		grid_bag.setConstraints(this.m_add_button, con2);
		grid_bag.setConstraints(this.m_delete_button, con2);
		grid_bag.setConstraints(this.m_gen_certs_button, con2);
		main_panel.add(this.m_add_button);		
		main_panel.add(this.m_delete_button);
		main_panel.add(this.m_gen_certs_button);
		
	}//function.
	
	
	/**
	 *	List cell renderer for the list of certificates.
	 */
	private final class CertificateListCellRenderer
											implements ListCellRenderer
	{
						
		
		/**
		 *	Constructor.
		 */
		public CertificateListCellRenderer()
		{
		}//constructor.
		
		
		/**
		 *	Returns the component for the specified arguments.
		 *
		 *	@param list				The JList object.
		 *	@param value			The value of the element in the list.
		 *	@param index			The index of the element in the list.
		 *	@param is_selected		Is the component selected.
		 *	@param cell_has_focus	Does the cell have focus.
		 *	@return rtn				The JLabel object.
		 */
		public final Component getListCellRendererComponent(JList list,
													  		Object value,
													  		int index,
													  		boolean is_selected,
													  		boolean cell_has_focus)
		{
			JLabel rtn = new JLabel("");//$NON-NLS-1$
			
			try
			{	
				//create the label for this list entry.																																		
				rtn = new JLabel((String)value,
								 m_cert_icon,
								 SwingConstants.LEFT);										 
				rtn.setOpaque(true);
				rtn.setBackground(is_selected ? Color.lightGray : Color.white);
         		rtn.setForeground(Color.black);											
				if(is_selected)
				{
					rtn.setBorder(BorderFactory.createLineBorder(Color.black, 1));
				}//if.
				
				
				String alias = (String)value;								
				
				KeyStore key_store = m_helper.getKeyStore(m_key_store_file,
															m_key_store_type,
															m_key_store_pwd);
				
				boolean is_key_entry = key_store.isKeyEntry(alias);				
				
				if(is_key_entry)
				{
					//key entry. change the icon,
					rtn.setText(alias+" (keyEntry)");//$NON-NLS-1$
					rtn.setIcon(m_key_icon);
				}
				else
				{
					rtn.setText(alias+" (trustedCertEntry)");//$NON-NLS-1$
				}//if/else.
				
				X509Certificate cert = 
						(X509Certificate)
									key_store.getCertificate(alias);																
				
				//check if the certificate is valid.					
				try
				{
					cert.checkValidity(new Date());
				}																									
				catch(CertificateNotYetValidException cnyve)
				{
					//not valid. change the icon.
					if(is_key_entry)
					{
						rtn.setIcon(m_inv_key_icon);
					}
					else
					{
						rtn.setIcon(m_inv_cert_icon);
					}//if/else.
				}
				catch(CertificateExpiredException cee)
				{
					//not valid. change the icon.
					if(is_key_entry)
					{
						rtn.setIcon(m_inv_key_icon);
					}
					else
					{
						rtn.setIcon(m_inv_cert_icon);
					}//if/else.
				}//try/catch.						
			}
			catch(WebCollatorException hce)
			{
				displayErrorMessage(hce.getMessage());
				
				if(m_debug_errors)
				{
					hce.printStackTrace();
				}//if.
			}
			catch(KeyStoreException kse)
			{
				displayErrorMessage(kse.getMessage());
				
				if(m_debug_errors)
				{
					kse.printStackTrace();
				}//if.
			}//try/catch.					
			
			return (rtn);
			
		}//inner function.
				
		
	}//inner class.
	
	
	/**
	 *	Used to make the list of aliases in the key store dynamic.	 
	 */
	private final class CertificateListModel
										extends DefaultListModel
	{
		private ArrayList m_alias_list = null;
		
		
		/**
		 *	Constructor.
		 */
		public CertificateListModel()
		{
			this.m_alias_list = new ArrayList();
			
		}//constructor.
		
		
		/**
		 *	Determines if the supplied alias is unique.
		 *		 
		 *	@param alias	The alias to check.
		 *	@return rtn		Unique or not.
		 *	@throws WebCollatorException	Error.
		 */
		public final boolean isUniqueAlias(String alias)throws WebCollatorException
		{
			if(alias == null)
			{				
				String err_msg = m_s38;
				throw (new WebCollatorException(err_msg));
			}//if.
			
			boolean rtn = true;						
			
			for(int a=0; (((int)a)<((int)this.m_alias_list.size())); ++a)
			{
				String temp_str = (String)this.m_alias_list.get(a);
				if(temp_str.equalsIgnoreCase(alias))
				{
					rtn = false;
					return (rtn);
				}//if.
			}//for.
			
			rtn = true;
			return (rtn);
			
		}//inner function.
		
		
		/**
		 *	Add the alias to the list.
		 *
		 *	@param alias		The alias to add.
		 *	@throws WebCollatorException	Error.
		 */
		public final void addAlias(String alias)throws WebCollatorException
		{
			if(alias == null)
			{				
				String err_msg = m_s38;
				throw (new WebCollatorException(err_msg));
			}//if.												
			
			if(!this.isUniqueAlias(alias))
			{				
				String err_msg = m_s39;
				throw (new WebCollatorException(err_msg));
			}//if.
			
			this.m_alias_list.add(alias);
			
			sortList();
			
			fireIntervalAdded(this, 
							  this.m_alias_list.indexOf(alias),
							  this.m_alias_list.indexOf(alias));
			
		}//inner function.
		
		
		/**
		 *	Delete an alias from the list.
		 *
		 *	@param alias		The alias to delete.
		 *	@throws WebCollatorException	Error.
		 */
		public final void deleteAlias(String alias)throws WebCollatorException
		{
			if(alias == null)
			{				
				String err_msg = m_s38;
				throw (new WebCollatorException(err_msg));
			}//if.						
			
			if(this.isUniqueAlias(alias))
			{				
				String err_msg = m_s40;
				throw (new WebCollatorException(err_msg));
			}//if.
			
			int a_index = this.m_alias_list.indexOf(alias);
			
			this.m_alias_list.remove(a_index);
			
			sortList();
			
			fireIntervalRemoved(this, 
								a_index,
								a_index);
			
		}//inner function.
		
		
		/**
		 *	Returns the size of the list.
		 *
		 *	@return rtn		The size of the list.
		 */		
		public final int getSize()
		{						
			int rtn = this.m_alias_list.size();					
			
			return (rtn);
			
		}//inner function.
		
		
		/**
		 *	Returns the element at the specified index.
		 *
		 *	@param index		The index of the element to get.
		 *	@return rtn			The element.
		 */
		public final Object getElementAt(int index)
		{						
			Object rtn  = this.m_alias_list.get(index);
			
			return (rtn);
			
		}//inner function.
		
		
		/**
		 *	Returns a copy of the list of aliases.
		 *
		 *	@return rtn		Copy of the list of alias names.
		 */
		public final ArrayList getAliasList()
		{
			ArrayList rtn = new ArrayList();
			
			for(int a=0; (((int)a)<((int)this.m_alias_list.size())); ++a)
			{
				rtn.add((String)this.m_alias_list.get(a));
			}//for.
			
			return (rtn);
			
		}//inner function.
		
		
		/**
		 *	Returns an array of alias strings.
		 *
		 *	@return rtn		Array of alias strings.
		 */
		public final String[] getAliasArray()
		{
			int size = this.getSize();
			String[] rtn = new String[size];
			
			for(int a=0; (((int)a)<((int)size)); ++a)
			{
				rtn[a] = (String)this.m_alias_list.get(a);
			}//for.
			
			return (rtn);
			
		}//function.
		
		
		/**
		 *	Sorts the list such that the key entries will appear at the top
		 *	of the list, followed by the trusted certificate entries.
		 */
		private final void sortList()
		{
			try
			{
				ArrayList key_entries = new ArrayList();
				ArrayList trusted_certs = new ArrayList();
				
				KeyStore key_store = m_helper.getKeyStore(m_key_store_file,
															m_key_store_type,
															m_key_store_pwd);
				
				for(int a=0; (((int)a)<((int)this.m_alias_list.size())); ++a)
				{
					String temp_alias = (String)this.m_alias_list.get(a);
					
					if(key_store.isKeyEntry(temp_alias))
					{
						key_entries.add(temp_alias);
					}
					else
					{
						trusted_certs.add(temp_alias);
					}//if/else.
										
				}//for.
				
				ArrayList sorted_list = new ArrayList();
				
				for(int a=0; (((int)a)<((int)key_entries.size())); ++a)
				{
					sorted_list.add((String)key_entries.get(a));
				}//for.
				
				for(int a=0; (((int)a)<((int)trusted_certs.size())); ++a)
				{
					sorted_list.add((String)trusted_certs.get(a));
				}//for.
				
				this.m_alias_list = sorted_list;
			}
			catch(WebCollatorException hce)
			{
				displayErrorMessage(hce.getMessage());
				
				if(m_debug_errors)
				{
					hce.printStackTrace();
				}//if.
			}
			catch(KeyStoreException kse)
			{
				displayErrorMessage(kse.getMessage());
				
				if(m_debug_errors)
				{
					kse.printStackTrace();
				}//if.
			}//try/catch.
			
		}//function.
		
		
	}//inner class.
	
	
	/**
	 *	Used to display certificate details.
	 */
	private final class CertificateViewer
										extends JFrame
	{		
		private Certificate m_cert = null;
		private JScrollPane m_cert_scroll = null;
		private JTextArea m_text_area = null;
		
		
		/**
		 *	Constructor.
		 *
		 *	@param alias	The alias.
		 *	@param cert		The certificate to display.
		 */
		public CertificateViewer(String alias, Certificate cert)
		{
			super("CertificateViewer: "+alias);//$NON-NLS-1$
			
			this.m_cert = cert;
			
			initFrame();						
			
		}//constructor.
		
		
		/**
		 *	Initialize the frame.
		 */
		private final void initFrame()
		{					
			this.m_text_area = new JTextArea(this.m_cert.toString());			
			this.m_cert_scroll = new JScrollPane(this.m_text_area);
			JPanel main_panel = new JPanel();
			GridBagLayout bagy = new GridBagLayout();
			GridBagConstraints con1 = new GridBagConstraints();
			
			setIconImage(m_scapa_image);
			
			setSize(new Dimension(607,300));						
			
			Dimension dialog_dime = this.getSize();			
			Dimension screen_dime = Toolkit.getDefaultToolkit().getScreenSize();	        						
			setLocation((screen_dime.width / 2)-(dialog_dime.width / 2),
							  (screen_dime.height / 2)-(dialog_dime.height / 2));
			
			setContentPane(main_panel);
			
			this.m_text_area.setEditable(false);
			
			main_panel.setLayout(bagy);
						
			con1.fill = GridBagConstraints.BOTH;
			con1.weightx = 1.0;
			con1.weighty = 1.0;
			con1.gridwidth = GridBagConstraints.REMAINDER;
			con1.gridheight = GridBagConstraints.REMAINDER;
			bagy.setConstraints(this.m_cert_scroll, con1);
			main_panel.add(this.m_cert_scroll);						
			
		}//inner function.
												
		
	}//inner class.
	
	
}//class.