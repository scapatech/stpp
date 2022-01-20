/*
 * @(#)Program.java	1998/11/16
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Lyndon J Clarke.
 *
 */

package com.scapatech.engine.program;

import java.util.*;
import com.scapatech.engine.utils.*;

/** Program is the class used to describe an engine program. This class and other classes in the
 * program package allow the consumer to construct a program, build up a complete description of
 * the program, end encode the program into a byte vector ready to be issued to the engine.
*/

public class Program
{
    public final static boolean DEBUG_CLUSTERS = false;

    public final static int PROGRAM_MAGIC  = 0XBEEFFEED;
    
    public final static int TRANSPORT_SOCK = 0;
    public final static int TRANSPORT_PIPE = 1;

    public final static int ENCODING_CLEAR  = 0;
    public final static int ENCODING_BASE64 = 1;
    
    public final static int CONTROL_TRACE_PROFILE = 0X00000001;
    public final static int CONTROL_TRACE_NOTIFY  = 0X00000002;
    
    public final static int CONTROL_SEMAPHORE_DISTRIBUTE = 0X00000010;
    public final static int CONTROL_IPADDR_POOLING = 0X00000020;
    public final static int CONTROL_SPAWN_FOREGROUND = 0X00000040;
    
    public final static int CONTROL_AGGREGATE_INSTANCE = 0X00000100;
    public final static int CONTROL_AGGREGATE_MACHINE  = 0X00000200;

    public final static int SE_UNDEF_T = 0;
    public final static int SE_BYTE_T = 1;
    public final static int SE_SHORT_T = 2;
    public final static int SE_INT_T = 3;
    public final static int SE_LONG_T = 4;
    public final static int SE_FLOAT_T = 5;
    public final static int SE_DOUBLE_T = 6;
    public final static int SE_OPAQUE_T = 7;
    public final static int SE_STRING_T = 8;
    public final static int SE_VARIABLE_T = 9;
    public final static int SE_SEMAPHORE_T = 10;
    public final static int SE_SPAWN_T = 11;
    public final static int SE_AGENT_T = 12;
    public final static int SE_BLOCK_T = 13;

    public final static int SE_SPAWN_VISIBLE      = 0X01;
    public final static int SE_SPAWN_LOCAL        = 0X02;
    public final static int SE_SPAWN_GLOBAL       = 0X04;
    public final static int SE_SPAWN_SHARE        = 0X06;
    public final static int SE_SPAWN_FOGREGROUND  = 0X08;
    public final static int SE_SPAWN_DEFAULT      = SE_SPAWN_GLOBAL;

    public final static int SE_VARIABLE_VISIBLE = 0X01;
    public final static int SE_VARIABLE_LOCAL   = 0X02;
    public final static int SE_VARIABLE_GLOBAL  = 0X04;
    public final static int SE_VARIABLE_SHARE   = 0X06;
    public final static int SE_VARIABLE_DEFAULT = SE_VARIABLE_GLOBAL;

    public final static int SE_SEMAPHORE_VISIBLE = 0X01;
    public final static int SE_SEMAPHORE_LOCAL   = 0X02;
    public final static int SE_SEMAPHORE_GLOBAL  = 0X04;
    public final static int SE_SEMAPHORE_SHARE   = 0X06;
    public final static int SE_SEMAPHORE_DEFAULT = SE_SEMAPHORE_GLOBAL;

    public final static int SE_SYMBOL_NULL    = (-1);
    public final static int SE_CONSTANT_NULL  = (-1);
    public final static int SE_MANIFEST_NULL  = (-1);
    public final static int SE_COMPONENT_NULL = (-1);
    public final static int SE_PROCEDURE_NULL = (-1);

    public final static int SE_RANDOM_UNIFORM = 0;
    public final static int SE_RANDOM_NORMAL  = 1;

    private String program     = null;
    private int    cntrl       = 0;
    private int    objects     = 0;
    private int    spawns      = 0;
    private int    agents      = 0;
    private int    semaphores  = 0;
    private int    variables   = 0;
    private int    strings     = 0;
    private int    entities    = 0;
    private int    controllers = 0;
    private int    containers  = 0;
    private int    simulaters  = 0;

    private String domain   = null;
    private Vector machines = null;

    private Vector clusters = null;

    private Vector symbols  = null;
    private Hashtable hashSymbols  = null;

