package com.scapatech.testeditor.widgets.controllers.runwidget.filters.agents_iterations;

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;

import com.scapatech.controller.SCException;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.ui.widgets.IntegerSelector;
import com.scapatech.utils.logger.LogStack;

public class IdSelector extends Composite
{
	RunWidget parentRunWidget;
	
	MyIntegerSelector selector;
    
    public IdSelector(Composite parent, RunWidget runWidget, Image img, String title)
    {
        super(parent, SWT.NONE);
        
        this.parentRunWidget = runWidget;
        
        setBackground(parent.getBackground());
        
        setLayout(new GridLayout());
		((GridLayout)getLayout()).marginHeight = 0;
		((GridLayout)getLayout()).marginWidth = 0;
		((GridLayout)getLayout()).horizontalSpacing = 0;
		((GridLayout)getLayout()).verticalSpacing = 0;
		((GridLayout)getLayout()).marginRight = 3;
		
		Composite titleComposite = new Composite(this, SWT.NONE);
		titleComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		titleComposite.setLayout(new GridLayout(2, false));
		((GridLayout)titleComposite.getLayout()).marginHeight = 3;
		((GridLayout)titleComposite.getLayout()).marginWidth = 3;
		
		Label label = new Label(titleComposite, SWT.NONE);
		label.setImage(img);
		
		label = new Label(titleComposite, SWT.NONE);
		label.setText(title);
		label.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		selector = new MyIntegerSelector(this, title, img, false, true, true);
		selector.setLayoutData(new GridData(GridData.FILL_BOTH));
		((GridData)selector.getLayoutData()).widthHint = 70;
    }
    
    class MyIntegerSelector extends IntegerSelector
    {
		public MyIntegerSelector(Composite parent, String title, Image img, boolean horizontal, boolean textEditable, boolean textFirst)
		{
			super(parent, title, img, null, horizontal, textEditable, textFirst);
		}
		
		public void updateContainer(int newValue)
		{
			apply();
			
			saveContainerSettings();
		}
		
		public void saveContainerSettings()
		{
			parentRunWidget.getFiltersWidget().getSettings().save();			
		}
    }
    
    public int getSelectedId()
    {
    	return selector.getValue();
    }
    
	public void setSelectedId(int id)
	{
		selector.setValue(id);
	}
	
	public int getMaxVis()
	{
		return selector.getMaxVis();
	}
	
	public void setMaxVis(int maxVis)
	{
		selector.setMaxVis(maxVis);
	}

	public int getMinVis()
	{
		return selector.getMinVis();
	}
	
	public void setMinVis(int minVis)
	{
		selector.setMinVis(minVis);
	}
	
	public int getMaxLim()
	{
		return selector.getMaxLim();
	}

	public void updateUI(int maxValue) throws ScapaJapiException, SCException
	{
		selector.setRange(1, maxValue);
	}
	
	private void apply()
	{
		CtmRun run = parentRunWidget.getRun();
		
		if (run != null)
		{
			LogStack logStack = new LogStack(this, "apply()");

			boolean useConch = false;
			boolean gotConch = false;

			try
			{
				if (useConch)
				{
					run.getCtmControllers().requestConch(logStack.methodDesc());	// we need to get the conch (for exclusive access to ControllerConnection, which is not thread-safe)
					gotConch = true;
				}
				
				parentRunWidget.updateStats(logStack, true);
				parentRunWidget.updateTable(logStack, true);
				parentRunWidget.updateLogs(logStack, true);
			}
			catch (Throwable t)
			{
				parentRunWidget.reportUIFailure(t);		
			}
			
			if (useConch && gotConch)
				run.getCtmControllers().relinquishConch(logStack.methodDesc(), false);
		}
	}

	public void dispose()
	{
		if (selector != null && !selector.isDisposed())
		{
			selector.dispose();
			selector = null;
		}

		super.dispose();
	}
}