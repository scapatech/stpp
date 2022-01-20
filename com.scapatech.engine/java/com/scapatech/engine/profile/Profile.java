/*
 * @(#)Profile.java	1998/11/16
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Lyndon J Clarke.
 *
 */

package com.scapatech.engine.profile;

import java.util.*;

import com.scapatech.utils.ScapaProgressListener;
import com.scapatech.utils.ScapaProgressQuitException;

import com.scapatech.engine.utils.*;
import com.scapatech.engine.program.*;

/** Profile is the class used to describe an engine profile. This class and the other classes in
 * the profile package allow the consumer to decode a byte vector accepted from the engine. The
 * profile class maintains the historical hierarchy of profiled engine objects (profile objects)
 * since the system defined profile events which describe that hierarchy are well known. The profile
 * objects accepts a callback handler object (profile handler) which is invoked in order to deal
 * with user defined profile events. The complete profile event log is never stored in decoded
 * form for reasons of storage conservation (these puppies can get big).
 */

public class Profile
{
  private static final int TRACE_INITIALISE =       ( 0);
  private static final int TRACE_FINALISE =         ( 1);
  private static final int TRACE_SPAWN =            ( 2);
  private static final int TRACE_AWAIT =            ( 3);
  private static final int TRACE_START =            ( 4);
  private static final int TRACE_EXITS =            ( 5);
  private static final int TRACE_CREATE_VARIABLE =  ( 6);
  private static final int TRACE_DELETE_VARIABLE =  ( 7);
  private static final int TRACE_CREATE_SEMAPHORE = ( 8);
  private static final int TRACE_DELETE_SEMAPHORE = ( 9);
  private static final int TRACE_USERDEFINED =      (10);
  private static final int TRACE_USERMESSAGE =      (11);

  private static final int PROFILE_USING_EVENT_INDEXES = 1;
  private static final int PROFILE_USING_TIME_INDEXES = 2;

  private static final int INCREMENT_INITIALISED = 1;
  private static final int INCREMENT_FINALISED = -1;
  private static final int INCREMENT_NOTHING = 0;
  
  private static final boolean DEBUG = false;
  private static final boolean DEBUG_HEADER = false;
  private static final boolean DEBUG_BODY = false;


  public static final int PROFILE_TO_END = -1;

  /** IDENT_NULL is the notional identifier of the notional
   * null profile object which is the owner of all otherwise
   * unowned objects. One example of such an object is the
   * first spawn of an engine program.
   */

  public static final int IDENT_NULL = (-1);
  
  private ProfileHandler handler = null;
//  private Hashtable hashObjects = null;
  private HashMap hashObjects = null;

  private ArrayList bvIndexes = new ArrayList();

  private Bytevec bvec = null;

  private ScapaProgressListener progress = null;

  /** Constructs a new (empty) profile object
  */

  public Profile(ProfileHandler handler, Bytevec bv) throws ProfileException
  {
    this.handler = handler;
    this.bvec = bv;

//    hashObjects = new Hashtable();
    hashObjects = new HashMap();
  }
  
  /** Looks up a profile object by identifier. If the identifier is IDENT_NULL
   * returns null as the notional null profile object, which is the owner of 
   * profile objects which do not have a natural owner.
   * @param ident the identifier
   */
  
  public ProfileObject lookupObject(int ident)
  {
    if (ident != Profile.IDENT_NULL)
    {
        return (ProfileObject) hashObjects.get(new Integer(ident));
    }
    else
    {
        return null;
    }
  }

  /**
   * Used to set the current ProfileHandler
   * @param handler the new ProfileHandler for this Profile to work with
   */
  public void setProfileHandler (ProfileHandler handler) {
      this.handler = handler;
  }//end method

  /**
   * decode(bv) should be called before this method in order to make access faster
   * the method can skip over many events using the index tables of every 500 events built
   * up in the decode(bv) method.  If not, the method has to search through the entire Bytevec
   * to get the information.
   * @param startTime the time of the event to start the profiling at
   * @param endTime the time of the event to end the profiling at. PROFILE_TO_END = end
   */ 
  public void decodeSubsectionTime(long startTime, long endTime) throws ProfileException {
    decodeSubsection(0,0,startTime,endTime,PROFILE_USING_TIME_INDEXES);
  }//end method


