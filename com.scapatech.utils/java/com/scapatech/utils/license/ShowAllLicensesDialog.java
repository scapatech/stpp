package com.scapatech.utils.license;

import java.awt.BorderLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.ArrayList;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTree;

import com.scapatech.utils.checktree.CheckNodeSelectionListener;
import com.scapatech.utils.checktree.CheckRenderer;
import com.scapatech.utils.checktree.IconNode;

public class ShowAllLicensesDialog extends JDialog {

    private int DEF_WIDTH = 400;
    private int DEF_HEIGHT = 400;
    
    public static final boolean DEBUG = true;

	String old_path = "";
    
    LicenseManager manager;
    
    JButton ok_button;
    JButton add_button;
    JButton remove_button;
    JButton view_button;
    
    IconNode licenses_root;
    
    JPanel main_panel;
    
    JTree license_tree;
    
    GridBagLayout glayout = new GridBagLayout();
    GridBagConstraints gcons = new GridBagConstraints();

    Frame parent;

    ArrayList licenses;
    
    JScrollPane license_scroll;

    ImageIcon license_icon;
    ImageIcon text_icon;
    ImageIcon ood_icon;
    
    public ShowAllLicensesDialog(Frame frame) {
        super(frame);
        parent = frame;

        Rectangle pb = parent.getBounds();
        setBounds(pb.x+(pb.width/2)-(DEF_WIDTH/2),pb.y+(pb.height/2)-(DEF_HEIGHT/2),DEF_WIDTH,DEF_HEIGHT);
        setModal(true);

        manager = new LicenseManager();
        getIcons();
        initialiseGraphics();
        setTitle("Licenses");
    }//end method

    private void getIcons() {
        license_icon = new ImageIcon(com.scapatech.utils.Utilities.stdPath("etc/images/logo_16.gif"));        
        text_icon = new ImageIcon(com.scapatech.utils.Utilities.stdPath("etc/images/text.gif"));        
        ood_icon = new ImageIcon(com.scapatech.utils.Utilities.stdPath("etc/images/invalid.gif"));        
    }//endmethod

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

    private void initialiseGraphics() {
        main_panel = new JPanel();
        getContentPane().setLayout(new GridLayout(1,1));
        getContentPane().add(main_panel);
        
        licenses_root = new IconNode("Licenses") {
            public boolean isSelected() {
                return false;
            }//end method
        };
        licenses_root.setIcon(license_icon);

        licenses = new ArrayList();
        
        try {
            licenses = manager.getAllValidLicenses();
//            licenses = manager.getAllValidLicenses(".");
        } catch (Exception e) {
            e.printStackTrace();
            licenses = new ArrayList();
        }//end try catch
        
        if (DEBUG) System.out.println(licenses.size()+" licenses found");
        
        for (int i = 0; i < licenses.size(); i++) {
            License l = (License) licenses.get(i);
            IconNode tmp_node = new IconNode(getLicenseName(l));
            if (l.isInDate(true,true)) {
	            tmp_node.setIcon(text_icon);
            } else {
            	tmp_node.setIcon(ood_icon);
            }//end if
            licenses_root.add(tmp_node);
        }//end for
        
        license_tree = new JTree(licenses_root);
        license_tree.setCellRenderer(new CheckRenderer(CheckRenderer.FILLED_BOX,3));
        license_tree.addMouseListener(new CheckNodeSelectionListener(license_tree));
        
        license_scroll = new JScrollPane(license_tree);
        
        JPanel button_panel = new JPanel();

        ok_button = new JButton("OK");
        gcons = new GridBagConstraints(0,0,1,1,100,100,gcons.NORTH,gcons.NONE,new Insets(5,50,5,5),0,0);
        glayout.setConstraints(ok_button,gcons);

        add_button = new JButton("Add new");
        gcons = new GridBagConstraints(1,0,1,1,100,100,gcons.NORTH,gcons.NONE,new Insets(5,5,5,5),0,0);
        glayout.setConstraints(add_button,gcons);

        remove_button = new JButton("Remove");
        gcons = new GridBagConstraints(2,0,1,1,100,100,gcons.NORTH,gcons.NONE,new Insets(5,5,5,5),0,0);
        glayout.setConstraints(remove_button,gcons);

        view_button = new JButton("View");
        gcons = new GridBagConstraints(2,0,1,1,100,100,gcons.NORTH,gcons.NONE,new Insets(5,5,5,50),0,0);
        glayout.setConstraints(view_button,gcons);

        button_panel.add(ok_button);
        button_panel.add(add_button);
        button_panel.add(remove_button);
        button_panel.add(view_button);

        main_panel.setLayout(new BorderLayout());
        main_panel.add("Center",license_scroll);
        main_panel.add("South",button_panel);
        
        ActionListener button_listener = new ButtonListener();
        ok_button.addActionListener(button_listener);
        add_button.addActionListener(button_listener);
        remove_button.addActionListener(button_listener);
        view_button.addActionListener(button_listener);
        
    }//end method

    public void recreateLicenseTree() {
        license_tree = new JTree(licenses_root);
        license_tree.setCellRenderer(new CheckRenderer(CheckRenderer.FILLED_BOX,3));
        license_tree.addMouseListener(new CheckNodeSelectionListener(license_tree));
        license_scroll.setViewportView(license_tree);            
        license_scroll.invalidate();
        license_scroll.validate();
        license_scroll.repaint();
    }//end method

