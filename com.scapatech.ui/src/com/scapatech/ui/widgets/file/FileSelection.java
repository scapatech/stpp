package com.scapatech.ui.widgets.file;

import java.io.File;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.Path;
import org.eclipse.emf.common.util.URI;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.jface.wizard.Wizard;
import org.eclipse.jface.wizard.WizardDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.FileDialog;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.ui.dialogs.WizardNewFileCreationPage;

import com.scapatech.ui.ScapaUIImageManager;
import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.utils.Utilities;

public class FileSelection
{
	public static File chooseLocalFile(Shell shell, String dialogTitle, String fileTitle, String[] filterExtensions, File currentFile)
	{
		return getLocalFile(shell, SWT.OPEN, dialogTitle, fileTitle, filterExtensions, currentFile);
	}
	
	public static File createLocalFile(Shell shell, String dialogTitle, String fileTitle, String[] filterExtensions, File currentFile)
	{
		return getLocalFile(shell, SWT.SAVE, dialogTitle, fileTitle, filterExtensions, currentFile);
	}
	
	public static IFile chooseWorkspaceIFile(Shell shell, String dialogTitle, String fileTitle, String fileDescription, String [] filterExtensions, IFile currentFile)
	{
		ChooseCreateWorkspaceFileDialog dialog = new ChooseCreateWorkspaceFileDialog(shell, dialogTitle, fileDescription, filterExtensions[0], fileTitle, currentFile);
		dialog.open();
		
		return dialog.getReturnCode() == ChooseCreateWorkspaceFileDialog.OK ? dialog.getResult() : null;
	}

	public static File chooseWorkspaceFile(Shell shell, String dialogTitle, String pageTitle, String fileTitle, String fileDescription, String [] filterExtensions, IFile currentFile)
	{
		File currentJavaFile = new File(FileSelection.iFile2String(currentFile));

		WorkspaceFileChooserWizard wizard = new WorkspaceFileChooserWizard(dialogTitle, pageTitle, fileTitle, fileDescription, filterExtensions, currentJavaFile, true);
		WizardDialog dialog = new WizardDialog(shell, wizard);
		dialog.open();
		
		return wizard.getFile();
	}
	
	public static File createWorkspaceFile(Shell shell, String dialogTitle, String pageTitle, String fileTitle, String fileDescription, IFile initialFile)
	{
		WorkspaceFileCreatorWizard wizard = new WorkspaceFileCreatorWizard(dialogTitle, pageTitle, fileTitle, fileDescription, initialFile);
		WizardDialog dialog = new WizardDialog(shell, wizard);
		dialog.open();
		
		return wizard.getFile();
	}
	
	public static void refreshWorkspace(File file, boolean refreshContainer) throws CoreException
	{
		if (refreshContainer)
			string2IFile(file.getPath()).getParent().refreshLocal(IResource.DEPTH_ONE, null);
		else
			string2IFile(file.getPath()).refreshLocal(IResource.DEPTH_ZERO, null);
	}
	
	private static File getLocalFile(Shell shell, int style, String dialogTitle, String fileTitle, String[] filterExtensions, File currentFile)
	{
		FileDialog dialog = new FileDialog(shell, style);
		dialog.setText(getDialogTitle(dialogTitle, fileTitle, style == SWT.OPEN));
		
		if (filterExtensions != null)
		{
			if (filterExtensions.length > 0)
			{
				String [] localFileExtensions = getLocalFileExtensions(filterExtensions);
				if (localFileExtensions.length > 0)
					dialog.setFilterExtensions(localFileExtensions);
			}
		}

		if (currentFile != null)
			dialog.setFileName(currentFile.getPath());
		
		try
		{
			return new File(dialog.open());
		}
		catch (Exception e){}
		
		return null;
	}
	
	private static class WorkspaceFileChooserWizard extends Wizard
	{
		File file;
		WorkspaceFileSelectionPage fileSelectionPage;
		
		public WorkspaceFileChooserWizard(String dialogTitle, String pageTitle, String fileTitle, String fileDescription, String [] filterExtensions, File currentFile, boolean allowCreate)
		{
			setWindowTitle(getDialogTitle(dialogTitle, fileTitle, true));
			setDefaultPageImageDescriptor(ScapaUIPlugin.imageManager.getImageDescriptor(ScapaUIImageManager.IMG_SCAPA48));

			fileSelectionPage = new WorkspaceFileSelectionPage("filePage", getPageTitle(pageTitle, fileTitle), getFileDescription(fileDescription), SWT.SINGLE);
			
			if (currentFile != null)
				fileSelectionPage.setSelectedFile(FileSelection.string2IFile(currentFile.getPath()));
			
			if (filterExtensions != null)
				if (filterExtensions.length > 0)
					fileSelectionPage.setExtensions(filterExtensions);
		}

		public WorkspaceFileSelectionPage getFileSelectionPage()
		{
			return fileSelectionPage;
		}
		
		public void addPages()
		{
			super.addPages();
			
			addPage(fileSelectionPage);
		}
		
		public boolean canFinish()
		{
			return getFileSelectionPage().getSelectedFile() != null;
		}
		
