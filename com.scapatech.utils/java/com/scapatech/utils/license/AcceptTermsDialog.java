package com.scapatech.utils.license;

import java.awt.Adjustable;
import java.awt.BorderLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.AdjustmentEvent;
import java.awt.event.AdjustmentListener;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * Used to display information on licenses
 */
public class AcceptTermsDialog extends JDialog
{

    public static final boolean DEBUG = false;

    private boolean license_terms_accepted = false;

    private boolean enforce = true;

    private String SCROLL_TEXT = "Please read all of the license terms and scroll to the bottom.";

    Frame parent;
    License license;

    String licenseString = new String();

    private int previous_maximum = 0;

    JPanel main_panel = new JPanel();

    GridBagLayout glayout = new GridBagLayout();
    GridBagConstraints gcons = new GridBagConstraints();

    JButton accept;
    JButton decline;

    JTextArea license_textarea;
    JScrollPane license_scrollpane;

   	/*
   	 * Constructor
   	 * @param parent the Frame which is to act as the parent of this dialog
   	 */
   	public AcceptTermsDialog(License license, Frame parent, boolean enforce)
	{
		super(parent);

        this.parent = parent;
        this.license = license;
        this.enforce = enforce;

        licenseString = license.getLicenseTerms();
        initialiseGraphics();

        setTitle("License Terms");
		this.setVisible(true);

        license_textarea.setCaretPosition(0);
        JScrollBar jsb = license_scrollpane.getVerticalScrollBar();
        jsb.setValue(0);
	}

    private void initialiseGraphics() {
        if (DEBUG) System.out.println("initialising graphics");

		setSize(700,400);
        setModal(true);

        getContentPane().add(main_panel);
        
        main_panel.setLayout(new GridLayout(1,1));
        
        JPanel terms_panel = new JPanel();
        terms_panel.setLayout(new BorderLayout());
        main_panel.add(terms_panel);
        
        license_textarea = new JTextArea(licenseString);
        license_textarea.setCaretPosition(0);
        license_textarea.setEditable(false);
        license_textarea.setLineWrap(true);
        license_textarea.setWrapStyleWord(true);
        license_scrollpane = new JScrollPane(license_textarea);
        
        JPanel buttons_panel = new JPanel();
        buttons_panel.setLayout(glayout);

        if (enforce) {
            accept = new JButton("Accept");
            accept.setEnabled(false);
        } else {
            accept = new JButton("OK");
            accept.setEnabled(true);
        }//end if
        decline = new JButton("Decline");
        decline.setEnabled(true);
        
        ButtonListener blist = new ButtonListener();
        
        accept.addActionListener(blist);
        if (enforce) {
            decline.addActionListener(blist);
        }//end if
        
        if (enforce) {
            gcons = new GridBagConstraints(0,0,1,1,100,100,gcons.NORTH,gcons.NONE,new Insets(5,50,5,5), 0,0);
        } else {
            gcons = new GridBagConstraints(0,0,1,1,100,100,gcons.NORTH,gcons.NONE,new Insets(5,50,5,50), 0,0);
        }//end if
        glayout.setConstraints(accept,gcons);
        buttons_panel.add(accept);

        gcons = new GridBagConstraints(1,0,1,1,100,100,gcons.NORTH,gcons.NONE,new Insets(5,5,5,50), 0,0);
        glayout.setConstraints(decline,gcons);
        if (enforce) {
            buttons_panel.add(decline);
        }//end if
        
        if (enforce) {
            terms_panel.add("North",new JLabel(SCROLL_TEXT));
        }//end if
        terms_panel.add("Center",license_scrollpane);
        terms_panel.add("South",buttons_panel);
        
        JScrollBar jsb = license_scrollpane.getVerticalScrollBar();
        jsb.addAdjustmentListener(new EndPrinter());

        license_scrollpane.getViewport().setViewPosition(new Point(0,0));

    }//end method

    public class EndPrinter implements AdjustmentListener {

        public void adjustmentValueChanged(AdjustmentEvent e) {
            
            Adjustable ad = e.getAdjustable();
            int admax = ad.getMaximum();

            //
            // Maxmimum has changed, all the license might not be on the screen,
            // make the user scroll to the bottom again
            //
            if (admax != previous_maximum) {
                previous_maximum = admax;
                if (enforce) {
                    accept.setEnabled(false);
                }//end if
            }//end if

            if (DEBUG) {

                System.out.println("e = "+e.getValue());
                System.out.println("ad = "+ad.getValue());
                System.out.println("admax = "+ad.getMaximum());
                System.out.println("advis = "+ad.getVisibleAmount());
    
            }//end if
            
            //
            // If the scrollbar is at the bottom then the user has read the text
            // so enable the accept button
            //
            if (ad.getMaximum() == (ad.getValue()+ad.getVisibleAmount())) {
                accept.setEnabled(true);
            }//end if
            
        }//end method
        
    }//end method

    class ButtonListener implements ActionListener {
        
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == decline) {
                if (DEBUG) System.out.println("license terms declined");
                license_terms_accepted = false;
                dispose();
                
            } else if (e.getSource() == accept) {
                if (DEBUG) System.out.println("license terms accepted");
                license_terms_accepted = true;
                dispose();
                
            }//end if
        }//end method
        
    }//end class

    public boolean getTermsAccepted() {
        return license_terms_accepted;
    }//end method

    /**
     * Shows or hides the component depending on the boolean flag b.
     * @param b  if true, show the component; otherwise, hide the component.
     * @see java.awt.Component#isVisible
     */
    public void setVisible(boolean b)
	{
		if(b)
		{
			Rectangle bounds = getParent().getBounds();
			Rectangle abounds = getBounds();
	
			setLocation(bounds.x + (bounds.width - abounds.width)/ 2,
				 bounds.y + (bounds.height - abounds.height)/2);
		}
		super.setVisible(b);
	}
	
}
