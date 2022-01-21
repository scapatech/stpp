package com.scapatech.testbench.views.testbench;

import java.io.File;

import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.ISelectionProvider;
import org.eclipse.jface.wizard.Wizard;
import org.eclipse.jface.wizard.WizardDialog;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.commands.ICommandService;

import com.scapatech.testbench.Testbench;
import com.scapatech.testbench.TestbenchPlugin;
import com.scapatech.testbench.model.ITestbenchProvider;
import com.scapatech.testbench.model.TestbenchFileProvider;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.models.dirtiable.IEditorFrame;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.wizard.ConnectorsWizardPage;
import com.scapatech.testeditor.widgets.testcomponent.toggle.TestComponentMultiWidget;
import com.scapatech.testeditor.widgets.testcomponent.toggle.TestComponentToggleWidget;
import com.scapatech.ui.ScapaUIImageManager;
import com.scapatech.ui.views.control.ControlView;
import com.scapatech.ui.widgets.dialogs.YesNoCancel;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.ui.widgets.file.FileSelection;

public class TestbenchView extends ControlView implements IEditorFrame
{
	public static final String VIEW_ID = "com.scapatech.testbench.views.testbench";
	
	private static final String VIEW_KEY = "scapa_testbench";
	
	private static final String LAST_OPEN_FILE = "LastOpenFile";
	
	TestComponentToggleWidget widget;
	
	public TestbenchFileProvider getProvider()
	{
		return TestbenchPlugin.getDefault().getProvider();
	}
	
	public void setProvider(TestbenchFileProvider provider)
	{
		TestbenchPlugin.getDefault().setProvider(provider);
	}
	
	public void updateFrame()
	{
		updateTitle();
		updateToolbar();
	}
	
	void updateTitle()
	{
		getSite().getShell().setText((isDirty()?"*":"") + (getProvider() == null ? "":(getProvider().getDescription() + " - ")) + TestbenchPlugin.getString("PRODUCT_NAME"));
	}
	
	void updateToolbar()
	{
		ICommandService cs = (ICommandService)PlatformUI.getWorkbench().getActiveWorkbenchWindow().getService(ICommandService.class);
		if (cs != null)
		{
			cs.refreshElements("org.eclipse.ui.file.save", null);
			cs.refreshElements("org.eclipse.ui.file.saveAs", null);
			cs.refreshElements("org.eclipse.ui.file.close", null);
			cs.refreshElements("com.scapatech.testbench.commands.run", null);
			cs.refreshElements("org.eclipse.ui.file.saveAll", null);
		}
	}
	
	public void newTest()
	{
		if (handleDirty())
		{
			try
			{
				openTest(new TestbenchFileProvider());
				widget.setEditor(TestComponentMultiWidget.TESTBENCH_EDITOR);
			}
			catch (Throwable t)
			{
				Testbench.unexpectedException(getSite().getShell(), "Create New Test", null, t, this, "newTest");			
			}
		}
	}
	
	public void newTestComponent()
	{
		if (handleDirty())
		{
			NewTestComponentWizard wizard = new NewTestComponentWizard();
			WizardDialog dialog = new WizardDialog(getSite().getShell(), wizard);
			dialog.open();
		}
	}

	public void openTest()
	{
		if (handleDirty())
		{
			File file = FileSelection.chooseLocalFile(getSite().getShell(), "Open", null, ITestbenchProvider.extensions, getProvider() == null ? null : getProvider().getFile());
			
			if (file != null)
			{
				try
				{
					openTest(new TestbenchFileProvider(file));
				}
				catch (Throwable t)
				{
					Testbench.unexpectedException(getSite().getShell(), "Open Test", "Failed to open file - '" + file.getPath() + "'", t, this, "openTest");
				}
			}
		}
	}
	
	private void openTest(TestbenchFileProvider provider)
	{
		if (provider != null)
		{
			setProvider(provider);
			
			widget.setTestComponent(provider.getModel(), null);
			
			updateFrame();
			
			getSettings().save();
		}
	}

	public void saveTest()
	{
		try
		{
			widget.save();
			
			if (getProvider() != null)
				getProvider().saveModelToFile();
			
			clearDirty();
		}
		catch (Throwable t)
		{
			Testbench.unexpectedException(getSite().getShell(), "Save Test", "Failed to save file " + (getProvider() == null ? " (no file specified)" : (" - '" + getProvider().getFile().getPath() + "'")), t, this, "saveTest");
		}
	}
	
	public void saveAsTest()
	{
		try
		{
			File file = FileSelection.createLocalFile(getSite().getShell(), "Save As...", null, ITestbenchProvider.extensions, getProvider() == null ? null : getProvider().getFile());
			
			if (file != null)
			{
				if (getProvider() != null)
					getProvider().setFile(file);
				
				saveTest();
			}
		}
		catch (Throwable t)
		{
			Testbench.unexpectedException(getSite().getShell(), "SaveAs Test", "Failed to save file " + (getProvider() == null ? " (no file specified)" : (" - '" + getProvider().getFile().getPath() + "'")), t, this, "saveAsTest");
		}
	}
	
