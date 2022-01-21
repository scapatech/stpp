package com.scapatech.sgi.gui;

import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.ProgressBar;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.sgi.SGISolver;
import com.scapatech.utils.swt.DialogProvider;
import com.scapatech.utils.swt.ProgressDialog;

public class GeneralisationProgressIndicator
{
    Shell shell;
    String title = "Generalizing...";
    ProgressDialog progressDialog;
    SGISolver solver;
    int totalTime, remainingTime;
    int targetVariants, currentVariants;
    GeneralisationProgressIndicatorDialog gpig;
    boolean running, finished;
    
    /**
     * Constructor
     * Constructs a GeneralisationProgressIndicator which constructs and shows a ProgressDialog 
     * and starts a thread to countdown remaining time
     * @param frame the JFrame which will be the parent of the modal dialog
     * @param solver the SGISolver which is constructing this GeneralisationProgressIndicator
     * @param time the total time available for generalisation
     * @param count the target number of variants to create
     */
    public GeneralisationProgressIndicator(Shell shell, SGISolver solver, int time, int count)
    {
        this.solver = solver;
        this.shell = shell;
        this.totalTime = time;
        this.targetVariants = count;
        
        remainingTime = totalTime;
        currentVariants = 0;
        
        Display.getDefault().syncExec(new DialogLauncher());
    }

    /**
     * Constructor
     * Constructs a GeneralisationProgressIndicator which constructs and shows a ProgressDialog 
     * and starts a thread to countdown remaining time
     * @param frame the JFrame which will be the parent of the modal dialog
     * @param solver the SGISolver which is constructing this GeneralisationProgressIndicator
     * @param time the total time available for generalisation
     * @param count the target number of variants to create
     * @param title the title for the dialog
     */
    public GeneralisationProgressIndicator(Shell shell, SGISolver solver, int time, int count, String title)
    {
        this.solver = solver;
        this.shell = shell;
        this.totalTime = time;
        this.targetVariants = count;
        this.title = title;
        
        remainingTime = totalTime;
        currentVariants = 0;
        
        Display.getDefault().syncExec(new DialogLauncher());
    }

    /**
     * Update the current displayed values for remainining time and current variants with authoratative values.
     * @param time the time remaining for generalisation
     * @param count the number of variants created so far
     */
    public synchronized void update(int time, int count)
    {
        remainingTime = time;
        currentVariants = count;
        if (!running)
        {
            try
            {
                gpig.showProgress(remainingTime, currentVariants);
            }
            catch (NullPointerException e)
            {
                // Just in case this update method is called before the dialog has been instantiated
            }    
        }    
    }

    /**
     * Dispose of the dialog after cleanly terminating threads
     */
    public void stop()
    {
        if (!running)
        {
            try
            {
                finish();
            }
            catch (NullPointerException e)
            {
                // Just in case this stop method is called before the dialog has been instantiated
            }    
        }

        finished = true;
        running = false;
    }

    public void finish()
    {
    	Display.getDefault().syncExec(new ProgressDialogCloser());
    } 
    
    class ProgressDialogCloser implements Runnable
	{
    	public void run()
    	{
        	gpig.close();

            if (currentVariants == 0)
            {
            	DialogProvider.displayErrorDialog(shell, "Generalization Failure", "No variants were generated in the allocated time");
            }    
            else if (currentVariants < targetVariants)
            {
    			DialogProvider.displayErrorDialog(shell, "Generalization Partially Successful", "" + currentVariants + " of the required " + targetVariants + " variants were generated in the allocated time");
            }
    	}
	}

    /**
     * Called when user presses the Cancel or X button.
     * Determines which type of cancel to invoke on the SGISolver, invokes it and then waits to be stopped 
     * by SGISolver
     */
    private void cancel()
    {
        if (currentVariants > 0)
        {
        	solver.cancel(DialogProvider.displayQuestionDialog(shell, "Cancel Generalisation", "Would you like to keep the variants already created?"));
            gpig.waitForSGICancel();
        }    
        else
        {
            solver.cancel(false);
            gpig.waitForSGICancel();
        }
    }
    
