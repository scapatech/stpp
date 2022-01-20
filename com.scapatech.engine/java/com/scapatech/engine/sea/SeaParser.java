/*
 * @(#)SeaParser.java	2000/02/26
 *
 * Copyright (c) 2000 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Lyndon J Clarke.
 *
 */

package com.scapatech.engine.sea;

import java.util.*;
import java.io.*;

import com.scapatech.engine.program.*;
import com.scapatech.engine.utils.*;

/**
SeaParser is the class used to parse a textual engine program into a new
Program object. This is a replacement for the front end of the console
program neptune. The Program class replaces the back end of neptune and
exposes the program representation.
*/

public class SeaParser
{
  private SeaReader sr = null;
  private Vector vl = null;

  /** Constructs a new parser for sea text.
   */

  public SeaParser() throws SeaException
  {
  }

  /** Parses sea text from reader and creates a new Program.
   * @param r the reader to parse text from.
   */

  public Program parse(Reader r) throws SeaException
  {
      Program p = null;
      sr = new SeaReader(r);

      try
      {
	  p = parseProgram();
      }
      catch (ProgramException e)
      {
	  throw new SeaException("ProgramException: " + e.getMessage());
      }

      return p;
  }

  /*----------------------------------------
   * program methods
   *----------------------------------------*/

  private Program parseProgram() throws SeaException, ProgramException
  {
      Program p = null;
      String key = null;

      for (;;)
      {
	  key = sr.readToken();

	  if (key.compareTo(".eof") == 0)
	  {
	      break;
	  }

	  if (p == null)
	  {
	      if (key.compareTo(".program") == 0)
	      {
		  String name = sr.readString();

		  p = new Program(name);

		  // predefined constants

		  p.addConstant(new Constant("MIN_BYTE", Byte.MIN_VALUE));
		  p.addConstant(new Constant("MAX_BYTE", Byte.MAX_VALUE));

		  p.addConstant(new Constant("MIN_SHORT", Short.MIN_VALUE));
		  p.addConstant(new Constant("MAX_SHORT", Short.MAX_VALUE));

		  p.addConstant(new Constant("MIN_INT", Integer.MIN_VALUE));
		  p.addConstant(new Constant("MAX_INT", Integer.MAX_VALUE));

		  p.addConstant(new Constant("MIN_LONG", Long.MIN_VALUE));
		  p.addConstant(new Constant("MAX_LONG", Long.MAX_VALUE));
		  
	      p.addConstant(new Constant("MIN_FLOAT", Float.MIN_VALUE));
		  p.addConstant(new Constant("MAX_FLOAT", Float.MAX_VALUE));

		  p.addConstant(new Constant("MIN_DOUBLE", Double.MIN_VALUE));
		  p.addConstant(new Constant("MAX_DOUBLE", Double.MAX_VALUE));
	      }
	      else
	      {
		  throw new SeaException(sr.getLineNumber() + ": Error in input: expect .program found " + key);
	      }
	  }
	  else
	  if (key.compareTo(".configure") == 0)
	  {
	      parseConfigure(p);
	  }
	  else
	  if (key.compareTo(".symbol") == 0)
	  {
	      parseSymbol(p);
	  }
	  else
      if (key.compareTo(".constant") == 0)
	  {
	      parseConstant(p);
	  }
	  else
	  if (key.compareTo(".manifest") == 0)
	  {
	      parseManifest(p);
	  }
	  else
	  if (key.compareTo(".component") == 0)
	  {
	      parseComponent(p);
	  }
	  else
	  if (key.compareTo(".procedure") == 0)
	  {
	      parseProcedure(p);
	  }
	  else
	  {
	      throw new SeaException(sr.getLineNumber() + ": Error in program: unexpected keyword " + key);
	  }
      }

      return p;
  }

