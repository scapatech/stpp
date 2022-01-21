package com.scapatech.testbench;

import org.eclipse.ui.IPageLayout;
import org.eclipse.ui.IPerspectiveFactory;

import com.scapatech.testbench.views.testbench.TestbenchView;
import com.scapatech.utils.Utilities;

public class TestbenchPerspective implements IPerspectiveFactory
{
	public void createInitialLayout(IPageLayout layout) 
	{
		layout.setEditorAreaVisible(false);
		
		layout.addStandaloneView(TestbenchView.VIEW_ID, false, IPageLayout.RIGHT, 0.25f, layout.getEditorArea());
		//layout.addStandaloneView(ControllersView.VIEW_ID, false, IPageLayout.LEFT, 0.20f, layout.getEditorArea());
		//layout.addStandaloneView(NavigatorView.VIEW_ID, false, IPageLayout.LEFT, 0.25f, layout.getEditorArea());
		
		//layout.addStandaloneView(IPageLayout.ID_PROGRESS_VIEW, true, IPageLayout.BOTTOM, 0.9f, TestbenchView.VIEW_ID);
	}
}