    private Vector constants         = null;
    private Hashtable hashConstants  = null;
    private Vector manifests         = null;
    private Hashtable hashManifests  = null;
    private Vector components        = null;
    private Hashtable hashComponents = null;
    private Vector procedures        = null;
    private Hashtable hashProcedures = null;

   /** Constructs a new Program with a given name.
    * @param name the name of the engine program.
    */

    public Program(String program) throws ProgramException
    {
	this.program = program;

	machines = new Vector();

	clusters = new Vector();

	symbols = new Vector();
	hashSymbols = new Hashtable();

	constants      = new Vector();
	hashConstants  = new Hashtable();
	manifests      = new Vector();
	hashManifests  = new Hashtable();
	components     = new Vector();
	hashComponents = new Hashtable();
	procedures     = new Vector();
	hashProcedures = new Hashtable();
	
    }

   /** Sets the engine control bits.
    */

    public void setControlBits(int cntrl) throws ProgramException
    {
	    this.cntrl = cntrl;
    }

   /** Gets the engine control bits.
    */

    public int getControlBits() throws ProgramException
    {
	    return cntrl;
    }

   /** Sets the engine objects configuration parameter. This is an upper
    * bound on the total number of objects which may be created by the
    * engine ove rthe lifetime of an execution of the engine program.
    * @param objects the value of the engine objects configuration parameter.
    */

    public void setObjects(int objects) throws ProgramException
    {
	this.objects = objects;
    }

   /** Gets the engine objects configuration parameter.
    */

    public int getObjects() throws ProgramException
    {
	return objects;
    }

   /** Sets the engine spawns configuration parameter. This is an upper bound
    * on the concurrent number of spawns which may be created during the
    * lifetime of an execution of the engine program.This parameter may be null in which case the engine will not allocate spawns; <i>but</i> in such case the program cannot execute since the root spawn cannot be created.
    * @param objects the value of the engine objects configuration parameter.
    */

    public void setSpawns(int spawns) throws ProgramException
    {
	this.spawns = spawns;
    }

   /** Gets the engine spawns configuration parameter.
    */

    public int getSpawns() throws ProgramException
    {
	return spawns;
    }

   /** Sets the engine agents configuration parameter. This is an upper bound
    * on the concurrent number of agents which may be created during the
    * lifetime of an execution of the engine program. This parameter may be null in which case the engine will not allocate agents; <i>but</i> in such case the program cannot execute since the first agent cannot be started.
    * @param agents the value of the engine agents configuration parameter.
    */

    public void setAgents(int agents) throws ProgramException
    {
	this.agents = agents;
    }

   /** Gets the engine agents configuration parameter.
    */

    public int getAgents() throws ProgramException
    {
	return agents;
    }

   /** Sets the engine semaphores configuration parameter. This is an upper bound
    * on the concurrent number of semaphores which may be created during the
    * lifetime of an execution of the engine program. This parameter may be null in which case the engine will not allocate semaphores.
    * @param semaphores the value of the engine semaphores configuration parameter.
    */

    public void setSemaphores(int semaphores) throws ProgramException
    {
	this.semaphores = semaphores;
    }

   /** Gets the engine agents configuration parameter.
    */

    public int getSemaphores() throws ProgramException
    {
	return semaphores;
    }

   /** Sets the engine variables configuration parameter. This is an upper bound
    * on the concurrent number of variables which may be created during the
    * lifetime of an execution of the engine program. This parameter may be null in which case the engine will not allocate variables.
    * @param variables the value of the engine variables configuration parameter.
    */

    public void setVariables(int variables) throws ProgramException
    {
	this.variables = variables;
    }

   /** Gets the engine variables configuration parameter.
    */

    public int getVariables() throws ProgramException
    {
	return variables;
    }

    /** Gets the symbols Vector
     */
    public Vector getSymbols()
    {
    	return symbols;
    }

   /** Sets the engine strings configuration parameter. This is an upper bound
    * on the concurrent number of strings for variables which may be created during the
    * lifetime of an execution of the engine program. This parameter may be null in which case the engine will not allocate strings for variables.
    * @param strings the value of the engine strings configuration parameter.
    */

    public void setStrings(int strings) throws ProgramException
    {
	this.strings = strings;
    }

   /** Gets the engine variables configuration parameter.
    */

    public int getStrings() throws ProgramException
    {
	return strings;
    }

