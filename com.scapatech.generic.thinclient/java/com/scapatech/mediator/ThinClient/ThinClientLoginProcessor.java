package com.scapatech.mediator.ThinClient;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.controller.mediator.MediatorAbandonException;
import com.scapatech.controller.mediator.MediatorAdapter;
import com.scapatech.controller.mediator.MediatorDomException;
import com.scapatech.testeditor.TestEditorPlugin;

public class ThinClientLoginProcessor extends MediatorAdapter
{    
    private Document use = null;
    private Document app = null;
    
    public ThinClientLoginProcessor()
    {
    }

    /** The execute method performs the real work of the framework.
     */
    public void execute() throws MediatorDomException, MediatorAbandonException
    {        
        if(parameters.length != 0)
        {
            throw new MediatorDomException(TestEditorPlugin.getString("THIN_CLI_LOG_PROC_MED_EXCP_WRONG_NO_PAR"));
        }        

        domCentral.addDomManipulator(this);
        domCentral.requestLock(this);
        app = domCentral.getApplication();       
        use = domCentral.getUsecase(this);        
        
        NodeList declareList = use.getElementsByTagName("declare");                
        NodeList executeList = use.getElementsByTagName("execute");
        
        if(declareList.getLength() != 1)
        {
	        domCentral.releaseLockWithoutUpdate(this);
            domCentral.removeDomManipulator(this);    
            throw new MediatorDomException(TestEditorPlugin.getString("THIN_CLI_LOG_PROC_MED_EXCP_MORE_DECL"));
        }

        if(executeList.getLength() != 1)
        {
	        domCentral.releaseLockWithoutUpdate(this);
            domCentral.removeDomManipulator(this);    
            throw new MediatorDomException(TestEditorPlugin.getString("THIN_CLI_LOG_PROC_MED_EXCP_MORE_EXEC"));
        }
        
        Element declare = (Element)declareList.item(0);
        Element execute = (Element)executeList.item(0);
        
        NodeList callList = execute.getElementsByTagName("call");
        
        boolean foundStartUpEx = false;
        
        for(int i = 0; i < callList.getLength(); i++)
        {
            Element call = (Element)callList.item(i);                    
            String name = call.getAttribute("procedure");

            if(name.equalsIgnoreCase("ThinClientStartupEx"))
            {
                foundStartUpEx = true;       
	        }                        
        }        
        
        NodeList groupList = declare.getElementsByTagName("group");
        
        for(int i = 0; i < groupList.getLength(); i++)
        {
            Element group = (Element)groupList.item(i);                    
            String name = group.getAttribute("name");

            if(name.equalsIgnoreCase("users"))
            {
	            domCentral.releaseLockWithoutUpdate(this);
                domCentral.removeDomManipulator(this);    
                throw new MediatorDomException(TestEditorPlugin.getString("THIN_CLI_LOG_PROC_MED_EXCP_GROUP_EXIST"));
            }
            if(foundStartUpEx)
            {
                if(name.equalsIgnoreCase("keystrokes"))
                {
	                domCentral.releaseLockWithoutUpdate(this);
                    domCentral.removeDomManipulator(this);    
                    throw new MediatorDomException(TestEditorPlugin.getString("THIN_CLI_LOG_PROC_MED_EXCP_KEYS_EXIST"));
                }
            }
            
        }
                
        Element group = use.createElement("group");
        group.setAttribute("name", "users");

        Element picker = use.createElement("picker");

        Element index = use.createElement("index");
        index.setAttribute("wraps", "no");
                
        picker.appendChild(index);
        group.appendChild(picker);
        
        Element firstChild = (Element)declare.getFirstChild();

        if(firstChild ==  null)
        {
	        domCentral.releaseLockWithoutUpdate(this);
            domCentral.removeDomManipulator(this);    
            throw new MediatorDomException(TestEditorPlugin.getString("THIN_CLI_LOG_PROC_MED_EXCP_NO_PARAM"));
        }        
        
        declare.insertBefore(group, firstChild);
        
        if(foundStartUpEx)
        {
            Element keystrokesGroup = use.createElement("group");
            keystrokesGroup.setAttribute("name", "keystrokes");            

            Element keystrokesPicker = use.createElement("picker");

            Element keystrokesIndex = use.createElement("index");

            keystrokesIndex.setAttribute("wraps", "no");
                    
            keystrokesPicker.appendChild(keystrokesIndex);
            keystrokesGroup.appendChild(keystrokesPicker);
            
            firstChild = (Element)declare.getFirstChild();

            if(firstChild ==  null)
            {
	            domCentral.releaseLockWithoutUpdate(this);
                domCentral.removeDomManipulator(this);    
                throw new MediatorDomException(TestEditorPlugin.getString("THIN_CLI_LOG_PROC_MED_EXCP_NO_PARAM"));
            }        
            
            declare.insertBefore(keystrokesGroup, firstChild);        
        }
        
        NodeList parameterList = declare.getElementsByTagName("parameter");
        
        int userCount = 0;
        int passwordCount = 0;
        int keystrokesCount = 0;
                
        for(int i = 0; i < parameterList.getLength(); i++)
        {
            Element parameter = (Element)parameterList.item(i);                    
            String complex = parameter.getAttribute("type");
            
            if(complex.equalsIgnoreCase("ThinClient_USER"))
            {
                parameter.setAttribute("group", "users");
                userCount++;
            }                        

            else if(complex.equalsIgnoreCase("ThinClient_PASSWORD"))
            {
                parameter.setAttribute("group", "users");
                passwordCount++;
            }                        

            else if(complex.equalsIgnoreCase("ThinClient_KEYSTROKES"))
            {
                parameter.setAttribute("group", "keystrokes");
                keystrokesCount++;
            }                                
        }
        
        if((userCount != 1))
        {
	        domCentral.releaseLockWithoutUpdate(this);
            domCentral.removeDomManipulator(this);    
            throw new MediatorDomException(TestEditorPlugin.getString("THIN_CLI_LOG_PROC_MED_EXCP_PAR_DEFINED"));            
        }

        if((passwordCount != 1))
        {
	        domCentral.releaseLockWithoutUpdate(this);
            domCentral.removeDomManipulator(this);    
            throw new MediatorDomException(TestEditorPlugin.getString("THIN_CLI_LOG_PROC_MED_EXCP_PAS_DEFINED"));            
        }

        if(foundStartUpEx)
        {
            if((keystrokesCount != 1))
            {
	            domCentral.releaseLockWithoutUpdate(this);
                domCentral.removeDomManipulator(this);    
                throw new MediatorDomException(TestEditorPlugin.getString("THIN_CLI_LOG_PROC_MED_EXCP_KEY_DEFINED"));            
            }
        }
                
	    domCentral.releaseLockWithUpdate(this);
        domCentral.removeDomManipulator(this);    
    }    
}
