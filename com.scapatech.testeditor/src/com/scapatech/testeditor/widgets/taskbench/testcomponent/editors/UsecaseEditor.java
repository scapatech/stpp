package com.scapatech.testeditor.widgets.taskbench.testcomponent.editors;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;

import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.ModifyEvent;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Text;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.search.TEMSearchProperty;
import com.scapatech.controller.testeditmodel.testcomponent.TEMFileBasedTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameterChild;
import com.scapatech.controller.testruntimemodel.XMLHolder;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.models.dirtiable.IEditorFrame;
import com.scapatech.testeditor.models.testcomponent.ResourceBasedTestComponent;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.GrabbingTitlePanel;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.TitlePanel;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.ConnectorLabels;
import com.scapatech.ui.widgets.dialogs.PwdDialog;
import com.scapatech.ui.widgets.dialogs.YesNoCancel;
import com.scapatech.utils.Utilities;

public class UsecaseEditor extends ElementEditor 
{
	Text nameText;
	Text connectorText;
	Text descriptionText;
	Text fileText;
	Text encryptorText;
	Button encryptorButton;

	UsecaseEditorModifyListener modifyListener;
	UsecaseEditorSelectionListener selectionListener;
	
    public UsecaseEditor(Composite parent, TEMTestComponent usecase, ScapaTreeSection section) throws TEMInvalidTestException
    {
        super(parent, usecase, section);
        
		TestEditorPlugin.DBG.info("Usecase Editor constructor - assigning widgets");
			
		modifyListener = new UsecaseEditorModifyListener();
		selectionListener = new UsecaseEditorSelectionListener();

		if (usecase.isReadOnly())
			nameText = new Text(new TitlePanel(northPanel, TestEditorPlugin.getString("GENERIC_NAME_TEXT")), SWT.FULL_SELECTION | SINGLE_MULTI | SWT.BORDER | SWT.READ_ONLY);
		else
			nameText = new Text(new TitlePanel(northPanel, TestEditorPlugin.getString("GENERIC_NAME_TEXT")), SWT.FULL_SELECTION | SINGLE_MULTI | SWT.BORDER);
		
		nameText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		nameText.setText(((TEMTestComponent)element).getName());
		if (!usecase.isReadOnly())
			nameText.addModifyListener(modifyListener);

		if (element instanceof ResourceBasedTestComponent || element instanceof TEMFileBasedTestComponent)
		{
			fileText = new Text(new TitlePanel(northPanel, TestEditorPlugin.getString("USE_CASE_EDITOR_TASK_FILE_TEXT")), SWT.FULL_SELECTION | SWT.SINGLE | SWT.BORDER | SWT.READ_ONLY);
			fileText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			
			try
			{
				fileText.setText(((ResourceBasedTestComponent)element).getFilePath().toString());
			}
			catch (Throwable t)
			{
				try
				{
					fileText.setText(((TEMFileBasedTestComponent)element).getFile().getPath());
				}
				catch (Throwable tt){}
			}
		}

		connectorText = new Text(new TitlePanel(northPanel, TestEditorPlugin.getString("USE_CASE_EDITOR_CONNECTOR_TEXT")), SWT.FULL_SELECTION | SWT.SINGLE | SWT.BORDER | SWT.READ_ONLY);
		connectorText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		connectorText.setText(ConnectorLabels.getConnectorDescription((TEMTestComponent)element));
		
		String encryptor = ((TEMTestComponent)element).getEncryptor();
		Composite encryptorComposite = new Composite(new TitlePanel(northPanel, TestEditorPlugin.getString("ENCRYPTION_KEY")), SWT.NONE);
		encryptorComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		encryptorComposite.setLayout(new GridLayout(2, false));
		((GridLayout)encryptorComposite.getLayout()).marginWidth = 0;
		((GridLayout)encryptorComposite.getLayout()).marginHeight = 0;
		encryptorText = new Text(encryptorComposite, SWT.FULL_SELECTION | SWT.SINGLE | SWT.BORDER | SWT.READ_ONLY);
		encryptorText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		encryptorText.setText(encryptor);
		
		if (!usecase.isReadOnly())
		{
			encryptorButton = new Button(encryptorComposite, SWT.PUSH);
			encryptorButton.setText("...");
			encryptorButton.addSelectionListener(selectionListener);
		}

		Composite composite = new Composite(centerPanel, SWT.NONE);
		composite.setLayout(new GridLayout());
		composite.setBackground(getBackground());
		
		GrabbingTitlePanel descriptionPanel = new GrabbingTitlePanel(composite, TestEditorPlugin.getString("GENERIC_DESCRIPTION"));
		descriptionPanel.setLayoutData(new GridData(GridData.FILL_BOTH));
		 
		if (usecase.isReadOnly())
			descriptionText = new Text(descriptionPanel, SWT.FULL_SELECTION | SWT.MULTI | SWT.WRAP | SWT.BORDER | SWT.READ_ONLY);
		else
			descriptionText = new Text(descriptionPanel, SWT.FULL_SELECTION | SWT.MULTI | SWT.WRAP | SWT.BORDER);

		
		descriptionText.setLayoutData(new GridData(GridData.FILL_BOTH));		
		descriptionText.setText(((TEMTestComponent)element).getDescription());

		if (!usecase.isReadOnly())
			descriptionText.addModifyListener(modifyListener);	
				
		setMinHeight(200);
		
		setContent(content);
    }
  
