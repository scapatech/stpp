package com.scapatech.sdom.utils.dtd;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.ArrayList;

import com.scapatech.sdom.Element;
import com.scapatech.sdom.app.AppElementNames;
import com.scapatech.sdom.app.AppValidationTemplate;
import com.scapatech.sdom.task.ComplexFieldElement;
import com.scapatech.sdom.task.TaskElementNames;
import com.scapatech.sdom.task.TaskValidationTemplate;
import com.scapatech.sdom.utils.version.UnsupportedVersionException;
import com.scapatech.sdom.utils.version.tasklang.VersionTable;
import com.scapatech.sdom.validate.ElementValidationTemplate;
import com.scapatech.sdom.validate.ValidatorException;

/**
 * @author stefan
 *
 * To change this generated comment edit the template variable "typecomment":
 * Window>Preferences>Java>Templates.
 * To enable and disable the creation of type comments go to
 * Window>Preferences>Java>Code Generation.
 */
public class DTDGenerator {
	
	private String getDTD(ElementValidationTemplate[] templates, String headerComment) throws DTDGeneratorException { 
		StringBuffer dtd = new StringBuffer();
		Class[] allowedChildren;
		byte[] childPolicy;
		
		String[] validAttrs;
		String[] defAttrVals;
		String[][] enumAttrVals;
		boolean[] attrPolicy;
		
		boolean anyAllowed = false;
		
		ArrayList exclusives = new ArrayList();
		ArrayList anywheres = new ArrayList();
		
		// if there are no templates we have to stop right here
		if (templates != null) {
			dtd.append(headerComment);
			
			// add the entity definitions first
			dtd.append(getEntityStrings());
			
			ElementValidationTemplate t = null;
			
			Class aC;
			byte cP;
			String nextValidAttr;
			
			// handle each template separately
			for (int i = 0; i < templates.length; i++) {
				anyAllowed = false;
				t = templates[i];
				if (t != null) {
					// >>>>>>>>>>>>>>>>>>>>> first the element definition
					dtd.append("<!ELEMENT ");
					dtd.append(t.getElementName());
					dtd.append("\t");
					
					allowedChildren = t.getValidChildElements();
					childPolicy = t.getChildCardinality();
					
					if (allowedChildren == null) {
						// if there are no allowedChildren at all then this element is either 
						// EMPTY or allows PCDATA
						anyAllowed = false;	
					} else {
						// if any of the allowed children is a complex field element class
						// instance, we must allow ANY in the DTD (ComplexFieldElement represents
						// serialised fields of complex type instances) 
						for (int ii = 0; ii < allowedChildren.length; ii++) {
							if (allowedChildren[ii] == ComplexFieldElement.class) {
								anyAllowed = true;
								break;	
							}	
						}	
					}
					
					if (anyAllowed) {
						// if any allowed put in ANY and we are done
						dtd.append("ANY ");
					} else if (   ((allowedChildren == null) || (allowedChildren.length == 0))
								&& (!t.getMixedContentPolicy().booleanValue())  ) {
						// if there are no allowed children and PCDATA isn't allowed either
						// this element must be EMPTY
						dtd.append("EMPTY ");
					} else {
						// this element will allow either elements, PCDATA or both
						dtd.append("(");
						
						// verify whether PCDATA is allowed (the mixed content policy must be
						// true in this case
						if (t.getMixedContentPolicy().booleanValue()) {
							dtd.append("#PCDATA");
							if ((allowedChildren != null) && (allowedChildren.length > 0)) {
								dtd.append(", ");
							}	
						}
						
						// if there are also allowed children we must add them together with 
						// qualifier for their cardinality
						if (allowedChildren != null) {
							for (int ii = 0; ii < allowedChildren.length; ii++) {
								aC = allowedChildren[ii];
								cP = childPolicy[ii];
							
								// append the name of this allowd child element
								try {
									if (cP == ElementValidationTemplate.ONCE_OR_MORE) {
										exclusives.add(((Element)aC.newInstance()).getQName().getQualifiedName());	
									} else if (cP == ElementValidationTemplate.ZERO_OR_MORE) {
										anywheres.add(((Element)aC.newInstance()).getQName().getQualifiedName());	
									} else {
										dtd.append( 
											((Element)aC.newInstance()).getQName().getQualifiedName() );	
									}
								} catch(IllegalAccessException ex) {
    								throw new DTDGeneratorException("IllegalAccessException (DTDGenerator):"+ex.getMessage());	
    							} catch(InstantiationException ex) {
    								throw new DTDGeneratorException("InstantiationException (DTDGenerator):"+ex.getMessage());		
    							}

								// determine the cardinality and ad the appropiate symbol
								switch (cP) {
									case ElementValidationTemplate.ONCE_OR_MORE : 
											//dtd.append("+");
											break;	
									case ElementValidationTemplate.ONCE_OR_NOT : 
											dtd.append("?");
											break;	
									case ElementValidationTemplate.ZERO_OR_MORE : 
											//dtd.append("*");
											break;	
									default : 
											break;	
									
								}
								
								// if this was not the last allowed child add a 
								// comma, there are more to come
								if (   (ii != allowedChildren.length-1) 
									&& (cP != ElementValidationTemplate.ONCE_OR_MORE) 
									&& (cP != ElementValidationTemplate.ZERO_OR_MORE) ) {
									dtd.append(", ");	
								} /*else if (   (ii == allowedChildren.length-1)
											&& ((exclusives.size() > 0) || (anywheres.size() > 0))
											&& (exclusives.size()+anywheres.size() != allowedChildren.length-1)) {
									dtd.append(", ");					
							    }*/
							}
							
							if (anywheres.size() > 0) {
								if ((anywheres.size()+exclusives.size()) == allowedChildren.length) {
									dtd.append(" (");
								} else if (dtd.toString().endsWith(", ")) {
									dtd.append(" (");
								} else {
									dtd.append(", (");
								}
								for (int iii = 0; iii < anywheres.size(); iii++) {
									dtd.append(anywheres.get(iii));
									if (iii == anywheres.size()-1) {
										dtd.append(")*");	
									} else {
										dtd.append(" | ");	
									}
								}
							}
			
							if (exclusives.size() > 0) {
								if ((anywheres.size()+exclusives.size()) == allowedChildren.length) {
									dtd.append(" (");
								} else if (anywheres.size() > 0) {
									dtd.append(", (");
								} else if (dtd.toString().endsWith(", ")) {
									dtd.append(" (");										
								} else {
									dtd.append(", (");
								}
								for (int iii = 0; iii < exclusives.size(); iii++) {
									dtd.append(exclusives.get(iii));
									if (iii == exclusives.size()-1) {
										dtd.append(")+");	
									} else {
										dtd.append(" | ");	
									}
								}
							}
							anywheres.clear();				
							exclusives.clear();
						}
						
						// finish with a closing bracket				
						dtd.append(") ");	
					} 
					
					// close the ELEMENT definition					
					dtd.append(">");
					dtd.append("\n");	
					
					// <<<<<<<<<<<<<<<<<<<<< that's the element definition done
					
					
					
					// >>>>>>>>>>>>>>>>>>>>> now for the attributes
					validAttrs = t.getValidAttributes();
					defAttrVals = t.getDefaultAttributeValues();
					enumAttrVals = t.getValidAttributeValues();
					attrPolicy = t.getAttributePolicy();
					
					if ((validAttrs == null) || (validAttrs.length == 0)) {
						// do nothing, no attributes to define
					} else {
						dtd.append("<!ATTLIST ");
						dtd.append(t.getElementName());
						dtd.append("\t");
						
						for (int jj = 0; jj < validAttrs.length; jj++) {
							dtd.append(validAttrs[jj]);
							dtd.append(" ");
							
							if ((enumAttrVals != null) && (enumAttrVals[jj][0] != null)) {
								dtd.append("(");
								for (int jjj = 0; jjj < enumAttrVals[jj].length; jjj++) {
									if (enumAttrVals[jj][jjj] != null) {
										dtd.append(enumAttrVals[jj][jjj]);
										if ((jjj != enumAttrVals[jj].length-1) && (enumAttrVals[jj][jjj+1] != null)) {
											dtd.append(" | ");
										}
									}
									if (jjj == enumAttrVals[jj].length-1) {
										dtd.append(") ");	
									}
								}
								
								if ((defAttrVals != null) && (defAttrVals[jj] != null)) {
									dtd.append("\"");
									dtd.append(defAttrVals[jj]);	
									dtd.append("\"");
								} else {
									if (attrPolicy != null) {
										if (attrPolicy[jj]) {
											dtd.append("#REQUIRED");
										} else {
											dtd.append("#IMPLIED");	
										}
									} else {
										dtd.append("#IMPLIED");
									}											
								}
							} else {
								dtd.append("CDATA ");
								if ((defAttrVals != null) && (defAttrVals[jj] != null)) {
									dtd.append("\"");
									dtd.append(defAttrVals[jj]);
									dtd.append("\"");
								} else if (attrPolicy != null) {
									if (attrPolicy[jj]) {
										dtd.append("#REQUIRED");
									} else {
										dtd.append("#IMPLIED");	
									}
								} else {
									dtd.append("#IMPLIED");
								}	
							}	
							
							if (jj != validAttrs.length-1) {
								dtd.append("\n\t\t");
							}
						}	
						
						dtd.append(">\n\n");
					}
					// <<<<<<<<<<<<<<<<<<<<< that's the attribute list definition done
				}	
			}
		}
		
		return dtd.toString();	
	}
	
	
	private String getEntityStrings() {
		StringBuffer sb = new StringBuffer();
		sb.append("<!ENTITY FORMFEED \"_FORM*FEED_#xC_\">\n");
		sb.append("<!ENTITY BACKSPACE \"_BACK*SPACE_#x8_\">\n\n");
		
		return sb.toString();	
	}
	
	
	protected String getDTDVersion(String docType, String version) throws DTDGeneratorException {
		String dtd = null;

		System.out.println("Generating DTD for DOCTYPE "+docType+" version "+version+".\n");
		
		try {
			short versionCode = VersionTable.getVersion(version);
			if (docType.equals(AppElementNames.APPLICATION)) {
				ElementValidationTemplate[] evt = AppValidationTemplate.getTemplates(versionCode);	
				dtd = getDTD(evt, createDTDHeader(version, docType));
			} else if (docType.equals(TaskElementNames.USECASE)) {
				ElementValidationTemplate[] evt = TaskValidationTemplate.getTemplates(versionCode);			
				dtd = getDTD(evt, createDTDHeader(version, docType));					
			} else {
				throw new DTDGeneratorException("Templates for doctype "+docType+" not available.\n");			
			}
		} catch(UnsupportedVersionException ex) {
			throw new DTDGeneratorException("Task Language version "+version+" not supported.\n"+ex.getMessage());
		} catch(NullPointerException ex) {
			throw new DTDGeneratorException("DocType was null.\n"+ex.getMessage());
		} catch(ValidatorException ex) {
			throw new DTDGeneratorException("Templates for doctype "+docType+" (version "+version+") not available.\n"+ex.getMessage());			
		}
		
		System.out.println("Completed DTD successfully...");
		
		return dtd;	
	}
	
	
	private String createDTDHeader(String version, String docType) {
		StringBuffer sb = new StringBuffer();
		
		sb.append("<!--\n\t");
		sb.append("This DTD was generated using ");
		sb.append(this.getClass().getName());
		sb.append("\n\t");
		sb.append("DOCTYPE: ");
		sb.append(docType);
		sb.append("\n\tTask Language version: ");
		sb.append(version);
		sb.append("\n\t");
		sb.append((new Timestamp(System.currentTimeMillis())).toString());
		sb.append("\n");
		sb.append("-->\n\n\n");
		
		return sb.toString();	
	}
	
	
	public static void main(String[] args) {
		DTDGenerator dtdGen = new DTDGenerator();
		String file = null; 
		
		try {
			System.out.println("SDOM DTDGenerator "+(new Timestamp(System.currentTimeMillis())).toString()+"\n");
			if ((args.length < 3) || (args[0] == null) || (args[1] == null) || (args[2] == null)) {
				System.out.println("Please provide a correct sequence of arguments.");
				System.out.println("[DOCTYPE] [TASK LANGUAGE VERSION] [DTD DESTINATION DIRECTORY]");
				System.out.println("( i.e. application 2.0 C:\\temp )");				 
				System.out.println("\nDTD generation failed ...");
			} else {
				String dtd = dtdGen.getDTDVersion(args[0], args[1]);
				
				file = args[2].trim();
				
				if (file.endsWith("\\")) {
					file = file + args[0] + ".dtd";	
				} else {
					file = file + "\\" + args[0] + ".dtd";
				}
				
				System.out.println("\nAttempting to write to "+file+"\n");
				
				BufferedWriter writer = new BufferedWriter(
												new FileWriter(file) );
				writer.write(dtd);
				writer.close();
												
				System.out.println("DONE");		
			}
		} catch(DTDGeneratorException ex) {
			System.out.println("DTD generation failed ...");
			System.out.println("The following problem occured:");
			ex.printStackTrace();	
		} catch(IOException ex) {
			System.out.println("Error while writing DTD to "+file+"\n");
			ex.printStackTrace();					
		}
	}
}
