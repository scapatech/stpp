/*
 * @(#)ProfileHandler.java	1998/11/16
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Lyndon J Clarke.
 *
 */

package com.scapatech.engine.profile;

import java.util.*;

/** The ProfileHandler interface should be implemented by a custom profile handler object.
 */

public interface ProfileHandler
{
  /**
   * Used to reset the handler to a state where it can resample a Profile or
   * some subsection of a Profile.  This means that any statistical information
   * should be reset but information on the structure of the test etc should
   * be retained.
   */
  public void reset();

  /**
   * Create a fake Profile Sample Start
   * @param fakeTime the timestamp to have this profile sample begin at
   * @param fakeSampleNumber the number to serve as an identifier for this sample
   */
  public void artificialStartSample(long fakeTime, int fakeSampleNumber);

  /**
   * Create a fake Profile Sample End
   */
  public void artificialEndSample();
    
    
  /** Called whenever a profile object is created. This method will often be
   * a no-op at the moment since the profile maintains the history of the
   * profile object hierarchy.
   * @param profile the profile within which the object is created
   * @param the object identifier of the created object
   */
   
  public void onCreate(Profile profile, int ident) throws ProfileException;

  /** Called whenever a profile object is updated. This method will always be
   * a no-op at the moment since the profile does not contain object update
   * records.
   * @param profile the profile within which the object is updated
   * @param the object identifier of the updated object
   */  
  
  public void onUpdate(Profile profile, int ident) throws ProfileException;

  /** Called whenever a profile object is deleted. This method will often be
   * a no-op at the moment since the profile maintains the history of the
   * profile object hierarchy.
   * @param profile the profile within which the object is created
   * @param the object identifier of the deleted object
   */  
  
  public void onDelete(Profile profile, int ident) throws ProfileException;

  /** Called whenever a user defined profile event is decoded.
   * @param profile the profile within which the object is created
   * @param the identifier of the profile object which generated the 
   * user defined event (either an agent object or the null object)
   * @param timestamp the timestamp of the event
   * @param values the vector of values within the user defined event
   */  
  
  public void onUserdef(Profile profile, int ident, long timestamp, Vector values) throws ProfileException;

  /** Called whenever a user message event is decoded.
   * @param profile the profile within which the object is created
   * @param the identifier of the profile object which generated the 
   * user defined event (either an agent object or the null object)
   * @param timestamp the timestamp of the event
   * @param values the string value within the user message event
   */  
  
  public void onUsermessage(Profile profile, int ident, long timestamp, String value) throws ProfileException;

}