    class ButtonListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == ok_button) {
                dispose();   
            } else if (e.getSource() == add_button) {
                addLicense();
                
            } else if (e.getSource() == remove_button) {
                int[] rows = license_tree.getSelectionRows();
                if (rows == null) {
                    return;   
                }//end if
                if (rows.length > 0) {
//                TreePath tmp = license_tree.getSelectionPath();
//                if (tmp == null) return;
//                int index = tmp.getPathCount() - 2;
                    rows[0] -= 1;
                    if (DEBUG) System.out.println("remove license "+rows[0]);
                    removeLicense(rows[0]);
                }//end if
                
            } else if (e.getSource() == view_button) {
                int[] rows = license_tree.getSelectionRows();
                if (rows == null) {
                    return;   
                }//end if
                if (rows.length > 0) {
//                TreePath tmp = license_tree.getSelectionPath();
//                if (tmp == null) return;
//                int index = tmp.getPathCount() - 2;
                    rows[0] -= 1;
                    if (DEBUG) System.out.println("view license "+rows[0]);
                    viewLicense(rows[0]);
                }//end if
                
                
            }//end if
        }//end method
    }//end class
    
    private void addLicense() {
        JFileChooser fc = new JFileChooser(old_path);
        fc.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
        fc.setFileFilter(new DotTextOnlyFilter());

        int returnVal = fc.showDialog(parent,"Add License");

		try {
			old_path = fc.getSelectedFile().getCanonicalPath();
		} catch (Exception e) {}
        
        if (returnVal == fc.APPROVE_OPTION) {
            File license_file = fc.getSelectedFile();
            try {
                LicenseStreamHelper lstream = new LicenseStreamHelper();
                String license_hex = lstream.fileToHexString(license_file);
//System.out.println("STARTHEX:"+license_hex+":ENDHEX");                
                License new_license = lstream.decodeLicense(license_hex,true);
                
                AcceptTermsDialog atd = new AcceptTermsDialog(new_license,parent,true);
                if (atd.getTermsAccepted() == false) {
                    if (DEBUG) System.out.println("license terms declined");
                    return;
                }//end if
                
                for (int i = 0; i < licenses.size(); i++) {
                    License tmp = (License)licenses.get(i);
                    
                    if ( tmp.getSerialNumber() == new_license.getSerialNumber() ) {
                        Object[] options = {"OK"};
                        int n = JOptionPane.showOptionDialog(parent,
                                    "The license you selected is a duplicate of license "+tmp.getSerialNumber(),
                                    "Duplicate license",
                                    JOptionPane.OK_OPTION,
                                    JOptionPane.PLAIN_MESSAGE,
                                    null,
                                    options,
                                    options[0]);
                        return;
                    }//end if
                }//end for
                
                LicenseManager manager = new LicenseManager();
                manager.addLicense(new_license);

                IconNode tmp = new IconNode(getLicenseName(new_license));
                if (new_license.isInDate(true,true)) {
	                tmp.setIcon(text_icon);
                } else {
	                tmp.setIcon(ood_icon);
                }//end if
                
                
                licenses_root.add(tmp);
                licenses.add(new_license);
                recreateLicenseTree();
                
            } catch (Throwable t) {
                t.printStackTrace();
                
                Object[] options = {"OK"};
                int n = JOptionPane.showOptionDialog(parent,
                            "The license you selected is invalid",
                            "Invalid license",
                            JOptionPane.OK_OPTION,
                            JOptionPane.PLAIN_MESSAGE,
                            null,
                            options,
                            options[0]);
                 
             }//end try catch
             
        }//end if
    }//end method
    
    private void viewLicense(int index) {
        
        if (index < 0 || index >= licenses.size()) {
            return;
        }//end if
        
        License l = (License)licenses.get(index);

if (DEBUG) {
    System.out.println("view "+index+" requested");
    for (int i = 0; i < licenses.size(); i++) {
        System.out.println(((License)licenses.get(i)).getSerialNumber()+" SERIAL");
    }//end if
}//end if


        AcceptTermsDialog atd = new AcceptTermsDialog(l,parent,false);

    }//end method
    
    private void removeLicense(int index) {
        
        if (index < 0 || index >= licenses.size()) {
            return;
        }//end if
        
        License l = (License)licenses.get(index);

        Object[] options = {"Yes","No"};
        int n = JOptionPane.showOptionDialog(parent,
                            "Are you sure you want to remove license "+l.getSerialNumber()+"?",
                            "Remove license "+l.getSerialNumber(),
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.PLAIN_MESSAGE,
                            null,
                            options,
                            options[1]);
        if (n == 0) {
            try {
                l.getFile().delete();
                if (l.getFile().exists()) {
                    l.getFile().deleteOnExit();
                }//end if
            } catch (NullPointerException e) {
                System.out.println("License file not found");    
            }//end try catch
            if (DEBUG) System.out.println(l.getFile()+" deleted");
            licenses_root.remove(index);
            licenses.remove(index);
            recreateLicenseTree();
        }//end if
    }//end method            
    
    public static void main(String[] args) {
        JFrame tmp = new JFrame();
        tmp.setBounds(50,50,800,600);
        tmp.setVisible(true);
        (new ShowAllLicensesDialog(tmp)).setVisible(true);
    }//end main

    class DotTextOnlyFilter extends  javax.swing.filechooser.FileFilter {
        public boolean accept(File f) {

            if (f.isDirectory()) return true;

            if (!f.getName().endsWith(".txt")) {
                return false;
            }//end 
            return true;
        }//end method
        
        public String getDescription() {
            return "(*.txt) Text license files";
        }//end method
    }//end class

    
}//end class
