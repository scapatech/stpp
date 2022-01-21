package com.scapatech.testeditor.widgets.license;

import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Dialog;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;

import com.scapatech.utils.license.License;

import com.scapatech.testeditor.TestEditorPlugin;

public class TermsDialog extends Dialog {

boolean DEBUG = true;

Shell shell;

public static final Object ACCEPTED = new Object();
public static final Object DECLINED = new Object();


Composite main_panel;

Text license_textarea;

Composite button_panel;
Button decline;
Button accept;

Object license_terms_accepted = DECLINED;

boolean view = false;

String terms;

	public TermsDialog(Shell shell, License license, boolean view) {
		super(shell);
		TestEditorPlugin.DBG.info("Terms Dialog constructor");
		setText(TestEditorPlugin.getString("LICENSE_TERMS"));
		this.view = view;
		this.terms = license.getLicenseTerms();	
	}
	public Object open () {

		TestEditorPlugin.DBG.info("creating shell");

		Shell parent = getParent();
		shell = new Shell(parent, SWT.DIALOG_TRIM | SWT.APPLICATION_MODAL);
		shell.setText(getText());
		shell.setLayout(new FillLayout());
		shell.setSize(600,400);
		// Your code goes here (widget creation, set result, etc).
		
		TestEditorPlugin.DBG.info("initialising graphics");
		initGraphics();
		
		TestEditorPlugin.DBG.info("opening dialog");
		shell.open();
		Display display = parent.getDisplay();
		while (!shell.isDisposed()) {
			if (!display.readAndDispatch()) display.sleep();
		}
		return license_terms_accepted;
	}
	
	private GridData getGridData(
							boolean grabH,
							boolean grabV,
							int width,
							int height,
							int hspan,
							int vspan,
							int halign,
							int valign
								) {
		GridData g = new GridData();
		g.grabExcessHorizontalSpace = grabH;
		g.grabExcessVerticalSpace = grabV;
		if (width >= 0) g.widthHint = width;
		if (height >= 0) g.heightHint = height;
		g.horizontalSpan = hspan;
		g.verticalSpan = vspan;
		g.horizontalAlignment = halign;
		g.verticalAlignment = valign;

		return g;
	}

	private void initGraphics() {
		main_panel = new Composite(shell,0);
		
		GridLayout glayout = new GridLayout();
		glayout.numColumns = 1;
		main_panel.setLayout(glayout);

		license_textarea = new Text(main_panel,SWT.BORDER|SWT.READ_ONLY|SWT.MULTI|SWT.WRAP|SWT.V_SCROLL);

		license_textarea.setLayoutData(getGridData(true,true,-1,-1,1,1,GridData.FILL,GridData.FILL));
		license_textarea.setText(terms);
		license_textarea.setBackground(shell.getDisplay().getSystemColor(SWT.COLOR_WHITE));
		license_textarea.setForeground(shell.getDisplay().getSystemColor(SWT.COLOR_BLACK));

		button_panel = new Composite(main_panel,0);
		button_panel.setLayoutData(getGridData(false,false,-1,-1,1,1,GridData.CENTER,GridData.CENTER));

		glayout = new GridLayout();
		glayout.numColumns = 2;
		button_panel.setLayout(glayout);

		accept = new Button(button_panel,0);
		accept.setLayoutData(getGridData(false,false,-1,-1,1,1,GridData.CENTER,GridData.CENTER));
		if (view) {
			TestEditorPlugin.DBG.info("view license only - providing OK button");
			accept.setText(TestEditorPlugin.getString("OK"));
		} else {
			TestEditorPlugin.DBG.info("license terms dialog - providing ACCEPT and DECLINE button");
			accept.setText(TestEditorPlugin.getString("ACCEPT"));
		}

		if (!view) {
			decline = new Button(button_panel,0);
			decline.setLayoutData(getGridData(false,false,-1,-1,1,1,GridData.CENTER,GridData.CENTER));
			decline.setText(TestEditorPlugin.getString("DECLINE"));
		}
	        
        ButtonListener blist = new ButtonListener();
        
        accept.addSelectionListener(blist);
        if (!view) {
            decline.addSelectionListener(blist);
        }//end if
    
	}
	
	
	class ButtonListener implements SelectionListener {
        
        public void widgetDefaultSelected(SelectionEvent e) {
        	widgetSelected(e);
        }
        public void widgetSelected(SelectionEvent e) {
            if (e.getSource() == decline) {
            	TestEditorPlugin.DBG.warning("license terms dialog - user DECLINED license terms");
                license_terms_accepted = DECLINED;
                shell.dispose();
                
            } else if (e.getSource() == accept) {
            	TestEditorPlugin.DBG.warning("license terms dialog - user ACCEPTED license terms");
                license_terms_accepted = ACCEPTED;
                shell.dispose();
                
            }//end if
        }//end method
        
    }//end class

}