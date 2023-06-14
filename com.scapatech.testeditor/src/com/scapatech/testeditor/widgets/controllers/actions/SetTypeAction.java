package com.scapatech.testeditor.widgets.controllers.actions;

import java.util.ArrayList;

import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.viewers.IStructuredContentProvider;
import org.eclipse.jface.viewers.LabelProvider;
import org.eclipse.jface.viewers.Viewer;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.ui.dialogs.ListDialog;

import com.scapatech.controller.projects.SCProjectsHelper;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllerTemplatesFolder;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmComponent;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTask;
import com.scapatech.utils.logger.LogStack;

/**
 * Component types are no longer supported and this class is redundant 
 */

public class SetTypeAction extends ControllersTreeAction implements IStructuredContentProvider
{
	ArrayList<String> types = new ArrayList<String>();
	
	public boolean applies(CtmElement element)
	{
		return element instanceof CtmProjectTask && !((CtmProjectTask)element).isDirty() && element.getCTMRootFolder() instanceof CtmControllerTemplatesFolder;
	}
	
	public boolean supportsMultiple()
	{
		return false;
	}
	
	public void run(LogStack logStack, String commandName, ControllersTree controllersTree) throws Exception
	{
		CtmElement selected = getSingleSelected(controllersTree);

		if (selected != null && selected instanceof CtmComponent)
		{
			CtmComponent task = (CtmComponent)selected;
			CtmProject project = task.getCtmProject();
			
			if (project != null)
			{
				types.clear();
				types.add("SCN");
				types.add("WFL");
				
			
				//if (!types.contains(task.getType()))
				//	types.add(task.getType());
				
				//TaskTypeDialog dialog = new TaskTypeDialog(controllersTree.getShell(), task.getType());
				TaskTypeDialog dialog = new TaskTypeDialog(controllersTree.getShell(), SCProjectsHelper.COMPONENT_TLA);
				
				dialog.open();
				
				if (dialog.getReturnCode() == InputDialog.OK)
				{
					String type = dialog.getResult()[0].toString();
					
					if (type != null)
					{
						project.getScapaJapiController().projectSetComponentType(project.getName(), ((CtmProjectTask)selected).getName(), type);
						
						//controllersTree.getViewer().refresh(selected);
						
						postActionSelectionParent = (CtmElement)task.getParent();
						postActionSelectionId = new String[]{task.getName()};
						postActionSelectionFullScan = true;
						
						//postActionSelection = new StructuredSelection(selected);
					}
				}
			}
		}
	}
	
	class TaskTypeDialog extends ListDialog
	{
		public TaskTypeDialog(Shell shell, String type) throws TEMInvalidTestException
		{
			super(shell);
			
			setTitle(TestEditorPlugin.getString("SELECT_TASK_TYPE"));
			setMessage(TestEditorPlugin.getString("TASK_TYPE_DESC"));
			setShellStyle(getShellStyle() | SWT.RESIZE);
			setContentProvider(SetTypeAction.this);
			setLabelProvider(new TestComponentLabelProvider());
			
			setInput("");
			
			setInitialSelections(new Object[]{type});
		}
		
		protected int getTableStyle()
		{
			return SWT.SINGLE | SWT.BORDER;
		}
	}

	class TestComponentLabelProvider extends LabelProvider
	{
		public Image getImage(Object element)
		{
			if (element.equals("WFL"))
				return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_WORKFLOW);
			else if (element.equals("SCN"))
				return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_SCENARIO);
			else
				return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_SCAPA_GREY);
		}
		 
		public String getText(Object element)
		{
			return TestEditorPlugin.getString(element.toString());
		}
	}

	public void inputChanged(Viewer viewer, Object oldInput, Object newInput){}

	public Object[] getElements(Object inputElement)
	{
		return types.toArray(new String[types.size()]);
	}
}
