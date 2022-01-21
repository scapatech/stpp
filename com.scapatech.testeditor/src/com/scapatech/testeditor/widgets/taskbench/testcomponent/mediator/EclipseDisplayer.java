package com.scapatech.testeditor.widgets.taskbench.testcomponent.mediator;

import java.awt.Component;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Pattern;

import javax.swing.JLabel;
import javax.swing.JPanel;

import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.dialogs.TitleAreaDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.layout.RowData;
import org.eclipse.swt.layout.RowLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;

import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.CaptureTimers;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.ConnectorLabels;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.InvokerAction;
import com.scapatech.utils.logger.Logger;
import com.scapatech.utils.swing.JWrappingLabel;

public class EclipseDisplayer extends ShellDisplayer
{
	String m_stop_timer_button_id = null;
	Object mWebLogManager;
	
	CaptureTimers captureTimers;
	
	DisplayerDialog dialog;
	
	Composite composite;
	Composite invokerButtonBar;
	Text msgText;
	ButtonManager bm; 	
	PanelWrapper panelWrapper;

	Shell shell;
	
	InvokerAction invokerAction;
	
	String testComponentName;
	String [] removees;
	String logTaskDir;
	
	 List<String> mTimerNames;
	 List<String> mAllTimerNames;
	 
	 Logger logger;
	 
	public EclipseDisplayer(Shell shell, InvokerAction invokerAction, boolean showDialog, String testComponentName, String [] removees)
	{
		TestEditorPlugin.DBG.info("Eclipse Displayer Constructor");
		this.shell = shell;
		
		  mTimerNames = new ArrayList<String>();
		  mAllTimerNames = new ArrayList<String>();
		
		this.invokerAction = invokerAction;
		this.testComponentName = testComponentName;
		this.removees = removees;

		bm = new ButtonManager();
		
		panelWrapper = new PanelWrapper();
		
		if (showDialog)
		{
			dialog = new DisplayerDialog();
			dialog.open();
		}
	}
	
	public void setLogger(Logger logger)
	{
		this.logger = logger;
	}
	
	 public void setWebLogManager(Object webLogManager)
	 {
		 mWebLogManager = webLogManager;
	 }
	 
	 public void setCaptureTimers(CaptureTimers ct)
	 {
		 this.captureTimers = ct;
	 }
	 
	public void openDialog(){
		new Thread(new Runnable() {
		      public void run() {
		         
		            Display.getDefault().asyncExec(new Runnable() {
		               public void run() {
		           			dialog.open();
		               }
		            });
		         
		      }
		   }).start();

	}
	
    public String getTestComponentName()
    {
    	if (testComponentName != null && testComponentName.length() > 0)
    		return testComponentName;
    	else
    		return super.getTestComponentName();
    }
    
    public String [] getRemovees()
    {
    	return removees;
    }
    
    public void setLogTaskDir(String dir)
	{
    	this.logTaskDir = dir;
	}
    
    public String getLogTaskDir()
    {
    	return logTaskDir;
    }
	
	class DisplayerDialog extends TitleAreaDialog
	{
		public DisplayerDialog()
		{
			super(shell);
			
			setShellStyle(super.getShellStyle() | SWT.RESIZE);
			
			setBlockOnOpen(false);
		}
		
		public Control createDialogArea(Composite parent)
		{
			composite = new Composite(parent, SWT.NONE);
			composite.setLayoutData(new GridData(GridData.FILL_BOTH));
			composite.setLayout(new GridLayout());

			//DisplayerDialog.this.setTitle(((TestComponentElement)invokerAction.getTestSuiteElement()).getNLSInvokerName(invokerAction.getInvoker().getName()));
			DisplayerDialog.this.setTitle(ConnectorLabels.getInvokerName((TEMTestComponentElement)invokerAction.getTestSuiteElement(), invokerAction.getInvoker().getName()));
			DisplayerDialog.this.setMessage(invokerAction.getToolTipText());
			
			msgText = new Text(composite, SWT.WRAP | SWT.V_SCROLL | SWT.BORDER | SWT.MULTI | SWT.READ_ONLY);
			msgText.setLayoutData(new GridData(GridData.FILL_BOTH));
			((GridData)msgText.getLayoutData()).widthHint = 600;
			((GridData)msgText.getLayoutData()).heightHint = 250;
		
			return composite;
		}
		
