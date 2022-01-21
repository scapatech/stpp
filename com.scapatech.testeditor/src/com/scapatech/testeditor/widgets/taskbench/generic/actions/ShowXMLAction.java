package com.scapatech.testeditor.widgets.taskbench.generic.actions;


import java.util.Iterator;

import org.eclipse.jface.dialogs.TitleAreaDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Text;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.TestSuiteImages;
import com.scapatech.testeditor.TestSuiteLabels;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;

public class ShowXMLAction extends TestSuiteElementCollectiveAction
{
	public ShowXMLAction(TEMElement testSuiteElement, ScapaTreeSection section)
	{
		super(testSuiteElement, TestEditorPlugin.getString("SHOW_XML_ACTION_SHOW"), TestEditorPlugin.getString("SHOW_XML_ACTION_SHOW_UNDER"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_XML), section);
	}
			
	public void run()
	{
		section.setWaitCursor(true);
		
		Iterator iterator = testSuiteElements.iterator();
		
		while (iterator.hasNext())
		{
			try
			{
				TEMElement next = (TEMElement)iterator.next();
				
				XMLDialog dialog = new XMLDialog(TestSuiteLabels.getLabel(next, true) + " " + TestEditorPlugin.getString("SHOW_XML_ACTION_FRAGMENT"), (new DocumentHelper()).convertDocumentToStringNoDTD((next).getDomElement().getOwnerDocument()), TestSuiteImages.getImage(next));
				dialog.open();
			}
			catch (DocumentHelperException e)
			{
				TestEditorPlugin.DBG.error("Unable to show XML fragment");
				TestEditorPlugin.DBG.logVisibleError(e,"Unable to show XML fragment",false);
			}
		}
		
		section.setWaitCursor(false);
	}
	
	class XMLDialog extends TitleAreaDialog
	{
		String title, xml;
		Image image;
		
		public XMLDialog(String title, String xml, Image image)
		{
			super(ShowXMLAction.this.getShell());
			
			this.xml = xml;
			this.title = title;
			this.image = image;
			
			setShellStyle(super.getShellStyle() | SWT.RESIZE);
		}
		
		public Control createDialogArea(Composite parent)
		{
			setTitle(title);

			Text text = new Text(parent, SWT.H_SCROLL | SWT.V_SCROLL | SWT.BORDER | SWT.MULTI);// | SWT.WRAP | SWT.BORDER
			text.setLayoutData(new GridData(GridData.FILL_BOTH));
			text.setText(xml);
			
			return text;
		}
	}
	
}
