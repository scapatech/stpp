package com.scapatech.ui.iui.model.adapter;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.util.ArrayList;
import java.util.EventObject;
import java.util.List;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IFolder;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.IPath;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.Status;
import org.eclipse.core.runtime.jobs.Job;
import org.eclipse.swt.graphics.Image;
import org.eclipse.ui.model.IWorkbenchAdapter;

import com.scapatech.ui.ScapaUIImageManager;
import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.widgets.file.FileSelection;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.iui.properties.UITextProperty;

public class OrchestrationFileProvider extends OrchestrationProviderAdapter
{
	IFile file;
	
	ArrayList engines = new ArrayList();
	
	public static final String BPEL_FILES_FOLDER_POSTFIX = "_bpel_files";
	
	static final DocumentHelper documentHelper = new DocumentHelper();
	
	public OrchestrationFileProvider(IFile file) throws Exception
	{
		this.file = file;
		
		if (file.getContents().available() > 0)
		{
			model.setDomElement(documentHelper.fetchDocumentFromXMLContainer(file.getLocation().toOSString(), false).getDocumentElement());
			model.setChoreographyProvider(this);
		}
		
		workbenchAdapter = new ChoreographyFileAdapter(this);
		
		commandStack.addCommandStackListener(this);
	}
	
	public IFile getFile()
	{
		return file;
	}
	
	public void setFile(IFile file)
	{
		this.file = file;
	}
	
	public Image getImage()
	{
		return ScapaUIPlugin.imageManager.getImage(ScapaUIImageManager.IMG_DEFAULT);
	}
	
	public String getDescription()
	{
		return file.getName();
	}
	
	public IWorkbenchAdapter getWorkbenchAdapter()
	{
		return workbenchAdapter;
	}
	
	public String getUniquePath(String baseName)
	{
		return getUniquePath(baseName, true);
	}
	
	public String getUniquePath(String baseName, boolean askModel)
	{
		askModel = false;
		
		int uniqueIndex = 1;
		
		int numberIndex = 0;
		boolean uniqueIndexFound = false;
		while(numberIndex < baseName.length() && !uniqueIndexFound)
		{
			try
			{
				uniqueIndex = Integer.parseInt(baseName.substring(numberIndex));
				uniqueIndexFound = true;
				baseName = baseName.substring(0, numberIndex);
			}
			catch (NumberFormatException e)
			{
				numberIndex++;
			}
		}
		
		String separator = baseName.endsWith(" ") ? "" : " ";
		
		String uniqueName = baseName + separator + (uniqueIndex++);
		
		while (askModel && getModel().isNameUsed(uniqueName, null))
		{
			uniqueName = baseName + separator + (uniqueIndex++);
		}
		
		uniqueName += ".bpel";
		
		while((new java.io.File(getBPELPath(uniqueName))).exists())
		{
			uniqueName = baseName + separator + (uniqueIndex++) + ".bpel";
		}
		
		return getBPELPath(uniqueName);
	}
	
	String getBPELPath(String fileName)
	{
		String path = file.getParent().getLocation().toString();
		
		path += (path.endsWith("/")?"":"/") + getBPELFilesFolderName();
		
		return path + (path.endsWith("/")?"":"/") + fileName;
	}
	
	String getBPELFilesFolderName()
	{
		return getChoreographyName() + BPEL_FILES_FOLDER_POSTFIX;
	}

	public String getChoreographyName()
	{
		return file.getName().substring(0, file.getName().lastIndexOf("."));
	}
	
	public void commandStackChanged(EventObject event)
	{
		saveModelToFile();
	}
	
	public void saveModelToFile()
	{
		try 
		{
			file.setContents(new ByteArrayInputStream(documentHelper.convertDocumentToStringNoDTD(getModel().getDomElement().getOwnerDocument()).getBytes()), true, false, null);
		}
		catch (Exception e) 
		{ 
			ScapaUIPlugin.DBG.logVisibleError(e, "Error Saving ITSA Diagram to file: " + FileSelection.iFile2String(file), true);
		}
	}
	
	/*
	public void registerEngine(RuntimeChoreographyElement runtime)
	{
		engines.add(runtime);

		try
		{
			file.refreshLocal(IResource.DEPTH_INFINITE, null);
		}
		catch (Exception e) 
		{ 
			e.printStackTrace();
		}
	}
	
	public void deregisterEngine(RuntimeChoreographyElement runtime)
	{
		engines.remove(runtime);

		try
		{
			file.refreshLocal(IResource.DEPTH_INFINITE, null);
		}
		catch (Exception e) 
		{ 
			e.printStackTrace();
		}
	}
	
	public ArrayList getEngines()
	{
		return engines;
	}
	
	public RuntimeChoreographyElement getRuntimeChoreographyElement(ChoreographyElement element)
	{
		for (int i=0; i<engines.size(); i++)
		{
			if (((RuntimeChoreographyElement)engines.get(i)).getModel() == element)
			{
				return (RuntimeChoreographyElement)engines.get(i);
			}
		}
		
		return null;
	}
	*/
	
