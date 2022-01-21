package com.scapatech.sgi.test;

import java.util.List;
import java.util.ArrayList;

import com.scapatech.sgi.SGIMetaDataConstructor;
import com.scapatech.sgi.graph.*;
import com.scapatech.sgi.*;

public class DAGTestMetaDataConstructor implements SGIMetaDataConstructor {
    int v = 0;
   
    public DAGTestMetaDataConstructor(int i) {
        v = i;  
    }
    
    public SGIEntityTemplate[] getSGIEntityTemplates() {
    	return null;	
    } 
      
    public List getPattern() {
        switch(v) {
            case 0 : 
                return getPattern_0();
            case 1 : 
                return getPattern_1();
            case 2 : 
                return getPattern_2();
            default :
                return null;
        }
    }
    
    
    public List getModel() {
        switch(v) {
            case 0 : 
                return getModel_0();
            case 1 : 
                return getModel_1();
            case 2 : 
                return getModel_2();
            default :
                return null;
        }
    }
    
    
    public SGIProblemInstance getSGIProblemInstance() throws SGIException {
    	SGIProblemInstance spi = 
    		new SGIProblemInstance(
    					getPattern(),
    					getModel(),
    					getSGIEntityTemplates() );
    					
    	return spi;	
    }
    
    
    public List getPattern_0() {
        List ls = new ArrayList();
        String p1 = "depth";
        
        MetaDataNode root = new MetaDataNode("DemoHelpDesk");
        MetaDataProperty root_p1 = new MetaDataProperty(p1, "0");
        root.addProperty(root_p1);
        ls.add(root);
        
        MetaDataNode f1 = new MetaDataNode("C1");
        MetaDataProperty f1_p1 = new MetaDataProperty(p1, "1_A");
        f1.addProperty(f1_p1);
        ls.add(f1);
        MetaDataNode f2 = new MetaDataNode("C8");
        MetaDataProperty f2_p1 = new MetaDataProperty(p1, "1_B");
        f2.addProperty(f2_p1);
        ls.add(f2);

        MetaDataNode f1v1 = new MetaDataNode("000001");
        MetaDataProperty f1v1_p1 = new MetaDataProperty(p1, "2");
        f1v1.addProperty(f1v1_p1);
        ls.add(f1v1);
        MetaDataNode f2v1 = new MetaDataNode("Rusty");
        MetaDataProperty f2v1_p1 = new MetaDataProperty(p1, "2");
        f2v1.addProperty(f2v1_p1);
        ls.add(f2v1);
        
        
        MetaDataEdge root_f1 = 
            new MetaDataEdge("1", root.getIndex(), f1.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE, "1");
        ls.add(root_f1);
        MetaDataEdge root_f2 = 
            new MetaDataEdge("2", root.getIndex(), f2.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE, "2");
        ls.add(root_f2);
        MetaDataEdge f1_f1v1 = 
            new MetaDataEdge("3", f1.getIndex(), f1v1.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE, "3");
        ls.add(f1_f1v1);
        MetaDataEdge f2_f2v1 = 
            new MetaDataEdge("4", f2.getIndex(), f2v1.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE, "4");
        ls.add(f2_f2v1);
        
        
        return ls;
    }
    