		public boolean performFinish()
		{
			try
			{
				file = ((IFile)fileSelectionPage.getSelectedFile()).getLocation().toFile(); 
				//String absolutePathString = ((IFile)fileSelectionPage.getSelectedFile()).getLocation().toFile().getAbsolutePath();
				return true;
			}
			catch (Exception e){}
			return false;
		}
		
		public File getFile()
		{
			return file;
		}
	}

	private static class WorkspaceFileCreatorWizard extends Wizard
	{
		WizardNewFileCreationPage fileSelectionPage;
		
		public WorkspaceFileCreatorWizard(String dialogTitle, String pageTitle, String fileTitle, String fileDescription, IFile initialFile)
		{
			setWindowTitle(getDialogTitle(dialogTitle, fileTitle, false));
			setDefaultPageImageDescriptor(ScapaUIPlugin.imageManager.getImageDescriptor(ScapaUIImageManager.IMG_SCAPA48));
			
			fileSelectionPage = new WizardNewFileCreationPage("filePage", new StructuredSelection(initialFile.getParent()));
			fileSelectionPage.setTitle(getPageTitle(pageTitle, fileTitle));
			fileSelectionPage.setDescription(getFileDescription(fileDescription));
			fileSelectionPage.setFileName(initialFile.getName());
		}

		public WizardNewFileCreationPage getFileSelectionPage()
		{
			return fileSelectionPage;
		}
		
		public void addPages()
		{
			super.addPages();
			
			addPage(fileSelectionPage);
		}
		
		public boolean canFinish()
		{
			return getFileSelectionPage().getFileName() != null;
		}
		
		public boolean performFinish()
		{
			try
			{
				//String absolutePathString = ((IFile)fileSelectionPage.getSelectedFile()).getLocation().toFile().getAbsolutePath();
				return true;
			}
			catch (Exception e){}
			return false;
		}
		
		public File getFile()
		{
			return new File(getFileSelectionPage().getFileName());
		}
	}
	
	private static String getDialogTitle(String dialogTitle, String fileTitle, boolean select)
	{
		return dialogTitle != null ? dialogTitle : ScapaUIPlugin.getString(select ? "OPEN_THING" : "CREATE_THING", getFileTitle(fileTitle)) + " " + ScapaUIPlugin.getString("FILE");
	}
	
	private static String getPageTitle(String pageTitle, String fileTitle)
	{
		return pageTitle != null ? pageTitle : ((!(fileTitle == null || fileTitle.trim().equals("")) ? fileTitle : ScapaUIPlugin.getString("FILE")));
	}
	
	private static String getFileTitle(String fileTitle)
	{
		return (!(fileTitle == null || fileTitle.trim().equals("")) ? fileTitle : ScapaUIPlugin.getString("FILE"));
	}

	private static String getFileDescription(String fileDescription)
	{
		return (!(fileDescription == null || fileDescription.trim().equals("")) ? fileDescription : ScapaUIPlugin.getString("FILE"));
	}
	
	private static String [] getLocalFileExtensions(String [] extensions)
	{
		if (extensions == null)
			return extensions;
		if (extensions.length == 0)
			return extensions;
		
		StringBuffer buffy = new StringBuffer();
		
		for (int i=0; i<extensions.length; i++)
			buffy.append((i==0 ? "" : ";") + getLocalFileExtension(extensions[i]));
		
		return new String[]{buffy.toString()};
	}
	
	private static String getLocalFileExtension(String extension)
	{
		if (extension.startsWith("*."))
			return extension;
		if (extension.startsWith("."))
			return "*" + extension;
		return "*." + extension;
	}
	
	public static String getFileBaseName(File file)
	{
		String name = file.getName();
		
		int lastDotIndex = name.lastIndexOf('.');
		
		if (lastDotIndex > 0)
			name = name.substring(0, lastDotIndex);
		
		return name;
	}
	
	private static String getWorkspaceRoot()
	{
		String workspaceRoot = ResourcesPlugin.getWorkspace().getRoot().getLocation().toString();
		if (!workspaceRoot.endsWith("/"))
			workspaceRoot += "/";
		
		return workspaceRoot;
	}

	public static IFile string2IFile(String path)
	{
		URI relativeURI = URI.createPlatformResourceURI(Utilities.enginePath(path)).deresolve(URI.createPlatformResourceURI(getWorkspaceRoot()));
		
		return ResourcesPlugin.getWorkspace().getRoot().getFile(new Path(relativeURI.path()));
	}
	
	public static String iFile2String(IFile f)
	{
		String fileLocation = f.getFullPath().toString();
		
		if (fileLocation.startsWith("/"))
			fileLocation = fileLocation.substring(1);
		
		return Utilities.enginePath(getWorkspaceRoot() + fileLocation);
	}
	
	public static IFile uri2IFile(org.eclipse.emf.common.util.URI uri)
	{
		URI deresolved = uri.deresolve(URI.createPlatformResourceURI("/"));
		
		return ResourcesPlugin.getWorkspace().getRoot().getFile(new Path(deresolved.path()));
	}
}