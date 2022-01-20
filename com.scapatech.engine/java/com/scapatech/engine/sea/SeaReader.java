/*
 * @(#)SeaReader.java	2000/02/26
 *
 * Copyright (c) 2000 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Lyndon J Clarke.
 *
 */

package com.scapatech.engine.sea;

import java.io.*;

/** SeaReader is the class used to read a textual engine program written in sea. This
 * is intended just for use in the sea package.
 */

public class SeaReader
{
  private final static char EOF = (char)(-1);
  private PushbackReader r = null;
  private int lineNumber = 0;
  
  /** Constructs a new reader for sea text.
   * @param r the reader to read sea text from.
   */

  public SeaReader(Reader f) throws SeaException
  {
      r = new PushbackReader(f);
  }

  /** Reads a byte literal from the sea text.
   */

  public byte readByte() throws SeaException
  {
      String s = readQuote();
      byte   v = 0;
      
      try
      {
        v = Byte.parseByte(s);
      }
      catch (NumberFormatException e)
      {
        throw new SeaException("NumberFormatException: " + e.getMessage());
      }
      
      return v;
  }

  /** Reads a short literal from the sea text.
   */

  public short readShort() throws SeaException
  {
      String s = readQuote();
      short v = 0;

      try
      {
        v = Short.parseShort(s);
      }
      catch (NumberFormatException e)
      {
        throw new SeaException("NumberFormatException: " + e.getMessage());
      }
      
      return v;
  }

  /** Reads an int literal from the sea text.
   */

  public int readInt() throws SeaException
  {
      String s = readQuote();
      int v = 0;

      try
      {
        v = Integer.parseInt(s);
      }
      catch (NumberFormatException e)
      {
        throw new SeaException("NumberFormatException: " + e.getMessage());
      }
      
      return v;
  }

  /** Reads a long literal from the sea text.
   */

  public long readLong() throws SeaException
  {
      String s = readQuote();
      long v = 0;

      try
      {
        v = Long.parseLong(s);
      }
      catch (NumberFormatException e)
      {
        throw new SeaException("NumberFormatException: " + e.getMessage());
      }
      
      return v;
  }

  /** Reads a float literal from the sea text.
   */

  public float readFloat() throws SeaException
  {
      String s = readQuote();
      float v = 0;

      try
      {
        v = Float.valueOf(s).floatValue();
      }
      catch (NumberFormatException e)
      {
        throw new SeaException("NumberFormatException: " + e.getMessage());
      }
      
      return v;
  }

  /** Reads a double literal from the sea text.
   */

  public double readDouble() throws SeaException
  {
      String s = readQuote();
      double v = 0;

      try
      {
        v = Double.valueOf(s).doubleValue();
      }
      catch (NumberFormatException e)
      {
        throw new SeaException("NumberFormatException: " + e.getMessage());
      }
      
      return v;
  }

  /** Reads a string literal from the sea text.
   */

  public String readString() throws SeaException
  {
      String s = readQuote();

      return s;
  }

  /** Reads a quote syntax entity the sea text.
   */

  public String readQuote() throws SeaException
  {
      StringBuffer s = new StringBuffer();
      boolean copying = false;
      boolean quoted  = false;
      boolean escape  = false;
      int hexing  = 0;
      int hexval  = 0;

      for (;;)
      {
	  char ch = getc();

	  if (iseof(ch))
	  {
	      if (! copying)
	      {
		  return ".eof";
	      }
	      else
	      {
		  throw new SeaException("Unexpected EOF reading quoted");
	      }
	  }

	  if (copying)
	  {
	      if (quoted)
	      {
		  if (hexing != 0)
		  {
		      hexval = hexval << 4;

		      if ((! (ch < '0')) && (! (ch > '9')))
		      {
			  hexval += ch - '0';
		      }
		      else
		      if ((! (ch < 'a')) && (! (ch > 'f')))
		      {
			  hexval += ch - 'a';
		      }
		      else
		      if ((! (ch < 'X')) && (! (ch > 'F')))
		      {
			  hexval += ch - 'A';
		      }
		      else
		      {
			  throw new SeaException("Illegal hexadecimal digit " + ch);
		      }

		      hexing--;

		      if (hexing == 0)
		      {
			  s.append(ch);
		      }
		  }
		  else
		  if (escape)
		  {
		      switch (ch)
		      {
		      case '0':
			  s.append('\0'); /* NUL */
			  break;
		      //case 'a':
			  //s.append('\a'); /* BEL */
			  //break;
		      case 'b':
			  s.append('\b'); /* BS */
			  break;
		      case 't':
			  s.append('\t'); /* HT */
			  break;
		      case 'n':
			  s.append('\n'); /* LF */
			  break;
		      //case 'v':
			  //s.append('\v'); /* VT */
			  //break;
		      case 'f':
			  s.append('\f'); /* FF */
			  break;
		      case 'r':
			  s.append('\r'); /* CR */
			  break;
		      case '\\':
			  s.append('\\'); /* escaped backslash */
			  break;
		      case '\"':
			  s.append('\"'); /* escaped double quote */
			  break;
		      case '\'':
			  s.append('\''); /* escaped single quote */
			  break;
		      case 'x':
		      case 'X':
			  hexing = 2;  /* embedded hexadecimal */
			  break;
		      default:
			  throw new SeaException("Illegal escape sequence " + ch);
		      }

		      if (hexing == 0)
		      {
			  escape = false;
		      }
		  }
		  else
		  if (ch == '\\')
		  {
		      escape = true;
		  }
		  else
		  if (isquote(ch))
		  {
		      break;
		  }
		  else
		  {
		      s.append(ch);
		  }
	      }
	      else
	      {
		  if (istoken(ch))
		  {
		      s.append(ch);
		  }
		  else
		  {
		      ungetc(ch);
		      break;
		  }
	      }
	  }
	  else
	  {
	      if (isspace(ch))
	      {
		  //
	      }
	      else
	      if (isbang(ch))
	      {
		  comment();
	      }
	      else
	      if (isquote(ch))
	      {
		  copying = true;
		  quoted  = true;
	      }
	      else
	      if (istoken(ch))
	      {
		  copying = true;
		  quoted  = false;
		  s.append(ch);
	      }
	      else
	      {
		  copying = true;
		  s.append(ch);
		  break;
	      }
	  }
      }

      return s.toString();
  }

