package com.scapatech.controller.mediator;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;

import org.w3c.dom.Document;

import com.scapatech.sdom.Element;
import com.scapatech.sdom.SDOMException;
import com.scapatech.sdom.XMLDoc;
import com.scapatech.sdom.task.WaitElement;
import com.scapatech.utils.document.DOMConverter;
import com.scapatech.utils.document.DOMConverterException;


/**
 * This class inserts start and end mark elements in the usecase document.  Where these
 * are set depends on whether the calls in the task prefer to be in the initialise, execute
 * or finalise blocks.  Which block they prefer to be in depends upon their associated 
 * &lt;procedure&gt; elements in the application document.  If this has a prefer attribute
 * of "ini", then it prefers, if possible, to be in the initialise block.  Likewise, an 
 * attribute of "fin" indicates a procedure whose &lt;call&gt; instances prefer to be in the
 * finalise block.  The start mark will be set immediately after the last call which
 * prefers to be in the initialise block, and the end mark will be set immediately before
 * the first call which prefers to be in the finalise block.  However, it is not necessarily
 * the case that a capture will always be this straightforward, as the first finalise
 * preferer may occur before the first initialise preferer.  In this case, a resolution
 * strategy is used, but it must be emphasised that this class may not always be able to
 * work out the ideal initialise and finalise blocks for a task.  Sometimes, user intervention
 * will be necessary to sort this out.
 *
 * @author Lyndon Clarke
 * @author Ian Hunter
 * @author Scapa Technologies
 * @version 1.0
 * @since 18 October 2000
 */
public class PreferenceProcessor implements IMediator
{
    Document application;
    Document usecaseDOM;
    
    // SDOM instances
    XMLDoc usecase;
    Element declare;
    Element execute;
    
    org.w3c.dom.Element declareDOM;
	org.w3c.dom.Element executeDOM;

    DomCentral domCentral;
    String[] parameters;
    Displayer displayer;

    final static String DECLARE   = "declare";
    final static String EXECUTE   = "execute";
    final static String PARAMETER = "parameter";
    final static String NAME      = "name";
    final static String VALUE     = "value";
    final static String VARIABLE  = "variable";
    final static String TRUE      = "yes";
    final static String FALSE     = "no";
    final static String GROUP     = "group";
    final static String CONTEXT   = "context";
    final static String OPTION    = "option";
    final static String REWRITER  = "rewriter";
    final static String PROCEDURE = "procedure";
    final static String PREFER    = "prefer";
    final static String INI       = "ini";
    final static String REP       = "rep";
    final static String FIN       = "fin";
    final static String FORMAL    = "argument";
    final static String TYPE      = "type";
    final static String INTENT    = "intent";
    final static String IN        = "in";
    final static String OUT       = "out";
    final static String INOUT     = "inout";
    final static String CALL      = "call";
    final static String ACTUAL    = "data";
    final static String MARK      = "mark";
    final static String START     = "start";
    final static String FINISH    = "finish";
    final static String DEFAULT   = "default";

    private Hashtable contextHash;
    private Hashtable procedureHash;
    private boolean abandon = false;
    
    List callList;
    private HashMap inPerCall, outPerCall, 
                    callPerOut, inPerOut,
                    prefPerCall, penaltyMap;
    private List inOutList, startBlocks,
                 repIniSumList, iniSumList, 
                 repFinSumList, finSumList,
                 ifFirstRep, ifLastRep;
    private int callCount;
    private String keyDivider = "@",
                   emptyString = "";

	private long currStartTime = 0;

    /**
     * Empty constructor
     */
    public PreferenceProcessor()
    {
    }

    /**
     * Sets the invoke parameters
     *
     * @param parameter An array of String.  These are ignored by PreferencesProcessor
     * @see MediatorInvoker#setParameters( String[] )
     */
    public void setParameters(String [] parameters)
    {
    	this.parameters = parameters;
    }
    
    /**
     * Sets the displayer
     *
     * @param input The displayer
     */
    public void setDisplayer( Displayer input )
    {
        displayer = input;
    }

    /**
     * Empty display function
     */
    public void display( Document usecase )
    {
    }
    
    /** 
     * Use to request an abandon.  Sets the abandon flag.
     */
    public void abandon()
    {
    	abandon = true;
    }
    
    /** 
     * Returns the lock status
     *
     * @return The lock status
     */
    public boolean hasLock()
    {
        return true;   
    }
    
    /**
     * Empty freeze method
	 */
    public void freeze()
    {
    }
    
    /**
     * Empty unfreeze method
     */
    public void unfreeze()
    {
    }
    
    /**
     * Sets domCentral and registers this as a domManipulator with domCentral
     *
     * @param input A copy of domCentral
     * 
     */
    public void setDomCentral( DomCentral input ) throws MediatorDomException
    {
        domCentral = input;
	    domCentral.addDomManipulator( this );   
    }
    
