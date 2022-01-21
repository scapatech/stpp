/*
 * Copyright Scapa Technologies Limited 1998-2005
 *
 * Created on 05.08.2005 by Stefan Daume
 *
 */
package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions;

import java.util.ArrayList;

import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.events.VerifyEvent;
import org.eclipse.swt.events.VerifyListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecute;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteLoopSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMPairedMarker;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMTimer;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMWait;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;

/**
 * <code>DiscoverTimedEventsAction</code>
 *
 * @author Stefan Daume
 */
public class DiscoverTimedEventsAction extends TestSuiteElementAction {
    private static final int DEFAULT_TIMED_EVENT_THRESHOLD = 1000;
    private static final String TIMED_EVENT_LABEL_BASE = "AutoTimedEvent";
    private static final String TIMED_EVENT_LABEL_BASE_INDEX_SEPARATOR = "_";
    
	public DiscoverTimedEventsAction(TEMElement testSuiteElement, ScapaTreeSection section) {
		super(
		        testSuiteElement, 
		        TestEditorPlugin.getString("ACTION_MARK_TIMED_EVENTS"),
		        TestEditorPlugin.getString("ACTION_MARK_TIMED_EVENTS"), 
		        TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_TIMERS_GENERATE), section);
	}
			
	public void run() {
		TestEditorPlugin.DBG.info("(Action Running) Searching for Timed Events");
		
		section.setWaitCursor(true);
	
		try	{
		    // first present the dialog that offers the user the option to set 
			// a threshold for waits that will serve as separators for timed events
			// offer option to delete all waits in the sequence
		    long timedEventThreshold = DEFAULT_TIMED_EVENT_THRESHOLD;
		    TimedEventSettingsDialog dialog = new TimedEventSettingsDialog(getShell());
		    int choice = dialog.open();
		    
			if (choice == TimedEventSettingsDialog.OK) {
			    timedEventThreshold = dialog.getTresholdMs();
				// next get the children of the execute element and scan for waits that 
				// will serve as a separator; if one is found insert a subsequence timer
				// around the found timed event sequence
				TEMExecuteLoopSection executeLoopSection = null;
				Object[] children =  null;
			    if (testSuiteElement instanceof TEMExecuteLoopSection)	{
			        executeLoopSection = (TEMExecuteLoopSection)testSuiteElement;
				} else if (testSuiteElement instanceof TEMExecute)	{
					TEMExecute exec = ((TEMExecute)testSuiteElement);
					TEMExecuteSection[] sections = exec.getSections();
					if (sections != null) {
					    for (int i = 0; i < sections.length; i++) {
					        if (sections[i] instanceof TEMExecuteLoopSection) {
					            executeLoopSection = (TEMExecuteLoopSection)sections[i];
					            break;
					        }
					    }
					}
				}
				
				if (executeLoopSection != null) {
				    if (dialog.getRemoveTimers()) {
				        executeLoopSection.removeTimers();
				    }
				    children =  executeLoopSection.getChildren();
				}
				
				if (children != null) {
				    // remove timers if this option was set				    
				    TEMTimer t1, t2;
				    long timedEventCount = getTimedEventCount(children); 
				    int currentTimedEventStart = 0;
				    boolean sequenceContainsCall = false;
				    boolean addedTimer = false;
				    TEMElement nextChild;
				    for (int i = 0; i < children.length; i++) {
				        nextChild = (TEMElement)children[i];
				        if (nextChild instanceof TEMPairedMarker) {
				            if (!(nextChild instanceof TEMTimer)) {
				                // if we have found the FINISH marker flag and this is not a
				                // timer we can stop because there must not be any timers in the
				                // finalize section
				                if (((TEMPairedMarker)nextChild).getType() == TEMPairedMarker.FINISH) {
				                    break;
				                }
				                // if we come across a START marker flag we have found the end
				                // of the init section and must move the lastStart pointer and the
				                // counter i forward to the next API call in the sequence;
				                if (((TEMPairedMarker)nextChild).getType() == TEMPairedMarker.START) {
				                    TEMElement nextCall;
				                    sequenceContainsCall = false;
				                    for (int ii = i+1; ii < children.length; ii++) {
				                        nextCall = (TEMElement)children[ii];
				                        if (nextCall instanceof TEMApiCall) {
				                            sequenceContainsCall = true;
				                            currentTimedEventStart = ii;
				                            i = ii;
				                            break;
				                        }
				                    }
				                }
				            }
				        } else if (nextChild instanceof TEMWait) {
				            if (((TEMWait)nextChild).getWaitTime() > timedEventThreshold) {
				                // if none of the elements up to this wait is a Call we
				                // will not create subsequence timer and continue with the
				                // search
				                if (sequenceContainsCall) {
				                    timedEventCount++;
				    				t1 = new TEMTimer(executeLoopSection, TIMED_EVENT_LABEL_BASE+TIMED_EVENT_LABEL_BASE_INDEX_SEPARATOR+timedEventCount, TEMPairedMarker.START);
				    				t2 = new TEMTimer(executeLoopSection, TIMED_EVENT_LABEL_BASE+TIMED_EVENT_LABEL_BASE_INDEX_SEPARATOR+timedEventCount, TEMPairedMarker.FINISH);
				    				
				    				executeLoopSection.insertChild(t2, nextChild);
				    				executeLoopSection.insertChild(t1, (TEMElement)children[currentTimedEventStart]);
				    				
				    				currentTimedEventStart = i+1;
				    				sequenceContainsCall = false;
				    				addedTimer = true;
				                }
				            } else if (i == children.length-1) {
				                if (sequenceContainsCall) {
				                    timedEventCount++;
				                    t1 = new TEMTimer(executeLoopSection, TIMED_EVENT_LABEL_BASE+TIMED_EVENT_LABEL_BASE_INDEX_SEPARATOR+timedEventCount, TEMPairedMarker.START);
			    					t2 = new TEMTimer(executeLoopSection, TIMED_EVENT_LABEL_BASE+TIMED_EVENT_LABEL_BASE_INDEX_SEPARATOR+timedEventCount, TEMPairedMarker.FINISH);
			    				
			    					executeLoopSection.addChild(t2);
			    					executeLoopSection.insertChild(t1, (TEMElement)children[currentTimedEventStart]);
				                }
				            }
				        } else if (nextChild instanceof TEMApiCall) {
				            if (nextChild instanceof TEMApiCall) {
				                sequenceContainsCall = true;
				                if (i == children.length-1) {
				                    timedEventCount++;
				                    t1 = new TEMTimer(executeLoopSection, TIMED_EVENT_LABEL_BASE+TIMED_EVENT_LABEL_BASE_INDEX_SEPARATOR+timedEventCount, TEMPairedMarker.START);
			    					t2 = new TEMTimer(executeLoopSection, TIMED_EVENT_LABEL_BASE+TIMED_EVENT_LABEL_BASE_INDEX_SEPARATOR+timedEventCount, TEMPairedMarker.FINISH);
			    				
			    					executeLoopSection.addChild(t2);
			    					executeLoopSection.insertChild(t1, (TEMElement)children[currentTimedEventStart]);
				                }
				            }
				        }
				    }
				}
				
				if (dialog.getRemoveWaits()) {
					if (testSuiteElement instanceof TEMExecuteLoopSection)	{
				        ((TEMExecuteLoopSection)testSuiteElement).removeWaits(timedEventThreshold);
					} else if (testSuiteElement instanceof TEMExecute)	{
					    ((TEMExecute)testSuiteElement).removeWaits(timedEventThreshold);
					}
				}
				
				// update and finish
				section.getViewer().refresh(testSuiteElement);
				section.getViewer().setSelection(new StructuredSelection(testSuiteElement), true);
				section.markDirty();	
			}
		}
		catch (TEMInvalidTestException e) {
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("ERROR_SEARCH_MARK_TIMED_EVENTS"), TestEditorPlugin.getString("ERROR_SEARCH_MARK_TIMED_EVENTS")+"\n\n" + e.getMessage());
		}
		
		section.setWaitCursor(false);
	}
	
	private long getTimedEventCount(Object[] children) {
	    long count = 0;
	    
	    if (children != null) {
	        ArrayList timerLabels = new ArrayList();
	        String timerLabel, indexPart;
	        int separatorIndex = -1;
	        long lastIndex = -1;
	        for (int i = 0; i < children.length; i++) {
	            if (children[i] instanceof TEMTimer) {
	                timerLabel = ((TEMTimer)children[i]).getName();
	                timerLabels.add(((TEMTimer)children[i]).getName());
	                if (timerLabel != null) {
	                    separatorIndex = timerLabel.indexOf(TIMED_EVENT_LABEL_BASE_INDEX_SEPARATOR);
	                    if (separatorIndex > -1) {
	                        indexPart = timerLabel.substring(separatorIndex+1);
	                        try {
	                            lastIndex = Long.parseLong(indexPart);
	                            count = Math.max(count, lastIndex);
	                        } catch(NumberFormatException ex) {
	                            lastIndex = -1;
	                        }
	                    }
	                }
	            }
	        }
	    }
	    
	    return count;
	}
	
	class TimedEventSettingsDialog extends Dialog {
	    public static final String DEFAULT_AUTO_TIMED_EVENT_THRESHOLD_MS = "1000";
	    
	    boolean fRemoveWaits = true;
	    boolean fRemoveTimers = true;
	    String fTresholdMs = DEFAULT_AUTO_TIMED_EVENT_THRESHOLD_MS;
	    
		Button fRemoveWaitBelowThresholdButton, fRemoveAllTimersButton;
		Text fThresholdMsText;
		Label fThresholdMsTextLabel;
	    
		public TimedEventSettingsDialog(Shell dialogShell) {
			super(dialogShell);
			setShellStyle(super.getShellStyle() | SWT.RESIZE);
		}
		
		public Control createDialogArea(Composite parent) {	    
			getShell().setText(TestEditorPlugin.getString("TIMED_EVENT_SETTINGS"));
			
			Composite composite = new Composite(parent, SWT.NONE);
			composite.setLayout(new GridLayout());
			((GridLayout)composite.getLayout()).verticalSpacing = 5;
			((GridLayout)composite.getLayout()).horizontalSpacing = 5;
			composite.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_FILL | GridData.GRAB_HORIZONTAL));
			
			fThresholdMsTextLabel = new Label(composite, SWT.NONE);
			fThresholdMsTextLabel.setText(TestEditorPlugin.getString("TIMED_EVENT_THRESHOLD_LABEL"));
			GridData gridData = new GridData(GridData.HORIZONTAL_ALIGN_FILL);
			gridData.grabExcessHorizontalSpace = true;
			fThresholdMsText = new Text(composite, SWT.BORDER);
			fThresholdMsText.setLayoutData(gridData);	
			fThresholdMsText.setText(fTresholdMs);
			fThresholdMsText.addVerifyListener(new VerifyListener() {
			    public void verifyText(VerifyEvent event) {
			        if (event.text.length() > 0) {
			            try	{
			                Integer.parseInt(event.text);
			                fTresholdMs = fThresholdMsText.getText();
			            } catch (NumberFormatException e) {
			                event.doit = false;
			            }
			        }
			    }
			});
			
			fRemoveWaitBelowThresholdButton = new Button(composite, SWT.CHECK);
			fRemoveWaitBelowThresholdButton.setText(TestEditorPlugin.getString("TIMED_EVENT_REMOVE_WAITS_OPTION"));
			fRemoveWaitBelowThresholdButton.setSelection(fRemoveWaits);
			fRemoveWaitBelowThresholdButton.addSelectionListener(new SelectionListener() {
				public void widgetSelected(SelectionEvent e) {
				    fRemoveWaits = fRemoveWaitBelowThresholdButton.getSelection();
				}
				public void widgetDefaultSelected(SelectionEvent e) {
				    fRemoveWaits = fRemoveWaitBelowThresholdButton.getSelection();
				}
			});
			
			fRemoveAllTimersButton  = new Button(composite, SWT.CHECK);
			fRemoveAllTimersButton.setText(TestEditorPlugin.getString("TIMED_EVENT_REMOVE_TIMERS_OPTION"));
			fRemoveAllTimersButton.setSelection(fRemoveTimers);
			fRemoveAllTimersButton.addSelectionListener(new SelectionListener() {
				public void widgetSelected(SelectionEvent e) {
				    fRemoveTimers = fRemoveAllTimersButton.getSelection();
				}
				public void widgetDefaultSelected(SelectionEvent e) {
				    fRemoveTimers = fRemoveAllTimersButton.getSelection();
				}
			});
			
			return composite;
		}
		
		public void okPressed() {
		    fTresholdMs = fThresholdMsText.getText();
		    super.okPressed();
		}
		
        /**
         * @return Returns the fRemoveTimers.
         */
        public boolean getRemoveTimers() {
            return fRemoveTimers;
        }
        /**
         * @return Returns the fRemoveWaits.
         */
        public boolean getRemoveWaits() {
            return fRemoveWaits;
        }
        /**
         * @return Returns the fTresholdMs.
         */
        public long getTresholdMs() {
            long threshold = 10;
            
            try {
                threshold = Long.parseLong(fTresholdMs);
            } catch(NumberFormatException ex) {
                threshold = Long.MAX_VALUE;
            }
            
            return threshold;
        }
	}
}