		public Control createButtonBar(Composite parent)
		{
			Composite myButtonBar = new Composite(parent, SWT.NONE);
			myButtonBar.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			
			myButtonBar.setLayout(new GridLayout(3,false));
			
			invokerButtonBar = new Composite(myButtonBar, SWT.NONE);
			invokerButtonBar.setLayoutData(new GridData(GridData.FILL_BOTH));		
		
			RowLayout rowLayout = new RowLayout();
			rowLayout.type = SWT.HORIZONTAL;
			rowLayout.wrap = false;
			rowLayout.pack = true;
			rowLayout.justify = false;
			rowLayout.spacing = 5;
			
			invokerButtonBar.setLayout(rowLayout);
			
			createButton(myButtonBar, IDialogConstants.OK_ID, TestEditorPlugin.getString("GENERIC_OK_BUTTON"), true);
			getButton(IDialogConstants.OK_ID).setEnabled(false);
			
			createButton(myButtonBar, IDialogConstants.CANCEL_ID, TestEditorPlugin.getString("GENERIC_ABORT_BUTTON"), false);
			
			return myButtonBar;			 
		}
		
		public void cancelPressed()
		{
			invokerAction.abandon();
			super.cancelPressed();
		}
		
		public void okPressed()
		{
			invokerAction.finish();
			super.okPressed();
		}
		
		public void enableOKButton()
		{
			getButton(IDialogConstants.OK_ID).setEnabled(true);
		}
		
		public void doLayout(){
			doLayout(true);
		}
		
		public void doLayout(boolean packMain)
		{
			invokerButtonBar.layout(true);
			composite.layout(true);	
			
			if(packMain)
				getShell().pack();
			
			//((Composite)super.getContents()).layout(true);
		}
	}
	
	public void enableOKButton()
	{
		shell.getDisplay().syncExec(new OKButtonEnabler());
	}
	
	class OKButtonEnabler implements Runnable
	{
		public void run()
		{
			if (dialog != null) dialog.enableOKButton();
		}
	}
	
	public Composite getComposite()
	{
		return composite;
	}
	
	public Shell getShell()
	{
		return shell;
	}
	
	public Shell getDialogShell()
	{
		return (dialog == null) ? null : dialog.getShell();
	}
	
    /**
     * Displays an error message on the screen in a JOptionPane
     * 
     * @param message The message to be displayed
     */
    public void setError( String message)
    {
    	displayMessage(TestEditorPlugin.getString("ECLIPSE_DISPLAYER_ERROR_MSG")+" " + message);
    	
    	if (logger != null)
    		logger.error("", message);
    }
    
    /**
     * Comments are written into a JLabel in the bottom
     * left-hand corner of MediatorFrame
     * 
     * @param message The status message
     */
    public void setStatus( String message)
    {
		displayMessage(message);
		
		if (logger != null)
			logger.log("", message);
	}
    
    /**
     * Displays a warning message on the screen in a JOptionPane
     * 
     * @param message The message to be displayed
     */
    public void setWarning( String message )
    {
		displayMessage(TestEditorPlugin.getString("ECLIPSE_DISPLAYER_WARNING_MSG")+" " + message);
		
		if (logger != null)
			logger.warning("", message);
    }
    
    public Composite getButtonBar()
    {
    	return invokerButtonBar;
    }
    
    public void doLayout(){
    	doLayout(true);
    }
    
