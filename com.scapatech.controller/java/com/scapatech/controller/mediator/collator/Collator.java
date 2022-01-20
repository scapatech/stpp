package com.scapatech.controller.mediator.collator;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.Vector;

import org.w3c.dom.Comment;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.w3c.dom.Text;

import com.scapatech.controller.mediator.MediatorStrings;

/** 
 *	Collator is the class which receives interceptor events from the connectors
 *  and collates the events into application invocations which are stored in a
 *  usecase document.
 */
public class Collator implements InterceptListener
{   
    private Vector<ServiceInterceptEvent> requestQueue = new Vector<ServiceInterceptEvent>();
    private Hashtable<String, Hashtable<Integer, Hashtable<Integer, ServiceInterceptEvent>>> machines = new Hashtable<String, Hashtable<Integer, Hashtable<Integer, ServiceInterceptEvent>>>();
    
    private Document application;
    private Document usecase;
    private IInterceptorMediator controllingMediator;
    private String m_connector;
    
    /** Constructs a collator which is part of the given framework. The collator
     *  will collate events from the interface(s) of the given application and
     *  store the collated invocation sequence in the given usecase.
     * @param application application document (in)
     * @param usecase     usecase document (out)
     * @param framework   the framework of which the collator is part
     */
    public Collator(Document application, Document usecase, IInterceptorMediator framework)
    {
        this.application = application;                
        this.usecase = usecase;        
        this.controllingMediator = framework;
        
		m_connector = application.getDocumentElement().getAttribute("name");
    }
                
