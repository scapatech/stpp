package com.scapatech.actions.ThinClient.taskui.properties;

import org.eclipse.swt.SWT;
import org.eclipse.swt.events.FocusEvent;
import org.eclipse.swt.events.FocusListener;
import org.eclipse.swt.events.KeyEvent;
import org.eclipse.swt.events.KeyListener;
import org.eclipse.swt.events.ModifyEvent;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;

import com.scapatech.actions.ThinClient.taskui.ThinClientTaskUI;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.models.testcomponent.taskproperties.DataCheckProperty;
import com.scapatech.testeditor.models.testcomponent.taskproperties.DataTextProperty;
import com.scapatech.testeditor.widgets.testcomponent.taskproperties.fragments.FragmentsDialog;
import com.scapatech.utils.document.DocumentHelperException;

public class DataBigTextPropertyEditor extends Composite implements SelectionListener, ModifyListener, FocusListener, KeyListener
{
	//static final Color titleColor = new Color(Display.getDefault(), 0, 69, 214);
	
	ThinClientTaskUI taskUI;
	DataTextProperty property;
	
	Label titleImageLabel;
	Label titleLabel;
	Text mainText;
	Composite editFragmentsComposite;
	Button editFragmentsButton;
	Button autoQuoteButton;
	
	Composite dynamicControlsComposite;
	
	boolean big = true;
	
	public DataBigTextPropertyEditor(ThinClientTaskUI taskUI, Composite parent, boolean big)
	{
		super(parent, SWT.NONE);
		
		this.taskUI = taskUI;
		this.big = big;
		
		if (big)
		{
			setLayout(new GridLayout());
			((GridLayout)getLayout()).marginWidth = 0;
			((GridLayout)getLayout()).marginHeight = 0;
			((GridLayout)getLayout()).verticalSpacing = 1;
			
			editFragmentsComposite = new Composite(this, SWT.NONE);
			editFragmentsComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			editFragmentsComposite.setLayout(new GridLayout(3, false));
			//editFragmentsComposite.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_RED));
			((GridLayout)editFragmentsComposite.getLayout()).marginWidth = 0;
			((GridLayout)editFragmentsComposite.getLayout()).marginHeight = 0;
			
			titleImageLabel = new Label(editFragmentsComposite, SWT.NONE);
			titleLabel = new Label(editFragmentsComposite, SWT.NONE);
			titleLabel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			
			mainText = new Text(this, SWT.BORDER|SWT.MULTI|SWT.WRAP|SWT.V_SCROLL);
			mainText.setLayoutData(new GridData(GridData.FILL_BOTH));
		}
		else
		{
			setLayout(new GridLayout(3, false));
			((GridLayout)getLayout()).marginWidth = 0;
			((GridLayout)getLayout()).marginHeight = 0;
			
			titleImageLabel = new Label(this, SWT.NONE);
			titleLabel = new Label(this, SWT.NONE);
			
			editFragmentsComposite = new Composite(this, SWT.NONE);
			editFragmentsComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			editFragmentsComposite.setLayout(new GridLayout(2, false));
			((GridLayout)editFragmentsComposite.getLayout()).marginWidth = 0;
			((GridLayout)editFragmentsComposite.getLayout()).marginHeight = 0;
			((GridLayout)editFragmentsComposite.getLayout()).horizontalSpacing = 0;
			
			mainText = new Text(editFragmentsComposite, SWT.BORDER);
			mainText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		}

		mainText.addFocusListener(this);
	}
	
	public void setDataTextProperty(DataTextProperty property)
	{
		this.property = property;
		refresh();
	}
	
	public DataTextProperty getDataTextProperty()
	{
		return property;
	}
	
