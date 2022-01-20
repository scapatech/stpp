package com.scapatech.collator.ThinClient;

import java.io.IOException;
import java.net.InetAddress;

import org.eclipse.jface.dialogs.MessageDialog;

import com.scapatech.controller.mediator.CaptureService;
import com.scapatech.controller.mediator.ConnectionException;
import com.scapatech.controller.mediator.collator.SocketInterceptor;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.mediator.ShellDisplayer;
import com.scapatech.utils.RegistryAccessException;
import com.scapatech.utils.Utilities;

public class ThinClientInterceptorInvoker extends SocketInterceptor 
{
    private Process process;
    
    CaptureService service;
    
    String captureHost = "localhost";
    String capturePort = CaptureService.DEFAULT_PORT;
    
    
    public ThinClientInterceptorInvoker()
    {
        super();
        
        service = new CaptureService();
        
        try
        {
            //captureHost = Utilities.getRegistryKeyValue("Software\\Scapa", "CaptureHost");
            capturePort = Utilities.getRegistryKeyValue("Software\\Scapa Express", "CapturePort");
        }
        catch (RegistryAccessException e)
        {
            // Do nothing, if we can't use the values from the registry we'll just use the defaults
        }
                
        service.setHost(captureHost, capturePort);
    }               

    public void startIntercept() throws ThinClientInterceptorInvokerException
    {   
        try
        {
            //startSocketIntercept();
            
            if (!captureHost.equalsIgnoreCase("localhost"))
            {
                if (!InetAddress.getByName(captureHost).equals(InetAddress.getLocalHost()))
                {
                    throw new ThinClientInterceptorInvokerException(TestEditorPlugin.getString("THIN_CLI_INT_IVK_INV_EXCP_FAILED_ENABLE", captureHost));
                }
            }    
            
            if (!service.toggle(true, configuration.getHost(), configuration.getPort(), ""))
            {
                throw new ThinClientInterceptorInvokerException(TestEditorPlugin.getString("THIN_CLI_INT_INV_INV_EXCP_FAIL_IMPORT"));
            }    

                        
            String[] args = new String[2];        
            args[0] = "\"" + Utilities.stdPath("applications\\com.scapatech.generic.ThinClient\\TaskBenchClient.exe") + "\"";
            args[1] = "import";

            process = Runtime.getRuntime().exec(args);
            process.waitFor();
            int retCode = process.exitValue();
        
            displayer.setStatus(TestEditorPlugin.getString("THIN_CLI_INT_INV_DISP_IMPORT_ACTIVE"));
            
            if (retCode != 0)
            {
            	throw new ThinClientInterceptorInvokerException(TestEditorPlugin.getString("THIN_CLI_INT_INV_INV_EXCP_FAIL_ENB_IMPORT"));
            }
        }
        catch (ConnectionException e)
        {
            throw new ThinClientInterceptorInvokerException(e.getMessage());
        }    
        /*
        catch (SocketInterceptorInvokerException e)
        {
            throw new ThinClientInterceptorInvokerException(e.toString());
        }
        */
        catch(IOException e)
        {
            throw new ThinClientInterceptorInvokerException(TestEditorPlugin.getString("THIN_CLI_INT_INV_INV_EXCP_FAIL_INTERCEPT")+"\n" + e.getClass().getName() + " : " + e.getMessage());
        }    
        catch(InterruptedException e)
        {
            throw new ThinClientInterceptorInvokerException(TestEditorPlugin.getString("THIN_CLI_INT_INV_INV_EXCP_FAIL_INTERCEPT")+"\n" + e.getClass().getName() + " : " + e.getMessage());
        }    
    }        

    public void stopIntercept()throws ThinClientInterceptorInvokerException
    {     
        try
        {            
            //stopSocketIntercept();
            
            if (!service.toggle(false, "", "", ""))
            {
            	MessageDialog.openInformation(getDisplayer().getShell(), TestEditorPlugin.getString("THIN_CLI_INT_INK_MSG_DIA_NO_CRIT_CAP_PROB"), TestEditorPlugin.getString("THIN_CLI_INT_INK_MSG_DIA_NO_CRIT_CAP_PROB1"));
                //JOptionPane.showMessageDialog(displayer.getFrame(), "Could not fully terminate capture session\nScapa Capture Service failed to toggle interceptor into quiet mode", "Non-Critical Capture De-Activation Problem", JOptionPane.INFORMATION_MESSAGE);                
            }    
        }
        catch (ConnectionException e)
        {
        	MessageDialog.openInformation(getDisplayer().getShell(), TestEditorPlugin.getString("THIN_CLI_INT_INK_MSG_DIA_NO_CRIT_CAP_PROB"), TestEditorPlugin.getString("THIN_CLI_INT_INK_MSG_DIA_CANT_TERM_CAPT")+"\n" + e.getClass().getName() + " : " + e.getMessage());
			//JOptionPane.showMessageDialog(displayer.getFrame(), "Could not fully terminate capture session\n" + e.getClass().getName() + " : " + e.getMessage(), "Non-Critical Capture De-Activation Problem", JOptionPane.INFORMATION_MESSAGE);
        }    
        
        /*
        catch (SocketInterceptorInvokerException e)
        {
            (new JOptionPane()).showMessageDialog(displayer.getFrame(), e.getMessage(), "Failed To Stop Socket Interceptor", JOptionPane.INFORMATION_MESSAGE);
            //throw new ThinClientInterceptorInvokerException(e.toString());
        }
        */
     }
    
	ShellDisplayer getDisplayer()
	{
		return (ShellDisplayer)displayer;
	}
}
