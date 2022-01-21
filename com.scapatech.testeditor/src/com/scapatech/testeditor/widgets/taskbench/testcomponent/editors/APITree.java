package com.scapatech.testeditor.widgets.taskbench.testcomponent.editors;

import org.eclipse.jface.viewers.ISelectionProvider;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.sdom.Element;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.views.control.IActionPlatform;
import com.scapatech.ui.views.control.IActionProvider;
import com.scapatech.ui.widgets.treeble.TreeAdapter;
import com.scapatech.ui.widgets.treeble.TreebleColumn;
import com.scapatech.utils.application.Application;
import com.scapatech.utils.application.Category;

public class APITree extends TreeAdapter implements IActionProvider
{
	public static final int NAME_COLUMN = 0;
	Application application;
	TEMApiCall initialApi;
	boolean showC = false;
	
	public APITree(Composite parent, Application application, TEMApiCall initialApi, boolean showC)
	{
		super(parent, false);
		
		this.application = application;
		this.initialApi = initialApi;
		this.showC = showC;
		
		setUniqueSettingsId(application.getApplicationName());
		
		getSettings().open();
		
		configure();
		
		getTreeViewer().getTree().setHeaderVisible(false); 
		getTreeViewer().getTree().setLinesVisible(false);
	}
	
	protected String getCurrentModelIdentifier()
	{
		return application == null ? "default" : application.getApplicationName();
	}
	
	public TreebleColumn [] getColumns()
	{
		return new TreebleColumn []{
	    	new TreebleColumn(ScapaUIPlugin.getString("NAME"), TreebleColumn.EXPAND_AUTO, true)};
	}
	
	public Object[] getElements(Object inputElement)
	{
		try
		{
			return ((Category)inputElement).getChildren();
			//return new Object[]{(Category)inputElement};
		}
		catch (Exception e)
		{
			return new Object[0];
		}
	}
	
	/*
	public void applySettings(boolean setSelection)
	{
		if (initialApi != null)
		{
			super.applySettings(false);
			
			String name = initialApi.getProcedure();
			Element element = application.getProcedureElement(name);
			
			String sig = application.getProcedureSignature(name, false);
			
			Category category = application.getRootCategory();
			
			
			
		
			getTreeViewer().setSelection(new StructuredSelection(element), true);
		}
		else
			super.applySettings(setSelection);
	}
	*/
	
	public Object getParent(Object element)
	{
		try
		{
			((Category)element).getParent();
		}
		catch (Exception e){}
		return null;
	}
		
	public boolean hasChildren(Object element)
	{
		try
		{
			return ((Category)element).hasChildren();
		}
		catch (Exception e){}
		
		return false;
	}
		
	public Object[] getChildren(Object element)
	{
		try
		{
			return ((Category)element).getChildren();
		}
		catch (Exception e){}
			
		return new Object[0];
	}
		
	public Image getColumnImage(Object element, int column)
	{
		try
		{
			switch (column)
			{
				case NAME_COLUMN:
					if (element instanceof Category)					
						return TestEditorImageManager.INSTANCE.getImage(((Category)element).hasChildren() ? (((Category)element).isNoop() ? TestEditorImageManager.IMG_FOLDER_ERROR : ((Category)element).isDeprecated() ? TestEditorImageManager.IMG_FOLDER_WARNING : TestEditorImageManager.IMG_FOLDER) : TestEditorImageManager.IMG_INFO);	//return PlatformUI.getWorkbench().getSharedImages().getImage(ISharedImages.IMG_OBJ_FOLDER);
					else
					{
			        	String deprecated = application.getProcedureDeprecated((String)element);
			        	boolean noop = application.isProcedureNoop((String)element);
			        	String img = TestEditorImageManager.IMG_API;
			        	
			        	if (showC && !Application.excludeFromC((String)element))
			        		img = noop ? TestEditorImageManager.IMG_CPP_ERROR : deprecated != null ? TestEditorImageManager.IMG_CPP_WARNING : TestEditorImageManager.IMG_CPP;
			        	else
			        		img = noop ? TestEditorImageManager.IMG_API_ERROR : deprecated != null ? TestEditorImageManager.IMG_API_WARNING : TestEditorImageManager.IMG_API;
							
						return TestEditorImageManager.INSTANCE.getImage(img);
						//return TestEditorImageManager.INSTANCE.getImage(showC && !Application.excludeFromC((String)element) ? TestEditorImageManager.IMG_CPP : TestEditorImageManager.IMG_API);
					}
			}
		}
		catch (Exception e){}
		
		return super.getColumnImage(element, column);
	}
	
	public String getStringValue(Object element, int column)
	{
		try
		{
			switch (column)
			{
				case NAME_COLUMN:
					if (element instanceof Category)
						return ((Category)element).getName();
					else if (element instanceof String)
						return application.getProcedureSignature((String)element, showC);
			}
		}
		catch (Exception e){}
		
		return super.getStringValue(element, column);
	}
	
	public String getToolTipTitle(Object element, int column)
	{
		try
		{
			switch (column)
			{
				case NAME_COLUMN:
					if (element instanceof Category)
						return ((Category)element).getDescription();
					else if (element instanceof String)
						return application.getProcedureSignature((String)element, showC);
			}
		}
		catch (Exception e){}
		
		return super.getToolTipTitle(element, column);
	}
	
	public ISelectionProvider getSelectionProvider()
	{
		return getTreeViewer();
	}
	
	public void showC(boolean showC)
	{
		this.showC = showC;
		
		getTreeViewer().refresh(true);
	}

	public void createActions(IActionPlatform platform) 
	{
		createPlatformActions(platform);
	}
	
	private static void createPlatformActions(IActionPlatform platform)
	{
		/*
		platform.createAction(new CreateProjectAction(platform), true, true, IActionPlatform.GROUP_NEW);
		platform.createAction(new CreateFolderAction(platform), true, true, IActionPlatform.GROUP_NEW);
		platform.createAction(new CreateOrchestrationFileAction(platform), true, true, IActionPlatform.GROUP_NEW);
		
		platform.createAction(new EditResourceAction(platform), true, true, IActionPlatform.GROUP_EDIT);
		platform.createAction(new MoveResourceAction(platform), true, true, IActionPlatform.GROUP_EDIT);
		platform.createAction(new RemoveResourceAction(platform), true, true, IActionPlatform.GROUP_EDIT);
		
		platform.createAction(new RefreshWorkspaceAction(platform, "refresh_workspace"), true, true, IActionPlatform.GROUP_MISC);
		*/
	}
	
	/*
	public static HelpProvider getHelpProvider()
	{
		ControlHelpProvider provider = new ControlHelpProvider("workspace", ScapaUIImageManager.IMG_WORKSPACE);
		
		createPlatformActions(provider);
		
		return provider;
	}
	*/
	
	/*
	protected ITSADialogSettings getSettings()
	{
		if (settings == null)
			settings = new APITreeDialogSettings(this);
		
		return settings;
	}
	
	class APITreeDialogSettings extends ITSADialogSettings
	{
		public APITreeDialogSettings(IDialogSettingsProvider provider) 
		{
			super(provider);
		}
		
		public String getName()
		{
			return super.getName() + "_" + application.getApplicationName();
		}
	}
	*/
}
