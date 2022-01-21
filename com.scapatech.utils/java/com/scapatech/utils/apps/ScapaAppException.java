package com.scapatech.utils.apps;

public final class ScapaAppException extends Exception {
	private int mErrCode = -1;
	private String mExtraMsg = null;
	
	private static final String ERR = "Please contact Scapa Technologies Ltd to get a license at freexentool@scapatech.com / freedesktonetool@scapatech.com";
	
	public static final String ERROR_INVALID_LICENSE_MSG = "Invalid License: "+ERR;
	public static final int ERROR_INVALID_LICENSE_CODE  = 101;
	
	public static final String ERROR_NO_EULA_MSG = "No End User License Agreement";
	public static final int ERROR_NO_EULA_CODE  = 102;
	
	public static final String ERROR_NO_LICENSE_MSG = "No License: "+ERR;
	public static final int ERROR_NO_LICENSE_CODE  = 103;
	
	public static final String ERROR_CREATE_EULA_MSG = "Error creating End User License Agreement acceptance file";
	public static final int ERROR_CREATE_EULA_CODE  = 104;
	
	public static final String ERROR_CREATE2_EULA_MSG = "Error modifying End User License Agreement acceptance file";
	public static final int ERROR_CREATE2_EULA_CODE  = 105;
	
	public static final String ERROR_READ_EULA_MSG = "Error reading End User License Agreement file";
	public static final int ERROR_READ_EULA_CODE  = 106;
	
	public ScapaAppException(){
		super();
	}
	
	public ScapaAppException(Exception ex) {
		super(ex);
	}
	
	public ScapaAppException(String errMsg) {
		super(errMsg);
	}
	
	public ScapaAppException(String errMsg, int errCode) {
		super(errMsg);
		mErrCode = errCode;
	}
	
	public ScapaAppException(String errMsg, String extraMsg){
		super(errMsg);
		mExtraMsg = extraMsg;
		}
	
	public final String getExtraMessage(){
			return mExtraMsg;
		}
	
	public final int getErrorCode(){
		return mErrCode;
	}
}