   /** Sets the engine entities configuration parameter. This is an upper
    * bound on the total number of entities which may be created by the
    * engine ove rthe lifetime of an execution of the engine program. This parameter may be null in which cas ethe engine uses a default based on the numbers
of controller, container and simulaters (see below).
    * @param entities the value of the engine entities configuration parameter.
    */

    public void setEntities(int entities) throws ProgramException
    {
	this.entities = entities;
    }

   /** Gets the engine entities configuration parameter.
    */

    public int getEntities() throws ProgramException
    {
	return entities;
    }

   /** Sets the engine controllers configuration parameter. This is an upper bound
    * on the concurrent number of (machine) controllers (per instance controller) which may be created during the  lifetime of an execution of the engine program. This parameter may be null in which case the engine uses a default based on the number of machines.
    * @param controllers the value of the engine controllers configuration parameter.
    */

    public void setControllers(int controllers) throws ProgramException
    {
	this.controllers = controllers;
    }

   /** Gets the engine controllers configuration parameter.
    */

    public int getControllers() throws ProgramException
    {
	return controllers;
    }

   /** Sets the engine containers configuration parameter. This is an upper bound
    * on the concurrent number of containers per machine controller which may be created during the
    * lifetime of an execution of the engine program. This parameter may be null in which case the engine uses a default based on the agents parameter.
    * @param containers the value of the engine containers configuration parameter.
    */

    public void setContainers(int containers) throws ProgramException
    {
	this.containers = containers;
    }

   /** Gets the engine containers configuration parameter.
    */

    public int getContainers() throws ProgramException
    {
	return containers;
    }

   /** Sets the engine simulaters configuration parameter. This is an upper bound
    * on the concurrent number of simualters per container which may be created during the lifetime of an execution of the engine program. This parameter may be null in which case the engine uses a default based on numbers of pink elephants.
    * @param simulaters the value of the engine simlulaters configuration parameter.
    */

    public void setSimulaters(int simulaters) throws ProgramException
    {
	this.simulaters = simulaters;
    }

   /** Gets the engine simulaters configuration parameter.
    */

    public int getSimulaters() throws ProgramException
    {
	return simulaters;
    }

    /** Sets the logical name of the domain of the machines used to run the program. This is ignored at the moment.
     * @param name the logical name of the domain.
     */

    public void setDomain(String domain) throws ProgramException
    {
	this.domain = domain;
    }

   /** Gets the logical domain name.
    */

    public String getDomain(String domain) throws ProgramException
    {
	return domain;
    }

    /** Adds a machine to the list of machines which will be used to run
     * machine controllers (hence containers (hence simulaters)).
     * @param machine the machine to add
     */

    public void addMachine(Machine machine) throws ProgramException
    {
    	machines.addElement(machine);
    }

    /** Adds a cluster to the list of clusters
     * @param cluster the cluster to add
     */

    public void addCluster(Cluster cluster) throws ProgramException
    {
    	clusters.addElement(cluster);
    }


    /** Resolve symbol string to index. Returns SE_SYMBOL_NULL if string is either null
     * or empty. Throws exception if symbol string not found in the symbol table.
     * @param string the symbol string
     */

    public int resolveSymbol(String string) throws ProgramException
    {
	    if (string != null)
	    {
	        if (! string.equals(""))
	        {

		    Integer index = (Integer) hashSymbols.get(string);

		    if (index != null)
		    {
			return index.intValue();
		    }

		    throw new ProgramException("Cannot resolve symbol " + string);
	        }
	}

	return SE_SYMBOL_NULL;
    }

    /** Lookup symbol string by  index. The symbol string for the space of negative
     * indices is defined to be the empty string. Throws exception if the symbol index
     * not found in the symbol table.
     * @param index the symbol index
     */

    public String lookupSymbol(int index) throws ProgramException
    {
	if (index < 0)
	{
	    return new String("");
	}
	else
	if (index < symbols.size())
	{
	    return (String) symbols.elementAt(index);
	}
        else
	{
	    throw new ProgramException("Invalid symbol index");
	}
    }

    /** Adds a symbol to the symbol table of the program.
     * @param string the symbol string
     */

    public void addSymbol(String string) throws ProgramException
    {
	if (string != null)
	{
	    if (! string.equals(""))
	    {
		if (hashSymbols.get(string) == null)
		{
		    hashSymbols.put(string, new Integer(symbols.size()));
		    symbols.addElement(string);
		}
	    }
	}
    }
    