  private void parseConfigure(Program p) throws SeaException, ProgramException
  {
      String key = null;

      key = sr.readToken();

      if (key.compareTo("objects") == 0)
      {
	  p.setObjects(sr.readInt());
      }
      else
      if (key.compareTo("spawns") == 0)
      {
	  p.setSpawns(sr.readInt());
      }
      else
      if (key.compareTo("agents") == 0)
      {
	  p.setAgents(sr.readInt());
      }
      else
      if (key.compareTo("semaphores") == 0)
      {
	  p.setSemaphores(sr.readInt());
      }
      else
      if (key.compareTo("variables") == 0)
      {
	  p.setVariables(sr.readInt());
      }
      else
      if (key.compareTo("strings") == 0)
      {
	  p.setStrings(sr.readInt());
      }
      else
      if (key.compareTo("containers") == 0)
      {
	  p.setContainers(sr.readInt());
      }
      else
      if ((key.compareTo("simulaters") == 0) || (key.compareTo("threads") == 0))
      {
	  p.setSimulaters(sr.readInt());
      }
      else
      if (key.compareTo("domain") == 0)
      {
	  p.setDomain(sr.readString());
      }
      else
      if (key.compareTo("machine") == 0)
      {
	  parseMachine(p);
      }
      else
      if (key.compareTo("cluster") == 0)
      {
//System.out.println(".configure cluster OK");        
	  parseCluster(p);
      }
      else
      if (key.compareTo("trace") == 0)
      {
            key = sr.readToken();
          
            if (key.compareTo("profile") == 0)
            {
                if (sr.readInt() != 0)
                {
                    p.setControlBits(p.getControlBits() | Program.CONTROL_TRACE_PROFILE);
                }
                else
                {
                    p.setControlBits(p.getControlBits() & ~Program.CONTROL_TRACE_PROFILE);
                }
            }
            else
            if (key.compareTo("notify") == 0)
            {
                if (sr.readInt() != 0)
                {
                    p.setControlBits(p.getControlBits() | Program.CONTROL_TRACE_NOTIFY);
                }
                else
                {
                    p.setControlBits(p.getControlBits() & ~Program.CONTROL_TRACE_NOTIFY);
                }
            }
            else
            {
	            throw new SeaException(sr.getLineNumber() + ": Error in trace configuration: bad key " + key);
            }

      }
      else
      if (key.compareTo("aggregate") == 0)
      {
            key = sr.readToken();
          
            if (key.compareTo("instance") == 0)
            {
                if (sr.readInt() != 0)
                {
                    p.setControlBits(p.getControlBits() | Program.CONTROL_AGGREGATE_INSTANCE);
                }
                else
                {
                    p.setControlBits(p.getControlBits() & ~Program.CONTROL_AGGREGATE_INSTANCE);
                }
            }
            else
            if (key.compareTo("machine") == 0)
            {
                if (sr.readInt() != 0)
                {
                    p.setControlBits(p.getControlBits() | Program.CONTROL_AGGREGATE_MACHINE);
                }
                else
                {
                    p.setControlBits(p.getControlBits() & ~Program.CONTROL_AGGREGATE_MACHINE);
                }
            }
            else
            {
	            throw new SeaException(sr.getLineNumber() + ": Error in trace configuration: bad key " + key);
            }

      }
      else
      if (key.compareTo("semaphore") == 0)
      {
            key = sr.readToken();
          
            if (key.compareTo("distribute") == 0)
            {
                if (sr.readInt() != 0)
                {
                    p.setControlBits(p.getControlBits() | Program.CONTROL_SEMAPHORE_DISTRIBUTE);
                }
                else
                {
                    p.setControlBits(p.getControlBits() & ~Program.CONTROL_SEMAPHORE_DISTRIBUTE);
                }
            }
            else
            {
            	throw new SeaException(sr.getLineNumber() + ": Error in semaphore configuration: bad key " + key);
            }

      }
      else
      if (key.compareTo("ipaddr") == 0)
      {
            key = sr.readToken();
          
            if (key.compareTo("pooling") == 0)
            {
                if (sr.readInt() != 0)
                {
                    p.setControlBits(p.getControlBits() | Program.CONTROL_IPADDR_POOLING);
                }
                else
                {
                    p.setControlBits(p.getControlBits() & ~Program.CONTROL_IPADDR_POOLING);
                }
            }
            else
            {
            	throw new SeaException(sr.getLineNumber() + ": Error in ipaadr configuration: bad key " + key);
            }

      }
      else
      if (key.compareTo("spawn") == 0)
      {
            key = sr.readToken();
          
            if (key.compareTo("foreground") == 0)
            {
                if (sr.readInt() != 0)
                {
                    p.setControlBits(p.getControlBits() | Program.CONTROL_SPAWN_FOREGROUND);
                }
                else
                {
                    p.setControlBits(p.getControlBits() & ~Program.CONTROL_SPAWN_FOREGROUND);
                }
            }
            else
            {
            	throw new SeaException(sr.getLineNumber() + ": Error in ipaadr configuration: bad key " + key);
            }

      }
      else
      {
System.out.println(".configure cluster FAILED!");        
		throw new SeaException(sr.getLineNumber() + ": Error in configuration: bad key " + key);
      }
  }

