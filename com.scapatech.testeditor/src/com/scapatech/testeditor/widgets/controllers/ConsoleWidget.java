package com.scapatech.testeditor.widgets.controllers;

import java.util.Iterator;

import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.ui.ISelectionListener;
import org.eclipse.ui.IWorkbenchPart;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.models.dirtiable.IEdit;
import com.scapatech.testeditor.models.dirtiable.IEditProvider;
import com.scapatech.testeditor.models.dirtiable.IEditorFrame;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.element.ITestComponentWrapper;
import com.scapatech.testeditor.widgets.controllers.model.files.CtmFile;
import com.scapatech.testeditor.widgets.controllers.model.files.CtmFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTask;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectUserFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs.CtmResultsDb;
import com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs.CtmResultsDbSnapshot;
import com.scapatech.testeditor.widgets.controllers.model.projects.tests.CtmTest;
import com.scapatech.testeditor.widgets.controllers.model.results.CtmStppdb;
import com.scapatech.testeditor.widgets.controllers.model.tasks.CtmTask;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.segments.SegmentFiltersWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.timerstable.SimpleTimersTree;
import com.scapatech.testeditor.widgets.testcomponent.toggle.TestComponentToggleWidget;
import com.scapatech.utils.logger.LogStack;

public class ConsoleWidget extends Composite implements ISelectionListener, IEditProvider, ISelectionDisplayer
{
	CtmElement		model;
	Control			widget;
	IEditorFrame 	parentEditorFrame;
	
	Composite titleComposite;
	Label imageLabel;
	Label typeLabel;
	Label titleLabel;
	Composite widgetParent;
	
	Composite customTitleComposite;
	
	public ConsoleWidget(Composite parent)
	{
		super(parent, SWT.NONE);
		
		//setBackground(new Color(getShell().getDisplay(), new RGB(183, 155, 191)));
		setLayout(new GridLayout());
		((GridLayout)getLayout()).marginWidth = 0;
		((GridLayout)getLayout()).marginHeight = 0;
		((GridLayout)getLayout()).verticalSpacing = 0;
		
		titleComposite = new Composite(this, SWT.NONE);
		titleComposite.setLayout(new GridLayout(4, false));
		((GridLayout)titleComposite.getLayout()).marginBottom = 0;
		((GridLayout)titleComposite.getLayout()).marginRight = 0;
		imageLabel = new Label(titleComposite, SWT.NONE);
		typeLabel = new Label(titleComposite, SWT.NONE);
		typeLabel.setForeground(getShell().getDisplay().getSystemColor(SWT.COLOR_DARK_GRAY));
		titleLabel = new Label(titleComposite, SWT.NONE);
		titleLabel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		customTitleComposite = new Composite(titleComposite, SWT.NONE);
		//customTitleComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		//((GridData)customTitleComposite.getLayoutData()).heightHint = 5;
		customTitleComposite.setLayout(new GridLayout());
		//customTitleComposite.setBackground(new Color(getShell().getDisplay(), new RGB(183, 155, 191)));
		titleComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		widgetParent = new Composite(this, SWT.NONE);
		widgetParent.setLayout(new FillLayout());
		widgetParent.setLayoutData(new GridData(GridData.FILL_BOTH));
	}
	
	public void selectionChanged(IWorkbenchPart part, ISelection selection)
	{
		if (part != null && part instanceof IEditorFrame)
			parentEditorFrame = (IEditorFrame)part;
		
		selectionHasChanged(new LogStack(this, "SelectionChanged()"), selection);
	}
	
	public void selectionHasChanged(LogStack logStack, ISelection selection)
	{
		model = null;
		
		try
		{
			if (selection != null && !selection.isEmpty())
			{
				if (selection instanceof StructuredSelection)
				{
					if (((StructuredSelection)selection).size() == 1)
					{
						model = (CtmElement)((StructuredSelection)selection).getFirstElement();
					}
					else if (((StructuredSelection)selection).size() > 1)
					{
						model = new MultiSelection(selection.getClass().getSimpleName());
						
						Iterator<?> selectedItems = ((StructuredSelection)selection).iterator();
						
						while (selectedItems.hasNext())
						try
						{
							((MultiSelection)model).addElement((CtmElement)selectedItems.next());
						}
						catch (Throwable ignore){}
					}
				}
			}
		}
		catch (Throwable ignore)
		{
			ignore.printStackTrace();
		}
		
		updateUI(logStack);
	}

