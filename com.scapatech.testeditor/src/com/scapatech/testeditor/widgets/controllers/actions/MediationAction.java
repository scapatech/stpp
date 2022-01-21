package com.scapatech.testeditor.widgets.controllers.actions;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.MessageDialog;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiControllerTask;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.mediation.ComponentMediation;
import com.scapatech.testeditor.widgets.controllers.mediation.MediationDialog;
import com.scapatech.testeditor.widgets.controllers.model.CtmException;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmComponent;
import com.scapatech.ui.views.control.ControlView;
import com.scapatech.utils.document.DocumentHelper;

/**
 * Here 'Mediator' refers to both mediators AND collators (which are essentially treated as a sub-class of mediators).
 * 
 * @author NeilS_000
 *
 */
public class MediationAction extends Action
{
	static final boolean INTERACTIVE = true;
	
	static final short CONFIGURE = 0;
	static final short RUN = 1;
	static final short COMPLETE = 2;
	
	ControlView controlView;
	ControllersTree controllersTree;
	CtmComponent component;
	
	String id;
	String name;
	String desc;
	
	public MediationAction(ControlView controlView, ControllersTree controllersTree, CtmComponent component, String mediatorId, String mediatorName, String mediatorDesc)
	{
		super();
		
		this.controlView = controlView;
		this.controllersTree = controllersTree;
		this.component = component;
		
		this.id = mediatorId;
		this.name = mediatorName;
		this.desc = mediatorDesc;
		
		setText(name);
		setToolTipText(desc);
	}
	
	public void run()
	{
		String methodDesc = getClass().getSimpleName() + "(" + id + ")";
		boolean useConch = false;
		
		try
		{
			if (useConch)
				controllersTree.getCtmControllers().requestConch(methodDesc);

			ComponentMediation mediation = null;
			
			try
			{
				if (INTERACTIVE)
				{
					mediation = new ComponentMediation(component, id, name, desc);
					
					Dialog dialog = new MediationDialog(controllersTree.getShell(), mediation);
					
					dialog.open();
				}
				else
				{
					ScapaJapiController controller = component.getScapaJapiController();
					
					// Create the Task editing session (seeding it with the behaviour from the Component)
					ScapaJapiControllerTask controllerTask = controller.createTask(new DocumentHelper().convertDocumentToStringNoDTD(component.getTestComponent(controller).getDomElement().getOwnerDocument()));
					
					controllerTask.mediate(id);
					
					component.getTestComponent(component.getScapaJapiController()).setDomElement(new DocumentHelper().fetchScapaDocFromXMLContainer(controllerTask.getBehaviour(), false).getDocumentElement());
					component.markModified();
					component.markDirty();
					
					controllerTask.destroy();
				}
			}
			catch (Exception e)
			{
				MessageDialog.openError(controllersTree.getShell(), "Cannot run " + name, "Unexpected " + e.getClass().getSimpleName() + ".\n\n" + e.getMessage());
			}
			
			try{if(mediation != null)mediation.finalise();}catch(ScapaJapiException ignore){}

			controllersTree.getViewer().refresh(controllersTree.getVisibleAncestor(component), true);
			
			if (useConch)
				controllersTree.getCtmControllers().relinquishConch(methodDesc, true);
		}
		catch (CtmException e)
		{
			MessageDialog.openError(controllersTree.getShell(), "Cannot run " + name, "Unexpected " + e.getClass().getSimpleName() + ".\n\n" + e.getMessage());
		}
		catch (InterruptedException ignore){}
	}
}