  private void parseCluster(Program p) throws SeaException, ProgramException
  {
      Vector chosts = new Vector();
      
      int hostcount = sr.readInt();
      
      for (int i = 0; i < hostcount; i++) {
          chosts.add(sr.readString());
      }//end for
      
      p.addCluster(new Cluster(chosts));
  }


  private void parseMachine(Program p) throws SeaException, ProgramException
  {
      String key = null;
      String hostname = null;
      int transport = -1;
      String portname = null;
      int encoding = -1;
      String username = null;
      String password = null;
      int userlimit = -1;

      hostname = sr.readString();

      key = sr.readToken();
      
      if (key.compareTo("sock") == 0)
      {
	  transport = Program.TRANSPORT_SOCK;
      }
      else
      if (key.compareTo("pipe") == 0)
      {
	  transport = Program.TRANSPORT_PIPE;
      }
      else
      {
	  throw new SeaException(sr.getLineNumber() + ": Error in machine: bad transport " + key);
      }

      portname = sr.readString();

      key = sr.readToken();
      
      if (key.compareTo("clear") == 0)
      {
	  encoding = Program.ENCODING_CLEAR;
      }
      else
      if (key.compareTo("base64") == 0)
      {
	  encoding = Program.ENCODING_BASE64;
      }
      else
      {
	  throw new SeaException(sr.getLineNumber() + ": Error in machine: bad encoding " + key);
      }

      username = sr.readString();
      password = sr.readString();

      userlimit = sr.readInt();

      p.addMachine(new Machine(hostname, transport, portname, encoding, username, password, userlimit));
  }

  private void parseSymbol(Program p) throws SeaException, ProgramException
  {
      String symbol = null;

      symbol = sr.readToken();
      p.addSymbol(symbol);
  }

  private void parseConstant(Program p) throws SeaException, ProgramException
  {
      Constant constant = null;
      String symbol = null;
      Object value = null;

      symbol = sr.readToken();
      
      if (symbol.equals("undef"))
      {
        symbol = "";
      }

      value = parseLiteral();

      if (value == null)
      {
	  throw new SeaException(sr.getLineNumber() + ": Illegal constant type undef");
      }

      constant = new Constant(symbol, value);
      Constant reuse = null;

      if (! symbol.equals(""))
      {
	  reuse = p.reuseConstant(constant);
      }

      if (reuse == null)
      {
	  p.addConstant(constant);
      }
  }

  private void parseManifest(Program p) throws SeaException, ProgramException
  {
      Manifest manifest;
      String key = null;
      boolean visible = false;
      String symbol;

      key = sr.readToken();

      if (key.compareTo("visible") == 0)
      {
	  visible = true;
	  key = sr.readToken();
      }

      symbol = sr.readToken();

      if (symbol.equals("undef"))
      {
        symbol = "";
      }

      if (key.compareTo("variable") == 0)
      {
	  Constant initial = null;
	  Object value = null;

	  value = parseLiteral();

	  if (value != null)
	  {
	      initial = new Constant(null, value);
	      Constant reuse = p.reuseConstant(initial);
	      
	      if (reuse == null)
	      {
		  p.addConstant(initial);
	      }
	      else
	      {
		  initial = reuse;
	      }
	  }

	  manifest = new Manifest(symbol, initial, visible);
      }
      else
      if (key.compareTo("semaphore") == 0)
      {
	  manifest = new Manifest(symbol, visible);
      }
      else
      {
	  throw new SeaException(sr.getLineNumber() + ": Error in manifest: unknown class " + key);
      }

      p.addManifest(manifest);
  }

  private void parseComponent(Program p) throws SeaException, ProgramException
  {
      Component component = null;
      String symbol;
      String file = null;

      symbol = sr.readToken();

      if (symbol.equals("undef"))
      {
        symbol = "";
      }

      file = sr.readString();

      component = new Component(symbol, file);

      Component reuse = null;

      if (! symbol.equals(""))
      {
	  reuse = p.reuseComponent(component); 
      }

      if (reuse == null)
      {
	  p.addComponent(component);
      }
  }