	public void refresh()
	{
		boolean visible = property.getVisible();
		boolean fragmented = property.getTaskProperty().isFragmented();
		boolean readOnly = property.getTaskProperty().isReadOnly();
		
		DataCheckProperty autoQuoteControlProperty = property.getTaskProperty().getAutoQuoteControlProperty();
		
		titleImageLabel.setImage(property.getTaskProperty().getImage());
		titleLabel.setText(property.getName() + (fragmented ? " (Fragmented)":""));
		titleLabel.setEnabled(visible);
		titleImageLabel.setEnabled(visible);
		
		if (editFragmentsButton != null && !editFragmentsButton.isDisposed())
		{
			editFragmentsButton.removeSelectionListener(this);
			editFragmentsButton.dispose();
			editFragmentsButton = null;
		}
		
		if (autoQuoteButton != null && !autoQuoteButton.isDisposed())
		{
			autoQuoteButton.removeSelectionListener(this);
			autoQuoteButton.dispose();
			autoQuoteButton = null;
		}

		if (dynamicControlsComposite != null && !dynamicControlsComposite.isDisposed())
		{
			dynamicControlsComposite.dispose();
			dynamicControlsComposite = null;
		}

		if (visible && (fragmented || autoQuoteControlProperty != null))
		{
			dynamicControlsComposite = new Composite(editFragmentsComposite, SWT.NONE);
			dynamicControlsComposite.setLayoutData(new GridData());
			dynamicControlsComposite.setLayout(new GridLayout(2,false));
			((GridLayout)dynamicControlsComposite.getLayout()).marginWidth = 0;
			((GridLayout)dynamicControlsComposite.getLayout()).marginHeight = 0;
			
			if (autoQuoteControlProperty != null)
			{
				autoQuoteButton = new Button(dynamicControlsComposite, SWT.CHECK);
				autoQuoteButton.setText("auto-quote");
				autoQuoteButton.setSelection(autoQuoteControlProperty.getValue());
				autoQuoteButton.setLayoutData(new GridData());
				if (readOnly)
					autoQuoteButton.setEnabled(false);
				else
					autoQuoteButton.addSelectionListener(this);
				
			}
			
			if (fragmented)
			{
				editFragmentsButton = new Button(dynamicControlsComposite, SWT.PUSH);
				editFragmentsButton.setLayoutData(new GridData());
				((GridData)editFragmentsButton.getLayoutData()).heightHint = 16;
				editFragmentsButton.setText("...");
				if (readOnly)
					editFragmentsButton.setEnabled(false);
				else
					editFragmentsButton.addSelectionListener(this);
			}
			
			editFragmentsComposite.layout(true);
		}

		mainText.setEnabled(visible);
		mainText.setEditable(!readOnly && visible && !fragmented && getDataTextProperty().getValue() != null);
		
		displayValue();
		
		layout(true);
	}
	
	public void displayParameter()
	{
		try
		{
			if (getDataTextProperty().getTaskProperty().isGeneralised() || getDataTextProperty().getTaskProperty().isFragmented())
				refresh();
		}
		catch (Throwable t){}
	}
	
	public void widgetDefaultSelected(SelectionEvent arg0) 
	{
		widgetSelected(arg0);
	}

	public void widgetSelected(SelectionEvent arg0) 
	{
		Object source = arg0.getSource();
		
		if (source == editFragmentsButton)
		{
			DataTextProperty clone = getDataTextProperty().clone();
			
			FragmentsDialog dialog = new FragmentsDialog(getShell(), clone);
			dialog.open();
			
			if (dialog.getReturnCode() == FragmentsDialog.OK)
			{
				try
				{
					getDataTextProperty().getTaskProperty().getData().setDomElement(clone.getTaskProperty().getData().getDomElement());
					
					refresh();
					
					if (taskUI != null)
						taskUI.configureDeclareNavigator();
				}
				catch (DocumentHelperException e){e.printStackTrace();}
				catch (TEMInvalidTestException e){e.printStackTrace();}
			}
		}
		else if (source == autoQuoteButton)
		{
			getDataTextProperty().getTaskProperty().getAutoQuoteControlProperty().setValue(autoQuoteButton.getSelection());
			getDataTextProperty().getTaskProperty().markDirty();
			displayValue();
		}
	}
	
	public void focusGained(FocusEvent arg0)
	{
		String value = getDataTextProperty().getValue();
		
		if (value != null)
			mainText.setText(value);
		
		mainText.addModifyListener(this);
		mainText.addKeyListener(this);
	}

	public void focusLost(FocusEvent arg0)
	{
		mainText.removeModifyListener(this);
		mainText.removeKeyListener(this);
		
		displayValue();
	}
	
	public void modifyText(ModifyEvent arg0)
	{
		getDataTextProperty().setValue(mainText.getText());
	}

    public void keyPressed(KeyEvent event)
    {
    	if (!getDataTextProperty().getFreeText())
    		if (event.keyCode == SWT.CR || event.keyCode == SWT.TAB)
    			event.doit = false;
    }

	public void keyReleased(KeyEvent e){}
	
	private void displayValue()
	{
		String value = "";
		
		if (getDataTextProperty().getVisible())
		{
			value = getDataTextProperty().getValue();
			
			if (value == null)
				value = TestEditorPlugin.getString("GENERIC_TABLE_NO_MORE_VARIANTS");
			else
			{	
				value = autoQuote(value);
				
				if (value.length() == 0)
					value = TestEditorPlugin.getString("GENERIC_TABLE_EMPTY_STRING");
			}
		}
		
		mainText.setText(value);
	}
	
	private String autoQuote(String value)
	{
		DataCheckProperty autoQuoteControlProperty = getDataTextProperty().getTaskProperty().getAutoQuoteControlProperty(); 
		if (autoQuoteControlProperty != null)
			if (autoQuoteControlProperty.getValue())
				value = "\"" + value + "\"";
		
		return value;
	}
}