	private void updateUI(LogStack logStack)
	{
		logStack.startMethod(this, "updateUI(" + (model == null ? "empty-selection" : (model.getTypeLabel() + ": " + model.getName())) + ")", true);
		
		TestEditorPlugin.debugger.log(logStack.methodDesc(), "Started");
		
		removeControl();
		
		try
		{
			if (model != null)
			{
				if (model instanceof MultiSelection)
				{
					widget = new ChildrenTable(widgetParent, parentEditorFrame);
					((ChildrenTable)widget).setElement((CtmElement)model);
				}
				else if (model instanceof CtmController)
				{
					widget = new ControllerWidget(widgetParent, parentEditorFrame);
					((ControllerWidget)widget).setController((CtmController)model);
				}
				else if (model instanceof CtmFolder || model instanceof CtmProjectUserFolder)
				{
					widget = new ChildrenWidget(widgetParent, parentEditorFrame);
					((ChildrenWidget)widget).setElement((CtmElement)model);
				}
				else if (model instanceof CtmTask || model instanceof CtmProjectTask)
				{
					widget = new TestComponentToggleWidget(widgetParent, parentEditorFrame);
					widget.setBackground(getBackground());
					
					((TestComponentToggleWidget)widget).setCtmTask(model.getScapaJapiController(), (ITestComponentWrapper)model);
				}
				else if (model instanceof CtmTest)
				{
					widget = new TestWidget(widgetParent, parentEditorFrame);
					((TestWidget)widget).setTest((CtmTest)model);
				}
				else if (model instanceof CtmResultsDbSnapshot)
				{
					widget = new ResultsDbSnapshotWidget(widgetParent, parentEditorFrame);
					((ResultsDbSnapshotWidget)widget).setResultsDbSnapshot((CtmResultsDbSnapshot)model);
				}
				else if (model instanceof CtmResultsDb)
				{
					widget = new ChildrenWidget(widgetParent, parentEditorFrame);
					((ChildrenWidget)widget).setElement((CtmElement)model);
				}
				else if (model instanceof CtmRun)
				{
					boolean useAdvanced = true; //model.getCtmControllers().getUseAdvancedRunView(); 
					if (useAdvanced)
					{
						widget = new RunWidget(widgetParent);
						((RunWidget)widget).setRun((CtmRun)model);
					}
					else
					{
						widget = new MessageWidget(widgetParent);
						((MessageWidget)widget).setMessage(model.getClass().getName(), MessageWidget.TYPE_INFO);

						//widget = new SimpleTimersTree(widgetParent);
						//((SimpleTimersTree)widget).setRun((CtmRun)model);
					}
				}
				else if (model instanceof CtmFile)
				{
					/*
					if (model instanceof ITestComponentWrapper)
					{
						widget = new TestComponentToggleWidget(this, parentEditorFrame);
						widget.setBackground(getBackground());
						
						((TestComponentToggleWidget)widget).setCtmTask((ITestComponentWrapper)model);
					}
					else*/ if (model instanceof CtmStppdb)
					{
						if (model.getCtmControllers().getUseAdvancedRunView())
						{
							widget = new RunWidget(widgetParent);
							((RunWidget)widget).setRun(((CtmStppdb)model).getCtmRun());
						}
						else
						{
							widget = new SimpleTimersTree(widgetParent);
							((SimpleTimersTree)widget).setRun(((CtmStppdb)model).getCtmRun());
						}
					}
					else if (model instanceof CtmProject)
					{
						widget = new ChildrenWidget(widgetParent, parentEditorFrame);
						((ChildrenWidget)widget).setElement((CtmElement)model);
					}
					else
					{
						widget = new MessageWidget(widgetParent);
						((MessageWidget)widget).setMessage(model.getClass().getName() + " " + model.getName(), MessageWidget.TYPE_INFO);
					}
				}
				else
				{
					widget = new MessageWidget(widgetParent);
					((MessageWidget)widget).setMessage(model.getClass().getName(), MessageWidget.TYPE_INFO);
				}
			}
		}
		catch (Exception e)
		{
			removeControl();
			
			widget = new MessageWidget(widgetParent);
			((MessageWidget)widget).setMessage("Unexpected " + e.getClass().getName() + "\n" + e.getMessage(), MessageWidget.TYPE_ERROR);
			
			e.printStackTrace();
		}
		
		widgetParent.layout(true);
		
		updateTitle();
		
		if (widget instanceof ITitleCustomisor)
		{
			((ITitleCustomisor)widget).createCustomTitleWidget(customTitleComposite);
			titleComposite.layout(true);
		}
		
		if (widget instanceof RunWidget)
			((RunWidget)widget).updateUI(false);
		else if (widget instanceof SimpleTimersTree)
			try
			{
				((SimpleTimersTree)widget).updateUI(logStack, true, false);
			}
			catch (Exception e)
			{
				e.printStackTrace();
			}
		
		logStack.finishMethod(TestEditorPlugin.debugger);
	}
	
	public void clearCache()
	{
		if (widget instanceof RunWidget)
		{
			((RunWidget)widget).flushDataCache();
			((RunWidget)widget).updateUI(true);	// Technically this is not an automatic update, but we set automatic to true here to force a data-refresh in all RunWidget's sub-widgets.
		}
	}
	
	private void removeControl()
	{
		if (widget != null)
		{
			widget.dispose();
			widget = null;
			
			Control[] customTitleChildren = customTitleComposite.getChildren();
			for (int i=0; i<customTitleChildren.length; i++)
				customTitleChildren[i].dispose();
		}
	}
	
	private void updateTitle()
	{
		Image titleImage = null;
		String titleType = "Nothing Selected";
		String titleText = "";
		
		if (model != null)
		{
			if (model instanceof MultiSelection)
				titleType = "Multiple items selected";
			else
			{
				titleImage = model.getImage();
				titleType = model.getTypeLabel();
				titleText = model.getTreeLabel();
			}
		}

		boolean changed = false;
		
		if (imageLabel.getImage() != titleImage)
		{
			changed = true;
			imageLabel.setImage(titleImage);
		}
		
		if (!typeLabel.getText().equals(titleType))
		{
			changed = true;
			typeLabel.setText(titleType);
		}
		
		if (!titleLabel.getText().equals(titleText))
		{
			changed = true;
			titleLabel.setText(titleText);
		}

		if (changed)
			titleComposite.layout(true);
	}
	
	public IEdit getIEditor()
	{
		if (widget != null)
		{
			if (widget instanceof IEdit)
				return (IEdit)widget;
			else if (widget instanceof IEditProvider)
				return ((IEditProvider)widget).getIEditor();
		}
		return null;
	}
	
	public void update()
	{
		updateTitle();
		
		if (widget != null && widget instanceof IUpdateable)
			((IUpdateable)widget).iUIUpdate();
	}
	
	class MultiSelection extends CtmElement
	{
		public MultiSelection(String name)
		{
			super(null, name);
		}
		
		public void addElement(CtmElement element) throws ScapaJapiException
		{
			children.add(element);
			markChildrenCached(true);
		}
	}
}