  /**
   * decode(bv) should be called before this method in order to make access faster
   * the method can skip over many events using the index tables of every 500 events built
   * up in the decode(bv) method.  If not, the method has to search through the entire Bytevec
   * to get the information.
   * @param startIndex the index of the event to start the profiling at
   * @param endIndex the index of the event to end the profiling at. PROFILE_TO_END = end
   */ 
  public void decodeSubsectionEvent(int startIndex, int endIndex) throws ProfileException {
    decodeSubsection(startIndex,endIndex,0,0,PROFILE_USING_EVENT_INDEXES);
  }//end method
  
  /**
   * decode(bv) should be called before this method in order to make access faster
   * the method can skip over many events using the index tables of every 500 events built
   * up in the decode(bv) method.  If not, the method has to search through the entire Bytevec
   * to get the information.
   * @param startIndex the index of the event to start the profiling at
   * @param endIndex the index of the event to end the profiling at. "-1" = end
   */ 
  private void decodeSubsection(int startIndex, int endIndex, long startTime, long endTime, int method) throws ProfileException {

    if (DEBUG) {
        System.out.println("\n\nBeginning Decode Subsection");
        System.out.println("StartIndex = "+startIndex+", EndIndex = "+endIndex);
        System.out.println("StartTime = "+startTime+", EndTime = "+endTime);
        if (method == PROFILE_USING_EVENT_INDEXES) System.out.println("Profiling using Event Indexing...\n");
        if (method == PROFILE_USING_TIME_INDEXES) System.out.println("Profiling using Timestamp Indexing...\n");
    }//end if

    int quickIndex = 0;
    int quickRemainder = 0;
    int endLength = 0;

    BytevecIndex quickBVIndex;
    int bvpointer;
    
    if (DEBUG) {
        for ( int i = 0; i < bvIndexes.size(); i++) {
            quickBVIndex = (BytevecIndex) bvIndexes.get(i);
            System.out.println("Bytevec Index "+i+": Time "+quickBVIndex.time+", Pointer "+quickBVIndex.pointerindex+", Event "+quickBVIndex.eventindex);
        }//end for
    }//end if
    
    switch (method) {
        case PROFILE_USING_EVENT_INDEXES:    
    
            //The bvIndexes ArrayList stores the Bytevec pointer & timestamp etc for every 500th event
            //this enables quick traversal of very large profiles
            quickIndex = (int)startIndex/500;
            quickRemainder = startIndex%500;
    
            //Out of range, start index far too high
            if (quickIndex >= bvIndexes.size()) {
                throw new ProfileException("Start Index Too High - startIndex="+startIndex);
            }//end if
            
            //Get the number of events to traverse (the size of the subsection in events)
            endLength = endIndex - startIndex + quickRemainder;
            if (endIndex == PROFILE_TO_END) {
                endLength = -1;
            }//end if

            break;

        case PROFILE_USING_TIME_INDEXES:
            for (int i = 0; i < bvIndexes.size(); i++) {
                quickBVIndex = (BytevecIndex) bvIndexes.get(i);
                if (quickBVIndex.time > startTime) {
                    break;
                }//end if
                quickIndex = i;
            }//end while
            break;
        
        default:
            throw new ProfileException ("Profiling method not recognised, not event based, not time based - "+method);
    
    }//end switch  
    
    
    //Get the closest index before the start point
    quickBVIndex = (BytevecIndex) bvIndexes.get(quickIndex);

    //Get the Bytevec pointer value for this index
    bvpointer = quickBVIndex.pointerindex;
    
    //reset the  Profile Handler to remove all old Samples
    handler.reset();

    //reset the Bytevec
    try {
        bvec.reset();
    } catch (Exception e) {
        throw new ProfileException("Could not reset Bytevec");
    }//end try catch

    //@@
    if (DEBUG) {
        System.out.println("\nstartIndex "+startIndex);    
        System.out.print("quickIndex "+quickIndex);    
        System.out.println("quickRemainder "+quickRemainder);    
        //
        //System.out.println("Start Point = "+bvpointer);    
        //System.out.println("EndLength = "+endLength);    
    }//end if    
    
    /* decode the bytevec, passing nothing to the ProfileHandler until 
     * the correct event or time has been reached.
     * Then decode the bytevec as normal and finish at the specified event
     * or time, or at the end of the Bytevec if no time is specified
     */
    try {
        int nextp = bvpointer;
        bvec.setPointer(nextp);

        int initialised = 0;
        int finalised = 0;
    
        //Initially do not pass events to the profile summariser / handler
        boolean passToHandler = false;
        //only insert a single artificial start
        boolean notSetArtificialStartYet = true;
    
        int len = -1;
        int tag = -1;
        long tik = -1;
        long oldtik = -1;
    
        for (int count = 0; /*-*/; count++) {        
        
            oldtik = tik;
        
            if (method == PROFILE_USING_EVENT_INDEXES) {
                //The end of this requested subsection summary
                if (count == endLength) {
                    if (DEBUG) { 
                        System.out.print("Event Subprofile Finish: end of chosen subsection:  (Last Processed) ");
                        System.out.println("Time "+oldtik+", Event "+((quickIndex*500)+count-1));
                    }//end if
                    break;
                }//end if
            }//end if
                        
            
            len = (-1);
            tag = (-1);
            tik = (-1);
        
            if (bvec.getPointer() != nextp) {
                if (DEBUG) System.out.println("Bvec pointer = "+bvec.getPointer()+", Nextp = "+nextp);
                throw new ProfileException("Record boundary error near record " + count);
            }//end if
        
            /* This is the first attempted read from the Bytevec - this reads the tag 
             * of the message and thus determines the type of the next message in Bytevec.
             * If Bytevec has no more elements (EOF) but this loop has not terminated
             * (finalised != initialised) then this exception denotes the end of the
             * test profiling information and thus the end of this loop
             * This also means that the test was aborted.
             */
            try {
                len = bvec.decodeInt();
            } catch (ArrayIndexOutOfBoundsException x) {
                if (DEBUG) System.out.println("Subprofile Finish: end of Bytevec");
                break;
            }//end try catch
            tag = bvec.decodeInt();
            tik = bvec.decodeLong();

if (DEBUG) System.out.println("Current Event - "+tik+":"+startTime+" - Event:"+((quickIndex*500)+count));

            nextp = nextp + 16;
        
            if (len > 0) {
                nextp = nextp + len;
            }//end if
        
            // System.out.println("RECORD " + count + " SIGNATURE " + tag);

            if (!notSetArtificialStartYet) {
            if (method == PROFILE_USING_TIME_INDEXES &&
                endTime != PROFILE_TO_END) {
                //The end of this requested subsection summary
                if (tik > endTime) {
//System.out.print("NO ");
                    if (DEBUG) { 
                        System.out.print("Time Subprofile Finish: end of chosen subsection: (Last Processed) ");
                        System.out.println("Time "+oldtik+", Event "+((quickIndex*500)+count-1));
                        System.out.println("Timestamp "+tik+" bigger than EndTime "+endTime);
                    }//end if
                    passToHandler = false;
//@@                    break;
                }//end if
                if (tik < endTime) {
//System.out.print("YES      ");
//@@                    if (DEBUG) {
                    if (false) {
                        System.out.print("Time Subprofile Finish: end of chosen subsection: (Last Processed) ");
                        System.out.println("Time "+oldtik+", Event "+((quickIndex*500)+count-1));
                        System.out.println("Timestamp "+tik+" bigger than EndTime "+endTime);
                    }//end if
                    passToHandler = true;
//@@                    break;
                }//end if
            }//end if
            }//end if

            if (notSetArtificialStartYet) {

                switch (method) {
                    case PROFILE_USING_EVENT_INDEXES:
                        //When the correct event has been reached, start sending events
                        if (count == quickRemainder) {
                            //Create a fake "Start Sample" event
                            handler.artificialStartSample(tik,80085);
                            //Start passing events to the ProfileHandler / ProfileSummariser
                            passToHandler = true;
                            notSetArtificialStartYet = false;
//System.out.println("Starting Sample - time:"+tik+" Event:"+((quickIndex*500)+count));                            
                        }//end if
                        break;
                
                    case PROFILE_USING_TIME_INDEXES:
                        //When the correct timestamp has been reached, start sending events            
                        if (tik == startTime) {
                            //Create a fake "Start Sample" event
                            handler.artificialStartSample(tik,80085);
                            //Start passing events to the ProfileHandler / ProfileSummariser
                            passToHandler = true;
                            notSetArtificialStartYet = false;
//System.out.println("Starting Sample - time:"+tik+" Event:"+((quickIndex*500)+count));                            
                        }//end if
                        break;

                }//end switch
            }//end if

            //Switch on the tag of the event and call the relevant methods
            switchOnTag(tag, tik, bvec, passToHandler, (quickIndex*500)+count, true);
	    
    	}//end for
	
    } catch (BytevecException e) {
        throw new ProfileException("BytevecException: " + e.getMessage());
    }//end try catch

    //At the end of the artificial sample create an onUserdef(TAG_KET) event and create
    //an end sample event
    handler.artificialEndSample();
    
  }//end method
  

