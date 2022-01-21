package com.scapatech.sdom.test;

import com.scapatech.sdom.SDOMException;
import com.scapatech.sdom.XMLDoc;
import com.scapatech.sdom.parser.SDOMParser;
import com.scapatech.sdom.task.TaskDoc;

public class SDOMValidatorTest {
    
    public SDOMValidatorTest() {
        
    }
    
    public static void main(String[] args) {
        try {
            SDOMValidatorTest test = new SDOMValidatorTest();
            String args0 = "C:\\LOCAL\\Scapa\\Users\\stefan\\Working\\BUILD_2_0\\projects\\chars_test_tl2";

            String args1 = "C:\\LOCAL\\Scapa\\Users\\stefan\\Working\\BUILD_2_0\\src\\core\\SDOM\\java\\ian_application.xml";
            //test.doTask(args0, true);

            test.doAppXML(args1, true);            
        } catch(SDOMException ex) {
            System.out.println("SOMETHING WENT WRONG ...");
            ex.printStackTrace();
        }
    }

    private void doTask(String file, boolean validate) throws SDOMException {
        SDOMParser parser = new SDOMParser();
        TaskDoc doc1 = (TaskDoc)parser.parseTask(file+".task", validate);
        System.out.println("HERE IS WHAT I GOT FOR TASK:\n"+doc1.getDocumentElement().toString()+"\n\n\n");
        
        parser.writeXMLFile(file+"_write_sdom.task", doc1);
            
        //parser.writeXMLFile("C:\\LOCAL\\taskout.task", doc1);
    }
    
    
    private void doAppXML(String file, boolean validate) throws SDOMException {
        SDOMParser parser = new SDOMParser();
        XMLDoc doc2 = parser.parseAppXml(file, validate);
        System.out.println("HERE IS WHAT I GOT FOR APP:\n"+doc2.getDocumentElement().toString()+"\n\n\n");
    }

}



