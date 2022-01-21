package com.scapatech.testeditor.widgets.taskbench.testcomponent.mediator;

import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.Status;
import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.ErrorDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Group;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;

import com.scapatech.controller.mediator.CaptureService;
import com.scapatech.testeditor.TestEditorPlugin;

public class HostDialog extends Dialog 
{
    MySelectionListener selectionListener;
    
    Composite 	hostComposite,
				portComposite,
				composite,
				chkBoxComposite;
	
	Label		hostLabel,
				checkBoxLabel,
				portLabel;
	
	Button		chkBox;
	
	Text		hostText,
				portText;
	
	String		host,
				port;
	
	Group 		group;
	
	boolean ok;
	static Point size = new Point(200, 210);
	
	
	public HostDialog(Shell shell) 
	{
		super(shell);
		setShellStyle(getShellStyle() | SWT.RESIZE);
	}
	
	protected void configureShell(Shell newShell)
	{
	    super.configureShell(newShell);
	    newShell.setText(TestEditorPlugin.getString("CAPTURE_DIALOG_CAPTUREHOST"));
	}
	
    public Point getInitialSize()
    {
    	return size;
    }
	
	public Control createDialogArea(Composite parent)
	{
		Composite composite = new Composite(parent, SWT.NONE);
		composite.setLayoutData(new GridData(GridData.FILL_BOTH));
		composite.setLayout(new GridLayout());
		
		hostComposite = new Composite (composite, SWT.NONE);
		hostComposite.setLayout(new GridLayout(2,false));
		hostComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		hostLabel = new Label(hostComposite, SWT.NONE);
		hostLabel.setText(TestEditorPlugin.getString("CAPTURE_LABEL_HOST"));
		
		hostText = new Text(hostComposite, SWT.BORDER);
		hostText.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_FILL | GridData.GRAB_HORIZONTAL));

		group = new Group(composite, SWT.SHADOW_ETCHED_IN);
		group.setText(TestEditorPlugin.getString("CAPTURE_LABEL_PORT"));
		group.setLayout(new GridLayout(1, false));
		group.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_FILL));
		
		chkBoxComposite = new Composite (group, SWT.NONE);
		chkBoxComposite.setLayout(new GridLayout(2,false));
		
		chkBox = new Button(chkBoxComposite, SWT.CHECK);
		checkBoxLabel = new Label(chkBoxComposite, SWT.NONE);
		checkBoxLabel.setText(TestEditorPlugin.getString("GENERIC_DEFAULT"));
				
		portComposite = new Composite (group, SWT.NONE);
		portComposite.setLayout(new GridLayout(2,false));
		portComposite.setLayoutData(new GridData(GridData.FILL_BOTH));

		portLabel = new Label(portComposite, SWT.NONE);
		portLabel.setText(TestEditorPlugin.getString("CAPTURE_LABEL_PORTNUM"));
		
		portText = new Text(portComposite, SWT.BORDER);
		portText.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_FILL | GridData.GRAB_HORIZONTAL));
		
		selectionListener = new MySelectionListener();
	    chkBox.addSelectionListener(selectionListener);
	    
		configure();
		
		return composite;
	}
	
	
	public void configure()
	{
	    if (port.equals(CaptureService.DEFAULT_PORT))
		{
			chkBox.setSelection(true);
			portText.setEnabled(false);
			portText.setText(TestEditorPlugin.getString("GENERIC_DEFAULT"));
		}
		else
		{
			chkBox.setSelection(false);
			portText.setEnabled(true);
			portText.setText(port);
		}
	    
	    hostText.setText(host);
	}
	
	public void setHost(String ahost)
	{
		host = ahost;
	}
   
	public void setPort(String aport)
	{
		port = aport;
	}   
   
   public String getHost()
   {
       return host;
   }
   
   public String getPort()
   {
       return port;
   }
   
   public boolean ok()
   {
       return ok;
   }    
   
   void chkBoxChecked()
   {
       if (chkBox.getSelection() == true)
       {
           portText.setText(TestEditorPlugin.getString("GENERIC_DEFAULT"));
           portText.setEnabled(false);
       }
       else
       {
           portText.setText("");
           portText.setEnabled(true);
       }    
   }
   
   void validate()
   {
       host = hostText.getText().trim();
       port = portText.getText().trim();
       
       if (host.equals(""))
       {
           host = CaptureService.DEFAULT_HOST;
       }    
   
       if (chkBox.getSelection() == true || port.equals("") || port.equals(TestEditorPlugin.getString("GENERIC_DEFAULT")))
       {
           port = CaptureService.DEFAULT_PORT;
       }
       else
       {
           try
           {
               int iPort = (new Integer(port)).intValue();
           
               if (iPort < 1025 || iPort > 65535)
               {
                   new ErrorDialog(
   							getShell(),
   							TestEditorPlugin.getString("CAPTURE_MSG_PORT_ERR_TITLE"),
   							TestEditorPlugin.getString("CAPTURE_MSG_PORT_ERR"),
   							new Status
   							(
   							        IStatus.ERROR,
   							        ResourcesPlugin.PI_RESOURCES,
   							        IStatus.OK,
   							        TestEditorPlugin.getString("CAPTURE_MSG_PORT_ERR_REASON"),
   							        null
   							), 
   							IStatus.ERROR)
   							.open();
                   return;
                   
               }                    
               
           }
           catch (NumberFormatException e)
           {
               new ErrorDialog(
                   getShell(),
                   TestEditorPlugin.getString("CAPTURE_MSG_PORT_ERR_TITLE"),
                   TestEditorPlugin.getString("CAPTURE_MSG_PORT_ERR"),
                   new Status
                   (
                           IStatus.ERROR,
                           ResourcesPlugin.PI_RESOURCES,
                           IStatus.OK,
                           TestEditorPlugin.getString("CAPTURE_MSG_PORT_ERR_REASON"),
						   null
                   ), 
                   IStatus.ERROR)
                   .open();
               return;
           }                
       }
   
       ok = true;
   }
   
   public void okPressed()
   {
       validate();
       if (ok)
       	   size = getShell().getSize();
           super.okPressed();
   }
   
   public void cancelPressed()
   {
       ok = false;
       super.cancelPressed();
   }
  
   class MySelectionListener extends SelectionAdapter
   {
       public void widgetSelected(SelectionEvent event)
       {
           Object source = event.getSource();
          
           if (source == chkBox)
           {
               chkBoxChecked();
           }
       }
   }
}