    /**
     *	Empty set lock method
     */
    public void setLock( boolean input )
    {
    }
 	
    
    /**
     * The entry function of this class.  Requests a lock with domCentral, then gets the
     * usecase and application document.  Runs startScratchpad(), scanInvocations() and
     * cleanScratchpad(), then release domCentral lock and deregisters this class with
     * domCentral.
     *
     * @exception MediatorDomException If the usecase document should have unexpected elements
     */
    public void execute() throws MediatorDomException
    {
        domCentral.requestLock( this );
	    application = domCentral.getApplication();
	    usecaseDOM = domCentral.getUsecase(this);

		//System.out.println("<USECASE> :"+usecaseDOM.getElementsByTagName("usecase").getLength());
		//System.out.println("<DECLARE> :"+usecaseDOM.getElementsByTagName("declare").getLength());
		//System.out.println("<EXECUTE> :"+usecaseDOM.getElementsByTagName("execute").getLength());
		//System.out.println("<CALL> :"+usecaseDOM.getElementsByTagName("call").getLength());
		

		// at this point we will convert our DOM usecase (usecaseDOM) in an 
		// instance of SDOM; all references to the usecase and its elements
		// our now referencing SDOM instances
		// NOTE: that the application Document remains a DOM instance  

		//displayer.setStatus("Starting DOM to SDOM conversion ...");
		//StopWatch.start();
		
		try {
			usecase = DOMConverter.convert_From_DOM_To_SDOM(usecaseDOM);
		} catch(DOMConverterException ex) {
			ex.printStackTrace();
			throw new MediatorDomException(ex.getMessage());
		}
		
		//displayer.setStatus("COMPLETED in "+StopWatch.stop()+" ms");
		
		//displayer.setStatus("Starting processing ...");
		//StopWatch.start();
				
        List declareList = usecase.getElementsByTagName(DECLARE);

        if (! (declareList.size() == 1))
        {
            throw new MediatorDomException(MediatorStrings.getString("GENERIC_MEDI_DOM_EXCP_PR_DECL_EL"));
        }

        declare = (Element) declareList.get(0);
        declareList = null;

        List executeList = usecase.getElementsByTagName(EXECUTE);

        if (! (executeList.size() == 1))
        {
            throw new MediatorDomException(MediatorStrings.getString("GENERIC_MEDI_DOM_EXCP_PR_EXEC_EL"));
        }
        
        execute = (Element) executeList.get(0);
        executeList = null;
        
        List executeComponents = execute.getChildren();
        
        if (executeComponents != null && executeComponents.size() != 0)
        {
            try
            {
  	            // start the scratchpad
                startScratchpad();
    	    	//displayer.setStatus("Done in "+StopWatch.stop()+" ms.");
    	    	
	            // scan the invocations (calls)
	            //displayer.setStatus("Dependency map ...");
	            createDataFlowMaps();
				//displayer.setStatus("Done in "+StopWatch.stop()+" ms.");
				
	            scanInvocations();
        	    
	            // clean the scratchpad
                cleanScratchpad();
            }
            catch(MediatorDomException ex) 
            {
                domCentral.releaseLockWithUpdate( this );
                domCentral.removeDomManipulator( this );
                throw ex;
            }
        }    
        
		//displayer.setStatus("COMPLETED in "+StopWatch.stop()+" ms");

		// at this point we have to convert the SDOM back to DOM and replace
		// the execute element (since no parameters are created by this 
		// processor the declare will not have changed)

		//displayer.setStatus("Starting SDOM to DOM conversion ...");
		//StopWatch.start();
		
		Document updatedDOM;
		try {
			updatedDOM = DOMConverter.convert_From_SDOM_To_DOM(usecase);
		} catch(DOMConverterException ex) {
			throw new MediatorDomException(ex.getMessage());
		}
		//displayer.setStatus("COMPLETED in "+StopWatch.stop()+" ms");
		
		org.w3c.dom.NodeList executeDOMList = usecaseDOM.getDocumentElement().getElementsByTagName(EXECUTE);
		if (! (executeDOMList.getLength() == 1))
		{
			throw new MediatorDomException(MediatorStrings.getString("GENERIC_MEDI_DOM_EXCP_PR_EXEC_EL"));
		}      
		executeDOM = (org.w3c.dom.Element)executeDOMList.item(0);
		
		
		usecaseDOM.getDocumentElement().removeChild(executeDOM);
		
		
		org.w3c.dom.NodeList updatedExecuteDOMList = updatedDOM.getDocumentElement().getElementsByTagName(EXECUTE);
		if (! (updatedExecuteDOMList.getLength() == 1))
		{
			throw new MediatorDomException(MediatorStrings.getString("GENERIC_MEDI_DOM_EXCP_PR_EXEC_EL"));
		}      
		org.w3c.dom.Element updatedExecuteDOM = (org.w3c.dom.Element)updatedExecuteDOMList.item(0);
		
		//displayer.setStatus("Node owner of executeDOM "+usecaseDOM.getDocumentElement().getOwnerDocument());
		
		//displayer.setStatus("Node owner of updatedDOM "+updatedDOM.getDocumentElement().getOwnerDocument());
		
		((com.sun.xml.tree.XmlDocument)usecaseDOM).changeNodeOwner(updatedExecuteDOM.getOwnerDocument().getDocumentElement());
		
		//displayer.setStatus("Node owner of updatedExecuteDOM "+updatedExecuteDOM.getOwnerDocument());
		
		
		
		usecaseDOM.getDocumentElement().appendChild(updatedExecuteDOM);
		
		//usecaseDOM.appendChild(
		//	usecaseDOM.getDocumentElement().getOwnerDocument().importNode(updatedExecuteDOM, true) );		
		
		// and now for the usual
		domCentral.setChanged( true );
        domCentral.releaseLockWithUpdate( this );
        domCentral.removeDomManipulator( this );
    }
    
    
    /**
     * Creates a HashMap that allows to retrieve the penalties defined for 
     * placing a call with a particular preference (i.e. ini) in a 
     * block not corresponding to this preference (i.e. exe). The defined 
     * penalties are crucial to the partitioning of the call sequence.
     */
    private void createPenaltyMap() {
       int ini_rep = 2, //2,
           ini_fin = 4, //4,
           rep_ini = 2, //1,
           rep_fin = 2, //1,
           fin_ini = 4, //4,
           fin_rep = 2; //2;
           
       penaltyMap = new HashMap();
       penaltyMap.put( INI+keyDivider+REP, new Integer(ini_rep) );
       penaltyMap.put( INI+keyDivider+FIN, new Integer(ini_fin) );
       penaltyMap.put( REP+keyDivider+INI, new Integer(rep_ini) );
       penaltyMap.put( REP+keyDivider+FIN, new Integer(rep_fin) );
       penaltyMap.put( FIN+keyDivider+INI, new Integer(fin_ini) );
       penaltyMap.put( FIN+keyDivider+REP, new Integer(fin_rep) );
    }
    
    
    /**
     * Sets up a series of HashMaps that describe relationships between calls
     * and parameters and can be used to establish the data flow in a sequence
     * of calls.
     */
    private void createDataFlowMaps() {
       callList = execute.getElementsByTagName(CALL);
       callCount = callList.size();
             
       // create the penalty map
       createPenaltyMap();
             
       // create call->[IN] and call->[OUT] maps
       Element call, nextPar;
       List inPars, outPars;
       int inCount, outCount;
       String nextParName, preference;
       List inList, outList, callPerOutList;
       Integer callKey;
       
       inPerCall = new HashMap();
       outPerCall = new HashMap();
       callPerOut = new HashMap();
       prefPerCall = new HashMap();
       inOutList = new ArrayList();
       
       // scan all calls for IN and OUT arguments
       for (int i = 0; i < callCount; i++) {
          call = (Element)callList.get(i);
          callKey = new Integer(i);
          
          // setup a preferenceMap
          preference = ((org.w3c.dom.Element)findProcedure(call.getAttributeValue(PROCEDURE))).getAttribute(PREFER);
          if (preference.equals(emptyString)) {
             preference = REP;  
          }
          prefPerCall.put(callKey, preference);
          
          // retrieve all IN and OUT arguments for this call
          inPars = call.getElementsByTagName(IN);
          inCount = inPars.size();
          outPars = call.getElementsByTagName(OUT);
          outCount = outPars.size();
          
          // IN arguments 
          inList = new ArrayList();
          for (int ii = 0; ii < inCount; ii++) {
             nextPar = (Element)inPars.get(ii);
             nextParName = nextPar.getAttributeValue(PARAMETER);
             if (nextParName != null && !nextParName.equals( emptyString )) {
                inList.add(nextParName);
             }
          }
          if (inList.size() != 0) {
             inPerCall.put(callKey, inList);
          }
          
          // OUT arguments
          outList = new ArrayList();
          for (int ii = 0; ii < outCount; ii++) {
             nextPar = (Element)outPars.get(ii);
             nextParName = nextPar.getAttributeValue(PARAMETER);
             //System.out.println("out parameter -"+nextParName+"-");
             if (nextParName != null && !nextParName.equals( emptyString )) {
                outList.add(nextParName);
                //System.out.println("added out -"+nextParName+"-");
                if (inList.contains(nextParName)) {
                   inOutList.add(new Integer(i)); 
                }
             
                // record all occurrences of a particular OUT
                callPerOutList = (List)callPerOut.get(nextParName);
                if (callPerOutList == null) {
                   callPerOutList = new ArrayList();
                   callPerOutList.add(callKey);
                   callPerOut.put(nextParName, callPerOutList);
                } else {
                   callPerOutList.add(callKey);
                }
             
             }
             
          }
          if (outList.size() != 0) {
             outPerCall.put(callKey, outList);
          }
       }
       
       // create hashmap mapping an OUT on the list of calls where
       // it appears as an IN parameter
       inPerOut = new HashMap();
       Iterator outKeys = callPerOut.keySet().iterator();
       List outAsInList;
       String nextOut;
       
       while (outKeys.hasNext()) {
          nextOut = (String)outKeys.next();
          callPerOutList = (List)callPerOut.get( nextOut );
          int start, end;
          
          for (int i = 0; i < callPerOutList.size(); i++) {
             // determine the sequence of calls in which we have to search 
             // for this OUT's occurrence as an IN
             start = ((Integer)callPerOutList.get(i)).intValue();
             if (i < callPerOutList.size()-1) {
                end = ((Integer)callPerOutList.get(i+1)).intValue(); 
             } else {
                end = callCount; 
             } 
             
             outAsInList = new ArrayList();
             
             for (int ii = start+1; ii < end+1; ii++) {
                inList = (List)inPerCall.get(new Integer(ii));
                if (inList != null) {
                   if (inList.contains(nextOut)) {
                      outAsInList.add(0, new Integer(ii));   
                   }
                }
             }
             
             // in order to distinguish between the same out in different
             // calls the call index has to be added to the out name in 
             // order to create a unique key
             inPerOut.put(nextOut+keyDivider+start, outAsInList);
          }
       }
       
       // create the sum list for rep/ini and rep/fin
       int repSum = 0,
           iniSum = 0;
       iniSumList = new ArrayList();
       repFinSumList = new ArrayList();
       
       for (int i = 0; i < callCount; i++) {
          Integer iniPenalty, repPenalty;
          String currPref;
          
          currPref = (String)prefPerCall.get(new Integer(i));
          if (currPref == null) {
             currPref = REP; 
          }
          
          iniPenalty = (Integer)penaltyMap.get(currPref+keyDivider+INI);
          if (iniPenalty != null) {
             iniSum += iniPenalty.intValue();
          }
          iniSumList.add(new Integer(iniSum));
          
          repPenalty = (Integer)penaltyMap.get(currPref+keyDivider+REP);
          if (repPenalty != null) {
             repSum += repPenalty.intValue();
          }
          repFinSumList.add(new Integer(repSum));
       }
       
       repSum = 0;
       int finSum = 0;
       finSumList = new ArrayList();
       repIniSumList = new ArrayList();
       for (int i = callCount-1; i > -1; i--) {
          Integer finPenalty, repPenalty;
          String currPref;
          
          currPref = (String)prefPerCall.get(new Integer(i));
          if (currPref == null) {
             currPref = REP; 
          }
          
          finPenalty = (Integer)penaltyMap.get(currPref+keyDivider+FIN);
          if (finPenalty != null) {
             finSum += finPenalty.intValue();
          }
          finSumList.add(0, new Integer(finSum));
          
          repPenalty = (Integer)penaltyMap.get(currPref+keyDivider+REP);
          if (repPenalty != null) {
             repSum += repPenalty.intValue();
          }
          repIniSumList.add(0, new Integer(repSum));
       }
       
       //System.out.println("repIniSumList: "+repIniSumList);
       //System.out.println("finSumList: "+finSumList);
       //System.out.println("repFinSumList: "+repFinSumList);
       //System.out.println("iniSumList: "+iniSumList);
       
       // create the sum lists for start and end pointers for the rep block
       ifFirstRep = new ArrayList();
       ifLastRep = new ArrayList();
       for (int i = 0; i < callCount; i++) {
          int penalty = 0;
          
          if (i == 0) {
             penalty += ((Integer)repIniSumList.get(i)).intValue(); 
          } else {
             penalty +=   ((Integer)repIniSumList.get(i)).intValue()
                        + ((Integer)iniSumList.get(i-1)).intValue();
          } 
          
          ifFirstRep.add(new Integer(penalty));
       }
       
       for (int i = 0; i < callCount; i++) {
          int penalty = 0;
          
          if (i == callCount-1) {
             penalty += ((Integer)repFinSumList.get(i)).intValue(); 
          } else {
             penalty +=   ((Integer)repFinSumList.get(i)).intValue()
                        + ((Integer)finSumList.get(i+1)).intValue();
          } 
          
          
          
          ifLastRep.add(new Integer(penalty));
       }
    }
    
    
    private void scanInvocations() throws MediatorDomException {
        try {
           // get the initial block 
           RepBlock initialBlock = getStartBlock();
           
           //System.out.println("all start are: "+startBlocks);
           //System.out.println("start is: "+initialBlock);
           
           RepBlock finalBlock = getFinalBlock(initialBlock);
        
           //System.out.println("and the winner is: "+finalBlock);
	       //printDependencyList();

           // delete marks found in the current document
           List markList = execute.getElementsByTagName(MARK);
           int length = markList.size();
        
           for ( int i=0; i<length; i++ )
           {
            	execute.removeChild( (Element)markList.get( i ) );
           }
        
           // insert start mark before start call
           // but include all waits before the start call in the execute section
           int execListPosition = execute.getChildren().indexOf(callList.get( finalBlock.getFirst() ));
           int updatedStartMark = execListPosition;
           Element nextPrecedingElement;
           for (int i = execListPosition-1; i >= 0; i--) {
               nextPrecedingElement = (Element)execute.getChildren().get( i );
               if (nextPrecedingElement instanceof WaitElement) {
                   updatedStartMark = i;
               } else {
                   break;
               }
           }
           Element startMark = usecase.createElement(MARK, null);
           startMark.setAttribute(TYPE, START);
           startMark.setAttribute(NAME, DEFAULT);
           execute.insertBefore(startMark, (Element)execute.getChildren().get( updatedStartMark )); //(Element)callList.get( finalBlock.getFirst() ));

           // insert finish mark after end call
           Element finishMark = usecase.createElement(MARK, null);
           finishMark.setAttribute(TYPE, FINISH);
           finishMark.setAttribute(NAME, DEFAULT);
           if (finalBlock.getLast()+1 == callList.size()) {
           		execute.addChild(finishMark);
           } else {
           		execute.insertBefore(finishMark, (Element)callList.get( finalBlock.getLast() + 1 ) );
           }
        } catch(MediatorDomException ex) {
           String errorMessage = 
              MediatorStrings.getString("PREFE_PROC_ERROR_MSG_CANT_FIND_MARKS");
           displayer.setStatus(ex.getMessage());
           throw new MediatorDomException(errorMessage);
        } catch(SDOMException ex) {
			String errorMessage = 
			   MediatorStrings.getString("PREFE_PROC_ERROR_MSG_CANT_FIND_MARKS");
			displayer.setStatus(ex.getMessage());
			throw new MediatorDomException(errorMessage);        	
        }
    }
    
    
    /**
     * Returns an instance of <code>RepBlock</code> representing the best 
     * possible sequence of calls to be used as the "execute" block. The 
     * returned block is considered the best possible block that improves
     * (with respect to the score) on the initial block provided as this 
     * method's argument. We assume that the initial block is valid which 
     * means that the sequence of calls is valid with respect to the data
     * flow and that an improvement can only be achieved by extending 
     * the initial sequence. Ideally the initial sequence should consist 
     * of calls only that have a preference to be in the "exe" block.
     *
     * @param initial the initial "execute" block which should be improved 
     *        upon if possible
     * @exception com.scapatech.controller.mediator.MediatorDomException 
     *            - if the initial block is <code>null</code> or invalid
     */
    private RepBlock getFinalBlock(RepBlock initial) throws MediatorDomException {
       RepBlock current = null;
       int currFirst, currLast,
           potFirst, potLast, 
           newFirst, newLast,
           potValidLast, potValidFirst,
           scoreGainEnd, scoreGainStart;
       boolean continueSearch = true,
               continueSearchForValidLast = false,
               continueSearchForValidFirst = false,
               tryLastNext = false;
       
       // make sure that the initial block on which we want to improve is
       // NOT null and that it is valid
       if (initial == null) {
          throw new MediatorDomException(MediatorStrings.getString("PREFE_PROC_MEDI_DOM_EXCP_INITIAL_EXEC_NULL"));
       } else {
          current = initial;
          currFirst = current.getFirst();
          currLast = current.getLast();
          if (!isValidSequence(currFirst, currLast)) {
             throw new MediatorDomException(MediatorStrings.getString("PREFE_PROC_MEDI_DOM_EXCP_INITIAL_EXEC_INVL"));
          }
       }
       
       try {
       // IF the initial sequence includes all calls there is no improvement possible
       // according to our assumption that we can only improve the block by 
       // extending it
       if ((currFirst == 0) && (currLast == callCount-1)) {
          return current;
       // ELSE we can try to improve the current block
       } else {
          newFirst = currFirst;
          newLast = currLast;
        
          // CONTINUE to try and improve the current block by moving its 
          // start and end pointers
          while (continueSearch) {
             // find the next best start and end pointers that improve on
             // the current score
             potFirst = getBetterStart(newFirst, 0);
             potLast = getBetterEnd(newLast, 0);
             
             // IF there are none, stop searching and use the last start and end pointers;
             // NO further improvement is possible 
             if ((potFirst == -1) && (potLast == -1)) {
                break; 
                
             // ELSE IF no alternative start pointer can be found,
             // proceed with the alternative end pointer that has been found
             } else if (potFirst == -1) {
                //System.out.println("(potFirst == -1)");
                // IF the current start pointer and the NEW end pointer build a valid 
                // sequence store the new end pointer and proceed with the search
                if (isValidSequence(newFirst, potLast)) {
                   newLast = potLast;
                   continueSearch = true;
                   
                // ELSE we have to continue searching for another end pointer such
                // that the sequence enclosed by current start and new end becomes
                // valid
                } else {
                   continueSearchForValidLast = true;
                   potValidLast = newLast;
                   while (continueSearchForValidLast) {
                      potValidLast = getBetterEnd(potValidLast, 0);
                      // if there exist no valid end pointer that improves the score,
                      // stop searching for an end pointer AND stop search, since
                      // there was also no start pointer that improved the score
                      if (potValidLast == -1) {
                         continueSearchForValidLast = false;
                         continueSearch = false;
                      // found a valid end pointer that improves the score,
                      // continue search in outer while loop
                      } else if (isValidSequence(newFirst, potValidLast)) {
                         newLast = potValidLast;
                         continueSearchForValidLast = false;
                         continueSearch = true;
                      // still no end pointer that produces a valid sequence,
                      // continue as long as there are more end pointers that 
                      // improve the score
                      } else {
                         continueSearchForValidFirst = true;
                         scoreGainEnd = getScoreGainEnd(newLast, potValidLast);
                         potValidFirst = newFirst;
                         while (continueSearchForValidFirst) {
                            potValidFirst = getBetterStart(potValidFirst, scoreGainEnd);
                            if (potValidFirst == -1) {
                               continueSearchForValidLast = true; 
                               continueSearchForValidFirst = false;
                            } else if (isValidSequence(potValidFirst, potValidLast)) {
                               newFirst = potValidFirst;
                               newLast = potValidLast;
                               continueSearchForValidLast = false;
                               continueSearchForValidFirst = false;
                               continueSearch = true;
                            } else {
                               continueSearchForValidFirst = true;   
                            }
                         }
                      }
                   } // end of valid last while
                } // end of valid sequence IF
                
                
             // ELSE IF no alternative end pointer can be found,
             // proceed with the alternative start pointer that has been found
             } else if (potLast == -1) {
                //System.out.println("(potLast == -1)");
                
                // IF the current end pointer and the NEW start pointer build a valid 
                // sequence store the new start pointer and proceed with the search
                if (isValidSequence(potFirst, newLast)) {
                   newFirst = potFirst;
                   continueSearch = true;
                // ELSE we have to continue searching for another start pointer such
                // that the sequence enclosed by current end and new start becomes
                // valid
                } else {
                   continueSearchForValidFirst = true;
                   potValidFirst = newFirst;
                   while (continueSearchForValidFirst) {
                      potValidFirst = getBetterStart(potValidFirst, 0);
                      // if there exist no valid start pointer that improves the score,
                      // stop searching for a start pointer AND stop search, since
                      // there was also no end pointer that improved the score
                      if (potValidFirst == -1) {
                         continueSearchForValidFirst = false;
                         continueSearch = false;
                      // found a valid start pointer that improves the score,
                      // continue search in outer while loop
                      } else if (isValidSequence(potValidFirst, newLast)) {
                         newFirst = potValidFirst;
                         continueSearchForValidFirst = false;
                         continueSearch = true;
                      // still no start pointer that produces a valid sequence,
                      // continue as long as there are more start pointers that 
                      // improve the score
                      } else {
                         continueSearchForValidLast = true;
                         scoreGainStart = getScoreGainStart(newFirst, potValidFirst);
                         potValidLast = newLast;
                         while (continueSearchForValidLast) {
                            potValidLast = getBetterEnd(potValidLast, scoreGainStart);
                            if (potValidLast == -1) {
                               continueSearchForValidLast = false; 
                               continueSearchForValidFirst = true;
                            } else if (isValidSequence(potValidFirst, potValidLast)) {
                               newFirst = potValidFirst;
                               newLast = potValidLast;
                               continueSearchForValidLast = false;
                               continueSearchForValidFirst = false;
                               continueSearch = true;
                            } else {
                               continueSearchForValidLast = true;   
                            }
                         }
                      }
                   } // end of valid first while
                }
             
             // ELSE IF both an alternative start and end pointer improving the score
             // exists we try the best first, failing that the second and if both 
             // improve the score by the same amount use the alternative start pointer
             } else {
                //System.out.println("both");
                scoreGainEnd = getScoreGainEnd(newLast, potLast);
                scoreGainStart = getScoreGainStart(newFirst, potFirst);
                //System.out.println("gain start "+scoreGainEnd);
                //System.out.println("gain end "+scoreGainStart);
                
                // IF the improvement using the first alternative start pointer
                // is greater or equal than using the first alternative 
                // end pointer try to establish a valid new sequence based on the new
                // start pointer
                if (scoreGainEnd >= scoreGainStart) { 
                   //System.out.println("both 1");
                   // IF the NEW start and the current end represent a valid sequence
                   // then store the new start and proceed search in outer while loop
                   if (isValidSequence(potFirst, newLast)) {
                      newFirst = potFirst;
                      continueSearch = true;
                   // ELSE try to find a valid end pointer that builds a valid sequence
                   // given the (potential) new start and still results in an improved
                   // score for this block
                   } else {
                      continueSearchForValidLast = true;
                      potValidLast = newLast;
                      while (continueSearchForValidLast) {
                         potValidLast = getBetterEnd(potValidLast, scoreGainStart);
                         // if there exist no valid end pointer that improves the score,
                         // stop searching for an end pointer; INSTEAD test the potential
                         // new end pointer identified previously as potLast and try
                         // to find a valid start pointer
                         if (potValidLast == -1) {
                            continueSearchForValidLast = false;
                            tryLastNext = true; // try potLast instead
                         // found a valid end pointer that improves the score,
                         // and results in valid sequence; 
                         // continue search in outer while loop
                         } else if (isValidSequence(potFirst, potValidLast)) {
                            newFirst = potFirst;
                            newLast = potValidLast;
                            continueSearchForValidLast = false;
                         // still no end pointer that produces a valid sequence,
                         // continue as long as there are more end pointers that 
                         // improve the score
                         } else {
                            //continueSearchForValidLast = true;
                            continueSearchForValidFirst = true;
                            scoreGainEnd = getScoreGainEnd(newLast, potValidLast);
                            potValidFirst = newFirst;
                            while (continueSearchForValidFirst) {
                               potValidFirst = getBetterStart(potValidFirst, scoreGainEnd);
                               if (potValidFirst == -1) {
                                  continueSearchForValidLast = true; 
                                  continueSearchForValidFirst = false;
                               } else if (isValidSequence(potValidFirst, potValidLast)) {
                                  newFirst = potValidFirst;
                                  newLast = potValidLast;
                                  continueSearchForValidLast = false;
                                  continueSearchForValidFirst = false;
                                  continueSearch = true;
                               } else {
                                  continueSearchForValidFirst = true;   
                               }
                            }
                         }
                      } // end of valid last while
                   }
                }
                
                // IF the improvement using the first alternative end pointer
                // is greater than using the first alternative start pointer
                // OR if the alternative start pointer tested in the previous
                // sequence failed to produce a valid sequence THEN
                // try to establish a valid new sequence based on the 
                // potential new end pointer
                if ((scoreGainEnd < scoreGainStart) || tryLastNext) {
                   //System.out.println("both 2"); 
                   // IF the current start pointer and the NEW end pointer build a valid 
                   // sequence store the new end pointer and proceed with the search
                   if (isValidSequence(newFirst, potLast)) {
                      newLast = potLast;
                      
                   // ELSE try to find a valid start pointer that builds a valid sequence
                   // given the (potential) new end and still results in an improved
                   // score for this block
                   } else {
                      continueSearchForValidFirst = true;
                      potValidFirst = newFirst;
                      while (continueSearchForValidFirst) {
                         potValidFirst = getBetterStart(potValidFirst, scoreGainEnd);
                         // if there exist no valid start pointer that improves the score,
                         // stop searching for a start pointer AND abandon search for 
                         // further improvement
                         if (potValidFirst == -1) {
                            continueSearchForValidFirst = false;
                            continueSearch = false;
                         // found a valid start pointer that improves the score,
                         // and results in valid sequence; 
                         // continue search in outer while loop
                         } else if (isValidSequence(potValidFirst, potLast)) {
                            newFirst = currFirst;
                            newLast = potLast;
                            continueSearchForValidFirst = false;
                            continueSearch = true;
                         // still no start pointer that produces a valid sequence,
                         // continue as long as there are more start pointers that 
                         // improve the score
                         } else {
                            //continueSearchForValidFirst = true;
                            continueSearchForValidLast = true;
                            scoreGainStart = getScoreGainStart(newFirst, potValidFirst);
                            potValidLast = newLast;
                            while (continueSearchForValidLast) {
                               potValidLast = getBetterEnd(potValidLast, scoreGainStart);
                               if (potValidLast == -1) {
                                  continueSearchForValidLast = false; 
                                  continueSearchForValidFirst = true;
                               } else if (isValidSequence(potValidFirst, potValidLast)) {
                                  newFirst = potValidFirst;
                                  newLast = potValidLast;
                                  continueSearchForValidLast = false;
                                  continueSearchForValidFirst = false;
                                  continueSearch = true;
                               } else {
                                  continueSearchForValidLast = true;   
                               }
                            }
                         }
                      } // end of valid first while
                   }
                   
                   tryLastNext = false;
                } 
             }
             
             //System.out.println("first: "+newFirst+", last: "+newLast+" - valid: "+this.isValidSequence(newFirst, newLast));
          } // end of outer while loop
          
          current.setFirst(newFirst);
          current.setLast(newLast);
       }
       } catch(Exception ex) { 
          throw new MediatorDomException(MediatorStrings.getString("PREFE_PROC_MEDI_DOM_EXCP_FAIL_EXC_BLOCK"));
       }
       return current;
    }
    
    
    /**
     * Returns the index of a call that would represent a better start call in
     * an execute block than the one provided as an argument to this method.
     * "Better" in this context means that the better call improves the score
     * (meaning that it reduces it) or at least does not worthen the score by
     * as much or more than the score change provided as the second argument.
     *
     * @param start index of the start call of an execute block
     * @param currGain score change that has to be taken into account when
     *        trying to determine a better start; a new start that worthens
     *        the score with respect to the start might still mean an 
     *        overall improvement if it is less than the improvement 
     *        specifiedby this argument
     */
    private int getBetterStart(int start, int currGain) {
       int next = -1;
       int currScore = ((Integer)ifFirstRep.get(start)).intValue();
       
       for (int i = start-1; i > -1; i--) {
          if (((Integer)ifFirstRep.get(i)).intValue() < currScore - currGain) {
             next = i;
             break;
          }
       }
       
       //System.out.println("Started with "+start+" and gain "+currGain+" got "+next);
       
       return next;
    }
    
    
    /**
     * Returns the resulting score change when changing the start call of 
     * the execute block from oldStart to newStart;
     *
     * @param oldStart index of the call that represents the current start of 
     *        an execute block
     * @param newStart index of the call that represents the new start of 
     *        an execute block
     */
    private int getScoreGainStart(int oldStart, int newStart) {
       int gain = 0;
       
       gain =  ((Integer)ifFirstRep.get(newStart)).intValue() 
             - ((Integer)ifFirstRep.get(oldStart)).intValue();
       
       return gain;
    }
    
    
    /**
     * Returns the index of a call that would represent a better end call in
     * an execute block than the one provided as an argument to this method.
     * "Better" in this context means that the better call improves the score
     * (meaning that it reduces it) or at least does not worthen the score by
     * as much or more than the score change provided as the second argument.
     *
     * @param end index of the end call of an execute block
     * @param currGain score change that has to be taken into account when
     *        trying to determine a better end; a new end that worthens
     *        the score with respect to the end might still mean an 
     *        overall improvement if it is less than the improvement 
     *        specified by this argument
     */
    private int getBetterEnd(int end, int currGain) {
       int next = -1;
       int currScore = ((Integer)ifLastRep.get(end)).intValue();
       
       for (int i = end+1; i < callCount; i++) {
          if (((Integer)ifLastRep.get(i)).intValue() < currScore - currGain) {
             next = i;
             break;
          }
       }
       
       //System.out.println("Ended with "+end+" and gain "+currGain+" got "+next);
       
       return next;
    }
    
    
    /**
     * Returns the resulting score change when changing the end call of 
     * the execute block from oldEnd to newEnd;
     *
     * @param oldEnd index of the call that represents the current end of 
     *        an execute block
     * @param newEnd index of the call that represents the new end of 
     *        an execute block
     */
    private int getScoreGainEnd(int oldEnd, int newEnd) {
       int gain = 0;
       
       gain =  ((Integer)ifLastRep.get(newEnd)).intValue() 
             - ((Integer)ifLastRep.get(oldEnd)).intValue();
       
       return gain;
    }
    
