package com.scapatech.utils;

import java.awt.Container;
import java.awt.Cursor;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JProgressBar;

public class ProgressDialog extends JDialog implements ScapaProgressListener, ActionListener {

	public static final boolean DEBUG_PROFILING = false;

	Frame frame;
    
//    JLabel label = new JLabel("");
//    JLabel progress_label = new JLabel("");
    JProgressBar bar = new JProgressBar();
    String units = "";
    String sectionname = "";
    String togostring = "";
    int min;
    int max;

	JLabel infoLabel;
	JLabel progressLabel;

    long lastmark;
    
    boolean[] failnow;

    public ProgressDialog(Frame frame,String title) {
    	super(frame,title);
    	this.frame = frame;
    	this.failnow = new boolean[]{false};
        lastmark = System.currentTimeMillis();
    	init();
    }//end constructor
    
    public ProgressDialog(Frame frame,String title,boolean[] failnow) {
    	super(frame,title);
    	this.frame = frame;
    	this.failnow = failnow;
        lastmark = System.currentTimeMillis();
    	init();
    }//end constructor

	private void init() {
        
        infoLabel = new JLabel("Please Wait...");
		progressLabel = new JLabel("");
        
        Container cp = getContentPane();
        setModal(false);
        setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        
        setBounds( frame.getX() + (frame.getWidth() / 2) - (230 / 2),
                   frame.getY() + (frame.getHeight() / 2) - (150 / 2),
                   230,
                   150);
       
        //layout stuff
        GridBagLayout lsgbl = new GridBagLayout();
        cp.setLayout(lsgbl);

        GridBagConstraints lsgbc = new GridBagConstraints(1,0,2,1,60,80,GridBagConstraints.NORTH,GridBagConstraints.BOTH,new Insets(0,15,0,15),0,0);
        lsgbl.setConstraints(infoLabel,lsgbc);

        lsgbc = new GridBagConstraints(1,1,2,1,60,80,GridBagConstraints.NORTH,GridBagConstraints.BOTH,new Insets(0,15,0,15),0,0);
        lsgbl.setConstraints(progressLabel,lsgbc);

        //sort out a progress bar
//        JProgressBar progress = new JProgressBar();
        lsgbc = new GridBagConstraints(1,2,1,1,60,50,GridBagConstraints.NORTH,GridBagConstraints.BOTH,new Insets(0,15,0,15),0,0);
        lsgbl.setConstraints(bar,lsgbc);
        
        JButton cancelButton = new JButton("Cancel");
        lsgbc = new GridBagConstraints(0,3,3,1,60,5,GridBagConstraints.NORTH,GridBagConstraints.BOTH,new Insets(7,65,3,65),0,0);
        lsgbl.setConstraints(cancelButton,lsgbc);

        failnow[0] = false;
        cancelButton.addActionListener(this);
        
        cp.add(infoLabel);
        cp.add(progressLabel);
        cp.add(bar);
        cp.add(cancelButton);

        frame.setEnabled(false);
        setVisible(true);

        frame.invalidate();
        frame.validate();
        frame.repaint();
        frame.setCursor(new Cursor(Cursor.WAIT_CURSOR));
        
	}//end method
    
    public void newSection(String newSectionText, int min, int max, String units){
        if (sectionname != null) {
            if (this.units != null) {
                lastmark = System.currentTimeMillis() - lastmark;
                double unitspersec = lastmark;
                unitspersec = ((double)this.max) / (unitspersec/1000.0);
                if (DEBUG_PROFILING) System.out.println("PROFILING: \""+sectionname+"\" ("+this.max+this.units+") TOOK "+lastmark+" = "+((int)unitspersec)+this.units+"/sec");
            } else {
                lastmark = System.currentTimeMillis() - lastmark;
                if (DEBUG_PROFILING) System.out.println("PROFILING: \""+sectionname+"\" TOOK "+lastmark);
            }//end if
        }//end if
        sectionname = newSectionText;
        infoLabel.setText(sectionname);
        progressLabel.setText("");
        bar.setMinimum(min);
        bar.setMaximum(max);
        bar.setValue(min);
        this.units = units;
        this.max = max;
        this.min = min;
        togostring = units+"/"+max+units+")";
        lastmark = System.currentTimeMillis();
        repaint();
    }//end method

    public void incrementLoading(int newvalue, long timeremaining)  throws ScapaProgressQuitException {
        if (failnow[0]) {
			shutdown();
			throw new ScapaProgressQuitException();
        }//ens if
        bar.setValue(newvalue);
//            int temp = max-newvalue;
        int percent = (int) (((double)newvalue / (double)max) * 100);

        if (units != null) {
            progressLabel.setText(percent+"% complete - ("+newvalue+togostring);
        }//end if
    }//end method

    public void complete() {
        try {
            lastmark = System.currentTimeMillis() - lastmark;
            double unitspersec = lastmark;
            unitspersec = ((double)this.max) / (unitspersec/1000.0);
            if (DEBUG_PROFILING) System.out.println("PROFILING: \""+sectionname+"\" ("+this.max+this.units+") TOOK "+lastmark+" = "+((int)unitspersec)+this.units+"/sec");
        } catch (Exception e) {
        }//end try catch
    }//end method

    public void finishedAllSections()  throws ScapaProgressQuitException {
      	shutdown();
        if (failnow[0]) throw new ScapaProgressQuitException();
    }//end method
    
    public void error(String message) {
        try {
        	shutdown();
        } catch (Exception e) {
        }//end try catch
    }//end method

	public void shutdown() {
        frame.toFront();
        dispose();            
        frame.setEnabled(true);
        frame.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
	}//end method    

	public void actionPerformed(ActionEvent e) {
		failnow[0] = true;        
	}//end method
    
}//end class
