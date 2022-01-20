package com.scapatech.mediator.ThinClient;

import java.io.File;
import java.io.IOException;
import java.net.URL;

import org.eclipse.core.runtime.Platform;
import org.osgi.framework.Bundle;

import com.scapatech.testeditor.TestEditorPlugin;

/**
 *	Interface to native ThinClient wrapper
 *
 *	@author		Aileen Rankin
 *	@version	3.1, 2004/11/17
 *
 *  Copyright(c) 2004 Scapa Technologies Limited. All rights Reserved
 */
 public class ThinClientWrapper
 {    
    public static native int Startup(int id, String protocol, String username, String password, String address, String type, String domain, String keystrokes, String keystrokeDelay, String hres, String vres, String workdir, String objectini, String appprog, String delay);
    public static native int SetRecoveryConfigFile(int id, String recoveryFile);
    public static native int SetScript(int id, String execute, String script, String initialize, String genFiles, int scriptType);
    public static native int Initialize(int id);
    public static native int Start(int id);
    public static native int Listener(int id);
    public static native int Finish(int id);
    public static native int Cleanup(int id);
    public static native int SetRuntimeVar(int id, int res, int band, int wait, int pickerVal);
    public static native int PullFile(int id, String source, String destination);
    public static native int PushFile(int id, String source, String destination);
    public static native int Blocking(int id);

	public void loadDll() throws IOException, UnsatisfiedLinkError
	{
	    String dir;
        URL url;
        Bundle bundle;
        
        bundle = TestEditorPlugin.getDefault().getBundle();
        url = bundle.getEntry("/");
        url = Platform.resolve(url);
        dir = new File(url.getFile()).getAbsolutePath();                    
        System.out.println("Loading dll's from "+dir);
        System.load(dir + "\\runtime\\system.dll");
        System.load(dir + "\\runtime\\component.dll");        
        System.load(dir + "\\applications\\com.scapatech.generic.thinclient\\ThinClient.dll");
	}
	
	public int jStartUp(int id, String[] args)
	{
		return Startup(id, args[0], args[1], args[2], args[3], args[4], args[5], args[6], args[7], args[8], args[9], args[10], args[11], args[12], args[13]);
	}
	
    public int jSetRecoveryConfigFile(int id, String recoveryFile)
    {
    	return SetRecoveryConfigFile(id, recoveryFile);
    }
    
    public int jSetScript(int id, String execute, String script, String initialize, String genFiles, int scriptType)
    {
    	return SetScript(id, execute, script, initialize, genFiles, scriptType);
    }
    
    public int jInitialize(int id)
    {
    	return Initialize(id);
    }
    
    public int jStart(int id)
    {
    	return Start(id);
    }
    
    public int jListener(int id)
    {
    	return Listener(id);
    }
    
    public int jFinish(int id)
    {
    	return Finish(id);
    }
    public int jCleanup(int id)
    {
    	return Cleanup(id);
    }
    
    public int jSetRuntimeVar(int id, int res, int band, int wait, int pickerVal)
    {
    	return SetRuntimeVar(id, res, band, wait, pickerVal);
    }
    
    public int jPullFile(int id, String source, String destination)
    {
    	return PullFile(id, source, destination);
    }
    
    public int jPushFile(int id, String source, String destination)
    {
    	return PushFile(id, source, destination);
    }
    
    public int jBlocking(int id)
    {
    	return Blocking(id);
    }
 }