    /** Translates a Service Request event and Service Responded Event pair into
     *  an invocation and records the invocation at the end of the usecase document.
     * @param request     the Service Requested event (in)
     * @param respond     the Service Responded vent (in)
     * @param procedureTable table of procedures in found application document (in)
     * @param contextTable table of contexts found in application document (in)
     */
    public synchronized void updateUsecaseDocument(ServiceRequestedInterceptEvent request, ServiceRespondedInterceptEvent response, Hashtable<String, Element> procedureTable, Hashtable<String, Element> contextTable) throws CollatorException
    {
        NodeList executeList = usecase.getDocumentElement().getElementsByTagName("execute");
        
        String baseVersion, connectorVersion;
        try
        {
        	baseVersion = application.getDocumentElement().getAttribute("baseVersion");
        	connectorVersion = application.getDocumentElement().getAttribute("connectorVersion");
        }
        catch(Exception ex) 
        {
        	throw new CollatorException(ex.getMessage());	
        }
        
        if (baseVersion == null || baseVersion.equals("") || connectorVersion == null || connectorVersion.equals(""))
        	throw new CollatorException(MediatorStrings.getString("COLLATOR_EXCP_INVL_APP_DOC"));
        
        usecase.getDocumentElement().setAttribute("baseVersion", baseVersion);
        usecase.getDocumentElement().setAttribute("connectorVersion", connectorVersion);
        
        Element execute = (Element) executeList.item(0);
        
        InterceptByteArrayInputStream inArguments = createInputStream(request.getRequestArguments());
         
        InterceptByteArrayInputStream outArguments = response == null ? null : createInputStream(response.getResponseArguments());

        Element call = usecase.createElement("call");

		Timestamp startTime = new Timestamp(request.getTimeStamp());
		Timestamp endTime = null;
		long duration = 0;
		
        if (response != null)
        {
        	endTime = new Timestamp(response.getTimeStamp());

        	duration = response.getTimeStamp() - request.getTimeStamp();
        }	

        String methodName = request.getMethod();
        
        Element procedure = procedureTable.get(methodName);

        if(procedure != null)
        {                
            call.setAttribute("procedure",methodName);
            if (startTime != null && endTime != null) {
            	call.setAttribute("startTime", startTime.toString());
            	call.setAttribute("endTime", endTime.toString());
            }
            call.setAttribute("duration",String.valueOf(duration));
            if (response != null)
            {
            	call.setAttribute("return",String.valueOf(response.getStatus()));
            }
            else
            {
            	call.setAttribute("return","0");
            }	
        
            NodeList arguments = procedure.getElementsByTagName("argument");
            int argsCount = arguments.getLength();
            
            for(int j=0; j<argsCount; j++)
            {
                Element argument = (Element)arguments.item(j);                    
                String intent = argument.getAttribute("intent");
                if(intent.equals(""))
                    intent = "in";
                
                String type = argument.getAttribute("type");
                
                // this should not happen in TL2, so no harm in leaving it
                if (type.equals("context"))
                {
                    String contextString = argument.getAttribute("context");
                    Element contextElement = contextTable.get(contextString);
                    
                    if (contextElement == null)
                        throw new CollatorException(MediatorStrings.getString("COLLATOR_EXCP_FATAL_ERROR_CANT_FIND_CONTX")+" " + contextString);
                    
                    type = contextElement.getAttribute("type");
                }
                
                if(!type.equalsIgnoreCase("string"))
                {
	                // we can't yet read complex types WITH fields from a byte 
	                // stream, so let's throw an exception; if the complex type has
	                // no fields we can pretend its an opaque and read it as such
	                try
	                {
	                	com.scapatech.utils.type.TypeHelper typeHelper = new com.scapatech.utils.type.TypeHelper(application);
	                	
	                	if (typeHelper.isValidComplexType(type))
	                	{
	                		if (!typeHelper.hasFields(type))
	                			type = "opaque";	
	                		else
	                			throw new CollatorException(MediatorStrings.getString("COLLATOR_EXCP_DESER_COMPLX_TYPE")+type+MediatorStrings.getString("COLLATOR_EXCP_WITH_FIELDS"));
	                	}
	                }
	                catch(com.scapatech.utils.type.TypeHelperException ex) 
	                {
	                	throw new CollatorException(ex.getMessage());	
	                }
                }
                
                //Element describeIt = (Element)argument.getFirstChild();
                //System.out.println("Doing "+j+":"+describeIt);
                               
              	Element data = createArgumentElement(type, intent, inArguments, outArguments, methodName);
                	
                call.appendChild(data);                                     
            }
                
            if (outArguments != null)
            {
            	if((inArguments.available() != 0) || (outArguments.available() != 0))
            	{
                	if(inArguments.available() != 0)
                	{
                		if (procedure.getAttribute("argLength").equalsIgnoreCase("variable"))
                		{
                			while(inArguments.available() > 0)
                			{
                              	Element data = createExtraArgumentElement("string", "in", inArguments, outArguments, methodName);
                           	
                              	call.appendChild(data);                                     
                			}
                		}
                		else
                			throw new CollatorException(MediatorStrings.getString("COLLATOR_EXCP_TRACE_SERIAL_ERROR") + methodName + "].");
                	}
                	else
                		throw new CollatorException(MediatorStrings.getString("COLLATOR_EXCP_TRACE_SERIAL_ERROR") + methodName + "].");
            	}
            }
            else
            {
            	if(inArguments.available() != 0)
            	{
            		if (procedure.getAttribute("argLength").equalsIgnoreCase("variable"))
            		{
            			while(inArguments.available() > 0)
            			{
                          	Element data = createExtraArgumentElement("string", "in", inArguments, outArguments, methodName);
                       	
                          	call.appendChild(data);                                     
            			}
            		}
            		else
            			throw new CollatorException(MediatorStrings.getString("COLLATOR_EXCP_TRACE_SERIAL_ERROR") + methodName + "].");
            	}
			}            	

            execute.appendChild(call);
        }
        
        else
        {        
            Comment comment = usecase.createComment(" "+MediatorStrings.getString("COLLATOR_CREATE_COMMENT_METHOD")+" " + request.getMethod() +" "+ MediatorStrings.getString("COLLATOR_CREATE_COMMENT_METHOD1")+" ");
            execute.appendChild(comment);
        }
    }
    
    private InterceptByteArrayInputStream createInputStream(byte [] bytes) throws CollatorException
    {
		try
		{
	    	if (m_connector.equalsIgnoreCase("com.scapatech.generic.http_1_1"))
	    		return (InterceptByteArrayInputStream)controllingMediator.createObject("com.scapatech.collator.http_1_1.HTTPInterceptByteArrayInputStream", bytes);
	    	else if (m_connector.equalsIgnoreCase("com.scapatech.arsystem.midtier"))
	    		return (InterceptByteArrayInputStream)controllingMediator.createObject("com.scapatech.collator.arsystemmidtier.HTTPInterceptByteArrayInputStream", bytes);
	        else if (m_connector.equalsIgnoreCase("com.scapatech.generic.web"))
	        	return (InterceptByteArrayInputStream)controllingMediator.createObject("com.scapatech.web.collator.WebInterceptByteArrayInputStream", bytes);
	        else
	        	return new InterceptByteArrayInputStream(bytes);
		}
		catch (Throwable t)
		{								
			throw new CollatorException(t.getMessage());
		}
    }
    