  /**
   * Used by the decode() and decodeSubsection() methods to switch on an event tag and
   * call the corresponding method.
   * @param tag the integer tag of the event
   * @param tik the timestamp of the event
   * @param bvec the Bytevec corresponding to and storing these events
   * @param passToHandler whether to pass these events on to the ProfileHandler / ProfileSummariser
   * @param count the number of the event
   */
  private int switchOnTag(int tag, long tik, Bytevec bvec, boolean passToHandler, int count, boolean filter) throws BytevecException, ProfileException
  {
      switch (tag)
      {
        //The creation of a Task
        case TRACE_INITIALISE:
            if (DEBUG_BODY) System.out.println("Trace create");        
            /* This has to be done here rather than in decode() otherwise in decodeSubsection
             * the Bytevec does not decode the int and gets out of sync
             */
            int ident = bvec.decodeInt();
            if (ident != IDENT_NULL) {
                return INCREMENT_INITIALISED;
            }//end if
            break;

	    //The deletion of a task
	    case TRACE_FINALISE:
            if (DEBUG_BODY) System.out.println("Task delete");        
            return INCREMENT_FINALISED;

    	//the creation of a spawn
	    case TRACE_SPAWN:
            if (DEBUG_BODY) System.out.println("Spawn create");        
            objectCreated((ProfileObject) (new ProfileSpawn()), tik, bvec, !filter);
	        break;
	                
    	//the deletion of a spawn
	    case TRACE_AWAIT:
            if (DEBUG_BODY) System.out.println("Spawn delete");        
            objectDeleted(tik, bvec, !filter);
	        break;
	                
    	//the creation of an agent?
	    case TRACE_START:
            if (DEBUG_BODY) System.out.println("Agent create");        
            objectCreated((ProfileObject) (new ProfileAgent()), tik, bvec, !filter);
	        break;
	               
    	//the deletion of an agent
	    case TRACE_EXITS:
            if (DEBUG_BODY) System.out.println("Agent delete");        
            objectDeleted(tik, bvec, !filter);
	        break;
	                
	    //the creation of the control variable    
    	case TRACE_CREATE_VARIABLE:
            if (DEBUG_BODY) System.out.println("Variable create");        
            objectCreated((ProfileObject) (new ProfileVariable()), tik, bvec, !filter);
	        break;
	                
	    //the deletion of the control variable
	    case TRACE_DELETE_VARIABLE:
            if (DEBUG_BODY) System.out.println("Variable delete");        
            objectDeleted(tik, bvec, !filter);
    	    break;
    	        
    	//the creation of a semaphore
	    case TRACE_CREATE_SEMAPHORE:
            if (DEBUG_BODY) System.out.println("Semaphore create");        
            objectCreated((ProfileObject) (new ProfileSemaphore()), tik, bvec, !filter);
	        break;
	            
	    //the deletion of a semaphore
	    case TRACE_DELETE_SEMAPHORE:
            if (DEBUG_BODY) System.out.println("Semaphore delete");        
            objectDeleted(tik, bvec, !filter);
	        break;
	               
	    //User defined message
	    //These need to be filtered sometimes when profiling subsections
	    //since they can mean many different things
	    case TRACE_USERDEFINED:
            if (DEBUG_BODY) System.out.println("Userdefined");        
	        userDefined(tik, bvec, passToHandler, filter);
	        break;
	                
	    //User message (API error etc)
    	case TRACE_USERMESSAGE:
            if (DEBUG_BODY) System.out.println("Usermessage");        
	        userMessage(tik, bvec, true);
	        break;
	                
	    default:
	        throw new ProfileException("Unknown record signature " + tag + " in profile record " + count);
      
      }//end switch
    
      return INCREMENT_NOTHING;
  }//end method

  
  /** Decodes a bytevec into a profile.
   */
  public void decode() throws ProfileException {
      try {
        decode(null);
      } catch (ScapaProgressQuitException e) {
          System.out.println("***Warning: Profile: decode(): ScapaProgressQuitException thrown illegally");
      }//end try catch
  }//end method
  
