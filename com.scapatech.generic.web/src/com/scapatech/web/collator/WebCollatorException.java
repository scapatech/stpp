package com.scapatech.web.collator;

/**
 *	An exception class for this package.
 */
@SuppressWarnings("serial")
public final class WebCollatorException extends Exception
{
	public static final int			m_ORACLE_FORMS_PROXY_PORT_INVALID = 1001;
	public static final int			END_OF_STREAM = 1002;
	public static final int			END_OF_STREAM_DURING_HEADERS = 1003;
	
	private int						errorCode = -1;
	private String					errorMessage = "";
	private Throwable				throwable;

	public WebCollatorException(String msg)
	{
		super(msg);

		if(msg != null)
			this.errorMessage = msg;
	}

	public WebCollatorException(Throwable t)
	{
		super(t.getMessage());

		if(t != null)
		{
			throwable = t;

			String thr_err_msg = throwable.getMessage();
			
			if(thr_err_msg != null)
				errorMessage = thr_err_msg;
			
			if (t instanceof NullPointerException)
				t.printStackTrace();
		}
	}
	
	public WebCollatorException(String msg, int errorCode)
	{
		this(msg);

		this.errorCode = errorCode;
	}

	public final int getErrorCode()
	{
		return errorCode;
	}
	
	public final void setErrorCode(int errorCode)
	{
		this.errorCode = errorCode;
	}

	public final String getMessage()
	{
		return throwable == null || throwable instanceof WebCollatorException ? errorMessage : "Caused by " + throwable.getClass().getName() + "(" + errorMessage + ")";
	}
	
	public static void throwWebCollatorException(Throwable thrown) throws WebCollatorException
	{
		throw thrown instanceof WebCollatorException ? (WebCollatorException)thrown : new WebCollatorException(thrown);
	}
}