  private void parseProcedure(Program p) throws SeaException, ProgramException
  {
      Procedure procedure = null;
      String symbol;
      String key = null;

      symbol = sr.readToken();
      
      // reduce symbol
      if (symbol.equals("undef"))
      {
        symbol = "";
      }

      // preload symbol 
      if (! symbol.equals(""))
      {
	  p.addSymbol(symbol);
      }

      key = sr.readToken();

      if (key.compareTo("standard") == 0)
      {
	  key = sr.readToken();

	  if (key.compareTo("nul") == 0)
	  {
	      procedure = new Procedure(symbol);
	  }
	  else
	  if (key.compareTo("vp") == 0)
	  {
	      VProcessor vp = parseVProcessor(p);
	      procedure = new Procedure(symbol, vp);
	  }
	  else
	  {
	      throw new SeaException(sr.getLineNumber() + ": Error in standard component: unknown method " + key);
	  }
      }
      else
      {
	    Component component = p.lookupComponent(key);
	    
	    if (component == null)
	    {
	      throw new SeaException(sr.getLineNumber() + ": No such component " + key);
	    }
	    
      	int method = sr.readInt();
	    procedure = new Procedure(symbol, component, method);
      }

      Procedure reuse = null;

      if (! symbol.equals(""))
      {
	  reuse = p.reuseProcedure(procedure);
      }

      if (reuse == null)
      {
	  p.addProcedure(procedure);
      }
  }

  private Object parseLiteral() throws SeaException
  {
      Object v = null;
      String s = null;

      s = sr.readToken();

      if (s.compareTo("undef") == 0)
      {
	  //
      }
      else
      if (s.compareTo("byte") == 0)
      {
	  v = new Byte(sr.readByte());
      }
      else
      if (s.compareTo("short") == 0)
      {
	  v = new Short(sr.readShort());
      }
      else
      if (s.compareTo("int") == 0)
      {
	  v = new Integer(sr.readInt());
      }
      else
      if (s.compareTo("long") == 0)
      {
	  v = new Long(sr.readLong());
      }
      else
      if (s.compareTo("float") == 0)
      {
	  v = new Float(sr.readFloat());
      }
      else
      if (s.compareTo("double") == 0)
      {
	  v = new Double(sr.readDouble());
      }
      else
      if (s.compareTo("opaque") == 0)
      {
	  throw new SeaException(sr.getLineNumber() + ": Error resolving type: illegal literal type  " + s);
      }
      else
      if (s.compareTo("string") == 0)
      {
	    v = sr.readString();
      }
      else
      if (s.compareTo("block") == 0)
      {
    	String ss = sr.readString();
    	v = new Block(ss);
      }
      else
      {
		throw new SeaException(sr.getLineNumber() + ": Error resolving type: unknown literal type " + s);
      }

      return v;
  }

  /*----------------------------------------
   * vprocessor methods
   *----------------------------------------*/

  private VProcessor parseVProcessor(Program p) throws SeaException, ProgramException
  {
      VProcessor vp = new VProcessor();
      String key = null;
      boolean flag = false;

      startupLabels();

      for (;;)
      {
	  key = sr.readToken();

	  if (key.compareTo(".register") == 0)
	  {
	      if (flag == true)
	      {
		  throw new SeaException(sr.getLineNumber() + ": Error: .register after instruction");
	      }

	      parseVRegister(p, vp, false);
	  }
	  else
	  if (key.compareTo(".argument") == 0)
	  {
	      if (flag == true)
	      {
		  throw new SeaException(sr.getLineNumber() + ": Error: .argument after instruction");
	      }

	      parseVRegister(p, vp, true);
	  }
	  else
	  if (key.compareTo(".label") == 0)
	  {
	      if (flag == false)
	      {
		  throw new SeaException(sr.getLineNumber() + ": Error: .label before instruction\n");
	      }

	      parseVLabel(p, vp);
	  }
	  else
	  if (key.compareTo(".end") == 0)
	  {
	      break;
	  }
	  else
	  {
	      if (flag == false)
	      {
		  flag = true;
	      }

	      parseVOperation(p, vp, key);
	  }
      }

      cleanupLabels();
      
      return vp;
  }

