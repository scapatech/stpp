package com.scapatech.utils.type;

/**
 * The <code>BuiltInTypeNames</code> interface provides a number of fields 
 * which represent the names
 * of all types which have been defined as built-in types in 
 * Task Language 2.0.
 * Classes which process types should extend this interface with application
 * specific types through these fields rather than
 * hardcode Strings.
 *
 * @author Stefan Daume, Scapa Technologies Limited
 * @since 23-Jan-2003
 * @version 1.0
 */
public interface BuiltInTypeNames {
	public static String
		BYTE				= "byte",
		SHORT				= "short",
		INT				= "int",
		LONG				= "long",
		FLOAT				= "float",
		DOUBLE			= "double",
		BOOLEAN			= "boolean",
		CHAR				= "char",
		CHAR16			= "char16",
		OBJECT			= "object",
		OPAQUE			= "opaque",
		STRING			= "string",
		BLOCK				= "block";
}