    public void doLayout(boolean packMain)
    {
    	if (dialog != null)
    		dialog.doLayout(packMain);
		/*
		getButtonBar().layout(true);
    	getComposite().layout(true);
    	*/
    }
    
	public JPanel getPanel()
	{
		return panelWrapper;
	}
	
	private void displayMessage(String message)
	{
		Display.getDefault().asyncExec(new MessageUpdater(message));
	}	
	
	public String addButtonControl(String image, String label, SelectionListener listener, String toolTip){
		return addButtonControl(image, label, listener, toolTip, true);
	}
	
	public String addButtonControl(String image, String label, SelectionListener listener, String toolTip, boolean enable) {
		return bm.addButton(image, label, listener, toolTip, enable);
	}

	public void removeButtonControl(String buttonKey) {
		bm.removeButton(buttonKey);
	}
	
	public void disableButtonControl(String buttonKey)
	{
		bm.disableButton(buttonKey);
	}
		
	class PanelWrapper extends JPanel
	{
		public Component add(Component component)
		{
			if (component instanceof JLabel)
			{
				displayMessage(((JLabel)component).getText());
			}
			else if (component instanceof JWrappingLabel)
			{
				displayMessage(((JWrappingLabel)component).getText());
			}
			return component;
		}
	}
	
	class MessageUpdater implements Runnable
	{
		String msg;
		public MessageUpdater(String msg)
		{
			this.msg = msg;
		}
		
		public void run()
		{
			if (msgText != null) if (!msgText.isDisposed()) msgText.append(msg + "\n");
		}
	}
	
	class ButtonManager {
		HashMap buttonHash = null;

		public ButtonManager() {
			buttonHash = new HashMap();
		}
		
		public String addButton(String image, String text, SelectionListener listener, String toolTip){
			return addButton(image, text, listener, toolTip, true);
		}
		
		public String addButton(String image, String text, SelectionListener listener, String toolTip, boolean enable) {
			try {
				ButtonHandler bh = new ButtonHandler(image, text, listener, toolTip, enable);
				//bh.setHandlerMode(ButtonHandler.CREATE);
				String buttonKey = bh.toString();
				buttonHash.put(buttonKey, bh);
				Display.getDefault().asyncExec(bh);
				return buttonKey;
			} 
			catch(Exception ex) 
			{
				TestEditorPlugin.DBG.error("Unable to add button",ex);
				return "";
			}
		}
		
		public ButtonHandler getButton(String buttonKey) {
			return (ButtonHandler)buttonHash.get(buttonKey);
		}
		
		public void removeButton(String buttonKey) {
			ButtonHandler bh = getButton(buttonKey);
			if (bh != null) {
				bh.setHandlerMode(ButtonHandler.REMOVE);
				Display.getDefault().asyncExec(bh);
				buttonHash.remove(buttonKey);
			}
		}
		
		public void disableButton(String buttonKey) {
			ButtonHandler bh = getButton(buttonKey);
			if (bh != null) {
				bh.setHandlerMode(ButtonHandler.DISABLE);
				Display.getDefault().asyncExec(bh);
				//buttonHash.remove(buttonKey);
			}
		}

	}
	
	
	class ButtonHandler implements Runnable 
	{
		String icon, buttonText, tip;
		SelectionListener listener;
		Button invokerButton = null;
		public static final short	REMOVE	= 0,
									CREATE 	= 1,
									DISABLE	= 2;
		short handlerMode = -1;
		boolean mEnable;
		
		public ButtonHandler(String image, String msg, SelectionListener l, String toolTip){
			this(image, msg, l, toolTip, true);
		}
		
		public ButtonHandler(String image, String msg, SelectionListener l, String toolTip, boolean enable) {
			this.icon = image;
			this.buttonText = msg;
			this.listener = l;
			this.tip = toolTip;
			this.handlerMode = ButtonHandler.CREATE;
			mEnable = enable;
		}
		
