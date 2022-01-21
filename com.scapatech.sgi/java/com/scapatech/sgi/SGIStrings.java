package com.scapatech.sgi;

/**
 * @author stefan
 *
 * To change this generated comment edit the template variable "typecomment":
 * Window>Preferences>Java>Templates.
 * To enable and disable the creation of type comments go to
 * Window>Preferences>Java>Code Generation.
 */
class SGIStrings {
	private static SGIStrings s = new SGIStrings();
	
	public String	ERROR_ENTITY_KEY,
					ERROR_ENTITY_NODES;
	
	private SGIStrings() {
		init();	
	}
	
	private void init() {
		// add locale specific string instantion here
		ERROR_ENTITY_KEY = "";
		ERROR_ENTITY_NODES = "";
	}
	
	public static SGIStrings ref() {
		return s;	
	}
}