    /**
     * An independent thread to instantiate and show the Progress Dialog and thereby avoid the thread which
     * constructs this GeneralisationProgressIndicator from being stuck waiting for the dialog to be dismissed.
     */
    private class DialogLauncher implements Runnable
    {
        public void run()
        {
        	gpig = new GeneralisationProgressIndicatorDialog(shell);
        	gpig.setBlockOnOpen(false);
        	gpig.open();

        	(new Thread(gpig)).start();
        }
    }    

    class GeneralisationProgressIndicatorDialog extends Dialog implements Runnable 
	{
    	final long SLEEP = 200;
    	Composite composite;
		ProgressBar timeBar, countBar;
		Label timeLabel, countLabel;
		
		/**
		 * @param parentShell
		 */
		protected GeneralisationProgressIndicatorDialog(Shell parentShell) 
		{
			super(parentShell);
		}

		public Point getInitialSize()
		{
			return new Point(250,160);
		}
		
		public Control createDialogArea(Composite parent)
		{
			
			composite = (Composite) super.createDialogArea(parent);	
			composite.setLayout(new FillLayout());
			composite.setLayout(new GridLayout(1,false));
			
			getShell().setText("Generalizing");
			
			timeLabel = new Label(composite, SWT.NONE);
			timeLabel.setText("Time Remaining");
			
			timeBar = new ProgressBar(composite, SWT.NONE);
			timeBar.setMinimum(0);
			timeBar.setMaximum(totalTime);
			timeBar.setSelection(totalTime);
			timeBar.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			
			countLabel = new Label(composite, SWT.NONE);
			countLabel.setText("Variants Created");
			
			countBar = new ProgressBar(composite, SWT.NONE);
			countBar.setMinimum(0);
			countBar.setMaximum(targetVariants);
			countBar.setSelection(0);
			countBar.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));

			return composite;
		}
		
		protected void createButtonsForButtonBar(Composite composite)
		{
			createButton(composite,IDialogConstants.CANCEL_ID,"Cancel",true);
		}
		
		public void cancelPressed()
		{
			cancel();
		}
		
        /**
         * The Runnable interface
         * Running this object causes the value of its timeBar (JProgressBar) to be automatically
         * reduced from totalTime to zero at 200ms intervals.
         */
        public void run()
        {
            running = true;

            int time = remainingTime;
            int count = currentVariants;
            
            long currentTime = System.currentTimeMillis();
                    
            while(running)
            {
                try
                {
                    Thread.currentThread().sleep(SLEEP);
                    
                    if (running)
                    {
                        synchronized(GeneralisationProgressIndicator.this)
                        {
                            if (count != currentVariants)
                            {
                                time = remainingTime;
                                count = currentVariants;
                            }
                            else
                            {
                                long newTime = System.currentTimeMillis();
                                    
                                time -= (newTime - currentTime);
                                    
                                currentTime = newTime;
                            }
                        }    
                                
                        if (time <= 0)
                        {
                            time = 0;
                            running = false;
                        }
                        if (count >= targetVariants)
                        {
                            count = targetVariants;
                            running = false;
                        }
                        
                        showProgress(time, count);
                    }    
                }
                catch (InterruptedException e)
                {
                    System.out.println("ProgressDialog - " + e.getMessage());
                }
            }
            
            if (finished)
            {
                finish();
            }    
        }    
		 
		 public synchronized void showProgress(int time, int count)
	     {
		 	Display.getDefault().syncExec(new ProgressUpdater(time, count));
	     }
		 
		 class ProgressUpdater implements Runnable
		 {
		 	int time, count;
		 	
		 	public ProgressUpdater(int time, int count)
		 	{
		 		this.time = time;
		 		this.count = count;
		 	}
		 	
		 	public void run()
		 	{
		 		timeLabel.setText("Time Remaining: " + time + " ms");
		        timeBar.setSelection(time);
		         
		        countLabel.setText("Variants Created: " + count);
		        countBar.setSelection(count);
		        composite.layout(true);
		 	}
		 }
		 
        public void waitForSGICancel()
        {
            running = false;
            getButton(Dialog.CANCEL).setEnabled(false);
        }    
	}
}