package com.scapatech.actions.ThinClient.model;

import java.util.ArrayList;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.testeditor.models.testcomponent.taskproperties.DataEnumerationProperty;
import com.scapatech.testeditor.models.testcomponent.taskproperties.ITaskProperty;
import com.scapatech.testeditor.models.testcomponent.taskproperties.TaskProperty;
import com.scapatech.utils.iui.element.UIElementAdapter;
import com.scapatech.utils.iui.properties.IUIProperty;
import com.scapatech.utils.iui.properties.UIEnumerationItem;

public class VDIS extends DataEnumerationProperty
{
	public static final int HINT_VDI_ALL	= 0;	// Show all VDI options, i.e. backwards compatible with the editor, before the hint existed.
	public static final int HINT_VDI_MIN	= 1;	// Show minimal set of VDI options, hides those VDI options which are not for public consumption, or are deprecated.
	public static final int HINT_VDI_ONLY	= 2;	// Show minimal VDI only, like 1, but hides any ThickClient options. 
	public static final int HINT_VDI_THICK	= 3;	// Scapa ThickClient mode only.
	public static final int HINT_VDI_CUST	= 4;	// Custom  mode only. 
	public static final int HINT_VDI_MRD	= 5;	// MRD (Microsoft Remote Desktop) mode only.
	public static final int HINT_VDI_XAP	= 6;	// XAP (Citrix Virtual Apps) mode only.
	public static final int HINT_VDI_XDT	= 7;	// XDT (Citrix Virtual Apps and Desktops) mode only.
	public static final int HINT_VDI_HZN	= 8;	// HZN (VMWare Horizon View) mode only.
	public static final int HINT_VDI_TCP	= 9;	// TCP (Scapa Socket) mode only.
	
	public static final String[] modeDescriptions = new String[10];
	
	static
	{
		modeDescriptions[0] = "Unrestricted";
		modeDescriptions[1] = "Recommended";
		modeDescriptions[2] = "Recommended VDI";
		modeDescriptions[3] = "Scapa ThickClient";
		modeDescriptions[4] = "Custom";
		modeDescriptions[5] = "Microsoft Remote Desktop";
		modeDescriptions[6] = "Citrix Virtual Apps";
		modeDescriptions[7] = "Citrix Virtual Apps and Desktops";
		modeDescriptions[8] = "VMWare Horizon";
		modeDescriptions[9] = "Scapa Socket";
	}

	public static VDI[] allVDIs = getAllVDIs();
	
	int editorHint;
	
	public VDIS(String name, int value, int defaultValue, String description, String attributeName, TaskProperty taskProperty, int editorHint) throws TEMInvalidTestException 
	{
		super(name, value, defaultValue, description, attributeName, new UIEnumerationItem[0], taskProperty);
		
		this.editorHint = editorHint;
		
		// Reset the options now that we have the editorHint.
		setOptions(new UIEnumerationItem[0]);
	}
	