    public void cntrlrSet()
    {
    	// Now that the parent ScapaTreeSection has had its ScapaJapiController property
    	// set, we can maybe get the description of the Task's encryption key from the
    	// Controller's security database
    	
    	String key = ((TEMTestComponent)element).getEncryptor();
    	String txt = "";
		
    	if (!Utilities.isBlank(key))
		{
			txt = key;
			
			ScapaJapiController cntrlr = section.getController();
			
			if (cntrlr != null)
				try
				{
					if (cntrlr.getSecurityStatus() == 2)
					{
						String desc = cntrlr.getKeyDescription(key);
						
						if (!Utilities.isBlank(desc))
							txt = key + " (" + desc + ")";
					}
				}
				catch (ScapaJapiException ignore){}
		}
    	
		encryptorText.setText(txt);
    }
    
	/* 
	 *  Facility to update macro sequence and configuration details if a testsuite is renamed
	 */
	public void updateMacros(String oldName, String newName) throws TEMInvalidTestException
	{
		section.renameMacros(oldName,newName);		
	}
	
	class UsecaseEditorModifyListener implements ModifyListener
	{
		public void modifyText(ModifyEvent event)
		{
			TestEditorPlugin.DBG.info("Usecase Editor - key release detected");
			
			Object source = event.getSource();

			if (source == nameText)
			{
				String newName = nameText.getText();
				
				if (!((TEMTestComponent)element).getName().equals(newName))
				{
					try
					{
						// Check if the macros can be correctly renamed, and update them
						String oldName = ((TEMTestComponent)element).getName();
												
						((TEMTestComponent)element).setName(nameText.getText());
						
						updateMacros(oldName,newName);							
						
						titleLabel.setText(TestEditorPlugin.getString("TESTCOMPONENT_EDITOR_LABEL",newName));							
						titleLabel.pack();
						titleLabel.redraw();
					
						updateTree(element);
						markDirty();
					}
					catch (TEMInvalidTestException e)
					{
						MessageDialog.openError(getShell(), TestEditorPlugin.getString("USE_CASE_EDITOR_OPENERROR_CANNOT_RENAME"), e.getMessage());
					}
				}
			}
			else if (source == descriptionText)
			{
				((TEMTestComponent)element).setDescription(descriptionText.getText());
				markDirty();
			}
		}
	}
	
	class UsecaseEditorSelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			Object src = e.getSource();
			
