package com.scapatech.controller.mediator;

import java.util.*;
import org.w3c.dom.*;

/**
 * A test class which splits any task into 5 bits
 */
public class TestFragmenter implements ITaskFragmenter {

Document usecase;
Document application;
DomCentral dc;

ArrayList tasklists;
ArrayList orphans;
    
    public void setUsecase( Document usecase ) {
        this.usecase = usecase;   
    }//end method
    
    public void setApplication( Document application ) {
        this.application = application;
    }//end method

    public void setDomCentral( DomCentral dc ) {
        this.dc = dc;
    }//end method

    public void processDocument() {
        findSeparateTasks();      
    }//end method

    public List getSessions() {
        return tasklists;
    }//end method
    
    public List getOrphans() {
        return orphans;
    }//end method
    
    public void setDomManipulator( IDomManipulator dm )
    {
    	
    }
    
    

    /**
     * Looks in the current DomCentral DomTree Vector and separates out
     * anything which seems like a separate task
     */
    private void findSeparateTasks() {
//        System.out.println("");        
        
        tasklists = new ArrayList();
        orphans = new ArrayList();
        
        //Create some fake DiscreteSessions
        DiscreteSession[] tasks_array = new DiscreteSession[5];
        //Construct the DiscreteSessions
        for (int i = 0; i < tasks_array.length; i++) {
            tasks_array[i] = new DiscreteSession();
        }//end for
        int count = 0;
        Element docnode = usecase.getDocumentElement();
        //Add calls to them
        NodeList calls = docnode.getElementsByTagName( "call" );
        int callsCount = calls.getLength();
        
        int orphan_call = 3;
        
        for ( int i=0; i<callsCount; i++ ) {
            Element call = (Element) calls.item( i );
//            if (count == tasks_array.length) {
            if (count == orphan_call) {
//System.out.println("Orphan call is 3rd call");
//            if (i == calls.getLength()-1) {
//System.out.println("Orphan call is last call");
                //Orphans will be the same as the first task
                orphans.add(call);
                orphan_call = -1;
            } else {
                tasks_array[count].addCall(call);
            }//end if
            count++;
            if (count == tasks_array.length) count = 0;
        }//end for
        //Put them in the proper container (the List)
        for (int i = 0; i < tasks_array.length; i++) {
            tasklists.add(tasks_array[i]);
        }//end for

    }//end method

    
}//end class