		public void enable(boolean b){
			invokerButton.setEnabled(b);
		}
		
		public void setHandlerMode(short mode) {
			handlerMode = mode;
		}
		
		public void run() {
			if (dialog != null)
			{
				if (handlerMode == ButtonHandler.CREATE) {
					invokerButton = new Button(invokerButtonBar, SWT.PUSH);
					invokerButton.setLayoutData(new RowData(25,25));
					if (icon != null) {
						try
						{
							Image image = TestEditorPlugin.imageDescriptorFromPlugin(TestEditorPlugin.getPluginId(), "applications\\" + ((TEMTestComponent)invokerAction.getTestSuiteElement()).getApplicationName() + "\\" + icon).createImage();
							invokerButton.setImage(image);
						}
						catch(Exception ex) 
						{
							TestEditorPlugin.DBG.warning("Unable to get button image",ex);
							invokerButton.setText( buttonText );
						}
					} else {
						invokerButton.setText( buttonText );
					}
					invokerButton.setToolTipText( tip );	
					invokerButton.addSelectionListener( listener );
					
					if(!mEnable){
						invokerButton.setEnabled(false);
					}
					
					//controlBar.layout(true);
					doLayout();
				} else if (handlerMode == ButtonHandler.REMOVE) {
					if (invokerButton != null) {
						invokerButton.dispose();
						//controlBar.layout(true);
						doLayout(false);
					}
				} else if (handlerMode == ButtonHandler.DISABLE) {
					if (invokerButton != null) {
						invokerButton.setEnabled(false);
						//controlBar.layout(true);
						//doLayout(false);
					}
				} else {
					TestEditorPlugin.DBG.warning("Required button \""+buttonText+"\" could not be created.");
					//displayMessage("Required button \""+buttonText+"\" could not be created.");
					displayMessage(TestEditorPlugin.getString("ECLIPSE_DISPLAYER_CANT_CREATE_BUTTON", buttonText));
					// do nothing
				}
			}
		}
	}
	
	public void setStopTimerButtonID(String id)
	{
		m_stop_timer_button_id = id;
	}
	
	public void stopAllTimers()
	{
		for(int a=mTimerNames.size() - 1; a>=0; a--)
			stopTimer((String)mTimerNames.get(a), false);
	}
	
	private void stopTimer(String timerName)
	{
		stopTimer(timerName, true);
	}
	
