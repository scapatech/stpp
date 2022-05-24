package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions;

import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.FileDialog;

import com.scapatech.controller.testeditmodel.TEMUseageException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMVariant;
import com.scapatech.controller.testruntimemodel.XMLHolder;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;
import com.scapatech.utils.Utilities;

public class ExportVariantsAction extends TestSuiteElementAction
{
	public ExportVariantsAction(TEMTestComponentElement usecaseElement, ScapaTreeSection section)
	{
		super(usecaseElement, TestEditorPlugin.getString("EXPORT_VARIANTS_GENERAlISATION_ACTION_NAME"), TestEditorPlugin.getString("EXPORT_VARIANTS_GENERAlISATION_ACTION_NAME"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_EXPORT_VARIANT), section);
	}
		
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Exporting Variants");

		TEMGroup group = null;
		ArrayList parameters = null;
		
		if (testSuiteElement instanceof TEMGroup)
		{
			group = (TEMGroup)testSuiteElement;
			parameters = group.getParameters();
		}
		else if (testSuiteElement instanceof TEMParameter)
		{
			group = ((TEMParameter)testSuiteElement).getGroup();
			(parameters = new ArrayList()).add((TEMParameter)testSuiteElement);
		}

		if (group != null && parameters != null)
		{
			String title = "Export " + (testSuiteElement instanceof TEMGroup ? "Group" : "Parameter") + " to Scapa Generalisation File";
			String separator = "\t"; //exportDialog.getSeparator();
			
			FileDialog fileDialog = new FileDialog(getShell(), SWT.SAVE);
			fileDialog.setText(title);
			fileDialog.setFilterExtensions(new String [] {"*.txt"});

			String file = fileDialog.open();
			
			if (file != null && (!(new File(file).exists()) || MessageDialog.openConfirm(getShell(), title, "File: '" + file + "'\nalready exists.\n\nPress OK to overwrite.")))
			{
				FileWriter writer = null;
			
				try
				{
					TEMParameter temparam = null;
					
					writer = new FileWriter(file);
					
					// NB - Make sure that all line-ends are CRLF

					// First write the header values (describing the group)
					
					writer.write("group\t" + group.getName() + "\r\n");
					writer.write("picker\t" + TEMGroup.pickerNames[group.getPicker()] + "\r\n");
					writer.write("wraps\t" + (group.getPickerWraps() ? "yes" : "no") + "\r\n");
					
					// Check if any Parameters are encrypted
					
					for (int i=0; i<parameters.size(); i++)
						if ((temparam = (TEMParameter)parameters.get(i)).getType().equals(XMLHolder.SCAPA_ENC_TYPE))
						{
							String encryptor = group.getUsecase().getEncryptor();
							
							if (Utilities.isBlank(encryptor))
							{
								throw new TEMUseageException("One or more Parameters are of type: " + XMLHolder.SCAPA_ENC_TYPE + ", but the parent Component has no Encryption-Key specified");
							}
							else
							{
								writer.write("encryptionKey\t" + encryptor + "\r\n");
								break;
							}
						}
					
					separator = ",";
					
					// Then write the Parameter names (marking the encrypted ones)
					
					for (int i=0; i<parameters.size(); i++)
						if ((temparam = (TEMParameter)parameters.get(i)).getType().equals(XMLHolder.SCAPA_ENC_TYPE))
							writer.write((i==0?"":separator) + enquote(XMLHolder.SCAPA_ENC_TYPE + "[" + temparam.getName() + "]"));
						else
							writer.write((i==0?"":separator) + enquote(temparam.getName()));
								
					// Finally write the Variant values
					
					int variantIndex = 1;
					ArrayList variants;
					boolean done = false;
					StringBuffer line;
					
					while (!done)
					{
						done = true;
						
						line = new StringBuffer();
						
						for (int i=0; i<parameters.size(); i++)
						{
							if (i>0)
								line.append(separator);
							
							variants = ((TEMParameter)parameters.get(i)).getVariants();
							
							if (variantIndex < variants.size())
							{
								if (variants.get(variantIndex) instanceof TEMVariant)
								{
									line.append(enquote(((TEMVariant)variants.get(variantIndex)).getValue()));
									done = false;
								}
							}
						}

						if (!done)
						{
							writer.write("\r\n");
							writer.write(line.toString());
						}
						
						variantIndex++;
					}
					
					MessageDialog.openInformation(getShell(), title, "Successfully exported " + (testSuiteElement instanceof TEMGroup ? "Group" : "Parameter") + " data to file:\n'" + file + "'"); 
				}
				catch (Exception e)
				{
					MessageDialog.openError(getShell(), "Export to Scapa ThinClient Generalisation file failed", e.getMessage());
				}
				
				try{if (writer != null) writer.close();}catch (Exception ignore){}
			}
		}
	}
	
	String enquote(String str)
	{
		char c;
		
		for (int i=0; i<str.length(); i++)
		{
			c = str.charAt(i);
			
			if (c == ' ' || c == ',' || c == ';' || c == '|' || c == '\t' || c == '\n' || c == '\r')
				return "\"" + str + "\"";
		}
		
		return str;
	}
}