	private static VDI[] getAllVDIs()
	{
		// Microsoft Remote Desktop
		VDI mrd = new VDI("Microsoft Remote Desktop", "" ,"MRD", "MS RD", "Remote Desktop Server", "Remote Desktop Client");
		mrd.addMask(ThinClientTask.METAGENT_PORT_RCPROP, "", "", false);
		mrd.addMask(ThinClientTask.WEB_SERVER_STDPROP, "", "", false);
		mrd.addMask(ThinClientTask.WEB_HOMEDIR_STDPROP, "", "", false);
		mrd.addMask(ThinClientTask.WEB_PROVIDER_RCPROP, "", "", false);
		mrd.addMask(ThinClientTask.PRELAUNCHTOOL_RETRIES_RCPROP, "", "", false);
		mrd.addMask(ThinClientTask.PRELAUNCHTOOL_RETRYDELAY_RCPROP, "", "", false);
		mrd.addMask(ThinClientTask.SCAPA_SERVER_TYPE_STDPROP, "", "", false, "0");
		mrd.addMask(ThinClientTask.APPLICATION_STDPROP, "", "", false);
		mrd.addMask(ThinClientTask.PRECONNECT_STDPROP, "", "", true, "cmd /c reg add \"HKEY_CURRENT_USER\\Software\\Microsoft\\Terminal Server Client\\LocalDevices\" /v <SRV> /f /t REG_DWORD /d 111");
		mrd.addMask(ThinClientTask.MANUAL_STDPROP, "", "Launches the installed Windows Remote Desktop client (mstsc.exe), with it's RDP connection file argument automatically managed, for the test-user, at runtime.", true, "mstsc.exe <TokenizedConnectionFile>");
		mrd.addMask(ThinClientTask.SERVER_HOST_FINDER_PORT_RCPROP, "", "", false);
		mrd.addMask(ThinClientTask.CONNECTION_FILE_STDPROP, "", "Standard RDP connection file content containing 'Scapa Data Tokens' as placeholders for test-user-specific values at runtime.", true, defaultTokenizedRDPConnectionFile());
		//mrd.addMask(ThinClientTask.SESSION_CLIENT_WINDOW_TITLE_RCPROP, "", "", true, "<Connection File Name>");
		//mrd.addMask(ThinClientTask.SESSION_CLIENT_WINDOW_CLASS_RCPROP, "", "", true, "TscShellContainerClass");

		// XEN APP
		VDI xap = new VDI("Citrix Virtual Apps (XenApp)", "", "XAP", "XenApp", "XenApp Server", "XenClient");
		xap.addMask(ThinClientTask.METAGENT_PORT_RCPROP, "", "", false);
		xap.addMask(ThinClientTask.WEB_SERVER_STDPROP, "", "", false);
		xap.addMask(ThinClientTask.WEB_HOMEDIR_STDPROP, "", "This is the Citrix Storefront home directory on the Citrix Server", true, "/Citrix/XenApp");
		xap.addMask(ThinClientTask.PRELAUNCHTOOL_RETRIES_RCPROP, "", "", false);
		xap.addMask(ThinClientTask.PRELAUNCHTOOL_RETRYDELAY_RCPROP, "", "", false);
		xap.addMask(ThinClientTask.SCAPA_SERVER_TYPE_STDPROP, "", "", false, "1");
		xap.addMask(ThinClientTask.APPLICATION_STDPROP, "Published Application", "The name of a Citrix Published Application is required for obtaining a Citrix Connection File", true);
		xap.addMask(ThinClientTask.PRECONNECT_STDPROP, "", "Runs ScapaXenTool which fetches a new ICA Connection File from Citrix Storefront", true, "\"%SCAPA_JRE_7_HOME%\\bin\\java\" -cp \"%SCAPA_ROOT%runtime\\xentool.jar\" com.scapatech.utils.xentool.ScapaXenTool -h <Server> -ho <WebDir> -u <Username> -p <Password> -d <Domain> -sf -s false -f <Application> -wi <WebProvider> -r <HRes>x<VRes> -i <CF>");
		xap.addMask(ThinClientTask.MANUAL_STDPROP, "", "Launches the installed Citrix Receiver client (wfcrun32.exe), with it's ICA connection file argument automatically managed, for the test-user, at runtime.", true, "\"%ProgramFiles(x86)%\\Citrix\\ICA Client\\wfcrun32.exe\" <CF>");
		xap.addMask(ThinClientTask.SERVER_HOST_FINDER_PORT_RCPROP, "", "", false);
		xap.addMask(ThinClientTask.CONNECTION_FILE_STDPROP, "", "", true, "");
		//xap.addMask(ThinClientTask.SESSION_CLIENT_WINDOW_TITLE_RCPROP, "", "", true, "<Username> - Citrix Receiver");
		//xap.addMask(ThinClientTask.SESSION_CLIENT_WINDOW_CLASS_RCPROP, "", "", true, "wMFService");
		
		// XEN DESKTOP
		VDI xdt = new VDI("Citrix Virtual Apps and Desktops (XenDesktop)", "", "XDT", "XenDesktop", "XenDesktop Server", "XenClient");
		xdt.addMask(ThinClientTask.METAGENT_PORT_RCPROP, "", "", false);
		xdt.addMask(ThinClientTask.WEB_SERVER_STDPROP, "", "", false);
		xdt.addMask(ThinClientTask.WEB_HOMEDIR_STDPROP, "", "This is the Citrix Storefront home directory on the Citrix Server", true, "/Citrix/DesktopWeb");
		xdt.addMask(ThinClientTask.PRELAUNCHTOOL_RETRIES_RCPROP, "", "", false);
		xdt.addMask(ThinClientTask.PRELAUNCHTOOL_RETRYDELAY_RCPROP, "", "", false);
		xdt.addMask(ThinClientTask.SCAPA_SERVER_TYPE_STDPROP, "", "", false, "1");
		xdt.addMask(ThinClientTask.APPLICATION_STDPROP, "Published Application", "The name of a Citrix Published Application is required for obtaining a Citrix Connection File", true);
		xdt.addMask(ThinClientTask.PRECONNECT_STDPROP, "", "Runs ScapaXenTool which fetches a new ICA Connection File from Citrix Storefront", true, "\"%SCAPA_JRE_7_HOME%\\bin\\java\" -cp \"%SCAPA_ROOT%runtime\\xentool.jar\" com.scapatech.utils.xentool.ScapaXenTool -xd -h <Server> -ho <WebDir> -u <Username> -p <Password> -d <Domain> -sf -s false -f <Application> -wi <WebProvider> -r <HRes>x<VRes> -i <CF>");
		xdt.addMask(ThinClientTask.MANUAL_STDPROP, "", "Launches the installed Citrix Receiver client (wfcrun32.exe), with it's ICA connection file argument automatically managed, for the test-user, at runtime.", true, "\"%ProgramFiles(x86)%\\Citrix\\ICA Client\\wfcrun32.exe\" <CF>");
		xdt.addMask(ThinClientTask.SERVER_HOST_FINDER_PORT_RCPROP, "", "", false);
		xdt.addMask(ThinClientTask.CONNECTION_FILE_STDPROP, "", "", true, "");
		//xdt.addMask(ThinClientTask.SESSION_CLIENT_WINDOW_TITLE_RCPROP, "", "", true, "<Username> - Citrix Receiver");
		//xdt.addMask(ThinClientTask.SESSION_CLIENT_WINDOW_CLASS_RCPROP, "", "", true, "wMFService");

		// VMWARE VIEW
		VDI vwv = new VDI("VMWare View 4", "" ,"VWV", "View", "View Desktop", "ViewClient");
		vwv.addMask(ThinClientTask.METAGENT_PORT_RCPROP, "", "", false);
		vwv.addMask(ThinClientTask.WEB_SERVER_STDPROP, "View Connection Server", "It is the View Connection Server that brokers connections to VMWare View Virtual Desktops", true);
		vwv.addMask(ThinClientTask.WEB_HOMEDIR_STDPROP, "", "", false);
		vwv.addMask(ThinClientTask.WEB_PROVIDER_RCPROP, "", "", false);
		vwv.addMask(ThinClientTask.PRELAUNCHTOOL_RETRIES_RCPROP, "", "", false);
		vwv.addMask(ThinClientTask.PRELAUNCHTOOL_RETRYDELAY_RCPROP, "", "", false);
		vwv.addMask(ThinClientTask.SCAPA_SERVER_STDPROP, "Desktop/Pool", "The Virtual Desktop Server can specified either as a Desktop name, or as a Pool name", true);
		vwv.addMask(ThinClientTask.SCAPA_SERVER_TYPE_STDPROP, "", "", false, "0");
		vwv.addMask(ThinClientTask.APPLICATION_STDPROP, "", "", false);
		vwv.addMask(ThinClientTask.PRECONNECT_STDPROP, "", "", true, "");
		vwv.addMask(ThinClientTask.MANUAL_STDPROP, "", "Launches the installed VMWare View client (wswc.exe), with its arguments automatically managed, for the test-user, at runtime.", true, "\"%ProgramFiles(x86)%\\VMWare\\VMWare View\\Client\\bin\\wswc.exe\" -serverURL <WebServer> -desktopName <Server> -domainName <Domain> -username <Username> -password <Password> -nonInteractive -desktopProtocol PCOIP -desktopLayout windowSmall");
		vwv.addMask(ThinClientTask.CONNECTION_FILE_STDPROP, "", "", true, "");
		//vmw.addMask(ThinClientTask.SESSION_CLIENT_WINDOW_TITLE_RCPROP, "", "", true, "");
		//vmw.addMask(ThinClientTask.SESSION_CLIENT_WINDOW_CLASS_RCPROP, "", "", true, "");

		// VMWARE HORIZON (uses vmware's RDP/PCoIP Bridge)
		VDI hzn = new VDI("VMWare Horizon View", "" ,"HZN", "Horizon", "Horizon Desktop", "HorizonClient");
		hzn.addMask(ThinClientTask.METAGENT_PORT_RCPROP, "", "", false);
		hzn.addMask(ThinClientTask.WEB_SERVER_STDPROP, "View Connection Server", "It is the View Connection Server that brokers connections to VMWare Horizon Virtual Desktops", true);
		hzn.addMask(ThinClientTask.WEB_HOMEDIR_STDPROP, "", "", false);
		hzn.addMask(ThinClientTask.WEB_PROVIDER_RCPROP, "", "", false);
		hzn.addMask(ThinClientTask.PRELAUNCHTOOL_RETRIES_RCPROP, "", "", false);
		hzn.addMask(ThinClientTask.PRELAUNCHTOOL_RETRYDELAY_RCPROP, "", "", false);
		hzn.addMask(ThinClientTask.SCAPA_SERVER_STDPROP, "Desktop/Pool", "The Virtual Desktop Server can specified either as a Desktop name, or as a Pool name", true);
		hzn.addMask(ThinClientTask.SCAPA_SERVER_TYPE_STDPROP, "", "", false, "0");
		hzn.addMask(ThinClientTask.APPLICATION_STDPROP, "", "", false);
		hzn.addMask(ThinClientTask.PRECONNECT_STDPROP, "", "", true, "");
		hzn.addMask(ThinClientTask.MANUAL_STDPROP, "", "Launches the installed VMWare Horizon client (vmware-view.exe), with its arguments automatically managed, for the test-user, at runtime.", true, "\"%ProgramFiles(x86)%\\VMware\\VMware Horizon View Client\\vmware-view.exe\" -serverURL <WebServer> -desktopName <Server> -domainName <Domain> -username <Username> -password <Password> -nonInteractive -desktopProtocol PCOIP -desktopLayout windowSmall");
		hzn.addMask(ThinClientTask.SERVER_HOST_FINDER_PORT_RCPROP, "", "", false);
		hzn.addMask(ThinClientTask.CONNECTION_FILE_STDPROP, "", "", true, "");
		//hzn.addMask(ThinClientTask.SESSION_CLIENT_WINDOW_TITLE_RCPROP, "", "", true, "");
		//hzn.addMask(ThinClientTask.SESSION_CLIENT_WINDOW_CLASS_RCPROP, "", "", true, "");

		// FAT CLIENT
		VDI fat = new VDI("Scapa Thick Client", "" ,"none", "Thick Client", "Script", "Scapa Client");
		fat.addMask(ThinClientTask.WEB_SERVER_STDPROP, "", "", false);
		fat.addMask(ThinClientTask.METAGENT_PORT_RCPROP, "", "", false);
		fat.addMask(ThinClientTask.WEB_HOMEDIR_STDPROP, "", "", false);
		fat.addMask(ThinClientTask.WEB_PROVIDER_RCPROP, "", "", false);
		fat.addMask(ThinClientTask.PRELAUNCHTOOL_RETRIES_RCPROP, "", "", false);
		fat.addMask(ThinClientTask.PRELAUNCHTOOL_RETRYDELAY_RCPROP, "", "", false);
		fat.addMask(ThinClientTask.SCAPA_SERVER_TYPE_STDPROP, "", "", false, "0");
		fat.addMask(ThinClientTask.SCAPA_SERVER_STDPROP, "", "", false);
		fat.addMask(ThinClientTask.DOMAIN_STDPROP, "", "", false);
		fat.addMask(ThinClientTask.USERNAME_STDPROP, "", "", false);
		fat.addMask(ThinClientTask.PASSWORD_STDPROP, "", "", false);
		fat.addMask(ThinClientTask.HRES_STDPROP, "", "", false);
		fat.addMask(ThinClientTask.VRES_STDPROP, "", "", false);
		fat.addMask(ThinClientTask.APPLICATION_STDPROP, "", "", false);
		fat.addMask(ThinClientTask.CONNECTION_FILE_STDPROP, "", "", false, "");
		fat.addMask(ThinClientTask.MANUAL_STDPROP, "", "In Thick Client Mode there is no Virtual-Desktop. The Scapa Client and Scapa Server are one. The 'Session Client' becomes the Scapa Server Agent. Its launch command-line is constructed internally.", false, "");
		fat.addMask(ThinClientTask.PRECONNECT_STDPROP, "", "", false, "");
		fat.addMask(ThinClientTask.PRECONNECT_DELAY_STDPROP, "", "", false);
		fat.addMask(ThinClientTask.PRE_CONNECTION_CMD_TIMEOUT_RCPROP, "", "", false);
		fat.addMask(ThinClientTask.STARTUP_KEYSTROKE_RCPROP, "", "", false);
		fat.addMask(ThinClientTask.USE_EXTRA_KEYSTROKES_STDPROP, "", "", false);
		fat.addMask(ThinClientTask.EXTRA_KEYSTROKES_STDPROP, "", "", false);
		fat.addMask(ThinClientTask.EXTRA_KEYSTROKES_DELAY_STDPROP, "", "", false);
		fat.addMask(ThinClientTask.CONNECTION_FILE_VALIDATION_STRING_RCPROP, "", "", false);
		fat.addMask(ThinClientTask.SESSION_CLIENT_WINDOW_TITLE_RCPROP, "", "", false);
		fat.addMask(ThinClientTask.SESSION_CLIENT_WINDOW_CLASS_RCPROP, "", "", false);
		fat.addMask(ThinClientTask.SERVER_HOST_FINDER_PORT_RCPROP, "", "", false);
		fat.addMask(ThinClientTask.SESSION_VALIDATION_WINDOW_TITLE_RCPROP, "", "", false);
		fat.addMask(ThinClientTask.SESSION_VALIDATION_WINDOW_CLASS_RCPROP, "", "", false);
		fat.addMask(ThinClientTask.SESSION_VALIDATION_WINDOW_PROCESS_RCPROP, "", "", false);
		fat.addMask(ThinClientTask.SESSION_VALIDATION_WINDOW_TIMEOUT_RCPROP, "", "", false);
		
		// TCP MODE
		VDI tcp = new VDI("Scapa Socket", "" ,"TCP", "Socket", "Script", "Scapa Client");
		tcp.addMask(ThinClientTask.WEB_SERVER_STDPROP, "", "", false);
		tcp.addMask(ThinClientTask.WEB_HOMEDIR_STDPROP, "", "", false);
		tcp.addMask(ThinClientTask.WEB_PROVIDER_RCPROP, "", "", false);
		tcp.addMask(ThinClientTask.PRELAUNCHTOOL_RETRIES_RCPROP, "", "", false);
		tcp.addMask(ThinClientTask.PRELAUNCHTOOL_RETRYDELAY_RCPROP, "", "", false);
		tcp.addMask(ThinClientTask.SCAPA_SERVER_TYPE_STDPROP, "", "", false, "0");
		tcp.addMask(ThinClientTask.SCAPA_SERVER_STDPROP, "", "", true);
		tcp.addMask(ThinClientTask.DOMAIN_STDPROP, "", "", false);
		tcp.addMask(ThinClientTask.USERNAME_STDPROP, "", "", false);
		tcp.addMask(ThinClientTask.PASSWORD_STDPROP, "", "", false);
		tcp.addMask(ThinClientTask.HRES_STDPROP, "", "", false);
		tcp.addMask(ThinClientTask.VRES_STDPROP, "", "", false);
		tcp.addMask(ThinClientTask.APPLICATION_STDPROP, "", "", false);
		tcp.addMask(ThinClientTask.CONNECTION_FILE_STDPROP, "", "", false, "");
		tcp.addMask(ThinClientTask.MANUAL_STDPROP, "", "In Sockets Mode there is no session client. The Scapa Client (engine) requires that the Scapa Server (metagent) is already listening on the specified Windows host, and it establishes a socket connection directly to it.", false, "");
		tcp.addMask(ThinClientTask.PRECONNECT_STDPROP, "", "", false, "");
		tcp.addMask(ThinClientTask.PRECONNECT_DELAY_STDPROP, "", "", false);
		tcp.addMask(ThinClientTask.PRE_CONNECTION_CMD_TIMEOUT_RCPROP, "", "", false);
		tcp.addMask(ThinClientTask.STARTUP_KEYSTROKE_RCPROP, "", "", false);
		tcp.addMask(ThinClientTask.USE_EXTRA_KEYSTROKES_STDPROP, "", "", false);
		tcp.addMask(ThinClientTask.EXTRA_KEYSTROKES_STDPROP, "", "", false);
		tcp.addMask(ThinClientTask.EXTRA_KEYSTROKES_DELAY_STDPROP, "", "", false);
		tcp.addMask(ThinClientTask.CONNECTION_FILE_VALIDATION_STRING_RCPROP, "", "", false);
		tcp.addMask(ThinClientTask.FINAlIZE_TIMEOUT_RCPROP, "", "", false);
		tcp.addMask(ThinClientTask.SESSION_CLIENT_WINDOW_TITLE_RCPROP, "", "", false);
		tcp.addMask(ThinClientTask.SESSION_CLIENT_WINDOW_CLASS_RCPROP, "", "", false);
		tcp.addMask(ThinClientTask.SERVER_HOST_FINDER_PORT_RCPROP, "", "", false);
		tcp.addMask(ThinClientTask.SESSION_VALIDATION_WINDOW_TITLE_RCPROP, "", "", false);
		tcp.addMask(ThinClientTask.SESSION_VALIDATION_WINDOW_CLASS_RCPROP, "", "", false);
		tcp.addMask(ThinClientTask.SESSION_VALIDATION_WINDOW_PROCESS_RCPROP, "", "", false);
		tcp.addMask(ThinClientTask.SESSION_VALIDATION_WINDOW_TIMEOUT_RCPROP, "", "", false);
		tcp.addMask(ThinClientTask.KILL_CLIENT_ON_CONNECT_FAIL_RCPROP, "", "", false);
		tcp.addMask(ThinClientTask.KILL_CLIENT_ON_DISCONNECT_FAIL_RCPROP, "", "", false);
		tcp.addMask(ThinClientTask.SESSION_TIMEOUT_RCPROP, "", "", false);
		tcp.addMask(ThinClientTask.SESSION_RECONNECTABLE_RCPROP, "", "", false);


		// SELF TEST MODE
		VDI stm = new VDI("Scapa Self-Test Mode", "" ,"STM", "Self-Test", "Scapa Server Agent", null);
		stm.addMask(ThinClientTask.WEB_SERVER_STDPROP, "", "", false);
		stm.addMask(ThinClientTask.METAGENT_PORT_RCPROP, "", "", false);
		stm.addMask(ThinClientTask.WEB_HOMEDIR_STDPROP, "", "", false);
		stm.addMask(ThinClientTask.WEB_PROVIDER_RCPROP, "", "", false);
		stm.addMask(ThinClientTask.PRELAUNCHTOOL_RETRIES_RCPROP, "", "", false);
		stm.addMask(ThinClientTask.PRELAUNCHTOOL_RETRYDELAY_RCPROP, "", "", false);
		stm.addMask(ThinClientTask.SCAPA_SERVER_TYPE_STDPROP, "", "", false, "0");
		stm.addMask(ThinClientTask.SCAPA_SERVER_STDPROP, "", "", false);
		stm.addMask(ThinClientTask.DOMAIN_STDPROP, "", "", false);
		stm.addMask(ThinClientTask.USERNAME_STDPROP, "", "", false);
		stm.addMask(ThinClientTask.PASSWORD_STDPROP, "", "", false);
		stm.addMask(ThinClientTask.HRES_STDPROP, "", "", false);
		stm.addMask(ThinClientTask.VRES_STDPROP, "", "", false);
		stm.addMask(ThinClientTask.APPLICATION_STDPROP, "", "", false);
		stm.addMask(ThinClientTask.CONNECTION_FILE_STDPROP, "", "", false, "");
		stm.addMask(ThinClientTask.MANUAL_STDPROP, "", "In Self-Test-Mode there is no Virtual-Desktop. The Scapa Client and Scapa Server are one. The 'Session Client' becomes the Scapa Server Agent. Its launch command can be customised.", true, "\"%SCAPA_INST%applications\\com.scapatech.generic.thinclient\\server\\bin\\metagent.exe\" -protocol TCP -timeout <SessionTimeout> -port 0");
		stm.addMask(ThinClientTask.PRECONNECT_STDPROP, "", "", false, "");
		stm.addMask(ThinClientTask.PRECONNECT_DELAY_STDPROP, "", "", false);
		stm.addMask(ThinClientTask.PRE_CONNECTION_CMD_TIMEOUT_RCPROP, "", "", false);
		stm.addMask(ThinClientTask.STARTUP_KEYSTROKE_RCPROP, "", "", false);
		stm.addMask(ThinClientTask.USE_EXTRA_KEYSTROKES_STDPROP, "", "", false);
		stm.addMask(ThinClientTask.EXTRA_KEYSTROKES_STDPROP, "", "", false);
		stm.addMask(ThinClientTask.EXTRA_KEYSTROKES_DELAY_STDPROP, "", "", false);
		stm.addMask(ThinClientTask.CONNECTION_FILE_VALIDATION_STRING_RCPROP, "", "", false);
		stm.addMask(ThinClientTask.SESSION_CLIENT_WINDOW_TITLE_RCPROP, "", "", false);
		stm.addMask(ThinClientTask.SESSION_CLIENT_WINDOW_CLASS_RCPROP, "", "", false);
		stm.addMask(ThinClientTask.SERVER_HOST_FINDER_PORT_RCPROP, "", "", false);
		//stm.addMask(ThinClientTask.SESSION_VALIDATION_WINDOW_TITLE_RCPROP, "", "", false);
		//stm.addMask(ThinClientTask.SESSION_VALIDATION_WINDOW_CLASS_RCPROP, "", "", false);
		//stm.addMask(ThinClientTask.SESSION_VALIDATION_WINDOW_PROCESS_RCPROP, "", "", false);
		//stm.addMask(ThinClientTask.SESSION_VALIDATION_WINDOW_TIMEOUT_RCPROP, "", "", false);

		// SCAPA RDP CLIENT (LEGACY)
		VDI rdp = new VDI("Scapa RDP (deprecated)", "" ,"RDP", "Scapa RDP", "Remote Desktop Server", "Scapa RDPClient");
		rdp.addMask(ThinClientTask.METAGENT_PORT_RCPROP, "", "", false);
		rdp.addMask(ThinClientTask.WEB_SERVER_STDPROP, "", "", false);
		rdp.addMask(ThinClientTask.WEB_HOMEDIR_STDPROP, "", "", false);
		rdp.addMask(ThinClientTask.WEB_PROVIDER_RCPROP, "", "", false);
		rdp.addMask(ThinClientTask.PRELAUNCHTOOL_RETRIES_RCPROP, "", "", false);
		rdp.addMask(ThinClientTask.PRELAUNCHTOOL_RETRYDELAY_RCPROP, "", "", false);
		//rdp.addMask(ThinClientTask.DOMAIN_STDPROP, "", "", true);
		//rdp.addMask(ThinClientTask.SCAPA_SERVER_STDPROP, "", "", true);
		rdp.addMask(ThinClientTask.SCAPA_SERVER_TYPE_STDPROP, "", "", false, "0");
		rdp.addMask(ThinClientTask.APPLICATION_STDPROP, "", "", false);
		rdp.addMask(ThinClientTask.MANUAL_STDPROP, "", "", false, "");
		rdp.addMask(ThinClientTask.PRECONNECT_STDPROP, "", "", true, "");
		rdp.addMask(ThinClientTask.SERVER_HOST_FINDER_PORT_RCPROP, "", "", false);
		rdp.addMask(ThinClientTask.CONNECTION_FILE_STDPROP, "", "", true, "");
		//rdp.addMask(ThinClientTask.SESSION_CLIENT_WINDOW_TITLE_RCPROP, "", "", true, "");
		//rdp.addMask(ThinClientTask.SESSION_CLIENT_WINDOW_CLASS_RCPROP, "", "", true, "");

		// SCAPA ICA CLIENT (LEGACY)
		VDI ica = new VDI("Scapa ICA (deprecated)", "" ,"ICA", "Scapa ICA", "Citrix Server", "Scapa ICAClient");
		ica.addMask(ThinClientTask.METAGENT_PORT_RCPROP, "", "", false);
		ica.addMask(ThinClientTask.WEB_SERVER_STDPROP, "", "", false);
		ica.addMask(ThinClientTask.WEB_HOMEDIR_STDPROP, "", "", false);
		ica.addMask(ThinClientTask.WEB_PROVIDER_RCPROP, "", "", false);
		ica.addMask(ThinClientTask.PRELAUNCHTOOL_RETRIES_RCPROP, "", "", false);
		ica.addMask(ThinClientTask.PRELAUNCHTOOL_RETRYDELAY_RCPROP, "", "", false);
		//ica.addMask(ThinClientTask.DOMAIN_STDPROP, "", "", true);
		ica.addMask(ThinClientTask.SCAPA_SERVER_STDPROP, "", "", true);
		ica.addMask(ThinClientTask.SCAPA_SERVER_TYPE_STDPROP, "", "", true, "1");
		//ica.addMask(ThinClientTask.APPLICATION_STDPROP, "", "", true);
		ica.addMask(ThinClientTask.MANUAL_STDPROP, "", "", false, "");
		ica.addMask(ThinClientTask.PRECONNECT_STDPROP, "", "", true, "");
		ica.addMask(ThinClientTask.SERVER_HOST_FINDER_PORT_RCPROP, "", "", false);
		ica.addMask(ThinClientTask.CONNECTION_FILE_STDPROP, "", "", true, "");
		//ica.addMask(ThinClientTask.SESSION_CLIENT_WINDOW_TITLE_RCPROP, "", "", true, "");
		//ica.addMask(ThinClientTask.SESSION_CLIENT_WINDOW_CLASS_RCPROP, "", "", true, "");
		

		// CUSTOM
		VDI man = new VDI("Custom", "" ,"MAN");
		
		VDI[] tmp = new VDI[11];
		tmp[0] = mrd;
		tmp[1] = xap;
		tmp[2] = xdt;
		tmp[3] = vwv;
		tmp[4] = hzn;
		tmp[5] = fat;
		tmp[6] = tcp;
		tmp[7] = stm;
		tmp[8] = rdp;
		tmp[9] = ica;
		tmp[10] = man;
		
		return tmp;
	}
	