  private void parseVRegister(Program p, VProcessor vp, boolean argument)  throws SeaException, ProgramException
  {
      String symbol = null;
      String key = null;
      int indicator = -1;
      int qualifier = -1;

      symbol = sr.readToken();

      // reduce symbol
      if (symbol.equals("undef"))
      {
        symbol = "";
      }

      // preload symbol 
      if (! symbol.equals(""))
      {
	  p.addSymbol(symbol);
      }

      key = sr.readToken();

      if (key.compareTo("byte") == 0)
      {
	  indicator = Program.SE_BYTE_T;
	  qualifier = (-1);
      }
      else
      if (key.compareTo("short") == 0)
      {
	  indicator = Program.SE_SHORT_T;
	  qualifier = (-1);
      }
      else
      if (key.compareTo("int") == 0)
      {
	  indicator = Program.SE_INT_T;
	  qualifier = (-1);
      }
      else
      if (key.compareTo("long") == 0)
      {
	  indicator = Program.SE_LONG_T;
	  qualifier = (-1);
      }
      else
      if (key.compareTo("float") == 0)
      {
	  indicator = Program.SE_FLOAT_T;
	  qualifier = (-1);
      }
      else
      if (key.compareTo("double") == 0)
      {
	  indicator = Program.SE_DOUBLE_T;
	  qualifier = (-1);
      }
      else
      if (key.compareTo("opaque") == 0)
      {
	  indicator = Program.SE_OPAQUE_T;
	  qualifier = (-1);
      }
      else
      if (key.compareTo("string") == 0)
      {
	  indicator = Program.SE_STRING_T;
	  qualifier = sr.readInt();
      }
      else
      if (key.compareTo("spawn") == 0)
      {
	  indicator = Program.SE_SPAWN_T;
	  qualifier = (-1);
      }
      else
      if (key.compareTo("semaphore") == 0)
      {
	  indicator = Program.SE_SEMAPHORE_T;
	  qualifier = (-1);
      }
      else
      if (key.compareTo("variable") == 0)
      {
	  indicator = Program.SE_VARIABLE_T;
	  qualifier = (-1);
      }
      else
      {
	  throw new SeaException(sr.getLineNumber() + ": Error in register: invalid type n" + key);
      }

      vp.addVInstruction(new VRegister(symbol, argument, indicator, qualifier));
  }

  private void parseVLabel(Program p, VProcessor vp) throws SeaException, ProgramException
  {
      String symbol = null;

      symbol = sr.readToken();

      // preload symbol 
      p.addSymbol(symbol);

      vp.addVInstruction(makeLabel(symbol));
  }