    /** Creates an argument value (data) element for insertion into the usecase document.
     * @param type the argument type (in)
     * @param intent the argument intent (in)
     * @param inArguments the input values of arguments from the Service Requested event
     * @param outArguments the output values of arguments from the Service Responded event
     * @param methodName the name of the method of which this is an argument (in)
     */
    private Element createArgumentElement(String type, String intent, InterceptByteArrayInputStream inArguments, InterceptByteArrayInputStream outArguments, String methodName) throws CollatorException
    {        
        Element data = usecase.createElement("data");
        
        if(intent.equalsIgnoreCase("in") || intent.equalsIgnoreCase("inout"))
        {
            String value = "";
            try
            {
                value = inArguments.typeToString(type);
                
                //System.out.println("AND the value is: "+value);
            }
            
            catch(InterceptByteArrayInputStreamException e)
            {
                throw new CollatorException(e.getClass().getName() + " [" + methodName + "]" + e.getMessage());
            }

            Element in = usecase.createElement("in");
            Text text = usecase.createTextNode(value);
            in.appendChild(text);
            data.appendChild(in);
        }
        
        if(intent.equalsIgnoreCase("out") || intent.equalsIgnoreCase("inout"))
        {
            String value = "";
            try
            {
                if (outArguments != null)
                {
                	value = outArguments.typeToString(type);
                }
                else
                {
                	value = "0";
                }	
            }

            catch(InterceptByteArrayInputStreamException e)
            {
                throw new CollatorException(e.getClass().getName() + " [" + methodName + "]" + e.getMessage());
            }
            
            Element out = usecase.createElement("out");
            Text text = usecase.createTextNode(value);
            out.appendChild(text);
            data.appendChild(out);
        }
        
        return data;
    }
    
    private Element createExtraArgumentElement(String type, String intent, InterceptByteArrayInputStream inArguments, InterceptByteArrayInputStream outArguments, String methodName) throws CollatorException
	{
    	Element e = createArgumentElement(type, intent, inArguments, outArguments, methodName);
    	e.setAttribute("type", type);
    	
    	return e;
	}
    
    /** Handles an incoming interceptor events. This can be a Service Requested event, or
     *  a Service Responded event, or a Terminated event which indicates that interception
     *  was terminated.
     * @param event the incoming interceptor event (in)
     */

    public synchronized void processEvent(InterceptEvent event)
    {        
        if(event instanceof ServiceRequestedInterceptEvent)
        {
        	String description = ((ServiceRequestedInterceptEvent)event).getMethod();
        	
        	if (((ServiceRequestedInterceptEvent)event).getDescription().length() > 0)
        		description += " (" + ((ServiceRequestedInterceptEvent)event).getDescription() + ")";
        		
       		controllingMediator.displayStatus(MediatorStrings.getString("COLLATOR_DISP_STATUS_CAPTURED") + " " + description);
        		
        	//framework.displayStatus(TestEditorPlugin.getString("COLLATOR_DISP_STATUS_CAPTURED")+" " + ((ServiceRequestedInterceptEvent)event).getMethod() + " " + ((ServiceRequestedInterceptEvent)event).getDescription());
            requestQueue.addElement((ServiceInterceptEvent)event);
        }

        else if(event instanceof ServiceRespondedInterceptEvent)
        {
            ServiceRespondedInterceptEvent sriEvent = (ServiceRespondedInterceptEvent) event;
            
            String ethernetAddress = event.getEthernetAddress();
            
            Hashtable<Integer, Hashtable<Integer, ServiceInterceptEvent>> processes = machines.get(ethernetAddress);
            
            if (processes == null)
                machines.put(ethernetAddress, processes = new Hashtable<Integer, Hashtable<Integer, ServiceInterceptEvent>>());
            
            Integer processID = new Integer(event.getProcessID());
            
            Hashtable<Integer, ServiceInterceptEvent> responseQueue = processes.get(processID);
            
            if (responseQueue == null)
                processes.put(processID, responseQueue = new Hashtable<Integer, ServiceInterceptEvent>());
            
            responseQueue.put(new Integer(sriEvent.getIdent()), sriEvent);            
        }

        else if(event instanceof InterceptorTerminatedInterceptEvent)
        {
            controllingMediator.terminateWithError(((InterceptorTerminatedInterceptEvent)event).getMessage());
        }
        
        else
        {
            controllingMediator.displayError(MediatorStrings.getString("COLLATOR_DISP_ERROR_EVT_NOT_HANDLED"));
        }
    }

    /** Collates the stored sequences of events and translates into the sequence of
     *  application procedure invocations, storing the invocations in the usecase document.
     */

