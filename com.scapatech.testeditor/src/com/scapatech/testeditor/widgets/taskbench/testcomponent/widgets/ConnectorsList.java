package com.scapatech.testeditor.widgets.taskbench.testcomponent.widgets;

import java.io.File;
import java.io.StringWriter;
import java.util.Vector;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.List;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;

public class ConnectorsList extends Composite
{
	Document [] docs;
	List list;
	
	public ConnectorsList(Composite parent) 
	{
		super(parent, SWT.NONE);
		setLayout(new FillLayout());
		
		list = new List(this, SWT.BORDER | SWT.H_SCROLL | SWT.V_SCROLL | SWT.SINGLE);
		
		try
		{
			docs = findApplications();
			
			if (docs != null)
			{
				for (int i=0; i<docs.length; i++)
				{
					String shortName = docs[i].getDocumentElement().getAttribute("wrapper");
					
					if (shortName == null || shortName.equals(""))
					{
						shortName = docs[i].getDocumentElement().getAttribute("name");
						if (shortName.lastIndexOf(".") != -1)
							shortName =  shortName.substring(shortName.lastIndexOf(".") + 1);
					}
					
					String connectorNameKey = shortName + ".describe";
					String connectorName = TestEditorPlugin.getString(connectorNameKey);
					
					if (!connectorName.equals(connectorNameKey))
					{
						list.add(connectorName);
					}
					else
					{
						list.add(docs[i].getDocumentElement().getElementsByTagName("describe").item(0).getFirstChild().getNodeValue());
					}
				}
				list.select(0);
			}
			else
			{
				TestEditorPlugin.DBG.warning("Cannot find any connectors - findApplication() returned null");
				MessageDialog.openWarning(getShell(), "Cannot Find Any Connectors", "findApplications() returned null");
			}
		}
		catch (DocumentHelperException e)
		{
			TestEditorPlugin.DBG.error("Cannot find any connectors");
			TestEditorPlugin.DBG.logVisibleError(e,"Cannot find any connectors",false);
			MessageDialog.openWarning(getShell(), "Problem Finding Connectors", "findApplications() threw exception : " + e);
		}
	}
	
	static Document[] findApplications() throws DocumentHelperException
	{
		String applicationsDirectoryName = Utilities.stdPath("applications");
        
		TestEditorPlugin.DBG.info("Found applications directory "+applicationsDirectoryName);
        
		File applicationsDirectoryFile = new File( applicationsDirectoryName );
		String[] list = applicationsDirectoryFile.list();

		if (list == null )
		{
			return null;
		}

		DocumentHelper helper = new DocumentHelper();
		Vector store = new Vector();

		for (int i = 0; i < list.length; i++)
		{
			if (!list[i].equals("CVS"))
			{
				try
				{
					if (!list[i].equals(TestEditorPlugin.SCAPAAPI_CONNECTOR) || TestEditorPlugin.getDefault().showScapaPAPI())
						store.addElement(helper.fetchScapaDocFromXMLContainer(applicationsDirectoryName + File.separator + list[i] + File.separator + "application.xml", true));
				}
				catch (DocumentHelperException e)
				{
					TestEditorPlugin.DBG.error("Exception in findApplications() - " + e.getMessage());
					TestEditorPlugin.DBG.logVisibleError(e,"Exception in findApplications()",false);
				}
			}
		}
		Document [] documents = new Document[ store.size() ];
		for ( int i=0; i<store.size(); i++ )
			documents[i] = (Document) store.elementAt( i );
		
		return documents;
	}
	
	public String getApplicationName()
	{
		return docs[list.getSelectionIndex()].getDocumentElement().getAttribute("name");
	}

	public String getTask()
	{
		try
		{
			DocumentHelper helper = new DocumentHelper();
			Document application = docs[list.getSelectionIndex()];
			
			Element applicationPrime = application.getDocumentElement();
			String applicationName = applicationPrime.getAttribute("name");
	                                                
			Document usecase = helper.blankDocument( "usecase" );
			
			Element usecasePrime = usecase.getDocumentElement();
			usecasePrime.setAttribute("application", applicationName );
			
			Element declareElement = usecase.createElement("declare");
			usecasePrime.appendChild(declareElement);
	            
			Element executeElement = usecase.createElement("execute");
			usecasePrime.appendChild(executeElement);
	            
			String baseVersion = applicationPrime.getAttribute("baseVersion");
			String connectorVersion = applicationPrime.getAttribute("connectorVersion");            
			usecasePrime.setAttribute("baseVersion",baseVersion);
			usecasePrime.setAttribute("connectorVersion",connectorVersion);
			
			StringWriter writer = new StringWriter();
			(new DocumentHelper()).storeDocument( usecase, writer );
			return writer.toString();
		}
		catch (DocumentHelperException e)
		{
			TestEditorPlugin.DBG.warning("Problem getting Task from ConnectorsWizardPage - " + e);
			return "";
		}
	}
}