	public void move(IPath newLocation) throws Exception
	{
		if (!newLocation.equals(getFile().getFullPath()))
		{
			/*
			List<EditableBPELFileElement> moveableBpelFileComponents = getMoveableBPELFileComponents(); 
			
			IFolder bpelFilesFolder = (IFolder)FileSelection.string2IFile(getUniquePath("_", false)).getParent();
			
			ScapaUIPlugin.DBG.logVisibleInfo(null, "BPELFileFolder (pre-move) = " + bpelFilesFolder.getFullPath(), false);
			
			IFile diagramFile = getFile();
			
			Job job = new MoveResourceJob(diagramFile, newLocation);
			job.schedule();
			job.join();
			
			setFile(ResourcesPlugin.getWorkspace().getRoot().getFile(newLocation));

			if (moveableBpelFileComponents.size() > 0)
				((IFolder)FileSelection.string2IFile(getUniquePath("_", false)).getParent()).create(false, true, null);
			
			moveMoveableBPELFileComponents(moveableBpelFileComponents, true);
			
			ScapaUIPlugin.DBG.logVisibleInfo(null, "BPELFileFolder (post-move) = " + bpelFilesFolder.getFullPath(), false);
			
			if (bpelFilesFolder.exists() && bpelFilesFolder.members().length == 0)
			{
				job = new DeleteResourceJob(bpelFilesFolder);
				job.schedule();
				job.join();
			}
			*/
		}
	}
	
	/*
	public void moveBPELFileComponents() throws Exception
	{
		List<EditableBPELFileElement> components = getMoveableBPELFileComponents();
		moveMoveableBPELFileComponents(components, false);
	}
	
	private List<EditableBPELFileElement> getMoveableBPELFileComponents()
	{
		List components = getModel().getChildren();
		
		List<EditableBPELFileElement> moveableBpelFileComponents = new ArrayList<EditableBPELFileElement>();
		 
		for (int i=0; i<components.size(); i++)
		{
			try
			{
				if (((UITextProperty)((EditableBPELFileElement)components.get(i)).getUIProperty(BPELFileElement.BPEL_FILE_PROP)).getValue().length() > 0)
				{
					File file = new File(BPELFile.getFileFromPath(((UITextProperty)((EditableBPELFileElement)components.get(i)).getUIProperty(EditableBPELFileElement.BPEL_FILE_PROP)).getValue()));
					
					String fileBaseName = file.getName();
					if (fileBaseName.indexOf('.') > 0)
						fileBaseName = fileBaseName.substring(0, fileBaseName.lastIndexOf('.'));
					
					System.out.println(file.getParentFile().getPath());
					System.out.println((new File(getUniquePath("_", false))).getParentFile().getPath());
					
					if ((!file.exists() || file.getParentFile().equals((new File(getUniquePath("_", false))).getParentFile())) && !moveableBpelFileComponents.contains(file))
						moveableBpelFileComponents.add((EditableBPELFileElement)components.get(i));
				}
			}
			catch (Exception e){}
		}
		
		return moveableBpelFileComponents;
	}
	
	private void moveMoveableBPELFileComponents(List<EditableBPELFileElement> components, boolean move)
	{
		for (int i=0; i<components.size(); i++)
		{
			try
			{
				UITextProperty bpelFileProperty = (UITextProperty)components.get(i).getUIProperty(EditableBPELFileElement.BPEL_FILE_PROP); 
				
				String componentBPELFilePath = bpelFileProperty.getValue();

				File bpelFile = new File(BPELFile.getFileFromPath(componentBPELFilePath));
				
				String fileBaseName = bpelFile.getName();
				if (fileBaseName.indexOf('.') > 0)
					fileBaseName = fileBaseName.substring(0, fileBaseName.lastIndexOf('.'));
				
				String newComponentBPELFilePath = getUniquePath(fileBaseName, false);
				
				if (move)
				{
					IPath newPath = FileSelection.string2IFile(newComponentBPELFilePath).getFullPath();
					
					Job job = new MoveResourceJob(FileSelection.string2IFile(bpelFile.getPath()), newPath);
					job.schedule();
					job.join();
				}
				else
				{
					newComponentBPELFilePath = newComponentBPELFilePath.substring(0, newComponentBPELFilePath.lastIndexOf('/') + 1);
					newComponentBPELFilePath += fileBaseName + ".bpel";
				}
				
				bpelFileProperty.setValue(BPELFile.getPathFromFile(newComponentBPELFilePath));
			}
			catch (Exception e)
			{
				ScapaUIPlugin.DBG.logVisibleError(e, "Error moving BPELFile Component", true);
			}
		}
		
		saveModelToFile();
	}
	*/
	
	class MoveResourceJob extends Job
	{
		IResource resource;
		IPath newPath;
		
		public MoveResourceJob(IResource resource, IPath newPath)
		{
			super("Move Resource");
			this.resource = resource;
			this.newPath = newPath;
		}
		
		public IStatus run(IProgressMonitor monitor)
		{
			IStatus status = Status.OK_STATUS;
			
			try
			{
				resource.move(newPath, true, monitor);
			}
			catch (Exception e)
			{
				ScapaUIPlugin.DBG.logVisibleError(e, "MoveContainerJob Error", true);
			}
			
			return status;
		}
	}
	
	class DeleteResourceJob extends Job
	{
		IResource resource;
		
		public DeleteResourceJob(IResource resource)
		{
			super("Delete Resource");
			this.resource = resource;
		}
		
		public IStatus run(IProgressMonitor monitor)
		{
			IStatus status = Status.OK_STATUS;
			
			try
			{
				resource.delete(true, monitor);
			}
			catch (Exception e)
			{
				ScapaUIPlugin.DBG.logVisibleError(e, this.getName() + " " + ScapaUIPlugin.getString("ERROR"), true);
			}
			
			return status;
		}
	}

}