    /**
     * Returns the index of the call that represents the first valid end
     * call in a sequence that starts with the call with index start.
     */
    /*
    private Integer getValidEnd(int start) {
       int end, minEnd, lastOccur;
       Integer validEnd = null;
       String nextOut;
       List outPars, inOccur;
       
       minEnd = start;
       
       for (int i = start; i <= minEnd; i++) {
          if (!hasOut(i)) {
             // we have a call that does not place restrictions on later calls
          } else {
             outPars = getOutForCall(i);
             for (int ii = 0; ii < outPars.size(); ii++) {
                nextOut = (String)outPars.get(ii);
                if (hasInvalidInBetween(nextOut, start, i)) {
                   validEnd = null;
                   return validEnd;   
                } else {
                   inOccur = getInCallsForOut(nextOut, i);
                   if (inOccur != null) {
                      if (inOccur.size() > 0) {
                         lastOccur = ((Integer)inOccur.get(0)).intValue(); 
                         if (lastOccur > minEnd) {
                            minEnd = lastOccur;  
                         }
                      }
                   }
                }
             }
          }
       }
       
       // if we have not returned yet, the current value of minEnd is the
       // last call in the valid sequence that has start as its first call
       validEnd = new Integer(minEnd);
       
       return validEnd;
    }
    
    
    private Integer getValidStart(int end) {
       Integer validStart = null;
       int minStart;
       List outPars, outCalls;
       String nextOut;
       Integer nextCall;
       
       minStart = end;
       
       for (int i = end; i >= minStart; i--) {
          if (!hasOut(i)) {
             // no restrictions due to OUT parameters; minStart is end 
          } else {
             outPars = getOutForCall(i);
             for (int ii = 0; ii < outPars.size(); ii++) {
                nextOut = (String)outPars.get(ii);
                if (hasInvalidInAfter(nextOut, i, end)) {
                   validStart = null;
                   //System.out.println("failed at "+i+" with "+nextOut);
                   return validStart;
                } else {
                   if (   isInOut(nextOut, i) 
                       || (isOut(nextOut, i) && hasInvalidInBetween(nextOut, minStart, i))) {
                      outCalls = getCallsForOut(nextOut);
                      //System.out.println("outCalls is "+outCalls);
                      for (int iii = outCalls.size()-1; iii >= 0; iii--) {
                         nextCall = (Integer)outCalls.get(iii);
                         if (nextCall.intValue() < i) {
                            if (nextCall.intValue() < minStart) {
                               minStart = nextCall.intValue();
                               i = end;
                               //System.out.println("breaked at "+i+" with "+nextOut);
                               break;
                            }
                         } else if (iii == 0) {
                            validStart = null;
                            return validStart; 
                         } 
                      } 
                   } 
                }
             }
          }
       }
       
       validStart = new Integer(minStart);
       
       return validStart;
    }
    */
    
    
    /**
     * Returns <code>true</code> if the sequence of calls starting with
     * start and ending with end is valid. It is valid if for all OUT
     * parameters in this sequence they do not have an invalid IN 
     * occurence after end (see <code>hasInvalidInAfter</code>) and 
     * and do not have an invalid IN occurence between start and the call
     * they occur in as an OUT parameter (see <code>hasInvalidInBetween</code>).
     *
     * @param start index of start call in execute block
     * @param end index of end call in execute block
     * @see #hasInvalidInAfter
     * @see #hasInvalidInBetween
     */
    private boolean isValidSequence(int start, int end) {
       boolean valid = true;
       List outList;
       String nextOut;
       
       if (end < start) {
          valid = false;
          return valid;
       }
       
       for (int i = start; i <= end; i++) {
          if (hasOut(i)) {
             outList = getOutForCall(i);
             for (int ii = 0; ii < outList.size(); ii++) {
                nextOut = (String)outList.get(ii);
                if (    hasInvalidInAfter(nextOut, i, end)
                     || hasInvalidInBetween(nextOut, start, i) ) {
                   valid = false;       
                   return valid;
                }
             }
          } 
       }
       
       return valid;
    }
    
    
    /**
     * Returns <code>true</code> if the call with the given index represents
     * a valid first element in a sequence of calls that should represent the
     * "exe" block. <BR>
     * At this point the only condition that has to be satisfied for the call
     * to be valid is that it does not have an INOUT parameter.
     *
     * @param start index of a call in the sequence of all calls
     */
    private boolean isValidStart(int start) {
       boolean valid = true;
       String nextOut = null, 
              nextIn = null;
       List out, in;
       
       out = getOutForCall(start);
       in = getInForCall(start);
       
       // tests if there is an INOUT parameter in this call; IF this is the
       // case this is not a valid start call
       try {
          for (int i = 0; i < out.size(); i++) {
             nextOut = (String)out.get(i);
             
             for (int ii = 0; ii < in.size(); ii++) {
                nextIn = (String)in.get(ii);
                if (nextOut.equals(nextIn)) {
                   valid = false;
                   break;
                }
             }
             
             if (!valid) {
                break;  
             }
          }
       } catch(Exception ex) {
          valid = false; 
       }
       
       return valid;
    }
    
    
    /**
     * Returns true if the call with index end represents a valid end call
     * in an execute block;
     *
     * @param end index of a call
     */
    private boolean isValidEnd(int end) {
       boolean valid = true;
       List outList;
       String nextOut;
       
       outList = getOutForCall(end);
       
       if (outList == null) {
          valid = true;
       } else if (outList.size() == 0) {
          valid = true;
       } else {
          for (int i = 0; i < outList.size(); i++) {
             nextOut = (String)outList.get(i);
             if (hasInvalidInAfter(nextOut, end, end)) {
                valid = false;
                break;
             }
          }
       }
       
       return valid;
    }
    
    
    /**
     * Returns <code>true</code> if the call with the given index has any OUT
     * parameter(s), <code>false</code> otherwise.
     *
     * @param callIndex index of a call
     */
    private boolean hasOut(int callIndex) {
       boolean out = false;
       List outList = getOutForCall(callIndex);
       if (outList != null) {
          if (outList.size() > 0) {
             out = true; 
          }
       }
       return out;
    }
    
    
    /**
     * Returns <code>true</code> if the call with the given index has any IN
     * parameter(s), <code>false</code> otherwise.
     *
     * @param callIndex index of a call
     */
    private boolean hasIn(int callIndex) {
       boolean in = false;
       List inList = getInForCall(callIndex);
       if (inList != null) {
          if (inList.size() > 0) {
             in = true; 
          }
       }
       return in;
    }
    
    
    /**
     * Returns <code>true</code> if the call with the given index has any INOUT
     * parameter(s), <code>false</code> otherwise.
     *
     * @param callIndex index of a call
     */
    private boolean hasInOut(int callIndex) {
       boolean inOut = false;
       List inList, outList;
       String nextOut, nextIn;
       
       if (hasIn(callIndex) && hasOut(callIndex)) {
          inList = getInForCall(callIndex);
          outList = getOutForCall(callIndex);
          
          for (int i = 0; i < outList.size(); i++) {
             nextOut = (String)outList.get(i);
             if (nextOut != null) {
                for (int ii = 0; ii < inList.size(); ii++) {
                   nextIn = (String)inList.get(ii);   
                   if (nextOut.equals(nextIn)) {
                      inOut = true;
                      break;
                   }
                }
             }
             if (inOut == true) {
                break;  
             }
          }
          
       }
       
       return inOut;
    }
    
    
    /**
     * Returns <code>true</code> if <code>parameter</code> is of type INOUT in
     * the call with the given index, <code>false</code> otherwise.
     *
     * @param parameter parameter name
     * @param callIndex index of a call
     */
    private boolean isInOut(String parameter, int callIndex) {
       boolean inOut = false;
       List inList, outList;
       String nextOut, nextIn;
       
       if (hasIn(callIndex) && hasOut(callIndex)) {
          outList = getOutForCall(callIndex);
          if (outList.contains(parameter)) {
             inList = getInForCall(callIndex);
             if (inList.contains(parameter)) {
                inOut = true;  
             }
          }
       }
       
       return inOut;
    }
    
    
    /**
     * Returns <code>true</code> if parameter is an OUT parameter in the 
     * call with index callIndex.
     *
     * @param parameter String identifying a parameter
     * @param callIndex index of a call
     */
    private boolean isOut(String parameter, int callIndex) {
       boolean out = false;
       List outList;
       
       if (hasOut(callIndex)) {
          outList = getOutForCall(callIndex);
          if (outList.contains(parameter)) {
             out = true; 
          }
       }
       
       return out;
    }
    
    
    /**
     * Returns <code>true</code> if parameter is an IN parameter in the 
     * call with index callIndex.
     *
     * @param parameter String identifying a parameter
     * @param callIndex index of a call
     */
    private boolean isIn(String parameter, int callIndex) {
       boolean in = false;
       List inList;
       
       if (hasIn(callIndex)) {
          inList = getInForCall(callIndex);
          if (inList.contains(parameter)) {
             in = true; 
          }
       }
       
       return in;
    }
    
    
    /** 
     * Returns <code>true</code> if <code>parameter</code> has an invalid occurence
     * as IN in the sequence of calls between and including <code>startIndex</code> 
     * and <code>callIndex</code>, <code>false</code> otherwise.
     * <BR>
     * Returns <code>true</code> if <code>startIndex &lt; callIndex</code>.
     * <BR> 
     * This method should be called within the context of <code>getValidEnd</code>
     * in order to test that an OUT parameter found in call <code>callIndex</code>
     * does not invalidate (interupt the data flow) for the sequence of calls 
     * starting with <code>startIndex</code>. This would be the case if anywhere
     * in this sequence <code>parameter</code> would occur as an IN before it
     * occurs as an OUT (this would also be the case if it is an INOUT).
     *
     * @param parameter parameter name
     * @param startIndex index of a call
     * @param callIndex index of a call
     */
    private boolean hasInvalidInBetween(String parameter, int startIndex, int callIndex) {
       boolean invalid = true;
       List inList, outList;
       
       // we assume to test a sequence where callIndex does not appear before 
       // startIndex
       if (startIndex > callIndex) {
        
          invalid = true;
          
       } else {
        
          for (int i = startIndex; i <= callIndex; i++) {
             if (hasIn(i)) {
                inList = getInForCall(i);
                if (inList.contains(parameter)) {
                   invalid = true;
                   break;
                }
             }
          
             if (hasOut(i)) {
                outList = getOutForCall(i);
                if (outList.contains(parameter)) {
                   invalid = false;
                   break;
                }
             }
          } // end of for loop
          
       } // end of else
       
       return invalid;
    }
    
    
    /**
     * Returns <code>true</code> if the call <code>callIndex</code> has an 
     * <code>outParameter</code> as a parameter of type OUT and that parameter
     * appears as a parameter of type IN after the call with index 
     * <code>endIndex</code> (the last call in the sequence), 
     * <code>false</code> otherwise.
     * <BR>
     * Returns <code>true</code> if <code>endIndex &lt; callIndex</code>.
     * <BR>
     * This is supposed to be used in the context of <code>getValidStart</code>
     * where a call has to be identified that would be the first valid call
     * to start an "exe" call sequence for which the last call has already been 
     * selected.
     *
     * @param outParameter parameter name
     * @param callIndex index of the current call
     * @param endIndex index of the last call in the currently explored sequence
     */
    private boolean hasInvalidInAfter(String outParameter, int callIndex, int endIndex) {
       boolean invalid = true;
       List outList, inList;
       Integer lastIn;
       
       // invalid indices
       if (endIndex < callIndex) {
          invalid = true;
          return invalid;
       }
       
       outList = getOutForCall(callIndex);
       
       if (outList == null) {
          invalid = false;
       } else if (outList.size() == 0) {
          invalid = false;
       } else if (!outList.contains(outParameter)) {   
          invalid = false;
       } else {
          inList = getInCallsForOut(outParameter, callIndex);
          if (inList == null) {
             invalid = false;
          } else if (inList.size() == 0) {
             invalid = false; 
          } else {
             lastIn = (Integer)inList.get(0);
             if (lastIn.intValue() > endIndex) {
                invalid = true;   
             } else {
                invalid = false;   
             }
          }
       }
       
       return invalid;
    }
    
    
    /**
     * Returns a list of all parameters occuring as IN parameters in the 
     * call with the given index. The elements in the List are Strings 
     * representing parameter names. 
     * <BR>
     * If this call does not have any IN parameters this method will return
     * <code>null</code> or an empty List.
     *
     * @param callIndex index of a call
     */
    private List getInForCall(int callIndex) {
       List inParameters = (List)inPerCall.get(new Integer(callIndex));
       return inParameters;   
    }
    
    
    /**
     * Returns a list of all parameters occuring as OUT parameters in the 
     * call with the given index. The elements in the List are Strings 
     * representing parameter names. 
     * <BR>
     * If this call does not have any OUT parameters this method will return
     * <code>null</code> or an empty List.
     *
     * @param callIndex index of a call
     */
    private List getOutForCall(int callIndex) {
       List outParameters = (List)outPerCall.get(new Integer(callIndex));
       return outParameters;   
    }
    
    
    /**
     * Returns a list of all calls in which the parameter with name 
     * <code>outParameter</code> occurs as an OUT parameter. 
     * The elements in the List are Integer objects representing call indices. 
     * <BR>
     * If this parameter does feature as an OUT parameter in any call 
     * this method will return <code>null</code> or an empty List.
     *
     * @param outParameter parameter name
     */
    private List getCallsForOut(String outParameter) {
       List calls = (List)callPerOut.get(outParameter);
       return calls;
    }
    
    
    /**
     * Returns a list of all calls in which the OUT parameter with name 
     * <code>outParameter</code> in the call with index <code>call</code>
     * occurs as an IN parameter. These calls must all have an index 
     * greater than <code>call</code>.
     * <BR>
     * The elements in the List are Integer objects representing call indices. 
     * <BR>
     * If this OUT parameter does feature as an IN parameter in any call 
     * this method will return <code>null</code> or an empty List.
     *
     * @param outParameter parameter name
     * @param call index of a call
     */
    private List getInCallsForOut(String outParameter, int call) {
       String outKey = outParameter + keyDivider + call;
       List calls = (List)inPerOut.get(outKey);
       return calls;
    }
    
    
    /**
     * This method determines the start sequence for the partitioning of the
     * call sequence. Here, the start sequence is the block of calls that will 
     * make up the "rep" block, thus the block of calls we intent to loop over 
     * when executing a task.
     * The selected sequence of calls that builds up the start block is (in this
     * order):
     * <OL>
     * <LI>the longest continuous sequence of calls with no preference or 
     * preference "rep" AND NO OUT parameters</LI>
     * <LI>OR the call with IN only parameters that has the best possible
     * score among all possible choices of IN only calls; if there are 
     * multiple calls with the same score the one closest to the call
     * that divides the complete call sequence into equal parts is chosen</LI>
     * </OL>
     */
    private RepBlock getStartBlock() {
       String pref;
       boolean noOut;
       int currStart, currEnd;
       RepBlock startBlock = null, 
                currBlock = null;
       
       startBlocks = new ArrayList(); 
        
       for (int i = 0; i < callCount; i++) {
          // preference of the call with index i
          pref = (String)prefPerCall.get(new Integer(i));
          if (pref == null) {
             pref = REP;  
          }
          
          // determine if it has no OUT parameters; 
          if (outPerCall.get(new Integer(i)) == null) {
             noOut = true;
          } else {
             try {
                if ( ((List)outPerCall.get(new Integer(i))).size() > 0 ) {
                   noOut = false;   
                } else {
                   noOut = true;   
                }
             } catch(java.lang.ClassCastException ex) {
                noOut = false; // better assume it has OUT
                //System.out.println("Unexplained exception in getStartBlock()");
             }
          }
          
          // if this call wants to be in "rep" AND has no OUT parameters
          // we continue our current sequence;
          if (pref.equals(REP) && noOut) {
             if (currBlock == null) {
                currBlock = new RepBlock(i, i);
             } else {
                currBlock.setLast(i); 
             }
          } else {
             if (currBlock == null) {
                // do nothing; ignore this call
             } else {
                startBlocks.add(currBlock);
                currBlock = null;
             }
          }
       }
       
       // find the longest sequence of calls with IN only parameters 
       for (int i = 0; i < startBlocks.size(); i++) {
          if (startBlock == null) {
             startBlock = (RepBlock)startBlocks.get(i); 
          } else {
             RepBlock b = (RepBlock)startBlocks.get(i);
             if (b.getLength() > startBlock.getLength()) {
                startBlock = b;
             } else if (b.getLength() == startBlock.getLength()) {
                int currScore = getScore(b.getFirst(), b.getLast());
                int bestScore = getScore(startBlock.getFirst(), startBlock.getLast());
                if ( currScore < bestScore ) {
                   startBlock = b;     
                } else if ( currScore == bestScore ) {
                   int median = (int)Math.floor(callCount / 2);
                   int currCenter = (int)Math.floor((b.getFirst() + b.getLast()) / 2);
                   int bestCenter = (int)Math.floor((startBlock.getFirst() + startBlock.getLast()) / 2);
                   if (Math.abs(currCenter-median) < Math.abs(bestCenter-median)) {
                      startBlock = b;
                   }
                }
             }
          }
       }
       
       // if we haven't assigned a start block yet we have to pick it 
       // another way; 
       if (startBlock == null) {
          int currScore;
          int currBest = -1;
          int bestScore = -1;
          int median = (int)Math.floor(callCount / 2);
          
          for (int i = 0; i < callCount; i++) {
             if ( ! hasOut(i) ) {
                currScore = getScore(i, i);
                if (currBest == -1) {
                   currBest = i;
                   bestScore = currScore;
                } else {
                   if (bestScore > currScore) {
                      currBest = i;
                      bestScore = currScore;
                   } else if (bestScore == currScore) {
                      if (Math.abs(i-median) < Math.abs(currBest-median)) {
                         currBest = i;
                      }
                   }
                }
             }
          }
          
          if (currBest == -1) { // couldn't find any call with no OUT parameter
             startBlock = null; 
          } else {
             startBlock = new RepBlock(currBest, currBest);
          }
       }
       
       
       return startBlock;
    }
    
    
    /**
     * Custom class to store the indices of the first and last call in
     * the sequence of calls representing the execute block.
     */
    private class RepBlock {
       private int first = 0;
       private int last = 0;
       