  /** Decodes a bytevec into a profile.
   * @param progress the progress listener to send progress information to
   */
  public void decode(ScapaProgressListener progress) throws ProfileException, ScapaProgressQuitException {

    this.progress = progress;
    
    int progress_report = -999;
    int progress_increment = 50000;

    if (progress != null) progress.newSection("Analysing Profile...",0,(int)(bvec.getSize()/1024),"k");

    handler.reset();

    try {
        bvec.reset();
    } catch (Exception e) {
        throw new ProfileException("Could not reset Bytevec");
    }//end try catch

    bvIndexes = new ArrayList();

    try {
        int nextp = 0;
        bvec.setPointer(nextp);

        int initialised = 0;
        int finalised = 0;
    
        int eventCount = 499;
        int eventPointer = -1;
    
        for (int count = 0; /*-*/; count++) {        
            if (progress != null) {
                if (progress_report < nextp) {
                    progress.incrementLoading((int)(nextp/1024),0);
                    progress_report += progress_increment;
                }//end if
            }//end if
            
            int len = (-1);
            int tag = (-1);
            long tik = (-1);
        
            if (bvec.getPointer() != nextp) {
                throw new ProfileException("Record boundary error near record " + count);
            }//end if
        
            eventCount++;
            eventPointer = bvec.getPointer();

            /* This is the first attempted read from the Bytevec - this reads the tag 
             * of the message and thus determines the type of the next message in Bytevec.
             * If Bytevec has no more elements (EOF) but this loop has not terminated
             * (finalised != initialised) then this exception denotes the end of the
             * test profiling information and thus the end of this loop
             * This also means that the test was aborted.
             */
            try {
                len = bvec.decodeInt();
            } catch (ArrayIndexOutOfBoundsException x) {
                if (DEBUG) System.out.println("There has been an abort, not all tasks were finalised");
                break;
            }//end try catch
            tag = bvec.decodeInt();
            tik = bvec.decodeLong();

            if (eventCount == 500) {
                if (DEBUG_HEADER) System.out.println("Timestamp = "+tik+", Event = "+count+", Pointer = "+eventPointer);
                bvIndexes.add(new BytevecIndex(tik,eventPointer,count));
                eventCount = 0;
            }//end if
            
            nextp = nextp + 16;
        
            if (len > 0) {
                nextp = nextp + len;
            }//end if
        
            //pass everything to the Profile Handler / Profile Summariser
            boolean passToHandler = true;

            //Switch on the tag of the event and call the relevant methods
            int increment = switchOnTag(tag, tik, bvec, passToHandler, count, false);
            
            if (increment == INCREMENT_INITIALISED) {
                initialised++;
                
            } else if (increment == INCREMENT_FINALISED) {
                if (initialised > 0) {
                    finalised++;
                }//end if
                
            }//end if

	        if (initialised > 0) {
    	        if (! (finalised < initialised)) { 
                    /* This is where the loop is terminated
                     * the termination is based on the finalised tasks being equal to the
                     * initialised tasks.
                     * this causes problems however if a profile is passed back with unterminated
                     * tasks.  For this reason the first call to decodeX in Bytevec for every 
                     * message tag is checked for exceptions (an exception denotes the end of the
                     * Bytevec information and thus the end of the test, finalised or not)
                     */
	                break;
	            }//end if
	        }//end if
    	}//end for
	
        if (progress != null) {
            progress.incrementLoading((int)(bvec.getSize()/1024),0);
        }//end if

    } catch (BytevecException e) {
        throw new ProfileException("BytevecException: " + e.getMessage());
    }//end try catch
      
  }//end method

