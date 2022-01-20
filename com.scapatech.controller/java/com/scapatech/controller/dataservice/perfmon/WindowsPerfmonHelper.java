package com.scapatech.controller.dataservice.perfmon;

public class WindowsPerfmonHelper
{
	// Field Usage
	static final int PERF_TYPE_NUMBER        = 0x00000000;  // a number (not a counter)
	static final int PERF_TYPE_COUNTER       = 0x00000400;  // an increasing numeric value
	static final int PERF_TYPE_TEXT          = 0x00000800;  // a text field
	static final int PERF_TYPE_ZERO          = 0x00000C00;  // displays a zero
	
	static final int PERF_NUMBER_HEX         = 0x00000000;  // display as HEX value
	static final int PERF_NUMBER_DECIMAL     = 0x00010000;  // display as a decimal integer
	static final int PERF_NUMBER_DEC_1000    = 0x00020000;  // display as a decimal/1000

	// Data Size
	static final int PERF_SIZE_DWORD         = 0x00000000;  // 32 bit field
	static final int PERF_SIZE_LARGE         = 0x00000100;  // 64 bit field
	static final int PERF_SIZE_ZERO          = 0x00000200;  // for Zero Length fields
	static final int PERF_SIZE_VARIABLE_LEN  = 0x00000300;  // length is in CounterLength field of Counter Definition struct
	
	// Presentation Suffix
	public static final int PERF_DISPLAY_NO_SUFFIX	= 0x00000000;  // no suffix
	public static final int PERF_DISPLAY_PER_SEC  	= 0x10000000;  // "/sec"
	public static final int PERF_DISPLAY_PERCENT	= 0x20000000;  // "%"
	public static final int PERF_DISPLAY_SECONDS	= 0x30000000;  // "secs"
	public static final int PERF_DISPLAY_NOSHOW		= 0x40000000;  // value is not displayed
	
	public static String getType(int type)
	{
		if ((PERF_TYPE_ZERO & type) == PERF_TYPE_ZERO)
			return "zero";
		else if ((PERF_TYPE_TEXT & type) == PERF_TYPE_TEXT)
			return "text";
		else if ((PERF_TYPE_COUNTER & type) == PERF_TYPE_COUNTER)
			return "counter";
		else // Must be PERF_TYPE_NUMBER
		{	
			if ((PERF_NUMBER_DEC_1000 & type) == PERF_NUMBER_DEC_1000)
				return "floating-point";
			else if ((PERF_NUMBER_DECIMAL & type) == PERF_NUMBER_DECIMAL)
				return "integer";
			else // Must be PERF_NUMBER_HEX
				return "hex";
		}
	}

	public static String getSize(int type)
	{
		if ((PERF_SIZE_VARIABLE_LEN & type) == PERF_SIZE_VARIABLE_LEN)
			return "variable";
		else if ((PERF_SIZE_ZERO & type) == PERF_SIZE_ZERO)
			return "zero";
		else if ((PERF_SIZE_LARGE & type) == PERF_SIZE_LARGE)
			return "64bit";
		else // Must be PERF_SIZE_DWORD
			return "32bit";
	}

	public static String getSuffix(int type)
	{
		if ((PERF_DISPLAY_NOSHOW & type) == PERF_DISPLAY_NOSHOW)
			return "n/a";
		else if ((PERF_DISPLAY_SECONDS & type) == PERF_DISPLAY_SECONDS)
			return "secs";
		else if ((PERF_DISPLAY_PERCENT & type) == PERF_DISPLAY_PERCENT)
			return "%";
		if ((PERF_DISPLAY_PER_SEC & type) == PERF_DISPLAY_PER_SEC)
			return "/sec";
		else // Must be PERF_DISPLAY_NO_SUFFIX
			return "none";
	}
}
