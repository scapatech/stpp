package com.scapatech.testeditor.widgets.taskbench.testcase.editors;

import org.eclipse.swt.SWT;
import org.eclipse.swt.events.FocusAdapter;
import org.eclipse.swt.events.FocusEvent;
import org.eclipse.swt.events.ModifyEvent;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Group;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;

import com.scapatech.controller.testeditmodel.testcase.distribution.TEMScapaController;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.TitlePanel;

public class ControllerComposite extends Composite implements DistributionPollee
{
	TEMScapaController scapaController;
	ElementEditor elementEditor;
	Text controllerText, controllerPortText, connectBackPortText;
	Label statusImageLabel, statusTextLabel;
	boolean compact;
	
	ControllerCompositeModifyListener modifyListener;
	ControllerCompositeFocusListener focusListener;
	
	public ControllerComposite(Composite parent, TEMScapaController scapaController, boolean compact, ElementEditor elementEditor)
	{
		super(parent, SWT.NONE);
		this.scapaController = scapaController;
		this.elementEditor = elementEditor;
		this.compact = compact;
		
		setLayout(new GridLayout());
		setBackground(parent.getBackground());
		
		if (compact)
		{
			Group controllerGroup = new Group(this, SWT.NONE);
			controllerGroup.setText(TestEditorPlugin.getString("SCAPA_CONTROLLER_TITLE"));
			controllerGroup.setLayoutData(new GridData(GridData.FILL_BOTH));
			controllerGroup.setBackground(getBackground());
			controllerGroup.setLayout(new GridLayout(8, false));

			Label label = new Label(controllerGroup, SWT.NONE);
			label.setBackground(getBackground());
			label.setText(TestEditorPlugin.getString("GENERIC_TABLE_COLUMN_HOST"));
			label.setLayoutData(new GridData());

			controllerText = new Text(controllerGroup, SWT.FULL_SELECTION | SWT.SINGLE | SWT.BORDER);
			controllerText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			
			label = new Label(controllerGroup, SWT.NONE);
			label.setBackground(getBackground());
			label.setText(TestEditorPlugin.getString(TestEditorPlugin.getString("PORT")));
			label.setLayoutData(new GridData());
			
			controllerPortText = new Text(controllerGroup, SWT.FULL_SELECTION | SWT.SINGLE | SWT.BORDER);
			controllerPortText.setLayoutData(new GridData());
			((GridData)controllerPortText.getLayoutData()).widthHint = 80;

			label = new Label(controllerGroup, SWT.NONE);
			label.setBackground(getBackground());
			label.setText(TestEditorPlugin.getString("CONNECTBACK_PORT_TEXT"));
			label.setLayoutData(new GridData());

			connectBackPortText = new Text(controllerGroup, SWT.FULL_SELECTION | SWT.SINGLE | SWT.BORDER);
			connectBackPortText.setLayoutData(new GridData());
			((GridData)connectBackPortText.getLayoutData()).widthHint = 80;
			
			label = new Label(controllerGroup, SWT.NONE);
			label.setBackground(getBackground());
			label.setText(TestEditorPlugin.getString("STATUS"));
			label.setLayoutData(new GridData());
			
			statusImageLabel = new Label(controllerGroup, SWT.NONE);
			statusImageLabel.setLayoutData(new GridData());
		}
		else
		{
			controllerText = new Text(new TitlePanel(this, TestEditorPlugin.getString("GENERIC_TABLE_COLUMN_HOST")), SWT.FULL_SELECTION | SWT.SINGLE | SWT.BORDER);
			controllerText.getParent().setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			controllerText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));