  /** Reads a token syntax entity the sea text.
   */

  public String readToken() throws SeaException
  {
      StringBuffer s = new StringBuffer();
      boolean copying = false;

      for (;;)
      {
	  char ch = getc();

	  if (iseof(ch))
	  {
	      if (! copying)
	      {
		  return ".eof";
	      }
	      else
	      {
		  throw new SeaException("Unexpected EOF reading token");
	      }
	  }

	  if (copying)
	  {
	      if (istoken(ch))
	      {
		  s.append(ch);
	      }
	      else
	      {
		  ungetc(ch);
		  break;
	      }
	  }
	  else
	  {
	      if (isspace(ch))
	      {
		  ///
	      }
	      else
	      if (isbang(ch))
	      {
		  comment();
	      }
	      else
	      if (istoken(ch))
	      {
		  copying = true;
		  s.append(ch);
	      }
	      else
	      {
		  copying = true;
		  s.append(ch);
		  break;
	      }
	  }
      }

      return s.toString();
  }
  
  /** Returns current line number in sea text.
   */

  public int getLineNumber()
  {
    return lineNumber;
  }

  /** Skips over commented text to end of line.
   */

  private void comment() throws SeaException
  {
      for (;;)
      {
	  char ch = getc();

	  if (iseof(ch))
	  {
	      throw new SeaException("Unexpected EOF in comment");
	  }

	  if (iseol(ch))
	  {
	      break;
	  }
      }
  }

  /** Gets the next character from the reader.
   */

  private char getc() throws SeaException
  {
    int ch = 0;
    
    try
    {
      ch = r.read();
    }
    catch (IOException e)
    {
        throw new SeaException("IOException: " + e.getMessage());
    }

    if (ch < 0)
    {
        return EOF;
    }
    
    if (ch == '\n')
    {
        lineNumber++;
    }
    
    return ((char) ch);
  }

  /** Puts the last character into the reader.
   */

  private void ungetc(char ch) throws SeaException
  {
    if (ch == '\n')
    {
        lineNumber--;
    }
   
    try
    {
        r.unread(((int) ch));
    }
    catch (IOException e)
    {
        throw new SeaException("IOException: " + e.getMessage());
    }
  }

  /** Tests whether character is a token character.
   */

  private final static boolean istoken(char ch)
  {
      return (((ch >= 'a') && (ch <= 'z')) ||
	      ((ch >= 'A') && (ch <= 'Z')) ||
	      ((ch >= '0') && (ch <= '9')) ||
	      (ch == '.') ||
	      (ch == '_') ||
              (ch == '-') ||
              (ch == '+'));
  }

  /** Tests whether character is a bang character.
   */

  private final static boolean isbang(char ch)
  {
      return (ch == '!');
  }

  /** Tests whether character is a quote character.
   */

  private final static boolean isquote(char ch)
  {
      return (ch == '\"');
  }

  /** Tests whether character is space character.
   */

  private final static boolean isspace(char ch)
  {
      return ((ch == ' ') || (ch == '\t') || (ch == '\r') || (ch == '\n'));
  }

  /** Tests whether character is end of line character.
   */

  private final static boolean iseol(char ch)
  {
      return (ch == '\n');
  }

  /** Tests whether character is end of file character.
   */

  private final static boolean iseof(char ch)
  {
      return (ch == EOF);
  }

}
