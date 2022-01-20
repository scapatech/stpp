/*
 * @(#)ProfileObject.java	1998/11/16
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Lyndon J Clarke.
 *
 */

package com.scapatech.engine.profile;

/** Object is the abstract class used to describe an abstract profile object. Consumers
 * should test a profile object as an instance of the subclasses of profile object.
 */

public abstract class ProfileObject
{
    int ident = (-1);
    int owner = (-1);
    int symbol = (-1);
    long created = (-1);
    long deleted = (-1);

  /** Constructor of a future (not yet created or deleted) profile object
   */

    public ProfileObject() throws ProfileException
    {
    }

  /** Returns the identifier of this profile object, which is unique among all objects
   * in the profile.
   */

    public int getIdent() throws ProfileException
    {
      return ident;
    }

  /** Returns the identifier of the owner of this profile object. The owner is
   * another profile object which can be found using the lookupObject method of
   * Profile.
   */

    public int getOwner() throws ProfileException
    {
      return owner;
    }

  /** Returns the symbol of this profile object, which we guess will be an index into
   * a program symbol table.
   */

    public int getSymbol() throws ProfileException
    {
      return symbol;
    }

  /** Returns the timestamp of creation.
   */

    public long getCreated() throws ProfileException
    {
      return created;
    }

  /** Returns the timestamp of deletion.
   */

    public long getDeleted() throws ProfileException
    {
      return deleted;
    }

  /** Called on creation of the profile object, for use in the profile package.
   * @param timestamp the creation timestamp
   * @param owner the identifier of the owner (creator) of this profile object
   * @param the symbol of this profile object which we guess will be an index into a program symbol table
   */

    protected void onCreate(long timestamp, int ident, int owner, int symbol) throws ProfileException
    {
      this.created = created;

      this.owner = owner;
      this.symbol = symbol;
    }

  /** Called on deletion of the profile object, for use in the profile package.
   * @param timestamp the deletion timestamp
   */

    protected void onDelete(long timestamp) throws ProfileException
    {
      this.deleted = deleted;
    }
}
