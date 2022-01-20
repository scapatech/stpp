package com.scapatech.controller.mediator.collator;

import org.w3c.dom.Document;

import com.scapatech.controller.mediator.DomCentral;
import com.scapatech.controller.mediator.IDomManipulator;

/** This is a harness for running a sniffer framework outside of the taskbench. It may or may not work.
 */

public class SnifferHarness implements IDomManipulator
{
    String invoker;
    
    public SnifferHarness(String invoker)
    {
        this.invoker = invoker;
    }
    
    /*
    public Document sniff(String applicationName)
    {
            Document app = null;
            
            try
            {
                app = (new DocumentHelper()).fetchDocument(Utilities.stdPath("applications\\" + applicationName + "\\application.xml"));
            }
            catch (DocumentHelperException e)
            {
                System.out.println(e.getMessage());
            }
            
            DomCentral domCentral = new DomCentral(new MediatorFrame());

            try
            {
                domCentral.addDomManipulator(this);
                domCentral.requestLock(this);
                domCentral.setApplication(app);
                domCentral.releaseLockWithUpdate(this);
            }
            catch(MediatorDomException e)
            {
                System.out.println(e);
            }            
                                    
            String[] params = new String[] {invoker};
            SnifferFramework mi = new SnifferFramework();
            mi.setParameters( params );
            mi.setDomCentral( domCentral );

            Document use = null;

            try
            {
                mi.execute();
                domCentral.requestLock(this);
                use = domCentral.getUsecase(this);
            }
            catch(MediatorDomException e)
            {
                System.out.println(e);
            }            
            catch(MediatorAbandonException e)
            {
                System.out.println(e);
            }            
            
            return null;
    }
    */

    public void display( Document usecase )
    {
        // do nothing
    }
    
    public boolean hasLock()
    {
        return false;
    }
    
    public void freeze()
    {
        // do nothing
    }
    
    public void unfreeze()
    {
        // do nothing
    }
    
    public void setDomCentral( DomCentral domCentral )
    {
    }
    
    public void setLock( boolean lock )
    {
    }

	/*
	static public void main(String args[])
	{
	    if(args.length != 3)
	    {
	        System.out.println("Usage: applicationName className fileName");
	        System.exit(1);
	    }
		try
		{
		    String applicationName = args[0];
		    String className = args[1];
		    String fileName = args[2];
            SnifferHarness sniffer = new SnifferHarness(className);
            Document d = sniffer.sniff(applicationName);
            
            try
            {
                (new DocumentHelper()).storeDocument(d, fileName);
		    }
		    catch(DocumentHelperException e)
		    {
		        System.out.println(e);
		    }
            
		} 
		catch (Throwable t)
		{
			t.printStackTrace();
			//Ensure the application exits with an error condition.
			System.exit(1);
		}
	}
	*/
    
}