	public void setOptions(UIEnumerationItem [] ignored)
	{
		if (editorHint > 0 && editorHint < 10)
		{
			try
			{
				String taskVdiTla = getTaskProperty().getValue();
				
				ArrayList<UIEnumerationItem> optionsList = new ArrayList<UIEnumerationItem>();
				
				VDI vdi;
				String tla;

				for (int i=0; i<allVDIs.length; i++)
				{
					vdi = allVDIs[i];
					tla = vdi.getAttributeValue();
					
					if (tla.equalsIgnoreCase(taskVdiTla))
					{
						optionsList.add(vdi);
					}
					else if (tla.equalsIgnoreCase("mrd"))
					{
						if (editorHint == HINT_VDI_MIN || editorHint == HINT_VDI_ONLY || editorHint == HINT_VDI_MRD)
							optionsList.add(vdi);
					}
					else if (tla.equalsIgnoreCase("hzn"))
					{
						if (editorHint == HINT_VDI_MIN || editorHint == HINT_VDI_ONLY || editorHint == HINT_VDI_HZN)
							optionsList.add(vdi);
					}
					else if (tla.equalsIgnoreCase("xdt"))
					{
						if (editorHint == HINT_VDI_MIN || editorHint == HINT_VDI_ONLY || editorHint == HINT_VDI_XDT)
							optionsList.add(vdi);
					}
					else if (tla.equalsIgnoreCase("xap"))
					{
						if (editorHint == HINT_VDI_XAP)
							optionsList.add(vdi);
					}
					else if (tla.equalsIgnoreCase("none"))
					{
						if (editorHint == HINT_VDI_MIN || editorHint == HINT_VDI_THICK)
							optionsList.add(vdi);
					}
					else if (tla.equalsIgnoreCase("tcp"))
					{
						if (editorHint == HINT_VDI_MIN || editorHint == HINT_VDI_TCP)
							optionsList.add(vdi);
					}
					else if (tla.equalsIgnoreCase("man"))
					{
						if (editorHint == HINT_VDI_CUST)
							optionsList.add(vdi);
					}
				}
				
				options = optionsList.toArray(new UIEnumerationItem[optionsList.size()]);
			}
			catch (TEMInvalidTestException e)
			{
				options = allVDIs;
			}
		}
		else
			options = allVDIs;
	}