  private void parseVOperation(Program p, VProcessor vp, String key) throws SeaException, ProgramException
  {
      int vopcode = -1;
      VOperation voperation = null;

      if (key.compareTo("noop") == 0)
      {
	  vopcode = VProcessor.VOPERATION_NOOP;
      }
      else
      if (key.compareTo("null") == 0)
      {
	  vopcode = VProcessor.VOPERATION_NULL;
      }
      else
      if (key.compareTo("copy") == 0)
      {
	  vopcode = VProcessor.VOPERATION_COPY;
      }
      else
      if (key.compareTo("add") == 0)
      {
	  vopcode = VProcessor.VOPERATION_ADD;
      }
      else
      if (key.compareTo("sub") == 0)
      {
	  vopcode = VProcessor.VOPERATION_SUB;
      }
      else
      if (key.compareTo("mul") == 0)
      {
	  vopcode = VProcessor.VOPERATION_MUL;
      }
      else
      if (key.compareTo("div") == 0)
      {
	  vopcode = VProcessor.VOPERATION_DIV;
      }
      else
      if (key.compareTo("rem") == 0)
      {
	  vopcode = VProcessor.VOPERATION_REM;
      }
      else
      if (key.compareTo("neg") == 0)
      {
	  vopcode = VProcessor.VOPERATION_NEG;
      }
      else
      if (key.compareTo("eq") == 0)
      {
	  vopcode = VProcessor.VOPERATION_EQ;
      }
      else
      if (key.compareTo("gt") == 0)
      {
	  vopcode = VProcessor.VOPERATION_GT;
      }
      else
      if (key.compareTo("lt") == 0)
      {
	  vopcode = VProcessor.VOPERATION_LT;
      }
      else
      if (key.compareTo("ge") == 0)
      {
	  vopcode = VProcessor.VOPERATION_GE;
      }
      else
      if (key.compareTo("le") == 0)
      {
	  vopcode = VProcessor.VOPERATION_LE;
      }
      else
      if (key.compareTo("neq") == 0)
      {
	  vopcode = VProcessor.VOPERATION_NEQ;
      }
      else
      if (key.compareTo("shift") == 0)
      {
	  vopcode = VProcessor.VOPERATION_SHIFT;
      }
      else
      if (key.compareTo("and") == 0)
      {
	  vopcode = VProcessor.VOPERATION_AND;
      }
      else
      if (key.compareTo("or") == 0)
      {
	  vopcode = VProcessor.VOPERATION_OR;
      }
      else
      if (key.compareTo("xor") == 0)
      {
	  vopcode = VProcessor.VOPERATION_XOR;
      }
      else
      if (key.compareTo("not") == 0)
      {
	  vopcode = VProcessor.VOPERATION_NOT;
      }
      else
      if (key.compareTo("cat") == 0)
      {
	  vopcode = VProcessor.VOPERATION_CAT;
      }
      else
      if (key.compareTo("jump") == 0)
      {
	  vopcode = VProcessor.VOPERATION_JUMP;
      }
      else
      if (key.compareTo("skip") == 0)
      {
	  vopcode = VProcessor.VOPERATION_SKIP;
      }
      else
      if (key.compareTo("call") == 0)
      {
	  vopcode = VProcessor.VOPERATION_CALL;
      }
      else
      if (key.compareTo("ret") == 0)
      {
	  vopcode = VProcessor.VOPERATION_RET;
      }
      else
      if (key.compareTo("uniform") == 0)
      {
	  vopcode = VProcessor.VOPERATION_UNIFORM;
      }
      else
      if (key.compareTo("normal") == 0)
      {
	  vopcode = VProcessor.VOPERATION_NORMAL;
      }
      else
      if (key.compareTo("debug") == 0)
      {
	  vopcode = VProcessor.VOPERATION_DEBUG;
      }
      else
      if (key.compareTo("print") == 0)
      {
	  vopcode = VProcessor.VOPERATION_PRINT;
      }
      else
      if (key.compareTo("cast") == 0)
      {
	  vopcode = VProcessor.VOPERATION_CAST;
      }
      else
      if (key.compareTo("index") == 0)
      {
	  vopcode = VProcessor.VOPERATION_INDEX;
      }
      else
      if (key.compareTo("trace") == 0)
      {
	  vopcode = VProcessor.VOPERATION_TRACE;
      }
		else
		if (key.compareTo("traceh") == 0)
		{
		vopcode = VProcessor.VOPERATION_TRACEH;
		}
      else
      if (key.compareTo("readtimer") == 0)
      {
	  vopcode = VProcessor.VOPERATION_READTIMER;
      }
      else
      if (key.compareTo("waittimer") == 0)
      {
	  vopcode = VProcessor.VOPERATION_WAITTIMER;
      }
      else
      if (key.compareTo("fetch") == 0)
      {
	  vopcode = VProcessor.VOPERATION_FETCH;
      }
      else
      if (key.compareTo("store") == 0)
      {
	  vopcode = VProcessor.VOPERATION_STORE;
      }
      else
      if (key.compareTo("signal") == 0)
      {
	  vopcode = VProcessor.VOPERATION_SIGNAL;
      }
      else
      if (key.compareTo("wait") == 0)
      {
	  vopcode = VProcessor.VOPERATION_WAIT;
      }
      else
      if (key.compareTo("attach") == 0)
      {
	  vopcode = VProcessor.VOPERATION_ATTACH;
      }
      else
      if (key.compareTo("detach") == 0)
      {
	  vopcode = VProcessor.VOPERATION_DETACH;
      }
      else
      if (key.compareTo("create") == 0)
      {
	  vopcode = VProcessor.VOPERATION_CREATE;
      }
      else
      if (key.compareTo("delete") == 0)
      {
	  vopcode = VProcessor.VOPERATION_DELETE;
      }
      else
      {
	  throw new SeaException(sr.getLineNumber() + ": Error in voperation: unrecognised vmnemonic " + key);
      }

      voperation = new VOperation(vopcode);
      parseVOperands(p, vp, voperation);
      vp.addVInstruction(voperation);
  }

  private void parseVOperands(Program p, VProcessor vp, VOperation vop) throws SeaException, ProgramException
  {
      VOperand voperand = null;
      String key = null;
      int count = 0;

      for (;;)
      {
	  key = sr.readToken();

	  if (key.compareTo(";") == 0)
	  {
	      break;
	  }
	  else
	  if (key.compareTo(",") == 0)
	  {
	      if (count > 0)
	      {
		  key = sr.readToken();
	      }
	      else
	      {
		  throw new SeaException(sr.getLineNumber() + ": Error in operands: expected operand, \',\' or \';\', found " + key);
	      }
	  }

	  voperand = parseVOperand(p, vp, key);
	  vop.addVOperand(voperand);
	  count++;
      }
  }

