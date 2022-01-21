package com.scapatech.sdom.test;

import com.scapatech.sdom.*;
import com.scapatech.sdom.task.*;
import com.scapatech.sdom.parser.*;
import com.scapatech.sdom.validate.*;
import java.io.*;

public class SDOMTest {
    
    public SDOMTest() {
        
    }
    
    public static void main(String[] args) {
        try {
            SyntaxException sy = new SyntaxException(new StringElement(), new UniqueElement(), 106);
            System.out.println(sy.getMessage());
            
            
            String streamString = "a quote \" and a tab \t and a newline \n and and a backspace \b and a formfeed \f and a return \r and a ampersand & and lt < and gt > a ' apos";  
            String xmlString;
            
            XMLCharacterHandler xch = XMLCharacterHandlerFactory.getXMLCharacterHandler("1.0");
            xmlString = xch.encodeElementValue(streamString);
            
            System.out.println("STREAM: "+streamString+"\nbecomes\nXML: "+xmlString);
            
            String xml1 = "\" ty kjkj \"";
            String xml2 = " 6  \" ty kjkj \"   ";
            String xml3 = "   ty kjkj \"   ";
            String xml4 = "   \" ty \" fff \" kjkj \"   ";
            String xml5 = "  \"\" ty kjkj \"\"   ";
            String xml6 = "   \" ty kjkj \"   ";
            
            System.out.println("\nXML: >"+xml1+"<\ndecodes to\n>"+xch.decodeElementValue(xml1)+"<");
            System.out.println("\nXML: >"+xml2+"<\ndecodes to\n>"+xch.decodeElementValue(xml2)+"<");
            System.out.println("\nXML: >"+xml3+"<\ndecodes to\n>"+xch.decodeElementValue(xml3)+"<");
            System.out.println("\nXML: >"+xml4+"<\ndecodes to\n>"+xch.decodeElementValue(xml4)+"<");
            System.out.println("\nXML: >"+xml5+"<\ndecodes to\n>"+xch.decodeElementValue(xml5)+"<");
            System.out.println("\nXML: >"+xml6+"<\ndecodes to\n>"+xch.decodeElementValue(xml6)+"<");
            
            System.out.println("ENCODING: "+System.getProperty("file.encoding"));
            try {
            String teststr = "x";
            String esc = ""+'\\';
            byte[] escb = esc.getBytes();
            byte[] unic = teststr.getBytes();
            
            byte[] newStr = new byte[escb.length+unic.length];
            
            System.arraycopy(escb, 0, newStr, 0, escb.length);
            System.arraycopy(unic, 0, newStr, escb.length, unic.length);
            
            String uniStr = new String(newStr, "UTF8");
            System.out.println(uniStr);
            } catch(Exception ex) {
              ex.printStackTrace();   
            }
            writeCharVars(true);
            readFileByLine();
            readFileByChar();
            
            System.out.println("1) A tab: \t and a newline \n and an e\be and a single quote \'");
            System.out.println("");
            System.out.println("2) A tab: \\t and a newline \\n and an e\\be and a single quote \\'");
            System.out.println("");
            
            
            SDOMTest test = new SDOMTest();
            SDOMParser parser = new SDOMParser();
            TaskDoc doc1 = (TaskDoc)parser.parseTask(args[0], false);
            System.out.println("HERE IS WHAT I GOT FOR TASK:\n"+doc1.getDocumentElement().toString()+"\n\n\n");
            //parser.writeXMLFile("C:\\LOCAL\\taskout.task", doc1.getDocumentElement().toString());
            
            parser.writeXMLFile("C:\\LOCAL\\taskout.task", doc1);
            
            //XMLDoc doc2 = parser.parseAppXml(args[1], false);
            //System.out.println("HERE IS WHAT I GOT FOR APP:\n"+doc2.getDocumentElement().toString()+"\n\n\n");
        
        } catch(SDOMException ex) {
            System.out.println("SOMETHING WENT WRONG ...");
            ex.printStackTrace();
        }
    }
    
    
    private static void readFileByLine() {
        try {
            BufferedReader reader = new BufferedReader( new FileReader ("C:\\LOCAL\\esc.txt") );
            System.out.println("OK MATEY BOY, HERE IT IS BY LINE: \n ****************"); 
            String s;
            while ((s = reader.readLine()) != null) {
            System.out.println(s);
            }
            reader.close();
            System.out.println("\n****************"); 
        } catch(IOException ex) {
            ex.printStackTrace();
        }
    }
    
    private static void readFileByChar() {
        try {
            BufferedReader reader = new BufferedReader( new FileReader ("C:\\LOCAL\\esc.txt") );
            System.out.println("OK MATEY BOY, HERE IT IS BY CHAR: \n ****************"); 
            int s;
            while ((s = reader.read()) != -1) {
            System.out.println(">>"+(char)s+"<<");
            }
            reader.close();
            System.out.println("\n****************"); 
        } catch(IOException ex) {
            ex.printStackTrace();
        }
    }
    
    private static void writeCharVars(boolean charWise) {
        try {
            BufferedWriter writer = 
                new BufferedWriter (
                        new FileWriter("C:\\LOCAL\\nonesc.txt") );
            String s = "A tab: \t and a newline \n and an e\re and a single quote \'";
            if (charWise) {
               char[] sc = s.toCharArray();
               for (int i = 0; i < sc.length; i++) {
                  writer.write((int)sc[i]);
               }
            } else {
               writer.write(s);
            }
            writer.close();
        } catch(IOException ex) {
            ex.printStackTrace();
        }
        
        try {
            BufferedWriter writer = 
                new BufferedWriter (
                        new FileWriter("C:\\LOCAL\\esc.txt") );
            String s = "A tab: \\t and a newline \\n and an e\\re and a single quote \\'";
            if (charWise) {
               char[] sc = s.toCharArray();
               for (int i = 0; i < sc.length; i++) {
                  writer.write((int)sc[i]);
               }
            } else {
               writer.write(s);
            }
            writer.close();
        } catch(IOException ex) {
            ex.printStackTrace();
        }
        
        try {
            //String s = "A tab: \u0000 and a newline \\u0A and a carriage return \\u0D and ...";
            String s = "Æ æ \u0182 \u00A5 ? 1: \u0001 and 2: \u0002 \u0038 \n \u0060 \u21B5 \u0085 and 3: \u0003";
            System.out.println("UNICODES: \n"+s);
            BufferedWriter writer = 
                new BufferedWriter (
                        new FileWriter("C:\\LOCAL\\unicode.txt") );
            writer.write(s);
            writer.close();
        } catch(IOException ex) {
            ex.printStackTrace();
        }
    }
    
    /*
    public static void main(String[] args) {
        try {   
           Namespace ns = new Namespace("scapa", "http://www.scapatech.com");
           QName qn1 = new QName("usecase", ns);   
           Element ue1 = new UsecaseElement(qn1, null);
           TaskDoc td = new TaskDoc(ue1, "2.0");

           //td.validatingSyntax(false);

           Element ue2 = new UsecaseElement(qn1, ue1);
           ue1.addChild(ue2);
           QName qn2 = new QName("fooAttr", ns);
           ue1.addAttribute(new Attribute(qn2, "someValue", ue1));
           
        } catch(SDOMException ex) {
            ex.printStackTrace();
        }
    }
    */
}