			if (src == encryptorButton)
			{
				ScapaJapiController cntrlr = section.getController();
				
				if (cntrlr != null)
				{
					try
					{
						int secSts;
						boolean controllerUnlocked = false;
						
						while (!(controllerUnlocked = (secSts = cntrlr.getSecurityStatus()) == 2))
						{
							String info = "Unlock Controller - " + cntrlr.getHost() + ":" + cntrlr.getPort() + (secSts == 0 ? "\n\nPlease create a secure password to initialise and protect\nthe Controller's cryptographic functionality." : "");
							
							PwdDialog pwdDialog = new PwdDialog(getShell(), "Unlock Controller", info, "Controller Password", secSts == 0);
							pwdDialog.open();
							
							if (pwdDialog.getReturnCode() == InputDialog.OK)
							{
								try
								{
									cntrlr.unlock(pwdDialog.getPwd());
									
									try{((IEditorFrame)section).updateFrame(null, null);}catch(Exception ignore){}
								}
								catch (ScapaJapiException ex)
								{
									MessageDialog.openError(getShell(), "Controller Unlock Failed", ex.getMessage());
								}
							}
							else
								break;
						}

						if (controllerUnlocked)
						{
							String oldKey = ((TEMTestComponent)element).getEncryptor();
							
							EncryptorsDialog dialog = new EncryptorsDialog(getShell(), cntrlr, oldKey, true);
							
							dialog.open();
							
							if (dialog.getReturnCode() == EncryptorsDialog.OK)
							{
								String newKey = dialog.getSelectedKey();
								
								if (!newKey.equalsIgnoreCase(oldKey))
								{
									boolean cancelled = false;
									
									if (!Utilities.isBlank(oldKey))
									{
										ArrayList params = ((TEMTestComponent)element).getDeclare().getAllParameters(XMLHolder.SCAPA_ENC_TYPE);
										TEMParameter param;
										ArrayList variants;
										TEMParameterChild variant;
										int varsCount = 0;
										boolean encVariantsExist = false;
										boolean modVariants = true;
										
										Hashtable<TEMParameter, String[]> valuesCache = new Hashtable<TEMParameter, String[]>();
	
										// 1. See if any variants need to be re-encrypted...
										
										for (int i=0; i<params.size() && !encVariantsExist; i++)
											if ((param = (TEMParameter)params.get(i)).getType().equals(XMLHolder.SCAPA_ENC_TYPE))
												if ((varsCount = (variants = param.getVariants()).size()) > 0)
													for (int j=0; j<varsCount && !encVariantsExist; j++)
														encVariantsExist = !Utilities.isBlank(((TEMParameterChild)variants.get(j)).getValue());
												
										if (encVariantsExist)
										{
											// 2. Handle the existing, encrypted variant values, by first asking the user what they want to do...
											
											String dialogTitle = "Component - " + (Utilities.isBlank(newKey) ? "Remove":"Change") + " Encryption Key";
											
											StringBuffer question = new StringBuffer();
											
											if (Utilities.isBlank(newKey))
												question.append("Decrypt Variants?\n\nPress Yes to automatically decrypt all '" + XMLHolder.SCAPA_ENC_TYPE + "' Variants, and set their Parameter types to 'string'.\n\nPress No to remove the Component's Encryption Key, but leave it's existing Variants and Parameters unmodified.");
											else
												question.append("Re-encrypt Variants?\n\nPress Yes to automatically re-encrypt all '" + XMLHolder.SCAPA_ENC_TYPE + "' Variants with the new key.\n\nPress No to change the Component's Encryption Key, but leave it's existing Variants unmodified.");
											
											switch (YesNoCancel.open(getShell(), dialogTitle, question.toString()))
											{
												case 0:	// Yes
													modVariants = true;
													break;
												case 1:	// No
													modVariants = false;
													break;
												case 2:	// Cancel
												default:
													cancelled = true;
													break;
											}
											
											if (modVariants)
											{
												// 3. User has chosen to process all existing encrypted Variant values.
												
												int totalCount = 0;
												int failCount = 0;
												String [] vals;
	
												// 3a. First decrypt all existing Variant values using the old key and store the results in a temporary cache
												
												for (int i=0; i<params.size(); i++)
												{
													if ((param = (TEMParameter)params.get(i)).getType().equals(XMLHolder.SCAPA_ENC_TYPE))
													{
														variants = param.getVariants();
														varsCount = variants.size();
														
														if (varsCount > 0)
														{
															vals = new String[varsCount];
															
															totalCount += varsCount;
															
															for (int j=0; j<varsCount; j++)
																try
																{
																	vals[j] = cntrlr.decrypt(oldKey, ((TEMParameterChild)variants.get(j)).getValue());
																}
																catch (ScapaJapiException ex)
																{
																	vals[j] = "";
																	failCount++;
																}
															
															valuesCache.put(param, vals);
														}
													}
												}
												
												if (failCount > 0)
												{
													if (failCount == totalCount)
														cancelled = !MessageDialog.openConfirm(getShell(), dialogTitle, "Decryption Failed!\n\nNone of the Component's " + totalCount + " encrypted Variant values could not be decrypted using the old key. These Variant values will be set to the empty-string.\n\nPress OK to proceed");
													else
														cancelled = !MessageDialog.openConfirm(getShell(), dialogTitle, "Decryption Failed!\n\n" + failCount + " of the Component's " + totalCount + " encrypted Variant values could not be decrypted using the old key. These Variant values will be set to the empty-string.\n\nPress OK to proceed");
												}
												
												if (!cancelled)
												{
													if (!Utilities.isBlank(newKey))
													{
														// 3b. Encrypt all the plain-text values in the cache using the new key (abandoning if any fail).
														
														Enumeration<TEMParameter> enumParams = valuesCache.keys();
														
														while(enumParams.hasMoreElements() && !cancelled)
														{
															vals = valuesCache.get(param = enumParams.nextElement());
															
															for (int i=0; i<vals.length && !cancelled; i++)
																try
																{
																	vals[i] = cntrlr.encrypt(newKey, vals[i]);
																}
																catch (ScapaJapiException ex)
																{
																	MessageDialog.openError(getShell(), dialogTitle, "Encryption Failed!\n\n" + ex.getMessage() + "\n\nEncryption-Key change abandoned! Component has not been modified.");
																	cancelled = true;
																}
														}
													}
													
													if (!cancelled)
													{
														// 3c. Overwrite all the Variant values with the corresponding values from the cache.
														
														for (int i=0; i<params.size(); i++)
															if ((param = (TEMParameter)params.get(i)).getType().equals(XMLHolder.SCAPA_ENC_TYPE))
															{
																if ((vals = valuesCache.get(param)) != null)
																{
																	variants = param.getVariants();
																	varsCount = variants.size();
																	
																	for (int j=0; j<varsCount && j<vals.length; j++)
																		((TEMParameterChild)variants.get(j)).setValue(vals[j]);
																}
																
																if (Utilities.isBlank(newKey))
																	param.setType("string");
															}
													}
												}
											}
										}
									}
									

									if (!cancelled)
									{
										((TEMTestComponent)element).setEncryptor(newKey);
										encryptorText.setText(newKey);
										cntrlrSet();
										refreshTree(element);
										markDirty();
									}
								}
							}
						}
					}
					catch (Exception ex)
					{
						MessageDialog.openError(getShell(), "Encryption Key Selection Failed", ex.getMessage());
					}
				}
			}
		}
	}
	
	public void showSearchResult(TEMSearchProperty searchProperty)
	{
		Text text = null;
		
		if (searchProperty.propertyName.equals("name"))
		{
			text = nameText;
		}
		else if (searchProperty.propertyName.equals("description"))
		{
			text = descriptionText;
		}

		if (text != null)
		{
			showSearchResult(searchProperty, text);
		}
	}
}