  private void objectCreated(ProfileObject object, long tik, Bytevec bv, boolean invokeHandler) throws ProfileException, BytevecException
  {
      int ident = bv.decodeInt();
      int owner = bv.decodeInt();
      int symbol = bv.decodeInt();

      object.onCreate(tik, ident, owner, symbol);
      hashObjects.put(new Integer(ident), object);

      if (handler != null &&
          invokeHandler) {
        handler.onCreate(this, ident);
      }//end if
  }

  private void objectDeleted(long tik, Bytevec bv, boolean invokeHandler) throws ProfileException, BytevecException
  {
      int ident = bv.decodeInt();

      ProfileObject object = (ProfileObject) hashObjects.get(new Integer(ident));
      object.onDelete(tik);

      if (handler != null &&
          invokeHandler) {
        handler.onDelete(this, ident);
      }//end if
  }

  private void userDefined(long tik, Bytevec bv, boolean invokeHandler, boolean filter) throws ProfileException, BytevecException
  {
      int ident = bv.decodeInt();
      int bytes = bv.decodeInt();
      int n = 0;
      Vector values = null;
      
      if (bytes > 0)
      {
        n = bv.decodeInt();
        values = new Vector();

        // this for loop is just building (decoding) the array of values after the
        // user defined event
        for (int i = 0; i < n; i++)
        {
	        Object value = null;
        	
	        int type = bv.decodeInt();
    	    
	        // System.out.println("VALUE " + i + " OF " + n + " SIGNATURE " + type);
            	
	        switch (type)
	        {
	            case Program.SE_BYTE_T:
	                value = new Byte(bv.decodeByte());
	                break;
	            case Program.SE_SHORT_T:
	                value = new Short(bv.decodeShort());
	                break;
	            case Program.SE_INT_T:
	                value = new Integer(bv.decodeInt());
	                break;
	            case Program.SE_LONG_T:
	                value = new Long(bv.decodeLong());
	                break;
	            case Program.SE_FLOAT_T:
	                value = new Float(bv.decodeFloat());
	                break;
	            case Program.SE_DOUBLE_T:
	                value = new Double(bv.decodeDouble());
	                break;
	            case Program.SE_STRING_T:
	                value = bv.decodeString();
	                break;
	            default:
	                throw new ProfileException("Unknown type signature " + type + " in record");
	        }
        	
  	        values.addElement(value);
        }
      }

      /* Heres the important part - the Profile has decoded the values and turned the Userdefined
       * event into a proper set of Java datatypes.  this information is passed on to the Profile
       * Summariser to summarise
       */
      if (handler != null &&
          invokeHandler) {

          /* if requested, filter out all smple start and end information
           * this also filters out shifts in the INITIALISE, EXECUTE and FINALISE
           * states but this is dealt with inside ProfileSummariser
           */
          if (values != null &&
              values.size() > 0 &&
              filter) {  
            if (values.elementAt(0).equals("<")) {
                return;
//                System.out.println("Filtered out TAG BRA");
            }
            if (values.elementAt(0).equals(">")) {
                return;
//                System.out.println("Filtered out TAG KET");
            }
          }//end if

      if (DEBUG_BODY) System.out.println("\tUserdefined ident="+ident+" values="+values);

          handler.onUserdef(this, ident, tik, values);
      }//end if
  }//end method
  
  
  private void userMessage(long tik, Bytevec bv, boolean invokeHandler) throws ProfileException, BytevecException 
  {
      //get the identifier for this userMessage and the number of bytes in the 
      //message string
      int ident = bv.decodeInt();
//      System.out.println("Identifier = "+ident);
      String value = bv.decodeString();
//      System.out.println("String message = "+value);
      
      if (DEBUG_BODY) System.out.println("\tUsermessage ident="+ident+" value="+value);
      
      if (handler != null &&
          invokeHandler) {
        //pass this userMessage event to the ProfileHandler
        handler.onUsermessage(this, ident, tik, value);
      }//end if

      //Debugging information only - to be removed after testing
  }

  private class BytevecIndex {
    
      public BytevecIndex (long t, int p, int e) {
          time = t;
          pointerindex = p;
          eventindex = e;
      }//end constructor
    
      long time;
      int pointerindex;
      int eventindex;
  }//end class

}
