/*
 * Copyright Scapa Technologies Limited 1998-2005
 *
 * Created on 12.08.2005 by Stefan Daume
 *
 */
package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions;

import java.util.ArrayList;

import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.events.VerifyEvent;
import org.eclipse.swt.events.VerifyListener;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.TableItem;
import org.eclipse.swt.widgets.Text;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMSampled;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMVariant;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;
import com.scapatech.ui.widgets.table.ExportToCSVAction;
import com.scapatech.ui.widgets.table.LegacyTableAdapter;

/**
 * <code>ImportGeneratedWaitTimeVariants</code>
 *
 * @author Stefan Daume
 */
public class ImportGeneratedWaitTimeVariants extends TestSuiteElementAction {

    public ImportGeneratedWaitTimeVariants(TEMElement testSuiteElement, ScapaTreeSection section) {
		super(
		        testSuiteElement, 
		        TestEditorPlugin.getString("ACTION_GENERATE_WAIT_TIME_VARIANTS"),
		        TestEditorPlugin.getString("ACTION_GENERATE_WAIT_TIME_VARIANTS"), 
		        TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_SLEEP_VARIANTS_GENERATE), section);
	}
    
    public void run() {
		TestEditorPlugin.DBG.info("(Action Running) Generating Wait Time variants");
		
		section.setWaitCursor(true);
		
		try	{
		    if (testSuiteElement instanceof TEMParameter) {
		        TEMParameter parameter = (TEMParameter)testSuiteElement;
		        WaitGeneratorSettingsItem setting = new WaitGeneratorSettingsItem(parameter);
		        
		        ParameterWaitTimeGeneratorSettingsDialog dialog = new ParameterWaitTimeGeneratorSettingsDialog(getShell(), setting);
			    int choice = dialog.open();
				
			    if (choice == ParameterWaitTimeGeneratorSettingsDialog.OK) {
			        WaitGeneratorSettingsItem modifiedSetting = dialog.getSettings();
			        
			        long min = (long)modifiedSetting.getLowerBound();
			        long max = (long)modifiedSetting.getUpperBound();
			        int count = modifiedSetting.getVariantCount();
			        
			        WaitTimeVariantsGenerator waitGenerator = new WaitTimeVariantsGenerator();
			        String[] waits = waitGenerator.generateWaitTimeVariants(min, max, count);

			        if (waits != null) {
			            TEMVariant firstVariant = null;
			            switch(modifiedSetting.getMode()) {
			            	case WaitGeneratorSettingsItem.REPLACE :
			            	    parameter.clearVariants();
			            		for (int ii = 0; ii < waits.length; ii++) {
			            		    parameter.addVariant(new TEMVariant(parameter, waits[ii]));
			            		}
			            	    break;
			            	case WaitGeneratorSettingsItem.APPEND :
			            	    for (int ii = 0; ii < waits.length; ii++) {
			            	        parameter.addVariant(new TEMVariant(parameter, waits[ii]));
			            		}
			            	    break;
			            	case WaitGeneratorSettingsItem.PREPEND :
			            	    if (parameter.getVariants() != null) {
			            	        if (parameter.getVariants().size() > 1) {
			            	            firstVariant = (TEMVariant)parameter.getVariants().get(1);
			            	            for (int ii = 0; ii < waits.length; ii++) {
			            	                parameter.insertChild(
			            	                        new TEMVariant(parameter, waits[ii]),
			            	                        firstVariant);
			            	            }
			            	        } else {
			            	            for (int ii = 0; ii < waits.length; ii++) {
			            	                parameter.addVariant(new TEMVariant(parameter, waits[ii]));
			            	            }
			            	        }
			            	    }
			            	    break;
			            	default :
			            	    break;
			            }
			        } else {
			            // show error dialog
			            MessageDialog.openError(getShell(), TestEditorPlugin.getString("ERROR_GENERATING_WAIT_TIME_VARIANTS"), TestEditorPlugin.getString("ERROR_GENERATING_WAIT_TIME_VARIANTS"));
			        }
			        
					// update and finish
					section.getViewer().refresh(testSuiteElement);
					section.getViewer().setSelection(new StructuredSelection(testSuiteElement), true);
					section.markDirty();
			    }
			} else if (testSuiteElement instanceof TEMGroup) {
			    TEMGroup group = (TEMGroup)testSuiteElement;
		        
		        ArrayList parameters = group.getParameters();
		        
		        if (parameters != null && parameters.size() > 0) {
			        ArrayList settings = new ArrayList();
			        for (int i = 0; i < parameters.size(); i++) {
			            settings.add( new WaitGeneratorSettingsItem((TEMParameter)parameters.get(i)) );
			        }
			        
			        WaitGeneratorSettingsItem[] settingItems = new WaitGeneratorSettingsItem[settings.size()];
			        settingItems = (WaitGeneratorSettingsItem[])settings.toArray(settingItems);
			        
			        GroupWaitTimeGeneratorSettingsDialog dialog = new GroupWaitTimeGeneratorSettingsDialog(getShell(), settingItems);
				    int choice = dialog.open();
				    
				    if (choice == GroupWaitTimeGeneratorSettingsDialog.OK) {
				        WaitGeneratorSettingsItem[] modifiedSettingItems = dialog.getSettings();
				        WaitTimeVariantsGenerator waitGenerator = new WaitTimeVariantsGenerator();
				        
				        String[] waits = null;
				        TEMParameter nextParameter = null;
				        TEMVariant firstVariant = null;
				        for (int i = 0; i < modifiedSettingItems.length; i++) {
				            waits = 
				                waitGenerator.generateWaitTimeVariants(
				                        modifiedSettingItems[i].getLowerBound(), 
				                        modifiedSettingItems[i].getUpperBound(), 
				                        modifiedSettingItems[i].getVariantCount());
				            
					        if (waits != null) {
					            nextParameter = modifiedSettingItems[i].getParameter();
					            
					            switch(modifiedSettingItems[i].getMode()) {
					            	case WaitGeneratorSettingsItem.REPLACE :
					            	    nextParameter.clearVariants();
					            		for (int ii = 0; ii < waits.length; ii++) {
					            		    nextParameter.addVariant(new TEMVariant(nextParameter, waits[ii]));
					            		}
					            	    break;
					            	case WaitGeneratorSettingsItem.APPEND :
					            	    for (int ii = 0; ii < waits.length; ii++) {
					            		    nextParameter.addVariant(new TEMVariant(nextParameter, waits[ii]));
					            		}
					            	    break;
					            	case WaitGeneratorSettingsItem.PREPEND :
					            	    if (nextParameter.getVariants() != null) {
					            	        if (nextParameter.getVariants().size() > 1) {
					            	            firstVariant = (TEMVariant)nextParameter.getVariants().get(1);
					            	            for (int ii = 0; ii < waits.length; ii++) {
					            	                nextParameter.insertChild(
					            	                        new TEMVariant(nextParameter, waits[ii]),
					            	                        firstVariant);
					            	            }
					            	        } else {
					            	            for (int ii = 0; ii < waits.length; ii++) {
					            	                nextParameter.addVariant(new TEMVariant(nextParameter, waits[ii]));
					            	            }
					            	        }
					            	    }
					            	    break;
					            	default :
					            	    break;
					            }
					        } else {
					            // show error dialog
					            MessageDialog.openError(getShell(), TestEditorPlugin.getString("ERROR_GENERATING_WAIT_TIME_VARIANTS"), TestEditorPlugin.getString("ERROR_GENERATING_WAIT_TIME_VARIANTS"));
					        }
				        }
						// update and finish
						section.getViewer().refresh(testSuiteElement);
						section.getViewer().setSelection(new StructuredSelection(testSuiteElement), true);
						section.markDirty();
				    }
		        } else {
		            MessageDialog.openError(getShell(), TestEditorPlugin.getString("ERROR_GENERATING_WAIT_TIME_VARIANTS"), TestEditorPlugin.getString("ERROR_GENERATING_WAIT_TIME_VARIANTS"));
			    }
				
			}
		} catch (TEMInvalidTestException ex) {
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("ERROR_GENERATING_WAIT_TIME_VARIANTS"), TestEditorPlugin.getString("ERROR_GENERATING_WAIT_TIME_VARIANTS")+"\n\n" + ex.getMessage());
		} catch (NumberFormatException ex) {
		    MessageDialog.openError(getShell(), TestEditorPlugin.getString("ERROR_GENERATING_WAIT_TIME_VARIANTS"), TestEditorPlugin.getString("ERROR_GENERATING_WAIT_TIME_VARIANTS")+"\n\n" + ex.getMessage());
		} catch (IllegalArgumentException ex) {
		    MessageDialog.openError(getShell(), TestEditorPlugin.getString("ERROR_GENERATING_WAIT_TIME_VARIANTS"), TestEditorPlugin.getString("ERROR_GENERATING_WAIT_TIME_VARIANTS")+"\n\n" + ex.getMessage());
		} catch (Exception ex) {
		    ex.printStackTrace();
		}
		
		section.setWaitCursor(false);
	}
    
    
    class WaitTimeVariantsGenerator {
		
		public String[] generateWaitTimeVariants(long min, long max, int variantCount) {
		    String[] waits = null;
		    
		    if (variantCount > 0 && min >= 0 && max > min) {
			    waits = new String[variantCount];
			    
				long diff = max - min;
				double step = (double)diff/(double)(variantCount-1);
				
				double nextVal = (double)min;
				
				waits[0] = ""+min;
				
				for (int i = 1; i < variantCount; i++) {
					nextVal = nextVal+step;
					waits[i] = ""+Math.round(nextVal);
				}
		    }
			
			return waits;
		}
	}
    
    class ParameterWaitTimeGeneratorSettingsDialog extends Dialog {
	    private int DEFAULT_MIN_WAIT = 0;
	    private int DEFAULT_MAX_WAIT = 1000;
	    private int DEFAULT_VARIANT_COUNT = 1;
        
        public static final int REPLACE = 0;
    	public static final int APPEND = 1;
    	public static final int PREPEND = 2;
        
    	private String REPLACE_MODE_TEXT = TestEditorPlugin.getString("REPLACE_IMPORT_MODE");
    	private String APPEND_MODE_TEXT = TestEditorPlugin.getString("APPEND_IMPORT_MODE");
    	private String PREPEND_MODE_TEXT = TestEditorPlugin.getString("PREPEND_IMPORT_MODE");
    	
	    WaitGeneratorSettingsItem fSettings;
	    
		Text fRangeMinText, fRangeMaxText, fVariantCountText;
		Label fRangeMinTextLabel, fRangeMaxTextLabel, fVariantCountTextLabel, fModeComboLabel;
		Combo fModeCombo;
	    
		public ParameterWaitTimeGeneratorSettingsDialog(Shell dialogShell, WaitGeneratorSettingsItem settings) {
			super(dialogShell);
			setShellStyle(super.getShellStyle() | SWT.RESIZE);
			if (settings != null) {
			    fSettings = settings;
			} else {
			    throw new IllegalArgumentException();
			}
		}
		
		public Control createDialogArea(Composite parent) {	    
			getShell().setText(TestEditorPlugin.getString("ACTION_GENERATE_WAIT_TIME_VARIANTS"));
			
			Composite composite = new Composite(parent, SWT.NONE);
			composite.setLayout(new GridLayout());
			((GridLayout)composite.getLayout()).verticalSpacing = 5;
			((GridLayout)composite.getLayout()).horizontalSpacing = 5;
			composite.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_FILL | GridData.GRAB_HORIZONTAL));
			
			fRangeMinTextLabel = new Label(composite, SWT.NONE);
			fRangeMinTextLabel.setText(TestEditorPlugin.getString("WAIT_TIME_GENERATE_MIN_LABEL"));
			fRangeMinText = new Text(composite, SWT.BORDER);
			fRangeMinText.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_FILL | GridData.GRAB_HORIZONTAL));	
			fRangeMinText.setText(""+fSettings.getLowerBound());
			fRangeMinText.addVerifyListener(new VerifyListener() {
			    public void verifyText(VerifyEvent event) {
			        if (event.text.length() > 0) {
			            try	{
			                Integer.parseInt(event.text);
			            } catch (NumberFormatException e) {
			                event.doit = false;
			            }
			        }
			    }
			});
			
			fRangeMaxTextLabel = new Label(composite, SWT.NONE);
			fRangeMaxTextLabel.setText(TestEditorPlugin.getString("WAIT_TIME_GENERATE_MAX_LABEL"));
			fRangeMaxText = new Text(composite, SWT.BORDER);
			fRangeMaxText.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_FILL | GridData.GRAB_HORIZONTAL));	
			fRangeMaxText.setText(""+fSettings.getUpperBound());
			fRangeMaxText.addVerifyListener(new VerifyListener() {
			    public void verifyText(VerifyEvent event) {
			        if (event.text.length() > 0) {
			            try	{
			                Integer.parseInt(event.text);
			            } catch (NumberFormatException e) {
			                event.doit = false;
			            }
			        }
			    }
			});
			
			fVariantCountTextLabel = new Label(composite, SWT.NONE);
			fVariantCountTextLabel.setText(TestEditorPlugin.getString("WAIT_TIME_VARIANTS_NUMBER_LABEL"));
			fVariantCountText = new Text(composite, SWT.BORDER);
			fVariantCountText.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_FILL | GridData.GRAB_HORIZONTAL));	
			fVariantCountText.setText(""+fSettings.getVariantCount());
			fVariantCountText.addVerifyListener(new VerifyListener() {
			    public void verifyText(VerifyEvent event) {
			        if (event.text.length() > 0) {
			            try	{
			                Integer.parseInt(event.text);
			            } catch (NumberFormatException e) {
			                event.doit = false;
			            }
			        }
			    }
			});
			
			fModeComboLabel = new Label(composite, SWT.NONE);
			fModeComboLabel.setText(TestEditorPlugin.getString("MODE_WAIT_TIME_GENERATE_TABLE_COLUMN"));
			fModeCombo = new Combo(composite, SWT.DROP_DOWN | SWT.BORDER | SWT.READ_ONLY);
			fModeCombo.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_FILL | GridData.GRAB_HORIZONTAL));	
			fModeCombo.add(REPLACE_MODE_TEXT);
			fModeCombo.add(APPEND_MODE_TEXT);
			fModeCombo.add(PREPEND_MODE_TEXT);
			fModeCombo.addSelectionListener(new SelectionListener() {
			    public void widgetSelected(SelectionEvent e) {
			        fSettings.setMode( ((Combo)e.getSource()).getSelectionIndex() );
				}
                public void widgetDefaultSelected(SelectionEvent e) {
                    widgetSelected(e);
                }
			});
			fModeCombo.select( fSettings.getMode() );
			
			
			return composite;
		}
		
		public void okPressed() {
		    try {
			    fSettings.setLowerBound(
			            Integer.parseInt( fRangeMinText.getText() ) );
			    fSettings.setUpperBound(
			            Integer.parseInt( fRangeMaxText.getText() ) );
			    fSettings.setVariantCount(
					    Integer.parseInt( fVariantCountText.getText() ) );
		    } catch(NumberFormatException ex) {
		        ex.printStackTrace();
		    }
		    super.okPressed();
		}
		
        
        /**
         * @return Returns the fSettings.
         */
        public WaitGeneratorSettingsItem getSettings() {
            return fSettings;
        }
	}
    
    
    
    class GroupWaitTimeGeneratorSettingsDialog extends Dialog {
	    private String DEFAULT_MIN_WAIT = "1000";
	    private String DEFAULT_MAX_WAIT = "5000";
	    private String DEFAULT_VARIANT_COUNT = "1";
	    
	    private WaitGeneratorSettingsItem[] fSettings;
	    
	    boolean fReplaceExistingVariants = true;
	    
	    String	fRangeMin = DEFAULT_MIN_WAIT, 
	    		fRangeMax = DEFAULT_MAX_WAIT, 
	    		fVariantCount = DEFAULT_VARIANT_COUNT;
	    
		Button fReplaceExistingVariantsButton;
		Text fRangeMinText, fRangeMaxText, fVariantCountText;
		Label fRangeMinTextLabel, fRangeMaxTextLabel, fVariantCountTextLabel;
		
	    
		public GroupWaitTimeGeneratorSettingsDialog(Shell dialogShell, WaitGeneratorSettingsItem[] settings) {
			super(dialogShell);
			setShellStyle(super.getShellStyle() | SWT.RESIZE);
			fSettings = settings; 
		}
		
		public Control createDialogArea(Composite parent) {	    
			getShell().setText(TestEditorPlugin.getString("ACTION_GENERATE_WAIT_TIME_VARIANTS"));
			
			Composite tableComposite = new Composite(parent, SWT.BORDER);
			tableComposite.setBackground(parent.getBackground());
			tableComposite.setLayout(new GridLayout());
			tableComposite.setLayoutData(new GridData(GridData.FILL_BOTH | GridData.GRAB_HORIZONTAL | GridData.GRAB_VERTICAL));
			
			WaitGeneratorSettingsTable table = new WaitGeneratorSettingsTable(tableComposite, fSettings);
			GridData gridData = new GridData(GridData.FILL_BOTH  | GridData.GRAB_HORIZONTAL);
			gridData.heightHint = 400;
			gridData.widthHint = 600;
			table.setLayoutData(gridData);
			
			return tableComposite;
		}
		        
        public WaitGeneratorSettingsItem[] getSettings() {
            return fSettings;
        }
	}
    
    
    class WaitGeneratorSettingsTable extends LegacyTableAdapter {
        public final String[] fModeDescriptions;
        
        private static final int COLUMN_COUNT = 6;
    	
        private WaitGeneratorSettingsItem[] fSettingsItems = null;
        
    	public WaitGeneratorSettingsTable(Composite parent, WaitGeneratorSettingsItem[] settings) { 
    		super(parent);
    		TestEditorPlugin.DBG.info("Wait time generator settings table constructor");		
    		
    		fSettingsItems = settings;
    		
    		fModeDescriptions = new String[3];
    		fModeDescriptions[0] = TestEditorPlugin.getString("REPLACE_IMPORT_MODE");
    		fModeDescriptions[1] = TestEditorPlugin.getString("APPEND_IMPORT_MODE");
    		fModeDescriptions[2] = TestEditorPlugin.getString("PREPEND_IMPORT_MODE");
    		
    		String[] colNames = new String[ COLUMN_COUNT ];    		
    		colNames[0] = TestEditorPlugin.getString("GROUP_WAIT_TIME_GENERATE_TABLE_COLUMN");
    		colNames[1] = TestEditorPlugin.getString("PARAMETER_WAIT_TIME_GENERATE_TABLE_COLUMN");
    		colNames[2] = TestEditorPlugin.getString("LOWER_BOUND_WAIT_TIME_GENERATE_TABLE_COLUMN");
    		colNames[3] = TestEditorPlugin.getString("UPPER_BOUND_WAIT_TIME_GENERATE_TABLE_COLUMN");
    		colNames[4] = TestEditorPlugin.getString("VARIANT_COUNT_WAIT_TIME_GENERATE_TABLE_COLUMN");
    		colNames[5] = TestEditorPlugin.getString("MODE_WAIT_TIME_GENERATE_TABLE_COLUMN");
    		
    		int[] colTypes = new int[ COLUMN_COUNT ];
    		colTypes[0] = LegacyTableAdapter.LABEL;
    		colTypes[1] = LegacyTableAdapter.LABEL;
    		colTypes[2] = LegacyTableAdapter.INTEGER;
    		colTypes[3] = LegacyTableAdapter.INTEGER;
    		colTypes[4] = LegacyTableAdapter.INTEGER;
    		colTypes[5] = LegacyTableAdapter.CHOICE;
    		
    		setColumnNames(colNames);			
    		setColumnTypes(colTypes);

    		for (int i=0; i<colNames.length; i++) {
    			columnExpands[i] = (i != 0);
    			autoSizeOnContents[i] = true;
    		}
    		
    		configure();
    		
    		enablePopupMenu();
    	}
    	
    	public void fillContributionManager(IContributionManager manager)
    	{
    		manager.add(new ExportToCSVAction(this));
    	}

    	public Object[] getElements(Object inputObject)
    	{
    		return fSettingsItems;
    	}
    	
    	public String getColumnText(Object element, int columnIndex) {
    		String result = "";
    		
    		WaitGeneratorSettingsItem item = (WaitGeneratorSettingsItem)element;
    		
    		switch(columnIndex) {
    			case 0 : 
    				result = item.getGroupName();
    				break;
    			case 1 :
    				result = item.getParameterName();
    				break;
    			case 2 :
    				result = ""+item.getLowerBound();
    				break;
    			case 3 :
    				result = ""+item.getUpperBound();
    				break;
    			case 4 :
    				result = ""+item.getVariantCount();
    				break;
    			case 5 :
    				result = item.getModeText();
    				break;	
    			default :
    				result = "?";
    				break;
    		}
    		
    		return result;
    	}

    	
    	public Image getColumnImage(Object element, int columnIndex) {
			switch (columnIndex) {
				case 0:
					return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_GROUP);
				case 1:
					return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_PARAMETER);
				default:
					return null;
			}
		}
    	/*
    	public Object getValue(Object element, String property) {
    		int columnIndex = getColumn(property);

    		Object result = null;
    		WaitGeneratorSettingsItem settingsItem = (WaitGeneratorSettingsItem)element;

    		switch (columnIndex) {
    			case 0 : 
    				result = ""+getRowIndex(element);
    				break;
    			case 1 : 
    				result = new Boolean(configItem.getEnabled());
    				break;
    			case 2 : 
    				result = configItem.getParameter();				
    				break;
    			default :
    				result = "?";
    		}
    		return result;	
    	}
    	*/
    	public boolean canModify(Object element, String property) {
    		int colIndex = getColumn(property);
    		
    		return (colIndex > 1) ? true : false;
    	}

    	public void modify(Object element, String property, Object value) {	
    		int columnIndex	= getColumn(property);
    	
    		TableItem tableItem = (TableItem)element;
    		WaitGeneratorSettingsItem settingsItem = (WaitGeneratorSettingsItem)tableItem.getData();
    		String valueString;

    		switch (columnIndex) {
    			case 0 :
    			case 1 :
    				break;
    			case 2 : 
    			    settingsItem.setLowerBound(Integer.parseInt((String)value));
    				break;
    			case 3 : 
    			    settingsItem.setUpperBound(Integer.parseInt((String)value));
    				break;
    			case 4 : 
    			    settingsItem.setVariantCount(Integer.parseInt((String)value));
    				break;
    			case 5 : 
    			    settingsItem.setMode(((Integer)value).intValue());
    				break;
    			default :
    				break;
    			}
    			
    		viewer.refresh();
    	}
    	
    	public String [] getComboChoices(Object element, int columnIndex) {
 			switch (columnIndex) {
 				case 5:
 					return fModeDescriptions; 
 				default:
 					return super.getComboChoices(element, columnIndex);
 			}
 		}
    }
    
    class WaitGeneratorSettingsItem {
        private TEMParameter fParameter;
        
        private int DEFAULT_MIN_WAIT = 0;
	    private int DEFAULT_MAX_WAIT = 1000;
	    private int DEFAULT_VARIANT_COUNT = 1;
        
        public static final int REPLACE = 0;
    	public static final int APPEND = 1;
    	public static final int PREPEND = 2;
        
    	private String REPLACE_MODE_TEXT = TestEditorPlugin.getString("REPLACE_IMPORT_MODE");
    	private String APPEND_MODE_TEXT = TestEditorPlugin.getString("APPEND_IMPORT_MODE");
    	private String PREPEND_MODE_TEXT = TestEditorPlugin.getString("PREPEND_IMPORT_MODE");
    	
        private String fGroupName;
        private String fParameterName;
        private int fLowerBound = DEFAULT_MIN_WAIT;
        private int fUpperBound = DEFAULT_MAX_WAIT;
        private int fVariantCount = DEFAULT_VARIANT_COUNT;
        private int fMode = REPLACE;
        
        public WaitGeneratorSettingsItem(TEMParameter parameter) {
            fParameter = parameter;
            
            if (parameter != null) {
                // group name
                if (parameter.getGroup() != null) {
                    fGroupName = parameter.getGroup().getName();
                } else {
                    fGroupName = "<none>";
                }
                // parameter name
                fParameterName = parameter.getName();
                
                // lower bound / upper bound / variant count
                ArrayList vars = parameter.getVariants();
                if (vars != null && vars.size() > 2) {
                    fVariantCount = vars.size()-1;
                    fLowerBound = Integer.MAX_VALUE;
                    fUpperBound = 0;
                    int nextVar;
                    for (int i = 1; i < vars.size(); i++) {
                        try {
                            nextVar = Integer.parseInt(((TEMVariant)vars.get(i)).getValue());
                            if (nextVar >= 0 && nextVar < fLowerBound) {
                                fLowerBound = nextVar;
                            }
                            if (nextVar > fUpperBound) {
                                fUpperBound = nextVar;
                            }
                        } catch(NumberFormatException ex) {
                            // continue
                        }
                    }
                } else {
                    if (vars != null && vars.size() > 0) {
                        try {
                            int sampled = Integer.parseInt(((TEMSampled)vars.get(0)).getValue());
                            fUpperBound = 2 * sampled;
                        } catch(NumberFormatException ex) {
                            fUpperBound = DEFAULT_MAX_WAIT;
                        }
                    }
                    fLowerBound = DEFAULT_MIN_WAIT;
                    fVariantCount = DEFAULT_VARIANT_COUNT;
                }
                // fMode
                if (vars == null && vars.size() < 2) {
                    fMode = APPEND;
                } else {
                    fMode = REPLACE;
                }
            }
        }
        
        /**
         * @return Returns the fGroupName.
         */
        public String getGroupName() {
            return fGroupName;
        }
        /**
         * @return Returns the fLowerBound.
         */
        public int getLowerBound() {
            return fLowerBound;
        }
        /**
         * @return Returns the fMode textual description.
         */
        public String getModeText() {
            switch(fMode) {
            	case REPLACE :
            	    return REPLACE_MODE_TEXT;
            	case APPEND :
            	    return APPEND_MODE_TEXT;
            	case PREPEND :
            	    return PREPEND_MODE_TEXT;
            	default :
            	    return "?";
            }
        }
        /**
         * @return Returns the fParameterName.
         */
        public String getParameterName() {
            return fParameterName;
        }
        /**
         * @return Returns the fUpperBound.
         */
        public int getUpperBound() {
            return fUpperBound;
        }
        /**
         * @return Returns the fVariantCount.
         */
        public int getVariantCount() {
            return fVariantCount;
        }
        /**
         * @param lowerBound The fLowerBound to set.
         */
        public void setLowerBound(int lowerBound) {
            fLowerBound = lowerBound;
        }
        /**
         * @param mode The fMode to set.
         */
        public void setMode(int mode) {
            fMode = mode;
        }
        /**
         * @param upperBound The fUpperBound to set.
         */
        public void setUpperBound(int upperBound) {
            fUpperBound = upperBound;
        }
        /**
         * @param variantCount The fVariantCount to set.
         */
        public void setVariantCount(int variantCount) {
            fVariantCount = variantCount;
        }
        /**
         * @return Returns the fMode.
         */
        public int getMode() {
            return fMode;
        }
        /**
         * @return Returns the fParameter.
         */
        public TEMParameter getParameter() {
            return fParameter;
        }
    }
}
