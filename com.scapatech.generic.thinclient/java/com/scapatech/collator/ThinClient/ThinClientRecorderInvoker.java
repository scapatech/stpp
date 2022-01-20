package com.scapatech.collator.ThinClient;

import java.io.IOException;

import org.w3c.dom.Document;

import com.scapatech.controller.mediator.DomCentral;
import com.scapatech.controller.mediator.MediatorAbandonException;
import com.scapatech.controller.mediator.Displayer;
import com.scapatech.controller.mediator.MediatorAdapter;
import com.scapatech.controller.mediator.MediatorDomException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.utils.Utilities;

public class ThinClientRecorderInvoker extends MediatorAdapter
{    
    private Displayer displayer = null;
    private boolean lock = false;
    
    public ThinClientRecorderInvoker()
    {
    }

    public void setDisplayer(Displayer displayer)
    {
        this.displayer = displayer;    
    }
    
    public Displayer getDisplayer()
    {
        return displayer;
    }    

    public void display( Document usecase )
    {
        // do nothing
    }

    public boolean hasLock()
    {
        return lock;
    }
    
    /** ???
     */

    public void freeze()
    {
        // do nothing
    }
    
    public void unfreeze()
    {
        // do nothing
    }

    /** Accepts a reference to the dom central of the mediator.
     * @param domCentral reference to the dom central of the mediator.
     */
    
    public void setDomCentral( DomCentral domCentral )
    {
        // do nothing        
    }
    
    public void setLock( boolean lock )
    {
        this.lock = lock;
    }
    
    public void setParameters(String[] parameters)
    {
        // do nothing        
    }

    public void execute() throws MediatorDomException, MediatorAbandonException
    {                
        try
        {                        
            String[] args = new String[2];        
            args[0] = "\"" + Utilities.stdPath("applications\\com.scapatech.generic.ThinClient\\TaskBenchClient.exe") + "\"";
            args[1] = "record";

            Process process = Runtime.getRuntime().exec(args);
            //process.waitFor();
            //int retCode = process.exitValue();            
        }
        catch(IOException e)
        {
            throw new MediatorDomException(TestEditorPlugin.getString("THIN_CLI_REC_INK_FAIL_LAUNCH_TEST")+"  " + e.getClass().getName() + " : " + e.getMessage());
        }    
        //catch(InterruptedException e)
        //{
        //    throw new MediatorDomException("Failed to launch ThinClient Test IDE -  " + e.getClass().getName() + " : " + e.getMessage());
        //}    
    }    

    public void abandon()
    {
        // do nothing        
    }
}