	public void closeTest()
	{
		if (getProvider() != null)
		{
			if (handleDirty())
			{
				setProvider(null);
				
				widget.setTestComponent(null, null);
				
				updateFrame();
				
				getSettings().save();
			}
		}
	}

	public boolean handleDirty()
	{
		boolean cancelled = false;

		if (isDirty())
		{
			switch (YesNoCancel.open(getSite().getShell(), "Save Changes", "Save changes" + (getProvider() == null ? "" : (" to " + getProvider().getShortDescription() + " file")) + "?"))
			{
				case 0:	// Yes
					saveTest();
					break;
				
				case 1:	// No
					break;

				case 2:	// Cancel
					cancelled = true;
					break;
			}
		}

		return !cancelled;
	}
	
	public void runTest()
	{
		if (getProvider() != null)
			new RunTestJob(getProvider()).schedule();
		else
			MessageDialog.openError(getSite().getShell(), "Run Test", "There is no test!");
	}
	
	public void setEditor(int editorID)
	{
		widget.setEditor(editorID);
		widget.saveSettings();
	}

	public void refresh() 
	{
	}

	public void refresh(Object element, boolean refreshStructure) 
	{
	}

	public void createWidget(Composite parent) 
	{
		widget = new TestComponentToggleWidget(parent, this);
		openTest(getProvider());
	}

	public Control getControlForPopupMenu() 
	{
		return null;
	}

	public Control getControl() 
	{
		return widget;
	}

	public ISelectionProvider getSelectionProvider() 
	{
		return null;
	}

	public String getViewKey()
	{
		return VIEW_KEY;
	}

	public String getViewIconFileName()
	{
		return "scapa_16.png";
	}
	
	public String getSmallViewIconFileName()
	{
		return ScapaUIImageManager.IMG_PERCENT;
	}
	
	public ScapaDialogSettings getSettings()
	{
		return settings == null ? (settings = new ScapaDialogSettings(this, getClass().getSimpleName())) : settings;
	}
	
	public void putDialogSettings(IDialogSettings settings)
	{
		try
		{
			String path = ScapaDialogSettings.get(settings, LAST_OPEN_FILE, "");
			
			if (path != null && path.length() > 0)
				setProvider(new TestbenchFileProvider(new File(path)));
			else
			{
				//setProvider(new TestbenchFileProvider());
			}
		}
		catch (Exception e){}
		
		updateFrame();
	}

	public void getDialogSettings(IDialogSettings settings)
	{
		try
		{
			if (getProvider() != null)
				settings.put(LAST_OPEN_FILE, getProvider().getFile().getPath());
		}
		catch (Exception e){}
	}
	
	public void markDirty()
	{
		try
		{
			if (getProvider() != null)
				getProvider().markDirty();
			updateFrame();
		}
		catch (Throwable t){}
	}
	
	public void clearDirty()
	{
		try
		{
			if (getProvider() != null)
				getProvider().clearDirty();
			//widget.clearDirty();
			updateFrame();
		}
		catch (Throwable t){}
	}
	
	public boolean isDirty()
	{
		try
		{
			if (getProvider() != null)
				return getProvider().isDirty();
			else
				return false;
		}
		catch (Throwable t){}

		return true;
	}
	
	public void updateFrame(String selectedTypeLabel, String selectionDescription)
	{
		TestEditorPlugin.updateFrame(selectedTypeLabel, selectionDescription);
	}
	
	class NewTestComponentWizard extends Wizard
	{
		ConnectorsWizardPage page;
		
		public NewTestComponentWizard()
		{
			setWindowTitle("New TestComponent");
			
			setDefaultPageImageDescriptor(TestEditorPlugin.img.getImageDescriptor(TestEditorImageManager.IMG_SCAPA_TECHNOLOGIES_LOGO));

			page = new ConnectorsWizardPage("SELECT_CONNECTOR");
			page.setDescription("Specify an Application (SUT) Connector");
		}
		
		public void addPages()
		{
			super.addPages();
			
			addPage(page);
		}
		
		public boolean canFinish()
		{
			return true;
		}

		public boolean performFinish()
		{
			boolean done = true;
			
			try
			{
				openTest(new TestbenchFileProvider(page.getApplicationName()));
				widget.setBestEditor();
			}
			catch (Exception e)
			{
				done = false;
				Testbench.unexpectedException(getSite().getShell(), "Create New TestComponent", null, e, this, "newTestComponent");
			}
			return done;
		}
	}
}
