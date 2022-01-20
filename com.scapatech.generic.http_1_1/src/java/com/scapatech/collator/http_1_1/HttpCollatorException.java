package com.scapatech.collator.http_1_1;


/**
 *	An exception class for this package.
 */
public final class HttpCollatorException
								extends Exception
{
	public static final int			m_ORACLE_FORMS_PROXY_PORT_INVALID = 1001;
	private int						m_error_code = -1;
	private String					m_error_message = "";//$NON-NLS-1$
	private Throwable				m_thr_exception = null;

	/**
	 *	Empty constructor.
	 */
	public HttpCollatorException()
	{
		super();

	}//constructor.


	/**
	 *	Construct the object.
	 *
	 *	@param err_msg		The error message.
	 */
	public HttpCollatorException(String err_msg)
	{
		super(err_msg);

		if(err_msg != null)
		{
			this.m_error_message = err_msg;
		}//if.

	}//constructor.


	/**
	 *	Construct the object.
	 *
	 *	@param thr_ex		The "Throwable" object.
	 */
	public HttpCollatorException(Throwable thr_ex)
	{
		super(thr_ex.getMessage());


		if(thr_ex != null)//null check.
		{
			this.m_thr_exception = thr_ex;

			String thr_err_msg = this.m_thr_exception.getMessage();
			if(thr_err_msg != null)
			{
				this.m_error_message = thr_err_msg;
			}//if.
		}//if.

	}//constructor.

	public HttpCollatorException(String 		error_msg,
								 int			error_code)
	{
		this(error_msg);

		m_error_code = error_code;
	}

	public final int getErrorCode()
	{
		return (m_error_code);
	}

	/**
	 *	Returns the error message.
	 *
	 *	@return error_message		The error message.
	 */
	public final String getMessage()
	{
		if(this.m_thr_exception != null)
		{
			String err_msg = this.getClass().getName()+":\n"//$NON-NLS-1$
							+ this.m_thr_exception.getClass().getName()+":\n"//$NON-NLS-1$
							+ this.m_error_message;
			return (err_msg);
		}
		else
		{
			String err_msg = this.getClass().getName()+":\n"//$NON-NLS-1$
							+ this.m_error_message;
			return (err_msg);
		}//if.

	}//function.


}//class.