    /** Support for reuse of constants. Looks for an existing constant which matches
     * the given constant and returns the existing constant else null. There is a match
     * if the given constant is named and there exists a named constant with the same
     * name and attributes, or if the given constant is anonymous and there exists an
     * explicit constant with the same attributes, or if the given constant is implicit
     * and there exists a constant with the same attributes.
     * @param constant the given constant.
     */

    public Constant reuseConstant(Constant constant) throws ProgramException
    {
        Constant reuse = null;
        
    	if (constant.getName() != null)
	    {
	        if (! constant.getName().equals(""))
	        {
	            // named constant: reuse any constant with same name, attrs
		    Constant tempo = (Constant) hashConstants.get(constant.getName());
                
		        if (tempo != null)
		        {
		            if (constant.equals(tempo))
		            {
		                reuse = tempo;
		            }
		        }
	        }
	        else
	        {
	            // anonymous constant: reuse any explicit constant with same attrs
		    for (int i = 0; i < constants.size(); i++)
		    {
			Constant tempo = (Constant) constants.elementAt(i);
	            
			if (tempo.getName() != null)
			{
			    if (constant.equals(tempo))
			    {
				reuse = tempo;
				break;
			    }
			}
		    }
	        }
	    }
	    else
	    {
	        // implicit constant: reuse any constant with same attrs
	        for (int i = 0; i < constants.size(); i++)
	        {
	            Constant tempo = (Constant) constants.elementAt(i);

		    if ((tempo.getName() == null) || (tempo.getName().equals("")))
			{
	            
	            if (constant.equals(tempo))
	            {
	                reuse = tempo;
	                break;
	            }
			}
	        }
	    }
	    
	    return reuse;
    }

    /** Adds a program constant to the constant table of the program.
     * @param constant the constant to add.
     */

    public void addConstant(Constant constant) throws ProgramException
    {
	if (constant.getName() != null)
	{
	    if (! constant.getName().equals(""))
	    {
		// named constant redefinition forbidden

		if (hashConstants.containsKey(constant.getName()))
		{
		    throw new ProgramException("Redefinition of constant " + constant.getName());
		}

		hashConstants.put(constant.getName(), constant);
		addSymbol(constant.getName());
		constant.setSymbol(resolveSymbol(constant.getName()));
	    }
	    else
	    {
		// anonymous constant
	    }
	}
	else
	{
	    // implicit constant
	}

	constant.setIndex(constants.size());
	constants.addElement(constant);
    }

    /** Looks up a program constant by index in the constants table of the program
     * @param index the index of the constant
     */

    public Constant lookupConstant(int index) throws ProgramException
    {
	if ((! (index < 0)) && (index < constants.size()))
	{
	    return (Constant) constants.elementAt(index);
	}

	return (Constant) null;
    }

    /** Looks up a program constant by name in the constants table of the program
     * @param name the name of the constant
     */

    public Constant lookupConstant(String name) throws ProgramException
    {
    	return (Constant) hashConstants.get(name);
    }

    /** Support for reuse of manifests. Looks for an existing manifest matching the
     * given manifest and returns an exsring manifest else null.  There is a match
     * if the given manifest is named and there exists a named manifest with the same
     * name and attributes, or if the given manifest is anonymous and there exists an
     * explicit manifest with the same attributes, or if the given manifest is implicit
     * and there exists a manifest with the same attributes.
     * @param manifest the given manifest.
     */

    public Manifest reuseManifest(Manifest manifest) throws ProgramException
    {
        Manifest reuse = null;
        
    	if (manifest.getName() != null)
	    {
	        if (! manifest.getName().equals(""))
	        {
	            // named manifest: reuse any manifest with same name, attrs
		    Manifest tempo = (Manifest) hashManifests.get(manifest.getName());
                
		    if (tempo != null)
		    {
			if (manifest.equals(tempo))
		        {
			    reuse = tempo;
			}
		    }
	        }
	        else
	        {
	            // anonymous manifest: reuse any explicit manifest with same attrs
		    for (int i = 0; i < manifests.size(); i++)
		    {
			Manifest tempo = (Manifest) manifests.elementAt(i);
	            
			if (tempo.getName() != null)
			{
			    if (manifest.equals(tempo))
			    {
				reuse = tempo;
				break;
			    }
			}
		    }
	        }
	    }
	    else
	    {
	        // implicit manifest: reuse any manifest with same attrs
	        for (int i = 0; i < manifests.size(); i++)
	        {
	            Manifest tempo = (Manifest) manifests.elementAt(i);
	            
	            if (manifest.equals(tempo))
	            {
	                reuse = tempo;
	                break;
	            }
	        }
	    }
	    
	    return reuse;
    }

