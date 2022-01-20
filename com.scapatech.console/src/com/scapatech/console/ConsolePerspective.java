package com.scapatech.console;

import org.eclipse.ui.IPageLayout;
import org.eclipse.ui.IPerspectiveFactory;

import com.scapatech.testeditor.views.ConsoleView;
import com.scapatech.testeditor.views.ControllersView;

public class ConsolePerspective implements IPerspectiveFactory
{
	public void createInitialLayout(IPageLayout layout) 
	{
		layout.setEditorAreaVisible(false);
		
		layout.addStandaloneView(ControllersView.VIEW_ID, false, IPageLayout.LEFT, 0.20f, layout.getEditorArea());
		layout.addStandaloneView(ConsoleView.VIEW_ID, false, IPageLayout.RIGHT, 0.25f, layout.getEditorArea());
		
		//layout.addActionSet(actionSetId);
	}
}