    public List getModel_0() {
        List ls = new ArrayList();
        String p1 = "depth";
        
        MetaDataNode root = new MetaDataNode("DemoHelpDesk");
        MetaDataProperty root_p1 = new MetaDataProperty(p1, "0");
        root.addProperty(root_p1);
        ls.add(root);
        
        MetaDataNode f1 = new MetaDataNode("C1");
        MetaDataProperty f1_p1 = new MetaDataProperty(p1, "1_A");
        f1.addProperty(f1_p1);
        ls.add(f1);
        MetaDataNode f2 = new MetaDataNode("C8");
        MetaDataProperty f2_p1 = new MetaDataProperty(p1, "1_B");
        f2.addProperty(f2_p1);
        ls.add(f2);

        MetaDataNode f1v1 = new MetaDataNode("000001");
        MetaDataProperty f1v1_p1 = new MetaDataProperty(p1, "2");
        f1v1.addProperty(f1v1_p1);
        ls.add(f1v1);
        MetaDataNode f2v1 = new MetaDataNode("Rusty");
        MetaDataProperty f2v1_p1 = new MetaDataProperty(p1, "2");
        f2v1.addProperty(f2v1_p1);
        ls.add(f2v1);
        
        MetaDataEdge root_f1 = 
            new MetaDataEdge("1", root.getIndex(), f1.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE, "1");
        ls.add(root_f1);
        MetaDataEdge root_f2 = 
            new MetaDataEdge("2", root.getIndex(), f2.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE, "2");
        ls.add(root_f2);
        MetaDataEdge f1_f1v1 = 
            new MetaDataEdge("3", f1.getIndex(), f1v1.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE, "3");
        ls.add(f1_f1v1);
        MetaDataEdge f2_f2v1 = 
            new MetaDataEdge("4", f2.getIndex(), f2v1.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE, "4");
        ls.add(f2_f2v1);
        
        return ls;
    }
    
    
    
    
    
    
    public List getPattern_1() {
        List ls = new ArrayList();
        String p1 = "depth";
        
        MetaDataNode root = new MetaDataNode("DemoHelpDesk");
        MetaDataProperty root_p1 = new MetaDataProperty(p1, "0");
        root.addProperty(root_p1);
        ls.add(root);
        
        MetaDataNode f1 = new MetaDataNode("C1");
        MetaDataProperty f1_p1 = new MetaDataProperty(p1, "1_A");
        f1.addProperty(f1_p1);
        ls.add(f1);
        MetaDataNode f2 = new MetaDataNode("C8");
        MetaDataProperty f2_p1 = new MetaDataProperty(p1, "1_B");
        f2.addProperty(f2_p1);
        ls.add(f2);

        MetaDataNode f1v1 = new MetaDataNode("000001");
        MetaDataProperty f1v1_p1 = new MetaDataProperty(p1, "2");
        f1v1.addProperty(f1v1_p1);
        ls.add(f1v1);
        MetaDataNode f2v1 = new MetaDataNode("Rusty");
        MetaDataProperty f2v1_p1 = new MetaDataProperty(p1, "2");
        f2v1.addProperty(f2v1_p1);
        ls.add(f2v1);
        
        MetaDataNode r1 = new MetaDataNode("1");
        MetaDataProperty r1_p1 = new MetaDataProperty(p1, "3");
        r1.addProperty(r1_p1);
        ls.add(r1);
        
        MetaDataEdge root_f1 = 
            new MetaDataEdge("1", root.getIndex(), f1.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE, "1");
        ls.add(root_f1);
        MetaDataEdge root_f2 = 
            new MetaDataEdge("2", root.getIndex(), f2.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE, "2");
        ls.add(root_f2);
        MetaDataEdge f1_f1v1 = 
            new MetaDataEdge("3", f1.getIndex(), f1v1.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE, "3");
        ls.add(f1_f1v1);
        MetaDataEdge f2_f2v1 = 
            new MetaDataEdge("4", f2.getIndex(), f2v1.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE, "4");
        ls.add(f2_f2v1);
        MetaDataEdge f1v1_r1 = 
            new MetaDataEdge("5", f1v1.getIndex(), r1.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE, "5");
        ls.add(f1v1_r1);
        MetaDataEdge f2v1_r1 = 
            new MetaDataEdge("6", f2v1.getIndex(), r1.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE, "6");
        ls.add(f2v1_r1);
        
        
        return ls;
    }
    
    public List getModel_1() {
        List ls = new ArrayList();
        String p1 = "depth";
        
        MetaDataNode root = new MetaDataNode("DemoHelpDesk");
        MetaDataProperty root_p1 = new MetaDataProperty(p1, "0");
        root.addProperty(root_p1);
        ls.add(root);
        
        MetaDataNode f1 = new MetaDataNode("C1");
        MetaDataProperty f1_p1 = new MetaDataProperty(p1, "1_A");
        f1.addProperty(f1_p1);
        ls.add(f1);
        MetaDataNode f2 = new MetaDataNode("C8");
        MetaDataProperty f2_p1 = new MetaDataProperty(p1, "1_B");
        f2.addProperty(f2_p1);
        ls.add(f2);

        MetaDataNode f1v1 = new MetaDataNode("000001");
        MetaDataProperty f1v1_p1 = new MetaDataProperty(p1, "2");
        f1v1.addProperty(f1v1_p1);
        ls.add(f1v1);
        MetaDataNode f2v1 = new MetaDataNode("Rusty");
        MetaDataProperty f2v1_p1 = new MetaDataProperty(p1, "2");
        f2v1.addProperty(f2v1_p1);
        ls.add(f2v1);
        
        MetaDataNode r1 = new MetaDataNode("1");
        MetaDataProperty r1_p1 = new MetaDataProperty(p1, "3");
        r1.addProperty(r1_p1);
        ls.add(r1);
        
        MetaDataEdge root_f1 = 
            new MetaDataEdge("1", root.getIndex(), f1.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE, "1");
        ls.add(root_f1);
        MetaDataEdge root_f2 = 
            new MetaDataEdge("2", root.getIndex(), f2.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE, "2");
        ls.add(root_f2);
        MetaDataEdge f1_f1v1 = 
            new MetaDataEdge("3", f1.getIndex(), f1v1.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE, "3");
        ls.add(f1_f1v1);
        MetaDataEdge f2_f2v1 = 
            new MetaDataEdge("4", f2.getIndex(), f2v1.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE, "4");
        ls.add(f2_f2v1);
        MetaDataEdge f1v1_r1 = 
            new MetaDataEdge("5", f1v1.getIndex(), r1.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE, "5");
        ls.add(f1v1_r1);
        MetaDataEdge f2v1_r1 = 
            new MetaDataEdge("6", f2v1.getIndex(), r1.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE, "6");
        ls.add(f2v1_r1);
        
        
        return ls;
    }
    
    
    
