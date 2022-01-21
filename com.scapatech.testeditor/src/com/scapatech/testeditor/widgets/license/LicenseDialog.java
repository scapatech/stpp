package com.scapatech.testeditor.widgets.license;

import java.io.File;
import java.util.ArrayList;

import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Dialog;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.FileDialog;
import org.eclipse.swt.widgets.MessageBox;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Tree;
import org.eclipse.swt.widgets.TreeItem;

import com.scapatech.utils.license.License;
import com.scapatech.utils.license.LicenseManager;
import com.scapatech.utils.license.LicenseStreamHelper;

import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.TestEditorImageManager;

public class LicenseDialog extends Dialog {

	Shell shell;

	Image logo = TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_LOGO);
	Image license_icon = TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_VALID);
	Image text_icon = TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_VALID);
	Image ood_icon = TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_INVALID);

	public LicenseDialog(Shell shell)
	{
		super(shell);
		TestEditorPlugin.DBG.info("License Dialog constructor");
		setText(TestEditorPlugin.getString("SCAPA_LICENSING"));	
	}
	
	public Object open ()
	{
		TestEditorPlugin.DBG.info("creating new shell");

		Shell parent = getParent();
		shell = new Shell(parent, SWT.DIALOG_TRIM | SWT.APPLICATION_MODAL);
		shell.setText(getText());
		shell.setLayout(new FillLayout());
		shell.setSize(400,400);
		// Your code goes here (widget creation, set result, etc).
		
		TestEditorPlugin.DBG.info("creating new license manager");
        manager = new LicenseManager();

		TestEditorPlugin.DBG.info("initialising graphics");
		initGraphics();
		
		TestEditorPlugin.DBG.info("opening dialog");
		shell.open();
		Display display = parent.getDisplay();
		while (!shell.isDisposed()) {
			if (!display.readAndDispatch()) display.sleep();
		}
		return null;
	}

    private int DEF_WIDTH = 400;
    private int DEF_HEIGHT = 400;
    
    public static final boolean DEBUG = true;

	String old_path = "";
    
    LicenseManager manager;
    
    Button ok_button;
    Button add_button;
    Button remove_button;
    Button view_button;
    
    TreeItem licenses_root;
    
    Composite main_panel;
    
    Tree license_tree;
    
    ArrayList licenses;
        
    private String getLicenseName(License l) {
        StringBuffer sb = new StringBuffer();
        
        sb.append("License ");
        sb.append(l.getSerialNumber());
        sb.append(": ");
        if (l.getConnector().equals("")) {
            sb.append("(any connector), ");
        } else {
            sb.append("(");
            sb.append(l.getConnector());
            sb.append("), ");
        }//end if

        if (l.getStartDay() == 0 &&
            l.getStartMonth() == 0 && 
            l.getStartYear() == 0) {
            sb.append("no start date, ");
        } else {
            sb.append("begins ");
            sb.append(l.getStartDay());
            sb.append("/");
            sb.append(l.getStartMonth());
            sb.append("/");
            sb.append(l.getStartYear());
            sb.append(", ");
        }//end if

        if (l.getFinishDay() == 0 &&
            l.getFinishMonth() == 0 &&
            l.getFinishYear() == 0) {
            sb.append("no expiry date");
        } else {
            sb.append("expires ");
            sb.append(l.getFinishDay());
            sb.append("/");
            sb.append(l.getFinishMonth());
            sb.append("/");
            sb.append(l.getFinishYear());
            sb.append("");
        }//end if

        return sb.toString();        
    }//end method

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
		main_panel.setLayout(glayout);
        
        license_tree = new Tree(main_panel,0);
        license_tree.setLayoutData(getGridData(true,true,-1,-1,4,1,GridData.FILL,GridData.FILL));
        