       public RepBlock(int start, int end) {
          first = start;
          last = end;
       }
       
       public int getLength() {
          int length = (last - first) + 1;
          return length;
       }
       
       public int getFirst() {
          return first;
       }
       
       public int getLast() {
          return last;
       }
       
       public void setFirst(int start) {
          this.first = start;
       }
       
       public void setLast(int end) {
          this.last = end;
       }
       
       public String toString() {
          String out = "Sequence "+first+"->"+last;
          return out;
       }
    }
    
    
    /**
     * Returns an integer representing the overall score assigned for 
     * an execute block defined by the indices of the start and end calls 
     * given as the arguments of this method.
     *
     * @param start index of the first call in the execute block
     * @param end index of the last call in the execute block
     */
    private int getScore(int start, int end) {
       int score = 0;
       Integer penalty;
       String currPosition, pref;
       
       for (int i = 0; i < callCount; i++) {
          pref = (String)prefPerCall.get(new Integer(i));
          if ((pref == null) || (emptyString.equals(pref))) {
             pref = REP;
          }
          
          if (i < start) {
             currPosition = INI; 
          } else if ((i >= start) && (i <= end)) {
             currPosition = REP; 
          } else {
             currPosition = FIN; 
          }
          
          penalty = (Integer)penaltyMap.get(pref+keyDivider+currPosition);
          if (penalty != null) {
             score += penalty.intValue();
          }
       }
       
       return score;
    }
 
 