	public void legacy()
	{
		if (getValue() == getOptionIndex("RDP") || getValue() == getOptionIndex("ICA"))
			setValue(getOptionIndex("MAN"));
	}
	
	public void check(ITaskProperty prop) throws TEMInvalidTestException
	{
		if (getValue() != getOptionIndex("MAN"))
			((VDI)getOptions()[getValue()]).checkUIProperty((IUIProperty)prop);
	}

	public void check(ArrayList<IUIProperty> props) throws TEMInvalidTestException
	{
		if (getValue() != getOptionIndex("MAN"))
			((VDI)getOptions()[getValue()]).checkUIProperties(props);
	}

	public void mask(ITaskProperty prop, boolean initial)
	{
		((VDI)getOptions()[getValue()]).maskUIProperty((IUIProperty)prop, initial);
	}

	public void mask(ArrayList<IUIProperty> props, boolean initial)
	{
		((VDI)getOptions()[getValue()]).maskUIProperties(props, initial);
	}
	
	public VDI getVDI(String id)
	{
		return (VDI)getOptions()[getOptionIndex(id)];
	}
	
	public int getOptionIndex(String attributeName)
	{
		if (attributeName.equalsIgnoreCase("FAT"))
			attributeName = "none";
			
		return super.getOptionIndex(attributeName);
	}
	