    public List getPattern_2() {
        List ls = new ArrayList();
        String p1 = "depth";
        
        /*
        MetaDataNode root = new MetaDataNode("DemoHelpDesk");
        MetaDataProperty root_p1 = new MetaDataProperty(p1, "0");
        root.addProperty(root_p1);
        ls.add(root);
        */
        MetaDataNode f1 = new MetaDataNode("C1");
        MetaDataProperty f1_p1 = new MetaDataProperty(p1, "1_A");
        f1.addProperty(f1_p1);
        ls.add(f1);
        MetaDataNode f2 = new MetaDataNode("C8");
        MetaDataProperty f2_p1 = new MetaDataProperty(p1, "1_B");
        f2.addProperty(f2_p1);
        ls.add(f2);

        MetaDataNode f1v1 = new MetaDataNode("000001");
        MetaDataProperty f1v1_p1 = new MetaDataProperty(p1, "2");
        f1v1.addProperty(f1v1_p1);
        ls.add(f1v1);
        MetaDataNode f2v1 = new MetaDataNode("Rusty");
        MetaDataProperty f2v1_p1 = new MetaDataProperty(p1, "2");
        f2v1.addProperty(f2v1_p1);
        ls.add(f2v1);
        
        MetaDataNode r1 = new MetaDataNode("1");
        MetaDataProperty r1_p1 = new MetaDataProperty(p1, "3");
        r1.addProperty(r1_p1);
        ls.add(r1);
        
        /*
        MetaDataEdge root_f1 = 
            new MetaDataEdge("1", root.getIndex(), f1.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE);
        ls.add(root_f1);
        MetaDataEdge root_f2 = 
            new MetaDataEdge("2", root.getIndex(), f2.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE);
        ls.add(root_f2);
        */
        MetaDataEdge f1_f1v1 = 
            new MetaDataEdge("3", f1.getIndex(), f1v1.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE, "3");
        ls.add(f1_f1v1);
        MetaDataEdge f2_f2v1 = 
            new MetaDataEdge("4", f2.getIndex(), f2v1.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE, "4");
        ls.add(f2_f2v1);
        MetaDataEdge f1v1_r1 = 
            new MetaDataEdge("5", f1v1.getIndex(), r1.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE, "5");
        ls.add(f1v1_r1);
        MetaDataEdge f2v1_r1 = 
            new MetaDataEdge("6", f2v1.getIndex(), r1.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE, "6");
        ls.add(f2v1_r1);
        
        
        return ls;
    }
    
    public List getModel_2() {
        List ls = new ArrayList();
        String p1 = "depth";
        
        /*
        MetaDataNode root = new MetaDataNode("DemoHelpDesk");
        MetaDataProperty root_p1 = new MetaDataProperty(p1, "0");
        root.addProperty(root_p1);
        ls.add(root);
        */
        MetaDataNode f1 = new MetaDataNode("C1");
        MetaDataProperty f1_p1 = new MetaDataProperty(p1, "1_A");
        f1.addProperty(f1_p1);
        ls.add(f1);
        MetaDataNode f2 = new MetaDataNode("C8");
        MetaDataProperty f2_p1 = new MetaDataProperty(p1, "1_B");
        f2.addProperty(f2_p1);
        ls.add(f2);

        MetaDataNode f1v1 = new MetaDataNode("000001");
        MetaDataProperty f1v1_p1 = new MetaDataProperty(p1, "2");
        f1v1.addProperty(f1v1_p1);
        ls.add(f1v1);
        MetaDataNode f2v1 = new MetaDataNode("Rusty");
        MetaDataProperty f2v1_p1 = new MetaDataProperty(p1, "2");
        f2v1.addProperty(f2v1_p1);
        ls.add(f2v1);
        
        MetaDataNode r1 = new MetaDataNode("1");
        MetaDataProperty r1_p1 = new MetaDataProperty(p1, "3");
        r1.addProperty(r1_p1);
        ls.add(r1);
        /*
        MetaDataEdge root_f1 = 
            new MetaDataEdge("1", root.getIndex(), f1.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE);
        ls.add(root_f1);
        MetaDataEdge root_f2 = 
            new MetaDataEdge("2", root.getIndex(), f2.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE);
        ls.add(root_f2);
        */
        MetaDataEdge f1_f1v1 = 
            new MetaDataEdge("3", f1.getIndex(), f1v1.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE, "3");
        ls.add(f1_f1v1);
        MetaDataEdge f2_f2v1 = 
            new MetaDataEdge("4", f2.getIndex(), f2v1.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE, "4");
        ls.add(f2_f2v1);
        MetaDataEdge f1v1_r1 = 
            new MetaDataEdge("5", f1v1.getIndex(), r1.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE, "5");
        ls.add(f1v1_r1);
        MetaDataEdge f2v1_r1 = 
            new MetaDataEdge("6", f2v1.getIndex(), r1.getIndex(), MetaDataEdge.DIRECTION_TYPE_NONE, "6");
        ls.add(f2v1_r1);
        
        
        return ls;
    }
}