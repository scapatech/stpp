package com.scapatech.testeditor.widgets.taskbench.testcomponent.editors;

import java.util.ArrayList;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.ModifyEvent;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecute;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMPairedMarker;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMTimer;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.TitlePanel;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.tables.ExecuteTable;

public class PairedMarkerEditor extends ElementEditor
{
	Text nameText;
//	Combo typeCombo;
	Text typeText;
	Button timedButton, viewButton, treeViewButton, flatViewButton;
	
	DeclareNavigator declareNavigator;
	
	PairedMarkerEditorModifyListener modifyListener;
	PairedMarkerEditorSelectionListener selectionListener;
	
    public PairedMarkerEditor(Composite parent, TEMPairedMarker mark, ScapaTreeSection section) throws TEMInvalidTestException
    {
        super(parent, mark, section);
        TestEditorPlugin.DBG.info("Paired Marker Editor constructor - assigning widgets");
        
        boolean readOnly = mark.getUsecase().isReadOnly();
        
		modifyListener = new PairedMarkerEditorModifyListener();
		selectionListener = new PairedMarkerEditorSelectionListener();
		
		int style = SWT.FULL_SELECTION | SWT.SINGLE | SWT.BORDER;
		if (readOnly)
			style = style | SWT.READ_ONLY;
		nameText = new Text(new TitlePanel(northPanel, TestEditorPlugin.getString("GENERIC_NAME_TEXT")), style);
		nameText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		nameText.setText(((TEMPairedMarker)element).getName());
		if (!readOnly)
			nameText.addModifyListener(modifyListener);
		
//		typeCombo = new Combo(new TitlePanel(northPanel, "Type"), SWT.DROP_DOWN | SWT.READ_ONLY | SWT.BORDER);
//		typeCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
//		typeCombo.setItems(PairedMarker.types);
//		typeCombo.select(((PairedMarker)element).getType());
//		typeCombo.addSelectionListener(selectionListener);

/*		typeText = new Text(new TitlePanel(northPanel, "Type"), SWT.FULL_SELECTION | SWT.SINGLE | SWT.BORDER);
		typeText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		typeText.setText(PairedMarker.types[((PairedMarker)element).getType()]);
		typeText.setEnabled(false);*/
		
        if (mark instanceof TEMTimer)
        {
        	if (mark.getParent() == mark.getUsecase().getExecute().getSections()[TEMExecute.EXECUTE])
        	{
            	timedButton = new Button(new TitlePanel(northPanel, "Timed"), SWT.CHECK);
        		timedButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
        		timedButton.setBackground(getBackground());
        		/*
    			if (mark.getParent() != mark.getUsecase().getExecute().getSections()[Execute.EXECUTE])
    			{
    				((Timer)mark).setTimed(false);
    				timedButton.setEnabled(false);
    				((TitlePanel)timedButton.getParent()).getLabel().setEnabled(false);
    			}
    			*/
        		timedButton.setSelection(((TEMTimer)mark).isTimed());
        		
        		if (readOnly)
        			timedButton.setEnabled(false);
        		else
        			timedButton.addSelectionListener(selectionListener);
        		
        	}
        	else
        		((TEMTimer)mark).setTimed(false);
        	
    		
    		Composite viewComposite = new Composite(northPanel, SWT.NONE);
    		viewComposite.setLayout(new GridLayout(3, false));
    		viewComposite.setBackground(getBackground());
    		
    		Label viewLabel = new Label(viewComposite, SWT.NONE);
    		viewLabel.setText("Presentation Preference");
    		viewLabel.setBackground(getBackground());
    		
    		treeViewButton = new Button(viewComposite, SWT.RADIO);
    		treeViewButton.setText("Tree View");
    		//treeViewButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
    		treeViewButton.setBackground(getBackground());
    		treeViewButton.setSelection(((TEMTimer)mark).prefersCollapsed());
    		if (readOnly)
    			treeViewButton.setEnabled(false);
    		else
    			treeViewButton.addSelectionListener(selectionListener);

    		flatViewButton = new Button(viewComposite, SWT.RADIO);
    		flatViewButton.setText("Flat View");
    		//flatViewButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
    		flatViewButton.setBackground(getBackground());
    		flatViewButton.setSelection(!((TEMTimer)mark).prefersCollapsed());
    		if (readOnly)
    			flatViewButton.setEnabled(false);
    		else
    			flatViewButton.addSelectionListener(selectionListener);
    		

    		
    		/*
    		viewButton = new Button(new TitlePanel(northPanel, "View"), SWT.CHECK);
    		viewButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
    		viewButton.setBackground(getBackground());
    		viewButton.setSelection(((Timer)mark).prefersCollapsed());
    		viewButton.addSelectionListener(selectionListener);
    		*/

    		//if (((Timer)mark).isCollapsible())
    		{
	        	ArrayList children = ((TEMTimer)mark).getFlattenedChildren();
	       
		        Composite composite = new Composite(centerPanel, SWT.NONE);
		        composite.setBackground(parent.getBackground());
		        composite.setLayout(new GridLayout());
		        
				Label label = new Label(composite, SWT.NONE);
				label.setText("Sub-Sequence Content");
				label.setBackground(getBackground());
		        ExecuteTable table = new ExecuteTable(composite, mark, children, this, false);
				table.setLayoutData(new GridData(GridData.FILL_BOTH));
				
				TitlePanel declarePanel = new TitlePanel(composite, TestEditorPlugin.getString("GENERIC_TITLE_PANEL_VARIANTINDEX") + ":");
				declarePanel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
				
				declareNavigator = new DeclareNavigator(mark.getUsecase(), declarePanel, table);
				declareNavigator.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
				declareNavigator.setZoomable(false);
				declareNavigator.setVariantCount(mark.getDeclare().getMaxVariantCount() - 1);
				
				setMinHeight(260);
    		}
        }
		else
			setMinHeight(120);
		
		setContent(content);
    }
    