    /** Adds a program manifest to the manifest table of the program
     * @param manifest the manifest to add
     */

    public void addManifest(Manifest manifest) throws ProgramException
    {
	if (manifest.getName() != null)
	{
	    if (! manifest.getName().equals(""))
	    {
		// named manifest redefinition forbidden

		if (hashManifests.containsKey(manifest.getName()))
		{
		    throw new ProgramException("Redefinition of manifest " + manifest.getName());
		}

		hashManifests.put(manifest.getName(), manifest);
		addSymbol(manifest.getName());
		manifest.setSymbol(resolveSymbol(manifest.getName()));
	    }
	    else
	    {
		// anonymous manifest
	    }
	}
	else
	{
	    // implicit manifest
	}

	manifest.setIndex(manifests.size());
    	manifests.addElement(manifest);
    }

    /** Looks up a program manifest by index in the manifests table of the program
     * @param index the index of the manifest
     */

    public Manifest lookupManifest(int index) throws ProgramException
    {
	if ((! (index < 0)) && (index < manifests.size()))
	{
	    return (Manifest) manifests.elementAt(index);
	}

	return (Manifest) null;
    }

    /** Looks up a program manifest by name in the manifests table of the program
     * @param name the name of the manifest
     */

    public Manifest lookupManifest(String name) throws ProgramException
    {
    	return (Manifest) hashManifests.get(name);
    }

    /** Support for reuse of components. Looks for an existing component matching the
     * given component and returns an existing component else null.   There is a match
     * if the given component is named and there exists a named component with the same
     * name and attributes, or if the given component is anonymous and there exists an
     * explicit component with the same attributes, or if the given component is implicit
     * and there exists a component with the same attributes.
     * @param component the given component.
     */

    public Component reuseComponent(Component component) throws ProgramException
    {
        Component reuse = null;
        
    	if (component.getName() != null)
	    {
	        if (! component.getName().equals(""))
	        {
	            // named component: reuse any component with same name, attrs
		    Component tempo = (Component) hashComponents.get(component.getName());
                
		        if (tempo != null)
		        {
		            if (component.equals(tempo))
		            {
		                reuse = tempo;
		            }
		        }
	        }
	        else
	        {
	            // anonymous component: reuse any explicit component with same attrs
		    for (int i = 0; i < components.size(); i++)
		    {
			Component tempo = (Component) components.elementAt(i);
	            
			if (tempo.getName() != null)
			{
			    if (component.equals(tempo))
			    {
				reuse = tempo;
				break;
			    }
			}
		    }
	        }
	    }
	    else
	    {
	        // implicit component: reuse any component with same attrs
	        for (int i = 0; i < components.size(); i++)
	        {
	            Component tempo = (Component) components.elementAt(i);
	            
	            if (component.equals(tempo))
	            {
	                reuse = tempo;
	                break;
	            }
	        }
	    }
	    
	    return reuse;
    }

    /** Adds a program component to the components table of the program
     * @param component the component to add
     */

    public void addComponent(Component component) throws ProgramException
    {
	if (component.getName() != null)
	{
	    if (! component.getName().equals(""))
	    {
		// named component redefinition forbidden

		if (hashComponents.containsKey(component.getName()))
		{
		    throw new ProgramException("Redefinition of component " + component.getName());
		}

		hashComponents.put(component.getName(), component);
		addSymbol(component.getName());
		component.setSymbol(resolveSymbol(component.getName()));
	    }
	    else
	    {
		// anonymous component
	    }
	}
	else
	{
	    // implicit component
	}

	component.setIndex(components.size());
	components.addElement(component);
    }

    /** Looks up a program component by name in the components table of the program.
     * @param name the name of the component
     */

    public Component lookupComponent(String name) throws ProgramException
    {
	    return (Component) hashComponents.get(name);
    }

    /** Looks up a program component by index in the components table of the program.
     * @param index the index of the component
     */

    public Component lookupComponent(int index) throws ProgramException
    {
	if ((! (index < 0)) && (index < components.size()))
	{
	    return (Component) components.elementAt(index);
	}

	return (Component) null;
    }