    /**
     * Creates two hashtables.  The first has all the &lt;context&gt; elements in the usecase
     * document, and the second has all the &lt;procedure&gt; elements in the application
     * document.  The keys to these two are the name attribute of the &lt;context&gt; element,
     * and the name attribute of the &lt;procedure&gt; element.
     */
    private void startScratchpad()
    {
	    // init the contexts
	    contextHash = new Hashtable();

	    org.w3c.dom.NodeList contextList = application.getDocumentElement().getElementsByTagName(CONTEXT);
	    int contextsCount = contextList.getLength();

	    for (int i = 0; i < contextsCount; i++)
	    {
			org.w3c.dom.Element context = (org.w3c.dom.Element) contextList.item(i);

	        contextHash.put(context.getAttribute(NAME), context);
	    }

	    // init the procedureHash
	    procedureHash = new Hashtable();

		org.w3c.dom.NodeList procedureList = application.getDocumentElement().getElementsByTagName(PROCEDURE);
		int procsCount = procedureList.getLength();
	    for (int i = 0; i < procsCount; i++)
	    {
	        org.w3c.dom.Element procedure = (org.w3c.dom.Element) procedureList.item(i);

	        procedureHash.put(procedure.getAttribute(NAME), procedure);
	    }
    }

    /**
     * Sets the procedure and context hashtables to null
     */
    private void cleanScratchpad()
    {
	    procedureHash = null;
	    contextHash = null;
    }

