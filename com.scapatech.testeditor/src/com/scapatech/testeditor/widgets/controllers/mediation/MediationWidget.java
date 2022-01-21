package com.scapatech.testeditor.widgets.controllers.mediation;

import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.japi.ScapaJapiControllerTaskMediation;
import com.scapatech.ui.widgets.sections.SectionedItem;
import com.scapatech.ui.widgets.sections.Sections;

public class MediationWidget extends Composite
{
	Sections sections;
	SectionedItem configurationSection, executionSection;
	MediationConfigurationWidget 	configurationWidget;
	MediationExecutionWidget		executionWidget;
	
	ComponentMediation mediation;
	
	ScapaJapiControllerTaskMediation taskMediation;
	
	public MediationWidget(Composite parent, ComponentMediation mediation)
	{
		super(parent, SWT.NONE);
		
		this.mediation = mediation;
		
		setLayout(new GridLayout());
		((GridLayout)getLayout()).marginWidth = 0;
		((GridLayout)getLayout()).marginHeight = 0;
		((GridLayout)getLayout()).verticalSpacing = 0;
		
		sections = new Sections(this, null);
		sections.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		configurationSection = new SectionedItem(sections);
		configurationSection.setText("Configuration");
		configurationWidget = new MediationConfigurationWidget(configurationSection.getContent(), mediation);
		
		executionSection = new SectionedItem(sections);
		executionSection.setText("Execution");
		executionWidget = new MediationExecutionWidget(executionSection.getContent(), mediation);
		
		sections.getSectionedForm().setMaxOpenSections(2);
		sections.itemsAdded();
	}
	
	public void prepareForStart()
	{
		configurationWidget.enableConfiguration(false);
		
		executionWidget.clearText();
		executionWidget.enableExecution(true);
		
		if (configurationSection.getOpen())
			sections.getSectionedForm().toggle(configurationSection);
	}
	
	public void prepareForStop()
	{
		executionWidget.enableExecution(false);
		executionWidget.refreshTimersTable();
	}
	
	public void prepareForAbort()
	{
		executionWidget.enableExecution(false);
		executionWidget.refreshTimersTable();
	}

	public void prepareForCompletion()
	{
		executionWidget.enableExecution(false);
		executionWidget.refreshTimersTable();
	}
	
	public void display(String msg)
	{
		executionWidget.appendText(msg);
	}
}
