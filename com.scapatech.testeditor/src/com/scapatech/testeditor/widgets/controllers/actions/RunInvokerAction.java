package com.scapatech.testeditor.widgets.controllers.actions;

import java.net.URL;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.resource.ImageDescriptor;

import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmComponent;
import com.scapatech.ui.views.control.ControlView;
import com.scapatech.utils.application.Invoker;

public class RunInvokerAction extends Action
{
	ControlView controlView;
	ControllersTree controllersTree;
	CtmComponent component;
	TEMTestComponent task;
	Invoker invoker;
	
	public RunInvokerAction(ControlView controlView, ControllersTree controllersTree, CtmComponent component, TEMTestComponent task, Invoker invoker)
	{
		super();
		
		this.controlView = controlView;
		this.controllersTree = controllersTree;
		this.component = component;
		this.task = task;
		this.invoker = invoker;
		
		setText(invoker.getName());
		
		try
		{
			setImageDescriptor(ImageDescriptor.createFromURL(new URL(TestEditorPlugin.getDefault().getBundle().getEntry("/"), "applications/" + task.getApplicationName() + "/" + invoker.getImage())));
		}
		catch (Exception e){}
	}
}
