package com.scapatech.testeditor.scapa3.editors.testcomponent;

import java.io.File;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.resources.IResourceChangeEvent;
import org.eclipse.core.resources.IResourceChangeListener;
import org.eclipse.core.resources.IResourceDelta;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.IPath;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.Path;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.ui.IEditorInput;
import org.eclipse.ui.IEditorSite;
import org.eclipse.ui.part.EditorPart;
import org.eclipse.ui.part.FileEditorInput;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentsContainerTest;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.models.dirtiable.IDirtiable;
import com.scapatech.testeditor.models.testcomponent.ResourceBasedTestComponent;
import com.scapatech.ui.widgets.file.FileSelection;

public class TestComponentEditorPart extends EditorPart implements TestComponentModificationListener, IResourceChangeListener, IDirtiable
{
	private boolean dirty = false;
	
	TestComponentEditorWidget editorWidget;
	
	ResourceBasedTestComponent testComponent;
	
	boolean fileChangedExternally = false;
	
	public void init(IEditorSite site, IEditorInput input)
	{
		setSite(site);
		setInput(input);
		
		ResourcesPlugin.getWorkspace().addResourceChangeListener(this);
		
		TEMTestComponentsContainerTest test = new TEMTestComponentsContainerTest();
		test.setName("<testcomponents_containertest_stub>");
		
		testComponent = new ResourceBasedTestComponent(test);
		test.addChild(testComponent);
	}
	
	public void dispose()
	{
		ResourcesPlugin.getWorkspace().removeResourceChangeListener(this);
		super.dispose();
	}

	public void createPartControl(Composite parent)
	{
		setPartName(((FileEditorInput)getEditorInput()).getName());
		
		editorWidget = new TestComponentEditorWidget(parent, this);
		
		try
		{
			setFile();
			testComponent.refreshFromFile();
			editorWidget.setInput(testComponent);
		}
		catch (Exception e)
		{
			TestEditorPlugin.logError(getClass().getSimpleName() + "::createPartControl()", "Failed to construct " + testComponent.getClass().getSimpleName() + " object from file: '" + getPathString() + "'", e);
		}
	}
	
	void setFile()
	{
		testComponent.setFilePath((Path)getIPath());
		
		String name = getFileBaseName();
			
		if (name.indexOf('.') > 0)
			name = name.substring(0, name.lastIndexOf('.'));
			
		try
		{
			testComponent.setName(name);
		}
		catch (TEMInvalidTestException e){}
	}
	
	IFile getIFile()
	{
		return ((FileEditorInput)getEditorInput()).getFile();
	}
	
	IPath getIPath()
	{
		return getIFile().getFullPath();
	}
	
	String getPathString()
	{
		return getIFile().getLocation().toFile().getAbsolutePath();
	}
	
	String getFileBaseName()
	{
		return (new File(getPathString())).getName();
	}
	
	public void templateModified(TestComponentModificationEvent evt)
	{
		markDirty();
	}
	
	public synchronized void markDirty()
	{
		if(!dirty)
		{
			dirty = true;
			firePropertyChange(PROP_DIRTY);
		}
	}
	
	public void clearDirty()
	{
		dirty = false;
		firePropertyChange(PROP_DIRTY);
	}
	
	public boolean isDirty()
	{
		return dirty;
	}
	
	public void doSave(IProgressMonitor monitor)
	{
		try
		{
			ResourcesPlugin.getWorkspace().removeResourceChangeListener(this);
			
			editorWidget.getTestComponent().save();
			
			clearDirty();
			
			getIFile().refreshLocal(IResource.DEPTH_ZERO, null);
			
			ResourcesPlugin.getWorkspace().addResourceChangeListener(this);
		}
		catch (Exception e)
		{
			TestEditorPlugin.logError(getClass().getSimpleName() + "::save()", "Save Failed", e);
		}
	}
	
	public void doSaveAs()
	{
		IFile f = FileSelection.chooseWorkspaceIFile(getEditorSite().getShell(), "Save As", "TestComponent", "Specify a new (or existing) *.task file, in the workspace.", new String[]{"task"}, getIFile());
		
		if (f != null)
		{
			boolean doSave = true;
			
			if (!f.equals(getIFile()))
			{
				if (f.exists() && !MessageDialog.openConfirm(getEditorSite().getShell(), "Confirm Overwrite", "File '" + FileSelection.iFile2String(f) + " already exists.\n\nDo you wish to overwrite it?"))
					doSave = false;
				
				if (doSave)
				{
					setInput(new FileEditorInput(f));
					setFile();
					
					setPartName(((FileEditorInput)getEditorInput()).getName());
					editorWidget.setInput(testComponent);
				}
			}
			
			if (doSave)
				doSave(null);
		}
	}
	
	public boolean isSaveAsAllowed()
	{
		try
		{
			return testComponent != null && testComponent.getApplicationName() != null && testComponent.getApplicationName().length() > 0;
		}
		catch (TEMInvalidTestException e)
		{
			return false;
		}
	}
	
	public void setFocus()
	{
		if (fileChangedExternally)
		{
			if (MessageDialog.openQuestion(getEditorSite().getShell(), "File Changed", "The file has been changed in the workspace.\n\nDo you wish to refresh the editor from file?"))
			{
				try
				{
					testComponent.refreshFromFile();
					editorWidget.setInput(testComponent);
				}
				catch (Exception e)
				{
					editorWidget.setInput(null);
				}
			}
			else
				markDirty();
			
			fileChangedExternally = false;
		}
	}
	
	public void resourceChanged(IResourceChangeEvent e) 
	{
		if (e == null)
			return;
		
		if (e.getDelta() == null)
			return;

		IPath path = getIPath();
		IResourceDelta affected = e.getDelta().findMember(path);
			
		if (affected != null)
		{
			if ((affected.getKind() & IResourceDelta.REMOVED) != 0)
				fileChangedExternally = true;
			else if (((affected.getKind() & IResourceDelta.CHANGED) != 0) || (((affected.getKind() & IResourceDelta.CONTENT) != 0)))
				fileChangedExternally = true;
		}
	}
}