  private VOperand parseVOperand(Program p, VProcessor vp, String key) throws SeaException, ProgramException
  {
      boolean index = false;

      if (key.compareTo("&") == 0)
      {
	  index = true;
	  key = sr.readToken();
      }

      if (key.compareTo("%") == 0)
      {
	  key = sr.readToken();

	  if (key.compareTo("%") == 0)
	  {
	      key = sr.readToken();

	      if (key.compareTo("%") == 0)
	      {
		  key = sr.readToken();

		  if (key.compareTo("[") == 0)
		  {
		      if (index == true)
		      {
			  throw new SeaException(sr.getLineNumber() + ": Error in operand: & before %%%%%%[");
		      }

		      key = sr.readToken();

		      if (key.compareTo("%") == 0)
		      {
			  key = sr.readToken();
			
			  VRegister vregister = vp.lookupVRegister(key);

			  if (vregister == null)
			  {
	            throw new SeaException(sr.getLineNumber() + ": No such vregister " + key);
	          }
		  
			  key = sr.readToken();

			  if (key.compareTo("]") != 0)
			  {
			      throw new SeaException(sr.getLineNumber() + ": Error in operand: expected ] found " + key);
			  }

			  return new VOperand(VProcessor.VOPERAND_CONSTANT_REGISTER, vregister);
		      }
		      else
		      {
			  throw new SeaException(sr.getLineNumber() + ": Error in operand: expected register found " + key);
		      }
		  }
		  else
		  {
		      Constant constant = p.lookupConstant(key);
		      
			  if (constant == null)
			  {
	            throw new SeaException(sr.getLineNumber() + ": No such constant " + key);
	          }	      
          
		      if (index == true)
		      {
			  return new VOperand(VProcessor.VOPERAND_VADDR, constant);
		      }
		      else
		      {
			  return new VOperand(VProcessor.VOPERAND_VALUE, constant);
		      }
		  }
	      }
	      else
	      {
		  if (key.compareTo("[") == 0)
		  {
		      if (index == true)
		      {
			  throw new SeaException(sr.getLineNumber() + ": Error in operand: & before %%%%[");
		      }

		      key = sr.readToken();

		      if (key.compareTo("%") == 0)
		      {
			  key = sr.readToken();

			  VRegister vregister = vp.lookupVRegister(key);

			  if (vregister == null)
			  {
	            throw new SeaException(sr.getLineNumber() + ": No such vregister " + key);
	          }	      
          
			  key = sr.readToken();

			  if (key.compareTo("]") != 0)
			  {
			      throw new SeaException(sr.getLineNumber() + ": Error in operand: expected ] found " + key);
			  }

			  return new VOperand(VProcessor.VOPERAND_MANIFEST_REGISTER, vregister);
		      }
		      else
		      {
			  throw new SeaException(sr.getLineNumber() + ": Error in operand: expected register found " + key);
		      }
		  }
		  else
		  {
		      Manifest manifest = p.lookupManifest(key);

			  if (manifest == null)
			  {
	            throw new SeaException(sr.getLineNumber() + ": No such manifest " + key);
	          }	      
          
		      if (index == true)
		      {
			  return new VOperand(VProcessor.VOPERAND_VADDR, manifest);
		      }
		      else
		      {
			  return new VOperand(VProcessor.VOPERAND_VALUE, manifest);
		      }
		  }
	      }
	  }
	  else
	  {
	      if (key.compareTo("[") == 0)
	      {
		  if (index == true)
		  {
		      throw new SeaException(sr.getLineNumber() + ": Error in operand: & before %%*");
		  }

		  key = sr.readToken();

		  if (key.compareTo("%") == 0)
		  {
		      key = sr.readToken();

		      VRegister vregister = vp.lookupVRegister(key);

			  if (vregister == null)
			  {
	            throw new SeaException(sr.getLineNumber() + ": No such vregister " + key);
	          }	      
          
		      key = sr.readToken();

		      if (key.compareTo("]") != 0)
		      {
			  throw new SeaException(sr.getLineNumber() + ": Error in operand: expected ] found "+ key);
		      }
		      
		      return new VOperand(VProcessor.VOPERAND_REGISTER_REGISTER, vregister);
		  }
		  else
		  {
		      throw new SeaException(sr.getLineNumber() + ": Error in operand: expected register found " + key);
		  }
	      }
	      else
	      {
		  VRegister vregister = vp.lookupVRegister(key);
      
          if (vregister == null)
		  {
	        throw new SeaException(sr.getLineNumber() + ": No such vregister " + key);
	      }	      
          
		  if (index == true)
		  {
		      return new VOperand(VProcessor.VOPERAND_VADDR, vregister);
		  }
		  else
		  {
		      return new VOperand(VProcessor.VOPERAND_VALUE, vregister);
		  }
	      }
	  }
      }
      else
      if (key.compareTo(":") == 0)
      {
          key = sr.readToken();

          if (key.compareTo(":") == 0)
          {
              key = sr.readToken();

              if (key.compareTo(":") == 0)
              {
                  key = sr.readToken();

                  Component component = p.lookupComponent(key);

                    if (component == null)
		            {
	                    throw new SeaException(sr.getLineNumber() + ": No such component " + key);
	                }	      
                           
                  return new VOperand(VProcessor.VOPERAND_VALUE, component);
              }
              else
              {
                  Procedure procedure = p.lookupProcedure(key);
                  
                    if (procedure == null)
		            {
	                    throw new SeaException(sr.getLineNumber() + ": No such procedure " + key);
	                }	      
                                             
                  return new VOperand(VProcessor.VOPERAND_VALUE, procedure);
              }
          }
          else
          {
	      // preload symbol
	      p.addSymbol(key);

	      return new VOperand(VProcessor.VOPERAND_VALUE, makeLabel(key));
          }
      }
      else
      if (key.compareTo("$") == 0)
      {
	  key = sr.readToken();

	  // preload symbol
	  p.addSymbol(key);
	      
	  int value = p.resolveSymbol(key);
	  return new VOperand(value);
      }
      else
      if (key.compareTo("byte") == 0)
      {
	  if (index == true)
	  {
	      throw new SeaException(sr.getLineNumber() + ": Error in operand: & before literal");
	  }

	  byte value = sr.readByte();
	  return new VOperand(value);
      }
      else
      if (key.compareTo("short") == 0)
      {
          if (index == true)
          {
              throw new SeaException(sr.getLineNumber() + ": Error in operand: & before literal");
          }

          short value = sr.readShort();
          return new VOperand(value);
      }
      else
      if (key.compareTo("int") == 0)
      {
          if (index == true)
          {
              throw new SeaException(sr.getLineNumber() + ": Error in operand: & before literal");
          }

          int value = sr.readInt();
          return new VOperand(value);
      }
      else
      if (key.compareTo("long") == 0)
      {
          if (index == true)
          {
              throw new SeaException(sr.getLineNumber() + ": Error in operand: & before literal");
          }

          long value = sr.readLong();
          return new VOperand(value);
      }
      else
      if (key.compareTo("float") == 0)
      {
          if (index == true)
          {
              throw new SeaException(sr.getLineNumber() + ": Error in operand: & before literal");
          }

          float value = sr.readFloat();
          return new VOperand(value);
      }
      else
      if (key.compareTo("double") == 0)
      {
          if (index == true)
          {
              throw new SeaException(sr.getLineNumber() + ": Error in operand: & before literal");
          }

          double value = sr.readDouble();
          return new VOperand(value);
      }
      else
      if (key.compareTo("string") == 0)
      {
          if (index == true)
          {
              throw new SeaException(sr.getLineNumber() + ": Error in operand: & before literal");
          }

          String value = sr.readString();
          return new VOperand(value);
      }
      else
      if (key.compareTo("opaque") == 0)
      {
          throw new SeaException(sr.getLineNumber() + ": Error in operand: invalid literal type " + key);
      }
      else
      if (key.compareTo("spawn") == 0)
      {
          throw new SeaException(sr.getLineNumber() + ": Error in operand: invalid literal type " + key);
      }
      else
      if (key.compareTo("semaphore") == 0)
      {
          throw new SeaException(sr.getLineNumber() + ": Error in operand: invalid literal type " + key);
      }
      else
      if (key.compareTo("variable") == 0)
      {
          throw new SeaException(sr.getLineNumber() + ": Error in operand: invalid literal type " + key);
      }
      else
      if (key.compareTo("block") == 0)
      {
          if (index == true)
          {
            throw new SeaException(sr.getLineNumber() + ": Error in operand: & before literal");
          }

    	  String ss = sr.readString();
    	  Block value = new Block(ss);
    	  return new VOperand(value);
      }
      else
      {
          throw new SeaException(sr.getLineNumber() + ": Error in operand: unrecognised keyword " + key);
      }
  }

  private void startupLabels() throws SeaException, ProgramException
  {
      vl = new Vector();
  }

  private void cleanupLabels() throws SeaException, ProgramException
  {
      vl = null;
  }

  private VLabel makeLabel(String name) throws SeaException, ProgramException
  {
      for (int i = 0; i < vl.size(); i++)
      {
	  VLabel label = ((VLabel) vl.elementAt(i));
	  if (label.getName().compareTo(name) == 0)
	  {
	      return label;
	  }
      }

      VLabel label = new VLabel(name);
      vl.addElement(label);
      return label;
  }

}
