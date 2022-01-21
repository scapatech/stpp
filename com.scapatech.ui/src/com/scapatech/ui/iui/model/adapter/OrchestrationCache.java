package com.scapatech.ui.iui.model.adapter;

import java.io.File;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IFolder;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.Path;
import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.ui.ScapaUIImageManager;
import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.widgets.dialogs.PersistedBoundsDialog;
import com.scapatech.ui.widgets.file.FileSelection;
import com.scapatech.ui.widgets.treeble.TableAdapter;
import com.scapatech.ui.widgets.treeble.TreebleColumn;
import com.scapatech.utils.iui.properties.UIEnumerationProperty;
import com.scapatech.utils.iui.properties.UITextProperty;

public class OrchestrationCache extends ArrayList
{
	public IOrchestrationProvider getChoreographyProvider(Object object)
	{
		if (object instanceof IOrchestrationProvider)
		{
			return (IOrchestrationProvider)object;
		}
		else if (object instanceof IFile)
		{
			return getChoreographyProvider((IFile)object);
		}
		else if (object instanceof File)
		{
			return getChoreographyProvider((File)object);
		}
		else if (object instanceof String)
		{
			return getChoreographyProvider(new File((String)object));
		}
		else if (object instanceof ChoreographyElement)
		{
			return getChoreographyProvider((ChoreographyElement)object);
		}
		/*
		else if (object instanceof GroupElement)
		{
			return getChoreographyProvider(((GroupElement)object).getChoreographyElement());
		}
		else if (object instanceof BPELFileElement)
		{
			return getChoreographyProvider(((BPELFileElement)object).getParent());
		}
		else if (object instanceof PartnerLinkElement)
		{
			return getChoreographyProvider(((PartnerLinkElement)object).getParent());
		}
		else if (object instanceof AllComponentsWorkbenchAdapter)
		{
			return ((AllComponentsWorkbenchAdapter)object).getChoreographyProvider();
		}
		else if (object instanceof AllGroupsWorkbenchAdapter)
		{
			return ((AllGroupsWorkbenchAdapter)object).getChoreographyProvider();
		}
		else if (object instanceof RuntimeContainerWorkbenchAdapter)
		{
			return ((RuntimeContainerWorkbenchAdapter)object).getChoreographyProvider();
		}
		else if (object instanceof RuntimeBPELFileElement)
		{
			return getChoreographyProvider(((RuntimeBPELFileElement)object).getParent());
		}
		else if (object instanceof RuntimePartnerLinkElement)
		{
			return getChoreographyProvider(((RuntimePartnerLinkElement)object).getParent());
		}
		else if (object instanceof WSEndpointReference)
		{
			
		}
		*/
		
		/*
		if (object instanceof GroupTreeEditPart)
		{
			GroupElement groupElement = (GroupElement)((GroupTreeEditPart)selected).getModel();
			
			ChoreographyElement ce = new ChoreographyElement();
			
			groupElement.getChoreographyElement().getClone(ce, groupElement.getMembers());
			
			widget.setChoreography(ce);
		}
		*/
		
		return null;
	}
	
	public IOrchestrationProvider getChoreographyProvider(IFile file)
	{
		for (int i=0; i<size(); i++)
		{
			try
			{
				if (((OrchestrationFileProvider)get(i)).getFile().equals(file))
					return (IOrchestrationProvider)get(i);
			}
			catch (Exception e)
			{
				System.out.println(e);
			}
		}
		
		try
		{
			if (ScapaUIPlugin.isValidBenchmarkFileExtension(file.getFileExtension()))
			{
				OrchestrationFileProvider newProvider = new OrchestrationFileProvider(file);
				add(newProvider);
				
				return newProvider;
			}
		}
		catch (Exception e)
		{
			ScapaUIPlugin.DBG.logVisibleError(e, "Failed to open itsa file \"" + file.getFullPath() + "\"", false);
		}
		
		return null;
	}
	
	public IOrchestrationProvider getChoreographyProvider(File file)
	{
		URI relativisedURI = ResourcesPlugin.getWorkspace().getRoot().getLocationURI().relativize(file.toURI());
		
		return getChoreographyProvider(ResourcesPlugin.getWorkspace().getRoot().getFile(new Path(relativisedURI.getPath())));
	}
	
	public IOrchestrationProvider getChoreographyProvider(ChoreographyElement element)
	{
		for (int i=0; i<size(); i++)
		{
			try
			{
				if (((OrchestrationFileProvider)get(i)).getModel() == element)
					return (IOrchestrationProvider)get(i);

				/*
				RuntimeChoreographyElement runtimeModel = ((OrchestrationFileProvider)get(i)).getRuntimeChoreographyElement(element); 
				if (runtimeModel != null)
					return runtimeModel;
				*/
			}
			catch (Exception e){}
		}
		
		return null;
	}
	
	public void refresh()
	{
		int i=0;
		
		while (i < size())
		{
			try
			{
				if (!((OrchestrationFileProvider)get(i)).getFile().exists())
					remove(i);
				else
					i++;
			}
			catch (Exception e)
			{
				i++;
			}
		}
		
		ScapaUIPlugin.DBG.info("OrchestrationCache count = " + size());
	}
	
