package com.scapatech.testeditor.widgets.taskbench.testcomponent.editors;

import org.eclipse.swt.SWT;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.events.ModifyEvent;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Text;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.search.TEMSearchProperty;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.GrabbingTitlePanel;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.TitlePanel;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.tables.IntentsTable;

public class CallEditor extends ElementEditor
{
	Text returnText;
	Text startTimeText;
	Text endTimeText;
	Text durationText;
	Text timingText;
	Text classText;
	Text functionText;
	Text signatureText;
	
	DeclareNavigator declareNavigator;
	
	CallEditorModifyListener modifyListener;
		
    public CallEditor(Composite parent, TEMApiCall call, ScapaTreeSection section) throws TEMInvalidTestException
    {
        super(parent, call, section);
        
		TestEditorPlugin.DBG.info("Call Editor constructor - assigning widgets");

		modifyListener = new CallEditorModifyListener();
		
		TitlePanel infoPanel = new TitlePanel(northPanel, TestEditorPlugin.getString("CALL_EDITOR_RETURN_TEXT"));
		
		Composite infoComposite = new Composite(infoPanel, SWT.NONE);
		//((GridLayout)infoPanel.getLayout()).marginHeight = 0;
		//((GridLayout)infoPanel.getLayout()).marginWidth = 0;
		infoComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		infoComposite.setBackground(getBackground());
		//infoComposite.setBackground(new Color(infoComposite.getDisplay(), 23,45,145));
		infoComposite.setLayout(new GridLayout(2, false));
		((GridLayout)infoComposite.getLayout()).marginHeight = 0;
		((GridLayout)infoComposite.getLayout()).marginWidth = 0;

		
		returnText = new Text(infoComposite, SWT.FULL_SELECTION | SINGLE_MULTI | SWT.BORDER | SWT.READ_ONLY);
		returnText.setLayoutData(new GridData());
		((GridData)returnText.getLayoutData()).widthHint = 50;
		returnText.setText(((TEMApiCall)element).getReturnValue());
		//returnText.addKeyListener(keyListener);
		
		TitlePanel timingPanel = new TitlePanel(infoComposite, TestEditorPlugin.getString("CALL_EDITOR_TIMING_TEXT"));

		timingText = new Text(timingPanel, SWT.FULL_SELECTION | SINGLE_MULTI | SWT.BORDER | SWT.READ_ONLY);
		timingPanel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		//((GridLayout)timingPanel.getLayout()).marginHeight = 0;
		((GridLayout)timingPanel.getLayout()).marginWidth = 0;
		timingText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		timingText.setText(((TEMApiCall)element).getTimingString());
		//timingText.addKeyListener(keyListener);
		
		/*
		returnText = new Text(new TitlePanel(northPanel, TestEditorPlugin.getString("CALL_EDITOR_RETURN_TEXT")), SWT.FULL_SELECTION | SINGLE_MULTI | SWT.BORDER | SWT.READ_ONLY);
		returnText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		returnText.setText(((Call)element).getReturnValue());
		//returnText.addKeyListener(keyListener);

		timingText = new Text(new TitlePanel(northPanel, TestEditorPlugin.getString("CALL_EDITOR_TIMING_TEXT")), SWT.FULL_SELECTION | SINGLE_MULTI | SWT.BORDER | SWT.READ_ONLY);
		timingText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		timingText.setText(((Call)element).getTimingString());
		//timingText.addKeyListener(keyListener);
		*/
		
		/*
		startTimeText = new Text(new TitlePanel(northPanel, "Start Time"), SWT.FULL_SELECTION | SINGLE_MULTI | SWT.BORDER);
		startTimeText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		startTimeText.setText(((Call)element).getStartTime());
		startTimeText.addKeyListener(keyListener);

		endTimeText = new Text(new TitlePanel(northPanel, "End Time"), SWT.FULL_SELECTION | SINGLE_MULTI | SWT.BORDER);
		endTimeText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		endTimeText.setText(((Call)element).getEndTime());
		endTimeText.addKeyListener(keyListener);

		Composite durationComposite = new Composite(new TitlePanel(northPanel, "Duration"), SWT.NONE);
		durationComposite.setBackground(getBackground());
		durationComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		durationComposite.setLayout(new GridLayout(2, false));
		((GridLayout)durationComposite.getLayout()).marginHeight = 0;
		((GridLayout)durationComposite.getLayout()).marginWidth = 0;
		durationText = new Text(durationComposite, SWT.FULL_SELECTION | SINGLE_MULTI | SWT.BORDER);
		durationText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		durationText.setText(((Call)element).getDuration());
		durationText.addKeyListener(keyListener);
		durationText.addVerifyListener(numericVerifyListener);
		Label msLabel = new Label(durationComposite, SWT.NONE);
		msLabel.setBackground(getBackground());
		msLabel.setText("ms");
		*/
		
		if (false && ((TEMApiCall)element).getConnector().isProcedureArgListVariable(((TEMApiCall)element).getProcedure()))
		{
			classText = new Text(new TitlePanel(northPanel, TestEditorPlugin.getString("CALL_EDITOR_CLASS_TEXT")), SWT.FULL_SELECTION | SINGLE_MULTI | SWT.BORDER);
			classText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			classText.setText(((TEMApiCall)element).getClassName());
			classText.addModifyListener(modifyListener);
			
			functionText = new Text(new TitlePanel(northPanel, TestEditorPlugin.getString("CALL_EDITOR_FUNCTION_TEXT")), SWT.FULL_SELECTION | SINGLE_MULTI | SWT.BORDER);
			functionText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			functionText.setText(((TEMApiCall)element).getFunction());
			functionText.addModifyListener(modifyListener);
	
			signatureText = new Text(new TitlePanel(northPanel, TestEditorPlugin.getString("CALL_EDITOR_SIGNATURE_TEXT")), SWT.FULL_SELECTION | SINGLE_MULTI | SWT.BORDER);
			signatureText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			signatureText.setText(((TEMApiCall)element).getSignature());
			signatureText.addModifyListener(modifyListener);
			
			setMinHeight(360);
		}
		else
		{
			setMinHeight(300);
		}
		
		Composite intentsComposite = new Composite(centerPanel, SWT.NONE);
		intentsComposite.setLayout(new GridLayout());
		intentsComposite.setBackground(getBackground());
		((GridLayout)intentsComposite.getLayout()).marginHeight = 0;
		((GridLayout)intentsComposite.getLayout()).horizontalSpacing = 0;
		//((GridLayout)intentsComposite.getLayout()).verticalSpacing = 0;
		
		//GrabbingTitlePanel intentsTitlePanel = new GrabbingTitlePanel(intentsComposite, TestEditorPlugin.getString("CALL_EDITOR_GRABBING_TITLEPANEL_ARGUMENTS"));
		//intentsTitlePanel.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		//IntentsTable intentsTable = new IntentsTable(intentsComposite, (TEMApiCall)element, this);
		
		Composite gtp = new GrabbingTitlePanel(intentsComposite, "Arguments");
		gtp.setLayoutData(new GridData(GridData.FILL_BOTH));
		((GridLayout)gtp.getLayout()).marginHeight = 0;
		((GridLayout)gtp.getLayout()).marginWidth = 0;
		
		IntentsTable intentsTable = new IntentsTable(gtp, (TEMApiCall)element, this);
		intentsTable.setLayoutData(new GridData(GridData.FILL_BOTH));

		TitlePanel declarePanel = new TitlePanel(intentsComposite, TestEditorPlugin.getString("GENERIC_TITLE_PANEL_VARIANTINDEX") + ":");
		declarePanel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		((GridLayout)declarePanel.getLayout()).marginWidth = 0;

		declareNavigator = new DeclareNavigator(((TEMTestComponentElement)element).getUsecase(), declarePanel, intentsTable);
		declareNavigator.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		declareNavigator.setZoomable(false);
		declareNavigator.setVariantCount(((TEMApiCall)element).getDeclare().getMaxVariantCount() - 1);
		
		setContent(content);
    }
    
	
	class CallEditorModifyListener implements ModifyListener
	{
		public void modifyText(ModifyEvent event)
		{
			Object source = event.getSource();
			
			TestEditorPlugin.DBG.info("Key Listestener - key release detected");			
			
			if (source == returnText)
			{
				String newReturnValue = returnText.getText();
				
				if (!((TEMApiCall)element).getReturnValue().equals(newReturnValue))
				{
					((TEMApiCall)element).setReturnValue(newReturnValue);
					markDirty();
				}
			}
			else if (source == startTimeText)
			{
				String newStartTime = startTimeText.getText();
				
				if (!((TEMApiCall)element).getStartTime().equals(newStartTime))
				{
					((TEMApiCall)element).setStartTime(newStartTime);
					markDirty();
				}
			}
			else if (source == endTimeText)
			{
				String newEndTime = endTimeText.getText();
				
				if (!((TEMApiCall)element).getEndTime().equals(newEndTime))
				{
					((TEMApiCall)element).setEndTime(newEndTime);
					markDirty();
				}
			}
			else if (source == durationText)
			{
				String newDuration = durationText.getText();
				
				if (!((TEMApiCall)element).getDuration().equals(newDuration))
				{
					((TEMApiCall)element).setDuration(newDuration);
					markDirty();
				}
			}
			else if (source == classText)
			{
				String newClassName = classText.getText();
				
				if (!((TEMApiCall)element).getClassName().equals(newClassName))
				{
					((TEMApiCall)element).setClassName(newClassName);
					markDirty();
				}
			}
			else if (source == functionText)
			{
				String newFunction = functionText.getText();
				
				if (!((TEMApiCall)element).getFunction().equals(newFunction))
				{
					((TEMApiCall)element).setFunction(newFunction);
					markDirty();
				}
			}
			else if (source == signatureText)
			{
				String newSignature = signatureText.getText();
				
				if (!((TEMApiCall)element).getSignature().equals(newSignature))
				{
					((TEMApiCall)element).setSignature(newSignature);
					markDirty();
				}
			}
		}
	}
	
	public void showSearchResult(TEMSearchProperty searchProperty)
	{
		//System.out.println("Here we go " + searchProperty.propertyName + " " + searchProperty.propertyValue + " " + searchProperty.startIndex + " " + searchProperty.endIndex);
		
		Text text = null;
		
		if (searchProperty.propertyName.equals("duration"))
		{
			text = timingText;
		}
		else if (searchProperty.propertyName.equals("startTime"))
		{
			text = timingText;
		}
		else if (searchProperty.propertyName.equals("endTime"))
		{
			text = timingText;
		}
		else if (searchProperty.propertyName.equals("returnValue"))
		{
			text = returnText;
		}
		else if (searchProperty.propertyName.equals("class"))
		{
			text = classText;
		}
		else if (searchProperty.propertyName.equals("function"))
		{
			text = functionText;
		}
		else if (searchProperty.propertyName.equals("signature"))
		{
			text = signatureText;
		}

		if (text != null)
		{
			showSearchResult(searchProperty, text);
		}
	}
	
    public void dispose()
    {
    	if (declareNavigator != null && !declareNavigator.isDisposed())
    		declareNavigator.dispose();
    	
    	super.dispose();
    }
}