//        licenses_root = new TreeItem(license_tree,0);
//        licenses_root.setText("Scapa Licenses");
//        licenses_root.setImage(logo);

        licenses = new ArrayList();
        
        try {
			TestEditorPlugin.DBG.info("trying to get all valid Scapa licenses");
            licenses = manager.getAllValidLicenses();
//            licenses = manager.getAllValidLicenses(".");
        } catch (Exception e) {
			TestEditorPlugin.DBG.error("error while getting all Scapa licenses",e);
			TestEditorPlugin.DBG.logVisibleError(e,"Error getting all Scapa licenses",true);
            licenses = new ArrayList();
        }//end try catch
        
		TestEditorPlugin.DBG.info(licenses.size()+" licenses found");
        
        for (int i = 0; i < licenses.size(); i++) {
            License l = (License) licenses.get(i);
            TreeItem tmp_node = new TreeItem(license_tree,0);
            tmp_node.setText(getLicenseName(l));
            if (l.isInDate(true,true)) {
	            tmp_node.setImage(text_icon);
            } else {
            	tmp_node.setImage(ood_icon);
            }//end if
        }//end for
        
        
        Composite button_panel = new Composite(main_panel,0);
        button_panel.setLayoutData(getGridData(true,false,-1,-1,1,1,GridData.CENTER,GridData.CENTER));

		glayout = new GridLayout();
		glayout.numColumns = 4;
		button_panel.setLayout(glayout);

        ok_button = new Button(button_panel,0);
		ok_button.setText(" OK ");

        add_button = new Button(button_panel,0);
		add_button.setText("Add new");

        remove_button = new Button(button_panel,0);
		remove_button.setText("Remove");

        view_button = new Button(button_panel,0);
		view_button.setText("View");

		ok_button.setLayoutData(getGridData(false,false,-1,-1,1,1,GridData.CENTER,GridData.CENTER));
		add_button.setLayoutData(getGridData(false,false,-1,-1,1,1,GridData.CENTER,GridData.CENTER));
		remove_button.setLayoutData(getGridData(false,false,-1,-1,1,1,GridData.CENTER,GridData.CENTER));
		view_button.setLayoutData(getGridData(false,false,-1,-1,1,1,GridData.CENTER,GridData.CENTER));

        SelectionListener button_listener = new ButtonListener();
        ok_button.addSelectionListener(button_listener);
        add_button.addSelectionListener(button_listener);
        remove_button.addSelectionListener(button_listener);
        view_button.addSelectionListener(button_listener);
        
    }//end method

    public void recreateLicenseTree() {
//        license_tree = new JTree(licenses_root);
//        license_tree.setCellRenderer(new CheckRenderer(CheckRenderer.FILLED_BOX,3));
//        license_tree.addMouseListener(new CheckNodeSelectionListener(license_tree));
//        license_scroll.setViewportView(license_tree);            
//        license_scroll.invalidate();
//        license_scroll.validate();
//        license_scroll.repaint();
    }//end method

    class ButtonListener implements SelectionListener {
    	public void widgetDefaultSelected(SelectionEvent e) {
    		widgetSelected(e);
    	}
        public void widgetSelected(SelectionEvent e) {
            if (e.getSource() == ok_button) {
				TestEditorPlugin.DBG.info("ok pressed");
                shell.dispose();   
            } else if (e.getSource() == add_button) {
				TestEditorPlugin.DBG.info("add license pressed");
                addLicense();
                
            } else if (e.getSource() == remove_button) {
				TestEditorPlugin.DBG.info("remove pressed");
                TreeItem[] selected = license_tree.getSelection();
                if (selected == null) {
                    return;   
                }//end if
                if (selected.length > 0) {
                	TreeItem[] count = license_tree.getItems();
                	
                	int n = 0;
                	for (n = 0; n < count.length; n++) {
                		if (selected[0] == count[n]) break;	
                	} 
	                	
 					TestEditorPlugin.DBG.info("removing license "+n);
                   removeLicense(n);
                }//end if
                
            } else if (e.getSource() == view_button) {
				TestEditorPlugin.DBG.info("view license pressed");
                TreeItem[] selected = license_tree.getSelection();
                if (selected == null) {
                    return;   
                }//end if
                if (selected.length > 0) {
                	TreeItem[] count = license_tree.getItems();
                	
                	int n = 0;
                	for (n = 0; n < count.length; n++) {
                		if (selected[0] == count[n]) break;	
                	} 
                	
 					TestEditorPlugin.DBG.info("viewing license "+n);
                    viewLicense(n);
                }//end if
                
                
            }//end if
        }//end method
    }//end class
    
    private void addLicense() {
        FileDialog fc = new FileDialog(shell,SWT.OPEN);
        fc.setFilterExtensions(new String[]{"*"});
        fc.setFileName(old_path);

        old_path = fc.open();

        if (old_path != null) {
            File license_file = new File(old_path);
            try {
                LicenseStreamHelper lstream = new LicenseStreamHelper();
                String license_hex = lstream.fileToHexString(license_file);
//System.out.println("STARTHEX:"+license_hex+":ENDHEX");                
                License new_license = lstream.decodeLicense(license_hex,true);

				TermsDialog atd = new TermsDialog(shell,new_license,false);                
				if (atd.open() != TermsDialog.ACCEPTED) {
 					TestEditorPlugin.DBG.warning("license terms declined");
                    return;
				}
				TestEditorPlugin.DBG.warning("license terms accepted");
                
                for (int i = 0; i < licenses.size(); i++) {
                    License tmp = (License)licenses.get(i);
                    
                    if ( tmp.getSerialNumber() == new_license.getSerialNumber() ) {

	 					TestEditorPlugin.DBG.warning("license is duplicate - serial="+tmp.getSerialNumber());
                    	
                    	MessageBox msgbox = new MessageBox(shell,SWT.OK|SWT.ICON_ERROR);
                    	msgbox.setText(TestEditorPlugin.getString("DUPLICATE_LICENSE"));
                    	msgbox.setMessage(TestEditorPlugin.getString("DUPLICATE_LICENSE_DESC")+" "+tmp.getSerialNumber());
						msgbox.open();

                        return;
                    }//end if
                }//end for
                
				TestEditorPlugin.DBG.warning("adding license");
                LicenseManager manager = new LicenseManager();
                manager.addLicense(new_license);

	            TreeItem tmp_node = new TreeItem(license_tree,0);
	            tmp_node.setText(getLicenseName(new_license));
	            if (new_license.isInDate(true,true)) {
		            tmp_node.setImage(text_icon);
	            } else {
	            	tmp_node.setImage(ood_icon);
	            }//end if

                licenses.add(new_license);
                recreateLicenseTree();
                
            } catch (Throwable t) {
				TestEditorPlugin.DBG.error("invalid license",t);

				MessageBox msgbox = new MessageBox(shell,SWT.OK|SWT.ICON_ERROR);
               	msgbox.setText(TestEditorPlugin.getString("INVALID_LICENSE"));
				msgbox.setMessage(TestEditorPlugin.getString("INVALID_LICENSE_DESC"));
				msgbox.open();
                    	
				return;

             }//end try catch
             
        }//end if
    }//end method
    
    private void viewLicense(int index) {
        
        if (index < 0 || index >= licenses.size()) {
            return;
        }//end if
        
        License l = (License)licenses.get(index);

		TestEditorPlugin.DBG.info("showing license view dialog");
		TermsDialog atd = new TermsDialog(shell,l,true);
		atd.open();

    }//end method
    
    private void removeLicense(int index) {
        
        if (index < 0 || index >= licenses.size()) {
            return;
        }//end if
        
        License l = (License)licenses.get(index);

		MessageBox msgbox = new MessageBox(shell,SWT.YES|SWT.NO|SWT.ICON_WARNING);
		msgbox.setText(TestEditorPlugin.getString("DELETE_LICENSE"));
		msgbox.setMessage(TestEditorPlugin.getString("DELETE_LICENSE_DESC")+" "+l.getSerialNumber()+"?");
		if (msgbox.open() == SWT.YES) {

            try {
                l.getFile().delete();
                if (l.getFile().exists()) {
                    l.getFile().deleteOnExit();
                }//end if
            } catch (NullPointerException e) {
            	TestEditorPlugin.DBG.error("delete license - license file not found");
            }//end try catch
           	TestEditorPlugin.DBG.warning("delete license - license "+l.getFile()+" deleted");
            license_tree.getItems()[index].dispose();
            licenses.remove(index);
            recreateLicenseTree();
        }//end if
    }//end method            
    
}