    /** Support for reuse of procedures. Looks for an existing procedure matching the
     * given procedure and returns an existing procedure else null.    There is a match
     * if the given procedure is named and there exists a named procedure with the same
     * name and attributes, or if the given procedure is anonymous and there exists an
     * explicit procedure with the same attributes, or if the given procedure is implicit
     * and there exists a procedure with the same attributes.
     * @param procedure the given procedure.
     */

    public Procedure reuseProcedure(Procedure procedure) throws ProgramException
    {
        Procedure reuse = null;
        
    	if (procedure.getName() != null)
	    {
	        if (! procedure.getName().equals(""))
	        {
	            // named procedure: reuse any procedure with same name, attrs
		    Procedure tempo = (Procedure) hashProcedures.get(procedure.getName());
                
		        if (tempo != null)
		        {
		            if (procedure.equals(tempo))
		            {
		                reuse = tempo;
		            }
		        }
	        }
	        else
	        {
	            // anonymous procedure: reuse any explicit procedure with same attrs
		    for (int i = 0; i < procedures.size(); i++)
		    {
			Procedure tempo = (Procedure) procedures.elementAt(i);
	            
			if (tempo.getName() != null)
			{
			    if (procedure.equals(tempo))
			    {
				reuse = tempo;
				break;
			    }
			}
		    }
	        }
	    }
	    else
	    {
	        // implicit procedure: reuse any procedure with same attrs
	        for (int i = 0; i < procedures.size(); i++)
	        {
	            Procedure tempo = (Procedure) procedures.elementAt(i);
	            
	            if (procedure.equals(tempo))
	            {
	                reuse = tempo;
	                break;
	            }
	        }
	    }
	    
	    return reuse;
    }

    /** Adds a program procedure to the procedures table of the program. Note that the
     * <i>last</i> procedure in the procedure table will be the start procedure which
     * the first agent of the program runs.
     * @param procedure the procedure to add
     */

    public void addProcedure(Procedure procedure) throws ProgramException
    {
	if (procedure.getName() != null)
	{
	    if (! procedure.getName().equals(""))
	    {
		// named procedure redefinition forbidden

		if (hashProcedures.containsKey(procedure.getName()))
		{
		    throw new ProgramException("Redefinition of procedure " + procedure.getName());
		}

		hashProcedures.put(procedure.getName(), procedure);
		addSymbol(procedure.getName());
		procedure.setSymbol(resolveSymbol(procedure.getName()));
	    }
	    else
	    {
		// anonymous procedure
	    }
	}
	else
	{
	    // implicit procedure
	}

	procedure.setIndex(procedures.size());
	procedures.addElement(procedure);

	procedure.export(this);
    }

    /** Looks up a program procedure by index in the procedures table of the program
     * @param index the index of the proceure
     */

    public Procedure lookupProcedure(int index) throws ProgramException
    {
	if ((! (index < 0)) && (index < procedures.size()))
	{
	    return (Procedure) procedures.elementAt(index);
	}

    	return (Procedure) null;
    }

    /** Looks up a program procedure by name in the procedure table of the Program.
     */

    public Procedure lookupProcedure(String name) throws ProgramException
    {
    	return (Procedure) hashProcedures.get(name);
    }

    /** Encodes the program into a bytevector.
     */

    public Bytevec encode() throws ProgramException
    {
	    Bytevec bv = null;

	    try
	    {
	        bv = new Bytevec();
	        encodeProgram(bv);
	    }
	    catch (BytevecException e)
	    {
	        throw new ProgramException("BytevecException: " + e.getMessage());
	    }

	    return bv;
    }