    /**
     * Retrieves an Element from the context hashtable using the input String as key
     * 
     * @param name The name of a context
     * @return A &lt;context&gt; element
     */
    private org.w3c.dom.Element findContext(String name)
    {
	    return (org.w3c.dom.Element) contextHash.get(name);
    }

    /**
     * Retrieves an Element from the procedure hashtable using the input String as key
     * 
     * @param name The name of a procedure
     * @return A &lt;procedure&gt; element
     */
    private org.w3c.dom.Element findProcedure(String name)
    {
	    return (org.w3c.dom.Element) procedureHash.get(name);
    }
    
    
    /**
     * Method for debugging purposes. Prints a list of all calls, their 
     * preferences and parameters.
     */
    private void printDependencyList() {
       List callList = execute.getElementsByTagName(CALL),
                inNodeList, outNodeList;
       List inList, outList;
       String procName, prefVal, nextPar;
       Element nextCall, nextData;
       int callSize = callList.size();
       
       System.out.println("ifFirstRep: "+ifFirstRep);
       System.out.println("ifLastRep: "+ifLastRep);
       
       System.out.println("inPerCall \n"+inPerCall);
       System.out.println("outPerCall \n"+outPerCall);
       System.out.println("callPerOut \n"+callPerOut);
       System.out.println("inPerOut \n"+inPerOut);
       System.out.println("inOutList \n"+inOutList);
       
       /*
       this.getStartBlock();
       System.out.println("Start blocks:"+startBlocks);
       RepBlock sB = this.getStartBlock();
       
       System.out.println("start block is: "+sB);
       System.out.println("final block is: "+this.getFinalBlock(sB));
       System.out.println("");
       
       sB.setFirst(7);
       sB.setLast(11);
       System.out.println("start block is: "+sB);
       System.out.println("final block is: "+this.getFinalBlock(sB));
       System.out.println("");
       

       sB.setFirst(5);
       sB.setLast(6);
       System.out.println("start block is: "+sB);
       System.out.println("final block is: "+this.getFinalBlock(sB));
       System.out.println("");
       
       sB.setFirst(16);
       sB.setLast(17);
       System.out.println("start block is: "+sB);
       System.out.println("final block is: "+this.getFinalBlock(sB));
       System.out.println("");
       
       sB.setFirst(3);
       sB.setLast(3);
       System.out.println("start block is: "+sB);
       System.out.println("final block is: "+this.getFinalBlock(sB));
       System.out.println("");
       
       sB.setFirst(4);
       sB.setLast(18);
       System.out.println("start block is: "+sB);
       System.out.println("final block is: "+this.getFinalBlock(sB));
       System.out.println("");
       
     
       sB.setFirst(4);
       sB.setLast(4);
       System.out.println("start block is: "+sB);
       System.out.println("final block is: "+this.getFinalBlock(sB));
       System.out.println("");
       
       sB.setFirst(18);
       sB.setLast(18);
       System.out.println("start block is: "+sB);
       System.out.println("final block is: "+this.getFinalBlock(sB));
       System.out.println("");
       
       sB.setFirst(0);
       sB.setLast(0);
       System.out.println("start block is: "+sB);
       System.out.println("final block is: "+this.getFinalBlock(sB));
       System.out.println("");
       
       sB.setFirst(19);
       sB.setLast(19);
       System.out.println("start block is: "+sB);
       System.out.println("final block is: "+this.getFinalBlock(sB));
       System.out.println("");
       
  
       System.out.println("ifFirstRep: "+ifFirstRep);
       System.out.println("ifLastRep: "+ifLastRep);
       */
       
       for (int i = 0; i < callSize; i++) {
          nextCall = (Element)callList.get(i);
          procName = nextCall.getAttributeValue(PROCEDURE);
          prefVal = findProcedure(procName).getAttribute(PREFER);
          
          inNodeList = nextCall.getElementsByTagName(IN);
          outNodeList = nextCall.getElementsByTagName(OUT);
          
          inList = new ArrayList();
          outList = new ArrayList();
          
          for (int ii = 0; ii < inNodeList.size(); ii++) {
             nextData = (Element)inNodeList.get(ii);
             nextPar = nextData.getAttributeValue(PARAMETER);
             if (nextPar != null && !nextPar.equals("")) {
                inList.add(nextPar);
             }
          }
          
          for (int ii = 0; ii < outNodeList.size(); ii++) {
             nextData = (Element)outNodeList.get(ii);
             nextPar = nextData.getAttributeValue(PARAMETER);
             if (nextPar != null && !nextPar.equals("")) {
                outList.add(nextPar);
             }
          }
          
          System.out.println(""+i+". \t"+procName+"\t"+prefVal+"\t"+inList+"\t"+outList);
       }
    }
    
    
    /////////////////////////////////////////////////////////////////////////////////
    // THIS IS THE ORIGINAL METHOD USED FOR IDENTIFYING THE EXECUTE BLOCK
	/**
	 * The main function of the class.  This function tries to work out where the start
	 * and finish markers should go.  It can do this as long as there is at least one 
	 * ini and one fin preferer in the task, they are not adjacent, and that the only
	 * parameters being left in more than one block are those where they are started
	 * in the initialise block and are finished in the finalise block.  Once positions
	 * have been found, new &lt;mark&gt; elements are inserted into the usecase document
	 * in the appropriate places
	 *
     * @exception MediatorDomException If the usecase document should have unexpected elements
	 */
    private void scanInvocations_2() throws  MediatorDomException, SDOMException
    {
        List callList = execute.getElementsByTagName(CALL);
        int callSize = callList.size();
        int ini = -1;
        int fin = -1;
        int alt = -1;
        boolean okay = false;
        
        // look for last ini preferer
        for (int i = 0; i < callSize; i++)
        {
            Element iniCall = ((Element) callList.get(i));
			org.w3c.dom.Element iniElement = findProcedure(iniCall.getAttributeValue(PROCEDURE));

            if (! (iniElement != null))
            {
                //throw new MediatorDomException("PreferenceProcessor: Cannot find procedure referred in call element");
                throw new MediatorDomException(MediatorStrings.getString("PREFE_PROC_MEDI_DOM_EXCP_CANT_FIND_PROC_EL"));
            }
            
            if (iniElement.getAttribute(PREFER).equals(INI))
            {
                ini = i;
            }
        }
        
        // check we have an ini preferer
        if (ini < 0)
        {
            displayer.setStatus(MediatorStrings.getString("PREFE_PROC_SET_STATUS_CANT_FIND_PROC"));
            return;
        }

        // look for first fin preferer and alt fin preferer as first after ini
        for (int i = 0; i < callSize; i++)
        {
            int j = (callSize - 1) - i;
            
            Element finCall = ((Element) callList.get(j));
			org.w3c.dom.Element finElement = findProcedure(finCall.getAttributeValue(PROCEDURE));

            if (! (finElement != null))
            {
                throw new MediatorDomException(MediatorStrings.getString("PREFE_PROC_MEDI_DOM_EXCP_CANT_FIND_PROC_EL"));
            }
            
            if (finElement.getAttribute(PREFER).equals(FIN))
            {
                fin = j;
                
                if (fin > ini)
                {
                    alt = fin;
                }
            }
        }
        
        // check we have a fin preferer
        if (fin < 0)
        {
            displayer.setStatus(MediatorStrings.getString("PREFE_PROC_SET_STATUS_CANT_FIND_FIN"));
            return;
        }
        
        // check last ini preferer is before first fin preferer
        if (! (ini < fin))
        {
            displayer.setStatus(MediatorStrings.getString("PREFE_PROC_SET_STATUS_FIN_PREFERER"));
            // return;

            // check we have alt preferer
            if (alt < 0)
            {
                displayer.setStatus(MediatorStrings.getString("PREFE_PROC_SET_STATUS_CANT_FIND_FIN_INI"));
                return;
            }
            
            fin = alt;
        }
        
        // check last ini and fin are not adjacent
        if (! ((ini + 1) < fin))
        {
            displayer.setStatus(MediatorStrings.getString("PREFE_PROC_SET_STATUS_CANT_FIND_INI_FIN"));
            return;
        }

        // check that the proposed ini and fin are okay
        okay = true; //for now ...
        
        Hashtable iniHash = new Hashtable();
        Hashtable repHash = new Hashtable();
        Hashtable finHash = new Hashtable();
        
        Hashtable hash = null;
        
        for (int i = 0; i < callSize; i++)
        {
            if (! (i > ini))
            {
                hash = iniHash;
            }
            else
            if (! (i < fin))
            {
                hash = finHash;
            }
            else
            {
                hash = repHash;
            }
            
            Element callElement = (Element) callList.get(i);

            // scan data in elements for parameter intents
            List inList = callElement.getElementsByTagName(IN);
            
            for (int j = 0; j < inList.size(); j++)
            {
                Element inElement = (Element) inList.get(j);
                String parameter = inElement.getAttributeValue(PARAMETER);
                
                if (parameter != null && ! parameter.equals(""))
                {
                    String was = (String) hash.get(parameter);
                    
                    if (was != null)
                    {
                        if (was.equals(IN))
                        {
                            // it was in and it is in
                        }
                        else
                        if (was.equals(OUT))
                        {
                            // it was out so it is out
                        }
                        else // if (now.equals(INOUT))
                        {
                            // it was in then it was out so it is inout
                        }
                    }
                    else
                    {
                        hash.put(parameter, IN);
                    }
                }
            }

            // scan data out elements for parameter intents
            List outList = callElement.getElementsByTagName(OUT);

            for (int j = 0; j < outList.size(); j++)
            {
                Element outElement = (Element) outList.get(j);
                String parameter = outElement.getAttributeValue(PARAMETER);
                
                if (parameter != null && !parameter.equals(""))
                {
                    String was = (String) hash.get(parameter);
                    
                    if (was != null)
                    {
                        if (was.equals(IN))
                        {
                            // it was in and it is out so it is inout
                            hash.put(parameter, INOUT);
                        }
                        else
                        if (was.equals(OUT))
                        {
                            // it was out and it is out
                        }
                        else // if (now.equals(INOUT))
                        {
                            // it was in then it was out so it is inout
                        }
                    }
                    else
                    {
                        hash.put(parameter, OUT);
                    }
                }
            }
        }
        
        // there must be no parameter which is
        // either
        //     [in]out in rep
        //     and
        //     in[out] in fin
        // or
        //     [in]out in rep
        //     and
        //     [in]out in fin
        // or
        //     inout in rep
        
        for (Enumeration e = repHash.keys(); e.hasMoreElements(); /*!*/)
        {
            String parameter = (String) e.nextElement();
            String repIntent = (String) repHash.get(parameter);
            
            if (repIntent.endsWith(OUT))
            {
                String finIntent = (String) finHash.get(parameter);
                
                if (finIntent != null)
                {
                    if (finIntent.startsWith(IN))
                    {
                        displayer.setStatus(MediatorStrings.getString("PREFE_PROC_SET_STATUS_CANT_PLACE_MARKERS")+" " + parameter);
                    }
                }
            }
                
            if (repIntent.endsWith(OUT))
            {
                String iniIntent = (String) iniHash.get(parameter);

                if (iniIntent != null)
                {
                    if (iniIntent.endsWith(OUT))
                    {
                        displayer.setStatus(MediatorStrings.getString("PREFE_PROC_SET_STATUS_CANT_PLACE_MARKERS_REP")+" " + parameter);
                    }
                }
                
            }
            
            if (repIntent.equals(INOUT))
            {
                displayer.setStatus(MediatorStrings.getString("PREFE_PROC_SET_STATUS_CANT_PLACE_MARKERS_REP1")+" " + parameter);
                okay = false;                
            }
        }
        
        if (! okay)
        {
            return;
        }

        // delete marks found in the current document
        List markList = execute.getElementsByTagName(MARK);
        int length = markList.size();
        
        for ( int i=0; i<length; i++ )
        {
        	execute.removeChild( (Element)markList.get( 0 ) );
        }
        

        // insert start mark after last init
        Element startMark = usecase.createElement(MARK, null);
        startMark.setAttribute(TYPE, START);
        startMark.setAttribute(NAME, DEFAULT);
        execute.insertBefore(startMark, (Element)callList.get(ini + 1));

        // insert finsh mark before first fin
        Element finishMark = usecase.createElement(MARK, null);
        finishMark.setAttribute(TYPE, FINISH);
        finishMark.setAttribute(NAME, DEFAULT);
        execute.insertBefore(finishMark, (Element)callList.get(fin));

    }
}