    public void collate() throws CollatorException
    {       
        Hashtable<String, Element> procedureTable = new Hashtable<String, Element>();
        Hashtable<String, Element> contextTable = new Hashtable<String, Element>();
        
        Element root = application.getDocumentElement();
        
        NodeList procedures = root.getElementsByTagName("procedure");
        int proceduresCount = procedures.getLength();
        for(int i=0; i<proceduresCount; i++)
        {
            Element procedure = (Element)procedures.item(i);
            procedureTable.put(procedure.getAttribute("name"), procedure);
        }
                
        NodeList contexts = root.getElementsByTagName("context");
        int contextsCount = contexts.getLength();
        for(int i=0; i<contextsCount; i++)
        {
            Element context = (Element)contexts.item(i);
            contextTable.put(context.getAttribute("name"), context);
        }
                
        ServiceInterceptEvent previousResponse = null;
        
        ArrayList<String> unResponded = new ArrayList<String>();
        
        int numRequests = requestQueue.size();
        
        for(int i=0; i<numRequests; i++)
        {
            ServiceInterceptEvent request = requestQueue.elementAt(i);
            ServiceInterceptEvent response = machines.get(request.getEthernetAddress()).get(new Integer(request.getProcessID())).get(new Integer(request.getIdent()));
            
            addWaitElement(request, previousResponse);
            
            if( response == null)
            {
            	unResponded.add(((ServiceRequestedInterceptEvent)request).getMethod() + " "+MediatorStrings.getString("COLLATOR_API_CALL_NO")+" " + (i+1) + ")");
                
                updateUsecaseDocument((ServiceRequestedInterceptEvent)request, null, procedureTable, contextTable);
            }
            else
            {
                previousResponse = response;
                
                updateUsecaseDocument((ServiceRequestedInterceptEvent)request,(ServiceRespondedInterceptEvent)response, procedureTable, contextTable);   
            }	
        }    
        
        if (unResponded.size() > 0)
        {
        	System.out.println("Capture completed with unresponded apis");
        	//Display.getDefault().syncExec(new UnrespondedAPIsDialogLauncher(unResponded));
        }    
    }
    
    /*
    class UnrespondedAPIsDialogLauncher implements Runnable
	{
    	ArrayList unrespondedAPIs;
    	
    	public UnrespondedAPIsDialogLauncher(ArrayList unrespondedAPIs)
    	{
    		this.unrespondedAPIs = unrespondedAPIs;
    	}
    	
    	public void run()
    	{
    		if (framework.getDisplayer() instanceof ShellDisplayer)
    			(new UnrespondedAPIsDialog(((ShellDisplayer)framework.getDisplayer()).getShell(), unrespondedAPIs)).open();
    	}
	}
    
	class UnrespondedAPIsDialog extends ListDialog
	{
		ArrayList unresponded;

		public UnrespondedAPIsDialog(Shell shell, ArrayList list)
		{
			super(shell);
			unresponded = list;
			
			setTitle(TestEditorPlugin.getString("COLLATOR_SET_TITLE_WARNING"));
			setMessage(TestEditorPlugin.getString("COLLATOR_SET_MSG_API_CAPTURED"));
			setShellStyle(getShellStyle() | SWT.RESIZE);
			setContentProvider(new UnrespondedAPIContentProvider());
			setLabelProvider(new UnrespondedAPILabelProvider());
			setAddCancelButton(false);
			
			setInput(unresponded);
			//setInitialSelections(new Object[]{names.get(0)});
		}
		
		class UnrespondedAPIContentProvider extends ArrayContentProvider
		{
			public Object[] getElements(Object inputElement)
			{
				return unresponded.toArray();
			}
		}
		
		class UnrespondedAPILabelProvider extends LabelProvider
		{
			public org.eclipse.swt.graphics.Image getImage(Object element)
			{
				return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_API);
			}
		 
			public String getText(Object element)
			{
				if (element instanceof String)
					return (String)element;
				if (element instanceof TEMElement)
					return TestSuiteLabels.getLabel((TEMElement)element, false);
				else
					return element.toString();
			}
		}
	}
	*/
    
    
    /** Creates and appends to the usecase document a wait element. This records the interval
     *  between a service requested event and the previous service responded event.
     * @param request the service requested event (in)
     * @param previousResponse the previous service responded event (in)
     */

    private void addWaitElement(ServiceInterceptEvent request, ServiceInterceptEvent previousResponse)
    {
        if(previousResponse != null)
        {
            NodeList executeList = usecase.getDocumentElement().getElementsByTagName("execute");
            Element execute = (Element) executeList.item(0);

            Element wait = usecase.createElement("wait");
            long duration = request.getTimeStamp() - previousResponse.getTimeStamp();
            if(duration > 0)
            {
                wait.setAttribute("duration", String.valueOf(duration));
                execute.appendChild(wait);
            }
        }
    }
    
    /** Returns the usecase document.
     */

    public Document getUsecase()
    {
        return usecase;
    }    

}