	class PairedMarkerEditorModifyListener implements ModifyListener
	{
		public void modifyText(ModifyEvent event)
		{
			TestEditorPlugin.DBG.info("Paired Marker Editor - key release detected");
			TEMPairedMarker element1, element2;			
			try
			{
				Object source = event.getSource();
				
				if (source == nameText)
				{
					String newName = nameText.getText();
					element1 = ((TEMPairedMarker)element);
										
					
					if (((TEMExecuteSection)element1.getParent()).isTimerNameUsed(element1, newName))
					{
						MessageDialog.openError(getShell(),TestEditorPlugin.getString("PAIRED_MARKER_NAME_USED_TITLE"),TestEditorPlugin.getString("PAIRED_MARKER_NAME_USED_MSG",newName));
						return;	
					}
					
					if (!element1.getName().equals(newName))
					{
						// Okay, lets find the other of the pair	
						element2 = ((TEMExecuteSection)element1.getParent()).getPair(element1);

						element1.setName(newName);
						element2.setName(newName);
											
						
						//titleLabel.setText(element.getEditorLabel());
						//titleLabel.pack(true);
						//titleLabel.redraw();
						
						refreshTitle();
						updateTree(element1);
						updateTree(element2);
						markDirty();
					}
				}
			}
			catch (TEMInvalidTestException e)
			{
				TestEditorPlugin.DBG.error("Cannot update TestComponent");
				//TestEditorPlugin.DBG.logVisibleError(e,"Cannot update TestComponent",false);
				MessageDialog.openError(getShell(),TestEditorPlugin.getString("GENERIC_OPEN_ERROR"), e.getMessage());
			}
		}
	}
	
	class PairedMarkerEditorSelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			Object source = e.getSource();
			
			if (source == timedButton)
			{
				TEMTimer partner = ((TEMTimer)((TEMExecuteSection)element.getParent()).getPair((TEMTimer)element));
				
				((TEMTimer)element).setTimed(timedButton.getSelection());
				partner.setTimed(timedButton.getSelection());
				
				refreshTitle();
				
				updateTree(element);
				updateTree(partner);
				markDirty();
			}
			else if (source == treeViewButton || source == flatViewButton)
			{
				if (((Button)source).getSelection())
				{
					boolean prefersCollapsed = source == treeViewButton;
				
					TEMTimer partner = ((TEMTimer)((TEMExecuteSection)element.getParent()).getPair((TEMTimer)element));
				
					((TEMTimer)element).setPrefersCollapsed(prefersCollapsed);
					partner.setPrefersCollapsed(prefersCollapsed);
					
					refreshTitle();
					
					refreshTree(element.getParent());
					markDirty();
					
					if (((TEMTimer)element).getType() == TEMTimer.FINISH && prefersCollapsed)
						setSelection(partner);
				}
			}
		}
	}
	
    public void dispose()
    {
    	if (declareNavigator != null && !declareNavigator.isDisposed())
    		declareNavigator.dispose();
    	
    	super.dispose();
    }
}