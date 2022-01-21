/*
 * Copyright Scapa Technologies Limited 1998-2005
 *
 * Created on 08.08.2005 by Stefan Daume
 *
 */
package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions;

import java.util.ArrayList;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.StructuredSelection;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMDeclareSection;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecute;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMWait;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;

/**
 * <code>ParameteriseWaitTimesAction</code>
 *
 * @author Stefan Daume
 */
public class ParameteriseWaitTimesAction extends TestSuiteElementAction {
    private static final String WAIT_PARAMETERS_DEFAULT_GROUP = "G_WaitTimes";
    private static final String WAIT_PARAMETER_LABEL_BASE = "P_Wait";
    private static final String WAIT_PARAMETER_LABEL_BASE_INDEX_SEPARATOR = "_";
    
    private static final String DEFAULT_WAIT_PARAMETER_TYPE = "int";
    
    public ParameteriseWaitTimesAction(TEMElement testSuiteElement, ScapaTreeSection section) {
		super(
		        testSuiteElement, 
		        TestEditorPlugin.getString("ACTION_PARAMETERISE_WAIT_TIMES"),
		        TestEditorPlugin.getString("ACTION_PARAMETERISE_WAIT_TIMES"), 
		        TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_SLEEP_PARAMETERISED), section);
	}
			
	public void run() {
		TestEditorPlugin.DBG.info("(Action Running) Parameterise wait times");
		
		section.setWaitCursor(true);
	
		try	{
		    boolean hasUnparameterisedWaits = false;
		    TEMExecuteSection executeSection = null;
			Object[] children =  null;
			int waitCounter = 0;
			TEMDeclareSection declareElement = null;
			
		    if (testSuiteElement instanceof TEMExecuteSection)	{
		        executeSection = (TEMExecuteSection)testSuiteElement;
		        children =  executeSection.getChildren();
		        declareElement = executeSection.getDeclare();
			} else if (testSuiteElement instanceof TEMExecute)	{
				TEMExecute exec = ((TEMExecute)testSuiteElement);
				declareElement = exec.getDeclare();
				ArrayList childList = new ArrayList();
				TEMExecuteSection[] sections = exec.getSections();
				if (sections != null) {
				    for (int i = 0; i < sections.length; i++) {
				        if (sections[i] != null) {
				            if (sections[i].getChildren() != null) {
				                for (int ii = 0; ii < sections[i].getChildren().length; ii++) {
				                    childList.add(sections[i].getChildren()[ii]);
				                }
				            }
				        }
				    }
				}
				children = childList.toArray();
			}
			
			if (children != null) {
			    int paramCount = 0;
			    boolean hasWaitGroup = false;
			    
			    // first we will try to find existing wait parameters in order to set
			    // the wait parameter index and we will determine if a wait group
			    // exists; if not we will create one
			    TEMGroup waitGroup = declareElement.getGroup(WAIT_PARAMETERS_DEFAULT_GROUP);
			    if (waitGroup == null) {
			        hasWaitGroup = false;
			        waitGroup = new TEMGroup(declareElement, WAIT_PARAMETERS_DEFAULT_GROUP);
			    } else {
			        hasWaitGroup = true;
			    }
			    
			    // next we check if there are already wait parameters
			    ArrayList existingParameters = declareElement.getAllParameters();
			    TEMParameter nextParameter;
			    String nextParamIndexString;
			    int paramIndex = 0;
			    for (int i = 0; i < existingParameters.size(); i++) {
			        nextParameter = (TEMParameter)existingParameters.get(i);
			        if (   nextParameter != null 
			            && nextParameter.getName() != null 
			            && nextParameter.getName().startsWith(WAIT_PARAMETER_LABEL_BASE+WAIT_PARAMETER_LABEL_BASE_INDEX_SEPARATOR)) {
			            nextParamIndexString = nextParameter.getName().substring((WAIT_PARAMETER_LABEL_BASE+WAIT_PARAMETER_LABEL_BASE_INDEX_SEPARATOR).length());
			            try {
			                paramIndex = Integer.parseInt(nextParamIndexString);
			                paramCount = Math.max(paramCount, paramIndex);
			            } catch(NumberFormatException ex) {
			                // continue
			            }
			        }
			    }
			    
			    // scan the children for wait elements; if one is found and it does not contain 
			    // a parameter we will create a new one and add it to the WAIT group, each 
			    // wait will get its own parameter !
			    TEMElement nextChild;
			    TEMParameter parameter; 
			    String name, value;
			    for (int i = 0; i < children.length; i++) {
			        nextChild = (TEMElement)children[i];
			        if (nextChild instanceof TEMWait) {
			            waitCounter++;
			            parameter = ((TEMWait)nextChild).getParameter();
			            if (parameter == null) {
			                hasUnparameterisedWaits = true;
			                
			                // get parameter information
			                paramCount++;
			                name = WAIT_PARAMETER_LABEL_BASE+WAIT_PARAMETER_LABEL_BASE_INDEX_SEPARATOR+paramCount;
			                value = ""+((TEMWait)nextChild).getWaitTime();
			                
			                // create a new parameter
			                parameter = new TEMParameter(waitGroup, name, DEFAULT_WAIT_PARAMETER_TYPE, value);
			                waitGroup.addParameter(parameter);
			                
			                // update wait time element
			                ((TEMWait)nextChild).setParameter(parameter);
			                ((TEMWait)nextChild).setType(TEMWait.MACHINE);
			            }
			        }
			    }
			    
			    // add the group if any waits have been parameterised and a group did not exist yet
			    if (hasUnparameterisedWaits && !hasWaitGroup) {
			        declareElement.addGroup(waitGroup);
			    }
			}
			
			// update and finish
			if (hasUnparameterisedWaits) {
			    section.getViewer().refresh(testSuiteElement);
			    section.getViewer().refresh(declareElement);
			    section.getViewer().setSelection(new StructuredSelection(testSuiteElement), true);
			    section.markDirty();
			} else {
			    if (waitCounter > 0) {
			        MessageDialog.openInformation(
			            getShell(), 
			            TestEditorPlugin.getString("NO_WAIT_TIME_PARAMETERS_DIALOG"),
			            TestEditorPlugin.getString("NO_WAIT_TIME_PARAMETERS_MESSAGE"));
			    } else {
			        MessageDialog.openInformation(
				        getShell(), 
				        TestEditorPlugin.getString("NO_WAIT_TIMES_DIALOG"),
				        TestEditorPlugin.getString("NO_WAIT_TIMES_MESSAGE"));
			    }
			}
		} catch (TEMInvalidTestException e) {
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("ERROR_PARAMETERISE_WAIT_TIMES"), TestEditorPlugin.getString("ERROR_PARAMETERISE_WAIT_TIMES")+"\n\n" + e.getMessage());
		}
		
		section.setWaitCursor(false);
	}
}