	private void stopTimer(String timerName, boolean remove)
	{
		try
		{
			if(remove)
				mTimerNames.remove(timerName);

			if (captureTimers != null)
			{
				captureTimers.logTimer("webStopTimer", timerName);
			}
			else
			{
				Class cls = Class.forName("com.scapatech.web.collator.LogManager");
				Method m = cls.getDeclaredMethod("logTimer", new Class[]{String.class,String.class});
				m.invoke(mWebLogManager, new Object[]{"webStopTimer", timerName});
			}
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
	}
	
	public void startTimer(){
		
		new Thread(new Runnable() {
		      public void run() {
		            Display.getDefault().asyncExec(new Runnable() {
		               public void run() {
		            	   new StartTimerDialog(shell).open();
		               }
		            });
		      }
		   }).start();
	}
	
	public class StartTimerDialog extends org.eclipse.jface.dialogs.Dialog
	{
		String title = TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_INPUT_TIMER");
		Text nameText;
		Combo previousTimersCombo;
		
		public StartTimerDialog(Shell shell)
		{
			super(shell);
		}
		
		public Control createDialogArea(Composite parent)
		{
			getShell().setText(title);
			
			Composite composite = (Composite)super.createDialogArea(parent);
			composite.setLayout(new GridLayout(2, false));
			
			Label label = new Label(composite, SWT.NONE);
			label.setText("Timer Name:");
			
			nameText = new Text(composite, SWT.BORDER);
			nameText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			
			label = new Label(composite, SWT.NONE);
			label.setText("Previous Timers:");
			
			previousTimersCombo = new Combo(composite, SWT.DROP_DOWN | SWT.READ_ONLY | SWT.BORDER);
			previousTimersCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			
			previousTimersCombo.setItems((String[])mAllTimerNames.toArray(new String[0]));
			previousTimersCombo.select(0);
			
			return composite;
		}
		
		public void okPressed()
		{
			String name = nameText.getText();
			
			if (name.length() > 0)
			{
				if (Pattern.matches("[\\w-]*", name))
				{
					if (!mAllTimerNames.contains(name))
					{
						try
						{
							if (captureTimers != null)
								captureTimers.logTimer("webStartTimer", name);
							else
							{
								Class cls = Class.forName("com.scapatech.web.collator.LogManager");
								Method m = cls.getDeclaredMethod("logTimer", new Class[]{String.class,String.class});
								m.invoke(mWebLogManager, new Object[]{"webStartTimer", name});
							}
							
							mTimerNames.add(name);
							mAllTimerNames.add(name);
	
							if(m_stop_timer_button_id != null)
								bm.getButton(m_stop_timer_button_id).enable(true);
	
							super.okPressed();
						}
						catch (Exception e)
						{
							MessageDialog.openError(getShell(), title, "Unexpected " + e.getClass().getName() + "(" + e.getMessage() + ")");
						}
					}
					else
						MessageDialog.openError(getShell(), title, "Timer name '" + name + "' is already used");
				}
				else
					MessageDialog.openError(getShell(), title, "Timer name '" + name + "' is invalid");
			}
			else
				MessageDialog.openError(getShell(), title, "Timer name is empty");
		}
	}
	
	public void stopTimer(){
		
		new Thread(new Runnable() {
		      public void run() {
		            Display.getDefault().asyncExec(new Runnable() {
		               public void run() {
		            	   new StopTimerDialog(shell).open();
		               }
		            });
		      }
		   }).start();
	}

	public class StopTimerDialog extends org.eclipse.jface.dialogs.Dialog
	{
		String title = TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_STOP_NAME");
		Combo activeTimersCombo;
		
		public StopTimerDialog(Shell shell)
		{
			super(shell);
		}
		
		public Control createDialogArea(Composite parent)
		{
			getShell().setText(title);
			
			Composite composite = (Composite)super.createDialogArea(parent);
			composite.setLayout(new GridLayout(2, false));
			
			Label label = new Label(composite, SWT.NONE);
			label.setText("Timer:");
			
			activeTimersCombo = new Combo(composite, SWT.DROP_DOWN | SWT.READ_ONLY | SWT.BORDER);
			activeTimersCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			
			activeTimersCombo.setItems((String[])mTimerNames.toArray(new String[0]));
			activeTimersCombo.select(0);
			
			return composite;
		}
		
		public void okPressed()
		{
			String name = activeTimersCombo.getItem(activeTimersCombo.getSelectionIndex());
			
			stopTimer(name);
	    		 
		 	 if(m_stop_timer_button_id != null)
		 		 bm.getButton(m_stop_timer_button_id).enable(mTimerNames.size() > 0);

		 	 super.okPressed();
		}
	}
	
	/*
	 
	public static Point getScreenCentredPoint(Shell s)
	{
		Display display = PlatformUI.getWorkbench().getDisplay();
		Shell centreShell = new Shell(display);
		Point size = centreShell.computeSize(-1, -1);
		Rectangle screen = display.getMonitors()[0].getBounds();
		Rectangle r = s.getBounds();
		return new Point(((screen.width-size.x)/2)-(r.width/8), (screen.height-size.y)/2);
	}

	public class TimerNameDialog extends Dialog
	{
		String value;
		  
		public TimerNameDialog(Shell parent)
		{
			super(parent);
		}
		 
		public TimerNameDialog(Shell parent, int style)
		{
			super(parent, style);
		}

		private void okHandler() throws Exception
		{	  
			mTimerNames.add(value);
			mAllTimerNames.add(value);
			
			if (captureTimers != null)
			{
				captureTimers.logTimer("webStartTimer", value);
			}
			else
			{
				Class cls = Class.forName("com.scapatech.web.collator.LogManager");
				Method m = cls.getDeclaredMethod("logTimer", new Class[]{String.class,String.class});
				m.invoke(mWebLogManager, new Object[]{"webStartTimer", value});
			}
		  
			if(m_stop_timer_button_id != null)
				bm.getButton(m_stop_timer_button_id).enable(true);
		}
		 
		public String open()
		{
		    Shell parent = getParent();
		    final Shell shell = new Shell(parent, SWT.TITLE | SWT.BORDER | SWT.APPLICATION_MODAL | SWT.CLOSE | SWT.RESIZE);
		    
		    shell.setImage(parent.getImage());

		    shell.setText(TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_INPUT_TIMER"));
		 
		    shell.setLayout(new GridLayout(2, true));
		 
		 	shell.setLocation(getScreenCentredPoint(shell));
		 	
		    Label label = new Label(shell, SWT.NULL);
		    label.setText(TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_ENTER_NAME"));
		 
		    final Text text = new Text(shell, SWT.SINGLE | SWT.BORDER);
		    GridData gd = new GridData(GridData.HORIZONTAL_ALIGN_FILL);
		    gd.grabExcessHorizontalSpace = true;
		    text.setLayoutData(gd);
		 
		    
		    Label label2 = new Label(shell, SWT.NULL);
		    label2.setText(TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_TIMER_NAMES"));
		    final Combo icons = new Combo(shell, SWT.DROP_DOWN | SWT.READ_ONLY);
		    
		    
		    GridData gd2 = new GridData(GridData.HORIZONTAL_ALIGN_FILL);
		    gd2.grabExcessHorizontalSpace = true;
		    icons.setLayoutData(gd2);
		    for (int a = 0, n = mAllTimerNames.size(); a < n; a++){
		      icons.add((String)mAllTimerNames.get(a));
		    }
		    
		    icons.select(0);
		    
		    
		    
		    final Button buttonOK = new Button(shell, SWT.PUSH);
		    buttonOK.setText(TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_BUTTON_START_TIMER"));
		    buttonOK.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_END));
		    Button buttonCancel = new Button(shell, SWT.PUSH);
		    buttonCancel.setText(TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_BUTTON_CANCEL"));
		    buttonOK.setEnabled(false);
		    

		    
		    
		    
		    
		    value = "";
		    
		    text.addKeyListener(new KeyAdapter(){
		    	public void keyPressed(KeyEvent ke){
		    		if(ke.keyCode == SWT.CR){
		    			 try{
				    		  okHandler();
				    	  }catch(Exception e){
				    		  e.printStackTrace();
				    		  buttonOK.setEnabled(false);
				    	  }

				    	  
				        shell.dispose();
		    		}
		    	}
		    });
		    
		    text.addListener(SWT.Modify, new Listener() {
		      public void handleEvent(Event event) {
		        try {
		        	if(text.getText().length() == 0){
		        		buttonOK.setEnabled(false);
		        		
		        }
		        else if(Pattern.matches("[\\w-]*", text.getText()) && !mAllTimerNames.contains(text.getText())){
		        		
		        		
		        		
				          value = text.getText();
				          
				          if(value.length() > 0){
				        	  buttonOK.setEnabled(true);
				          }
				     }
		        	else{
		        		if(!text.getText().equals(value)){
		        			text.setText(value);
		        			text.setSelection(value.length(), value.length());
		        		}
		        	}
		        } catch (Exception e) {
		        	e.printStackTrace();
		          buttonOK.setEnabled(false);
		        }
		      }
		    });
		 
		    buttonOK.addListener(SWT.Selection, new Listener() {
		      public void handleEvent(Event event) {
		    	  
		    	  
		    	  
		    	  try{
		    		  okHandler();
		    	  }catch(Exception e){
		    		  e.printStackTrace();
		    		  buttonOK.setEnabled(false);
		    	  }

		    	  
		        shell.dispose();
		      }
		    });
		 
		    buttonCancel.addListener(SWT.Selection, new Listener() {
		      public void handleEvent(Event event) {
		    	  

		    	  
		        value = null;
		        shell.dispose();
		      }
		    });
		    shell.addListener(SWT.Traverse, new Listener() {
		      public void handleEvent(Event event) {
		    	  
		    	  
		    	  
		        if(event.detail == SWT.TRAVERSE_ESCAPE)
		          event.doit = false;
		      }
		    });
		 
		    text.setText("");
		    shell.pack();
		    shell.setSize(385,130);
		    
		   
		    
		    shell.open();
		 
		    Display display = parent.getDisplay();
		    while (!shell.isDisposed()) {
		      if (!display.readAndDispatch())
		        display.sleep();
		    }
		 
		    return value;
		  }
	}
	
	
	public void stopTimerOld(){
		
		new Thread(new Runnable() {
		      public void run() {
		         
		            Display.getDefault().asyncExec(new ShowMessageBox(shell));
		         
		      }
		   }).start();
		
		
	}

	public class ShowMessageBox implements Runnable{

		Shell mParent;
		
		public ShowMessageBox(Shell parent){
			mParent = parent;
		}
		  
		  public void run() {
		    Display display = mParent.getDisplay();
		    final Shell shell =
				      new Shell(mParent, SWT.TITLE | SWT.BORDER | SWT.APPLICATION_MODAL | SWT.CLOSE | SWT.RESIZE);
		    
		    shell.setImage(mParent.getImage());

		    shell.setText(TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_STOP_TIMER"));
		   
		 	shell.setLocation(getScreenCentredPoint(shell));
		    
		    createContents(shell);
		    
		    shell.pack();
		    
		    shell.setSize(385,100);

		   
		    
		    shell.open();
		    while (!shell.isDisposed()) {
		      if (!display.readAndDispatch()) {
		        display.sleep();
		      }
		    }
		   
		  }

		  
		  private void createContents(final Shell shell) {
			  
			  
			  
		    shell.setLayout(new GridLayout(2, true));

		    new Label(shell, SWT.NONE).setText(TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_STOP_NAME"));
		    final Combo icons = new Combo(shell, SWT.DROP_DOWN | SWT.READ_ONLY);
		    		    
		    
		    GridData gd = new GridData(GridData.HORIZONTAL_ALIGN_FILL);
		    gd.grabExcessHorizontalSpace = true;
		    icons.setLayoutData(gd);
		    for (int a = 0, n = mTimerNames.size(); a < n; a++){
		      icons.add((String)mTimerNames.get(a));
		    }
		    
		    icons.select(0);

		    Button button = new Button(shell, SWT.PUSH);
		    button.setText(TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_STOP_TIMER"));
		    button.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_END));
		    button.addSelectionListener(new SelectionAdapter() {
		      public void widgetSelected(SelectionEvent event) {
		        
		    	  stopTimer((String)mTimerNames.get(icons.getSelectionIndex()));
		    		 
		    		 if(mTimerNames.size() == 0){
		    		 	 if(m_stop_timer_button_id != null){
	    		  	bm.getButton(m_stop_timer_button_id).enable(false);
	    		  }
		      }
		    		 
		    		 shell.dispose();
		    }
		  });

		    Button buttonCancel = new Button(shell, SWT.PUSH);
		    buttonCancel.setText(TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_BUTTON_CANCEL"));
		 
		    buttonCancel.addListener(SWT.Selection, new Listener() {
		      public void handleEvent(Event event) {
		        shell.dispose();
		      }
		    });
		}
	}
	*/
}
