package com.scapatech.controller.mediator;

import java.util.List;
import org.w3c.dom.Document;



/**
 * Provides methods to task a task composed of many sessions, and split
 * the sessions into DiscreteSessions, plus orphan calls
 */
public interface ITaskFragmenter {

    public void setUsecase( Document usecase );
    
    public void setApplication( Document application );

    public void setDomCentral( DomCentral dc );

    public void processDocument()
    	throws MediatorDomException;

    public List getSessions();
    
    public List getOrphans();
    
    public void setDomManipulator( IDomManipulator dm );

}//end method