	public static UIElementAdapter getMasks(String attributeName)
	{
		int index = -1;
		
		if (attributeName.equalsIgnoreCase("FAT"))
			attributeName = "none";
		
		for(int i=0; i<allVDIs.length && index < 0; i++)
			if (allVDIs[i].getAttributeValue().equalsIgnoreCase(attributeName))
				index = i;
			
		return index >= 0 ? allVDIs[index].getMasks() : null;
	}
	
	public String [] getOptionStrings(int editorHint)
	{
		String [] optionStrings = new String[options.length];
		for (int i=0; i<options.length; i++)
		{
			optionStrings[i] = options[i].getName();
		}
		return optionStrings;
	}
	
	public Object getValueObject()
	{
		try
		{
			if (getTaskProperty().getValue().equalsIgnoreCase("FAT"))
				getTaskProperty().setValue("none");
		}
		catch (Exception e){}
		
		return super.getValueObject();
	}
	
	static String defaultTokenizedRDPConnectionFile()
	{
		StringBuffer buf = new StringBuffer();
		String lt = "\r\n";
		
		buf.append("administrative session:i:0" + lt);
		buf.append("allow desktop composition:i:1" + lt);
		buf.append("allow font smoothing:i:0" + lt);
		buf.append("alternate full address:s:<SRV>" + lt);
		buf.append("alternate shell:s:" + lt);
		buf.append("audiocapturemode:i:0" + lt);
		buf.append("audiomode:i:0" + lt);
		buf.append("audioqualitymode:i:0" + lt);
		buf.append("authentication level:i:0" + lt);
		buf.append("autoreconnection enabled:i:0" + lt);
		buf.append("autoreconnect max retries:i:20" + lt);
		buf.append("bitmapcachepersistenable:i:1" + lt);
		buf.append("bitmapcachesize:i:1500" + lt);
		buf.append("compression:i:1" + lt);
		buf.append("connect to console:i:0" + lt);
		buf.append("connection type:i:2" + lt);
		buf.append("desktopheight:i:<VRES>" + lt);
		buf.append("desktopwidth:i:<HRES>" + lt);
		buf.append("devicestoredirect:s:" + lt);
		buf.append("disable ctrl+alt+del:i:1" + lt);
		buf.append("disable cursor setting:i:0" + lt);
		buf.append("disable full window drag:i:0" + lt);
		buf.append("disable menu anims:i:0" + lt);
		buf.append("disable themes:i:0" + lt);
		buf.append("disable wallpaper:i:1" + lt);
		buf.append("disableconnectionsharing:i:1" + lt);
		buf.append("disableremoteappcapscheck:i:1" + lt);
		buf.append("displayconnectionbar:i:1" + lt);
		buf.append("domain:s:<DOM>" + lt);
		buf.append("drivestoredirect:s:" + lt);
		buf.append("enablecredsspsupport:i:0" + lt);
		buf.append("enablesuperpan:i:0" + lt);
		buf.append("full address:s:<SRV>" + lt);
		buf.append("gatewaycredentialssource:i:4" + lt);
		buf.append("gatewayhostname:s:" + lt);
		buf.append("gatewayprofileusagemethod:i:0" + lt);
		buf.append("gatewayusagemethod:i:4" + lt);
		buf.append("keyboardhook:i:2" + lt);
		buf.append("negotiate security layer:i:1" + lt);
		buf.append("password 51:b:<PWD51>" + lt);
		buf.append("pinconnectionbar:i:1" + lt);
		buf.append("prompt for credentials:i:0" + lt);
		buf.append("prompt for credentials on client:i:0" + lt);
		buf.append("promptcredentialonce:i:1" + lt);
		buf.append("public mode:i:0" + lt);
		buf.append("redirectclipboard:i:0" + lt);
		buf.append("redirectcomports:i:0" + lt);
		buf.append("redirectdirectx:i:0" + lt);
		buf.append("redirectdrives:i:0" + lt);
		buf.append("redirectposdevices:i:0" + lt);
		buf.append("redirectprinters:i:0" + lt);
		buf.append("redirectsmartcards:i:0" + lt);
		buf.append("remoteapplicationcmdline:s:" + lt);
		buf.append("remoteapplicationfile:s:" + lt);
		buf.append("remoteapplicationexpandcmdline:i:1" + lt);
		buf.append("remoteapplicationexpandworkingdir:i:0" + lt);
		buf.append("remoteapplicationicon:s:" + lt);
		buf.append("remoteapplicationmode:i:0" + lt);
		buf.append("remoteapplicationname:s:" + lt);
		buf.append("remoteapplicationprogram:s:" + lt);
		buf.append("screen mode id:i:1" + lt);
		buf.append("server port:i:3389" + lt);
		buf.append("session bpp:i:32" + lt);
		buf.append("shell working directory:s:" + lt);
		buf.append("smart sizing:i:0" + lt);
		buf.append("span monitors:i:0" + lt);
		buf.append("superpanaccelerationfactor:i:1" + lt);
		buf.append("usbdevicestoredirect:s:" + lt);
		buf.append("use multimon:i:0" + lt);
		buf.append("use redirection server name:i:0" + lt);
		buf.append("username:s:<USR>" + lt);
		buf.append("videoplaybackmode:i:1" + lt);
		buf.append("winposstr:s:0,3,0,0,<HRES>,<VRES>" + lt);

		return buf.toString();
	}
}
