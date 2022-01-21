package com.scapatech.testeditor.widgets.testcomponent.template_tree;

import java.util.ArrayList;

import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;

import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameterChild;
import com.scapatech.testeditor.widgets.testcomponent.template.VariableParametersArrayList;
import com.scapatech.testeditor.widgets.testcomponent.template.VariableParametersWidget;
import com.scapatech.ui.widgets.sections.SectionedItem;
import com.scapatech.ui.widgets.sections.Sections;

public class TemplatisedTestComponentWidget2 extends Composite
{
	TemplatisedTestComponent model;
	
	Composite ungroupedParametersComposite;
	
	public TemplatisedTestComponentWidget2(Composite parent)
	{
		super(parent, SWT.NONE);
		
		setLayout(new GridLayout());
	}
	
	public void setTestComponent(TEMTestComponent testComponent)
	{
		model = new TemplatisedTestComponent(null);
		model.setTestComponent(testComponent);
		
		ArrayList<TemplatisedParameter> ungroupedParameters = model.getUngroupedParameters();
		
		if (ungroupedParameters != null && ungroupedParameters.size() > 0)
		{
			ungroupedParametersComposite = new Composite(this, SWT.NONE);
			ungroupedParametersComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			ungroupedParametersComposite.setLayout(new GridLayout(2, false));
			
			presentTemplatisedParameters(ungroupedParameters, ungroupedParametersComposite);
		}
		
		ArrayList<TemplatisedGroup> groups = model.getGroups();
		
		if (groups != null && groups.size() > 0)
		{
			Sections sections = new Sections(this, getClass().getSimpleName() + "_" + testComponent.getName() + "_Sections");
			sections.setLayoutData(new GridData(GridData.FILL_BOTH));
			
			for (int i=0; i<groups.size(); i++)
			{
				TemplatisedGroup tg = groups.get(i);

				SectionedItem item = new SectionedItem(sections);
				item.setText(tg.getName());
				
				Composite composite = new Composite(item.getContent(), SWT.NONE);
				//ungroupedParametersComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
				composite.setLayout(new GridLayout(2, false));
				
				ArrayList<TemplatisedParameter> parameters = tg.getParameters();
				
				presentTemplatisedParameters(parameters, composite);
			}
			
			sections.itemsAdded();
		}
	}
	
	private void presentTemplatisedParameters(ArrayList<TemplatisedParameter> parameters, Composite parent)
	{
		VariableParametersArrayList vp = new VariableParametersArrayList();
		
		for (int i=0; i<parameters.size(); i++)
		{
			TemplatisedParameter tp = parameters.get(i);
			
			if (tp.getParameter().isVariedAtRuntime())
				vp.add(tp.getParameter());
			else
			{
				Label label = new Label(parent, SWT.NONE);
				label.setText(tp.getParameter().getName());
				
				Text text = new Text(parent, SWT.BORDER);
				text.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
				
				ArrayList variants = tp.getParameter().getVariants();
				
				int index = variants.size() == 1 ? 0 : 1;
				
				text.setText(((TEMParameterChild)variants.get(index)).getValue());
			}
		}
		
		if (vp.size() > 0)
		{
			VariableParametersWidget variantsComposite = new VariableParametersWidget(parent, null, vp, null);
			variantsComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
			((GridData)variantsComposite.getLayoutData()).horizontalSpan = 2;
		}
	}
}