			controllerPortText = new Text(new TitlePanel(this, TestEditorPlugin.getString("PORT")), SWT.FULL_SELECTION | SWT.SINGLE | SWT.BORDER);
			controllerPortText.getParent().setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			controllerPortText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));

			connectBackPortText = new Text(new TitlePanel(this, TestEditorPlugin.getString("CONNECTBACK_PORT_TEXT")), SWT.FULL_SELECTION | SWT.SINGLE | SWT.BORDER);
			connectBackPortText.getParent().setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			connectBackPortText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			
			Composite statusComposite = new Composite(new TitlePanel(this, TestEditorPlugin.getString("STATUS")), SWT.NONE);
			statusComposite.setBackground(getBackground());
			statusComposite.getParent().setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			statusComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			statusComposite.setLayout(new GridLayout(2, false));
			((GridLayout)statusComposite.getLayout()).marginHeight = 0;
			((GridLayout)statusComposite.getLayout()).marginWidth = 0;

			statusImageLabel = new Label(statusComposite, SWT.NONE);
			statusImageLabel.setLayoutData(new GridData());
			
			statusTextLabel = new Label(statusComposite, SWT.NONE);
			statusTextLabel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			statusTextLabel.setBackground(getBackground());
		}
		
		modifyListener = new ControllerCompositeModifyListener();
		focusListener = new ControllerCompositeFocusListener();
		
		controllerText.setText(scapaController.getController());
		controllerText.addModifyListener(modifyListener);
		controllerText.addFocusListener(focusListener);
		
		controllerPortText.setText(new Integer(scapaController.getControllerPort()).toString());
		controllerPortText.addModifyListener(modifyListener);
		controllerPortText.addVerifyListener(elementEditor.numericVerifyListener);
		controllerPortText.addFocusListener(focusListener);
		
		connectBackPortText.setText(new Integer(scapaController.getConnectBackPort()).toString());
		connectBackPortText.addModifyListener(modifyListener);
		connectBackPortText.addVerifyListener(elementEditor.numericVerifyListener);
		connectBackPortText.addFocusListener(focusListener);
		
		statusImageLabel.setBackground(getBackground());
		
		refreshUI();
	}
	
	public void reset()
	{
		resetStatus();
	}
	
	private void resetStatus()
	{
		scapaController.tested = false;
		scapaController.connectionErrorMsg = null;
		
		try
		{
			scapaController.getDistribution().getHosts().resetAllHosts(false, false, null);
		}
		catch (Exception e){}
		
		try
		{
			((DistributionPollee)elementEditor).refreshUI();
		}
		catch (Exception e)
		{
			refreshUI();
		}
		
		elementEditor.getScapaTreeSection().reconfigureDistributionPoller();
	}
	
	public void refreshUI()
	{
		boolean connected = scapaController.connectionErrorMsg == null || scapaController.connectionErrorMsg.trim().length() == 0;
		
    	statusImageLabel.setImage(TestEditorPlugin.img.getImage(scapaController.tested ? (connected ? TestEditorImageManager.IMG_VALID : TestEditorImageManager.IMG_INVALID) : TestEditorImageManager.IMG_UNKNOWN));

    	String msg = scapaController.tested ? (connected ? "Available" : scapaController.connectionErrorMsg) : "Checking..."; 
    		
		if (compact)
			statusImageLabel.setToolTipText(msg);
		else
    	{
    		try
    		{
    			statusTextLabel.setText(msg);
    		}
    		catch (Exception e){}
    	}
	}
	
	class ControllerCompositeModifyListener implements ModifyListener
	{
		public void modifyText(ModifyEvent event)
		{
			Object source = event.getSource();

			if (source == controllerPortText)
			{
				int oldPort = scapaController.getControllerPort();
				int newPort = oldPort;
				
				if (!controllerPortText.getText().equals("")) 
				{
					try
					{
						newPort = (new Integer(controllerPortText.getText()).intValue()); 
					}
					catch (NumberFormatException e)
					{
						controllerPortText.setText("" + newPort);
					}
				}

				if (scapaController.getControllerPort() != newPort)
				{
					scapaController.setControllerPort(newPort);
					elementEditor.markDirty();
					resetStatus();
				}
			}
			else if (source == connectBackPortText)
			{
				int oldPort = scapaController.getConnectBackPort();
				int newPort = oldPort;
				
				if (!connectBackPortText.getText().equals("")) 
				{
					try
					{
						newPort = (new Integer(connectBackPortText.getText()).intValue()); 
					}
					catch (NumberFormatException e)
					{
						connectBackPortText.setText("" + newPort);
					}
				}

				if (scapaController.getConnectBackPort() != newPort)
				{
					scapaController.setConnectBackPort(newPort);
					elementEditor.markDirty();
				}
			}
			else if (source == controllerText)
			{
				String newController = controllerText.getText();
				
				if (newController == null || newController.trim().length() == 0)
					newController = "localhost";

				if (scapaController.getController() != newController)
				{
					scapaController.setController(newController);
					elementEditor.markDirty();
					resetStatus();
				}
			}
		}
	}
	
    class ControllerCompositeFocusListener extends FocusAdapter
	{
		public void focusLost(FocusEvent event)
		{
			Object source = event.getSource();
			
			if (source == controllerPortText)
			{
				if (controllerPortText.getText().equals(""))
					controllerPortText.setText(""+(new Integer(scapaController.getControllerPort()).toString()));
			}
			else if (source == connectBackPortText)
			{
				if (connectBackPortText.getText().equals(""))
					connectBackPortText.setText(""+(new Integer(scapaController.getConnectBackPort()).toString()));
			}
		}
	}
}