	public boolean deleteChoreographyProvider(Shell shell, OrchestrationFileProvider provider) throws Exception
	{
		if (MessageDialog.openConfirm(shell, ScapaUIPlugin.getString("CONFIRM_ELEMENT_DELETION_TITLE", ScapaUIPlugin.getString("ITSA_DIAGRAM_FILE")), ScapaUIPlugin.getString("CONFIRM_ELEMENT_DELETION_MESSAGE", new String[]{ScapaUIPlugin.getString("ITSA_DIAGRAM_FILE"), FileSelection.iFile2String(provider.getFile())})))
		{
			boolean cancelled = false;
			
			List components = provider.getModel().getChildren();
			
			List<File> files = new ArrayList<File>();
			 
			for (int i=0; i<components.size(); i++)
			{
				try
				{
					/*
					if (((UIEnumerationProperty)((EditableBPELFileElement)components.get(i)).getUIProperty(EditableBPELFileElement.STUBBED_PROP)).getValue() == BPELFile.EXTERNAL_STATE)
					{
						File file = new File(BPELFile.getFileFromPath(((UITextProperty)((EditableBPELFileElement)components.get(i)).getUIProperty(EditableBPELFileElement.BPEL_FILE_PROP)).getValue()));

						if (!files.contains(file))
							files.add(file);
					}
					*/
				}
				catch (Exception e){}
			}
			
			if (files.size() > 0)
			{
				ConfirmDeleteDialog d = new ConfirmDeleteDialog(shell, files, provider);
				
				if (d.open() == Dialog.OK)
				{
					boolean [] deletes = d.getDeletes();
					
					for (int j=0; j<deletes.length; j++)
					{
						if (deletes[j])
						{
							try
							{
								FileSelection.string2IFile(files.get(j).getPath()).delete(false, null);
							}
							catch (Exception e)
							{
								ScapaUIPlugin.DBG.logVisibleError(e, "Error deleting file", false);
							}
						}
							
					}
				}
				else
				{
					cancelled = true;
				}
			}
			
			if (!cancelled)
			{
				IFolder bpelFilesFolder = (IFolder)FileSelection.string2IFile(provider.getUniquePath("_")).getParent();
				if (bpelFilesFolder.exists() && bpelFilesFolder.members().length == 0)
					bpelFilesFolder.delete(false, null);
				
				provider.getFile().delete(false, null);
				
				remove(provider);
				
				return true;
			}
		}
		return false;
	}
	
	class ConfirmDeleteDialog extends PersistedBoundsDialog
	{
		IOrchestrationProvider provider;
		
		List<File>files;
		boolean [] deletes;
		
		public ConfirmDeleteDialog(Shell shell, List<File> files, IOrchestrationProvider provider)
		{
			super(shell, null);
			
			this.provider = provider;
			
			this.files = files;
			
			deletes = new boolean[files.size()];
			
			for (int i=0; i<deletes.length; i++)
				deletes[i] = true;
			
		}
		
		public Control createDialogArea(Composite parent)
		{
			getShell().setText("Delete Referenced BPEL Files");
			
			Composite composite = (Composite) super.createDialogArea(parent);
			
			composite.setLayout(new GridLayout());
			
			Label label = new Label(composite, SWT.NONE);
			label.setText(provider.getDescription() + " references the following BPEL Files.");

			label = new Label(composite, SWT.NONE);
			label.setText("Delete these files also?");

			FilesList list = new FilesList(composite);
			list.setLayoutData(new GridData(GridData.FILL_BOTH));
			
			return composite;
		}
		
		public boolean [] getDeletes()
		{
			return deletes;
		}
		
		class FilesList extends TableAdapter
		{
			public FilesList(Composite parent)
			{
				super(parent);
				
				getTableViewer().getTable().setLinesVisible(false);
			}
			
			public Object [] getElements(Object inputElement)
			{
				return files.toArray();
			}
			
			public TreebleColumn [] getColumns()
			{
				return new TreebleColumn []{new TreebleColumn("BPEL File", TreebleColumn.EXPAND_AUTO, false),
											new TreebleColumn("Delete", TreebleColumn.EXPAND_NONE, false)};
			}
			
			public String getStringValue(Object element, int column)
			{
				return column == 0 ? ((File)element).getPath() : super.getStringValue(element, column);
			}
			
			public Image getColumnImage(Object element, int column)
			{
				return column == 0 ? ScapaUIPlugin.imageManager.getImage(ScapaUIImageManager.IMG_DEFAULT) : super.getColumnImage(element, column);
			}
			
			public int getColumnType(Object element, int column)
			{
				return column == 0 ? LABEL : BOOLEAN;
			}
			
			public Boolean getBooleanValue(Object element, int column)
			{
				return deletes[files.indexOf(element)];
			}
			
			public void setBooleanValue(Object element, int column, Boolean newValue)
			{
				deletes[files.indexOf(element)] = newValue.booleanValue();
			}
			
		}
	}
}