    private void encodeProgram(Bytevec bv) throws ProgramException, BytevecException
    {
        int p_base = 0;
        
	bv.setPointer(p_base);

        // put magic
        bv.encodeInt(PROGRAM_MAGIC);

        // put section index

        int p_identification = bv.getPointer();
        bv.encodeInt(-1);
    
        bv.encodeInt(cntrl); // control bits kludge
    
        int p_configuration = bv.getPointer();
        bv.encodeInt(-1);

        int p_symbols = bv.getPointer();
        bv.encodeInt(-1);
 
        int p_constants = bv.getPointer();
        bv.encodeInt(-1);

        int p_manifests = bv.getPointer();
        bv.encodeInt(-1);

        bv.encodeInt(-1); //reserved

        int p_components = bv.getPointer();
        bv.encodeInt(-1);

        int p_procedures = bv.getPointer();
        bv.encodeInt(-1);
    
        // put identification
        BytevecHelper.encodeIntAtPointer(bv, (bv.getPointer() - p_base), p_identification);
        encodeIdentification(bv);

        // put configuration
        BytevecHelper.encodeIntAtPointer(bv, (bv.getPointer() - p_base), p_configuration);
        encodeConfiguration(bv);

        // put symbols
        BytevecHelper.encodeIntAtPointer(bv, (bv.getPointer() - p_base), p_symbols);
        encodeSymbols(bv);

        // put constants
        BytevecHelper.encodeIntAtPointer(bv, (bv.getPointer() - p_base), p_constants);
        encodeConstants(bv);
                
        // put manifests
        BytevecHelper.encodeIntAtPointer(bv, (bv.getPointer() - p_base), p_manifests);
        encodeManifests(bv);
    
        // put components
        BytevecHelper.encodeIntAtPointer(bv, (bv.getPointer() - p_base), p_components);
        encodeComponents(bv);
    
        // put procedures
        BytevecHelper.encodeIntAtPointer(bv, (bv.getPointer() - p_base), p_procedures);
        encodeProcedures(bv);

        // put zero byte
        bv.encodeByte((byte)0);
    
        // finished
    }
    

  private void encodeIdentification(Bytevec bv) throws BytevecException, ProgramException
  {
    // put the program name
    bv.encodeString(program);

    // finished
  }

  private void encodeConfiguration(Bytevec bv) throws BytevecException, ProgramException
  {
    int p_base = bv.getPointer();
    //System.out.println(bv.getPointer());
    
    // put the header
    
    bv.encodeInt(objects);
    bv.encodeInt(spawns);
    bv.encodeInt(agents);
    bv.encodeInt(semaphores);
    bv.encodeInt(variables);
    bv.encodeInt(strings);
    bv.encodeInt(simulaters);
    bv.encodeInt(containers);
    bv.encodeInt(machines.size());
    bv.encodeInt(clusters.size());

    int p_clusters = bv.getPointer(); // just point to the first cluster
    //System.out.println("Location of clusterlist pointer = "+bv.getPointer());
    bv.encodeInt(-1);

    int p_machines = bv.getPointer();
    
    for (int machine = 0; machine < machines.size(); machine++)
    {
      bv.encodeInt(-1);
    }

    // put the machine entries

    for (int machine = 0; machine < machines.size(); machine++)
    {
	  p_machines = BytevecHelper.encodeIntAtPointer(bv, (bv.getPointer() - p_base), p_machines);
      encodeMachine(bv, (Machine) machines.elementAt(machine));
    }

    // set the pointer to the first cluster (right after the machine encodings
//System.out.println("Location of first cluster"+bv.getPointer());
    p_clusters = BytevecHelper.encodeIntAtPointer(bv, (bv.getPointer() - p_base), p_clusters);
    
    for (int cluster = 0; cluster < clusters.size(); cluster++)
    {
    	//System.out.println("Location of cluster "+cluster+" = "+bv.getPointer());
	  // encode the cluster
	  encodeCluster(bv, (Cluster) clusters.elementAt(cluster));
    }


    // finished
  }

  private void encodeCluster(Bytevec bv, Cluster cluster) throws BytevecException, ProgramException
  {
    int p_base = bv.getPointer();

    Vector hosts = cluster.getHosts();
    
    // put the header
    
    bv.encodeInt(hosts.size());

    // put the indexes to the machines

if (DEBUG_CLUSTERS) System.out.println("encoding cluster...");

    for (int host = 0; host < hosts.size(); host++)
    {
      int machine_index = -1;
      String hostname = (String)hosts.elementAt(host);
      String portname = null;
      if (hostname.indexOf(":") != -1)
      {
      	portname = hostname.substring(hostname.indexOf(":")+1);
      	hostname = hostname.substring(0, hostname.indexOf(":"));
      }


if (DEBUG_CLUSTERS) System.out.println("\ttrying to encode host "+hostname);

      for (int i = 0; i < machines.size(); i++) 
      {
        Machine m = (Machine)machines.elementAt(i);
        if (m.getHost().equals(hostname) && (portname==null || m.getPortname().equals(portname)))
        {
            machine_index = i;
            break;
        }
      }
      
      if (machine_index < 0) 
      {
        throw new ProgramException("machine \""+hostname+"\" referenced in cluster not found");
      }
      
if (DEBUG_CLUSTERS) System.out.println("\tencoding host "+machine_index);
      bv.encodeInt(machine_index);
    }
    
    // finished
  }

