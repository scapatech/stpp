package com.scapatech.controller.testruntimemodel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;

import com.scapatech.utils.ProgressDialog;
import com.scapatech.utils.ScapaProgressListener;
import com.scapatech.utils.ScapaProgressQuitException;

public class EngineProfileTracker  extends Thread implements ScapaProgressListener, ActionListener
{
	static ThreadGroup enginepgroup = new ThreadGroup("Engine Profile Tracker Thread Group");
	
    ProgressDialog progressDialog;
	JPanel panel;
    
    JLabel name;
    JProgressBar progress;
    JLabel ulose;
    JButton abort;

    int section = 0;

    int min, max, scope;
    int val = min;
    String units;

    String text = "";
    
    ScapaTest test;
    
    public EngineProfileTracker(ScapaTest test) 
    {
    	super(enginepgroup,"EngineProfileTracker:tracker");
    	this.test = test;
        initialise();
        newSection("Waiting for Scapa Engine to collect profile...",0,1,"");    
    }

    private void initialise() 
    {
        name = new JLabel(text, JLabel.CENTER);
        progress = new JProgressBar(min, max);
        ulose = new JLabel("Warning: aborting will lose the profile", JLabel.CENTER);
        abort = new JButton("Abort");
        
		panel = new JPanel(new BorderLayout(5, 5));
		
		JPanel mainPanel = new JPanel(new GridLayout(0, 1, 5, 5));
		panel.add("Center", mainPanel);
		
		JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
		panel.add("South", southPanel);
		
		mainPanel.add(name);
		mainPanel.add(progress);
		mainPanel.add(ulose);
		southPanel.add(abort);

        abort.addActionListener(this);
    }

    public void run() 
    {
    	if (test.profilingEnabled) 
    	{
    		/*
    		 * Use of DialogProvider.displayProgressDialog is commented out because it's dependent on internal classes
    		 * This should be ok because isProfilingEnabled() should always be false with Scapa 3.
    		 * If we ever need to re-implement this, look out for other calls to progressDialog.close() in this file.
    		 */
    		//progressDialog = DialogProvider.displayProgressDialog(project.getFoundation().getShell(), "Receiving Profile...", panel, 270, 150);
    	}
    }

    public void actionPerformed(ActionEvent e) 
    {
        //progressDialog.closeDialog();
        
        test.abort(e.getActionCommand());
    }

    public void newSection(String newSectionText, int min, int max, String units) 
    {
        section++;
        
        if (section == 1) 
        {
            text = "Waiting for Scapa Engine to collect profile...";
        }
        else
        {
            text = "Receiving profile...";
        }
        
        this.min = min;
        this.max = max;
        this.units = units;

        name.setText(text);
        progress.setMinimum(min);
        progress.setMaximum(max);
        progress.setValue(min);
        panel.repaint();

        scope = max-min;
    }

    public void incrementLoading(int newvalue, long time_remaining) throws ScapaProgressQuitException 
    {
        val = newvalue;
        progress.setValue(val);
    }
        
    public void finishedAllSections() throws ScapaProgressQuitException 
    {
        progress.setValue(max);
        panel.repaint();
    }
        
    public void error(String errormessage) 
    {
    }
}