  private void encodeMachine(Bytevec bv, Machine machine) throws BytevecException, ProgramException
  {
    int p_base = bv.getPointer();
    
    // put the header
    
    int p_hostname = bv.getPointer();
    bv.encodeInt(-1);

    bv.encodeInt(machine.getTransport());

    int p_portname = bv.getPointer();
    bv.encodeInt(-1);

    bv.encodeInt(machine.getEncoding());

    int p_username = bv.getPointer();
    bv.encodeInt(-1);

    int p_password = bv.getPointer();
    bv.encodeInt(-1);

    bv.encodeInt(machine.getUserlimit());

    // put the strings
	BytevecHelper.encodeIntAtPointer(bv, (bv.getPointer() - p_base), p_hostname);
    bv.encodeString(machine.getHost());

	BytevecHelper.encodeIntAtPointer(bv, (bv.getPointer() - p_base), p_portname);
    bv.encodeString(machine.getPortname());

	BytevecHelper.encodeIntAtPointer(bv, (bv.getPointer() - p_base), p_username);
    bv.encodeString(machine.getUsername());

	BytevecHelper.encodeIntAtPointer(bv, (bv.getPointer() - p_base), p_password);
    bv.encodeString(machine.getPassword());

    // finished
  }

  private void encodeSymbols(Bytevec bv) throws BytevecException, ProgramException
  {
    int p_base = bv.getPointer();
    
    bv.encodeInt(symbols.size());

    int p_symbols = bv.getPointer();

    for (int symbol = 0; symbol < symbols.size(); symbol++)
    {
      bv.encodeInt(-1);
    }

    // put the symbol strings

    for (int symbol = 0; symbol < symbols.size(); symbol++)
    {
      p_symbols = BytevecHelper.encodeIntAtPointer(bv, (bv.getPointer() - p_base), p_symbols);
      bv.encodeString((String) symbols.elementAt(symbol));
    }

    // finished
  }

  private void encodeConstants(Bytevec bv) throws BytevecException, ProgramException
  {
    int p_base = bv.getPointer();
    
    bv.encodeInt(constants.size());

    int p_constants = bv.getPointer();

    for (int constant = 0; constant < constants.size(); constant++)
    {
      bv.encodeInt(-1);
    }

    // put the constants

    for (int constant = 0; constant < constants.size(); constant++)
    {
      p_constants = BytevecHelper.encodeIntAtPointer(bv, (bv.getPointer() - p_base), p_constants);
      ((Constant) constants.elementAt(constant)).encode(this, bv);
    }

    // finished
  }

  private void encodeManifests(Bytevec bv) throws BytevecException, ProgramException
  {
    int p_base = bv.getPointer();
    
    bv.encodeInt(manifests.size());

    int p_manifests = bv.getPointer();

    for (int manifest = 0; manifest < manifests.size(); manifest++)
    {
      bv.encodeInt(-1);
    }

    // put the manifests

    for (int manifest = 0; manifest < manifests.size(); manifest++)
    {
      p_manifests = BytevecHelper.encodeIntAtPointer(bv, (bv.getPointer() - p_base), p_manifests);
      ((Manifest) manifests.elementAt(manifest)).encode(this, bv);
    }

    // finished
  }

  private void encodeComponents(Bytevec bv) throws BytevecException, ProgramException
  {
    int p_base = bv.getPointer();
    
    bv.encodeInt(components.size());

    int p_components = bv.getPointer();

    for (int component = 0; component < components.size(); component++)
    {
      bv.encodeInt(-1);
    }

    // put the components

    for (int component = 0; component < components.size(); component++)
    {
      p_components = BytevecHelper.encodeIntAtPointer(bv, (bv.getPointer() - p_base), p_components);
      ((Component) components.elementAt(component)).encode(this, bv);
    }

    // finished
  }

  private void encodeProcedures(Bytevec bv) throws BytevecException, ProgramException
  {
    int p_base = bv.getPointer();
    
    bv.encodeInt(procedures.size());

    int p_procedures = bv.getPointer();

    for (int procedure = 0; procedure < procedures.size(); procedure++)
    {
      bv.encodeInt(-1);
    }

    // put the procedures

    for (int procedure = 0; procedure < procedures.size(); procedure++)
    {
      p_procedures = BytevecHelper.encodeIntAtPointer(bv, (bv.getPointer() - p_base), p_procedures);
      ((Procedure) procedures.elementAt(procedure)).encode(this, bv);
    }

    // finished
  }
}
