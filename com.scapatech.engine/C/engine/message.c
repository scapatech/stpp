
/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1998
 *
 * Component: ScaPA Engine
 * Overview:  Implementation of messages
 * Authors:   Lyndon J. Clarke (LJC)
 * Revisions: 1998/08/04 LJC Outline Implementation
 *
 ***********************************************************************/

#include "engine.h"

/***********************************************************************
 * Function: MessageSend
 * Purpose: send one message on one channel
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int MessageSend(SE_XChannel *channel, Message *message)
{
  int okay; 
  unsigned int headlength;

  headlength = message->head.len;

  MessageTailToNeutral(message);

  MessageToNeutral(message);
  
  if ((okay = SE_XChannelSend(channel, (void *)message, MESSAGE_BYTE_MINIM)) != SUCCESS)
  {
      DEBUGF(("ChannelSend failed [%X]\n", okay));
      return okay;
  }
    
  if (headlength > MESSAGE_BYTE_MINIM)
//  if (message->head.len > MESSAGE_BYTE_MINIM)
  {
    if ((okay = SE_XChannelSend(channel, (void *)((SE_XBYTE *)message + MESSAGE_BYTE_MINIM),
                            (headlength - MESSAGE_BYTE_MINIM))) != SUCCESS)
//    if ((okay = SE_XChannelSend(channel, (void *)((SE_XBYTE *)message + MESSAGE_BYTE_MINIM),
//                            (message->head.len - MESSAGE_BYTE_MINIM))) != SUCCESS)
    {
      DEBUGF(("ChannelSend failed [%X]\n", okay));
      return okay;
    }
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: MessageRecv
 * Purpose: recv one message on one channel
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int MessageRecv(SE_XChannel *channel, Message *message)
{
  int okay;

  if ((okay = SE_XChannelRecv(channel, (void *)message, MESSAGE_BYTE_MINIM)) != SUCCESS)
  {
    DEBUGF(("ChannelRecv failed [%X]\n", okay));
    return okay;
  }

  MessageToNative(message);
  
  MessageTailToNative(message);
  
  if (message->head.len > MESSAGE_BYTE_MINIM)
  {
    if ((okay = SE_XChannelRecv(channel, (void *)((SE_XBYTE *)message + MESSAGE_BYTE_MINIM),
                            (message->head.len - MESSAGE_BYTE_MINIM))) != SUCCESS)
    {
      DEBUGF(("ChannelRecv failed [%X]\n", okay));
      return okay;
    }
  }

  return SUCCESS;
}

/***********************************************************************
 * Function: MessageCopy
 * Purpose: copies one message between disjoint buffers
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int MessageCopy(Message *dst, Message *src)
{
  (void) memcpy(dst, src, src->head.len);

  return SUCCESS;
}

/***********************************************************************
 * Function: MessageTestNative
 * Purpose: does a weak (not guarenteed) test to see if a message is native
 * will not always return FAILURE when it should, will always return
 * SUCCESS when it should.
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int MessageTestNativeWeak(Message *src)
{
  SE_XUINT16 type;
  type = src->head.type & MESSAGE_CLASS;
  if (type != MESSAGE_CONTROL &&
      type != MESSAGE_REQUEST &&
      type != MESSAGE_RESPOND &&
      type != MESSAGE_NOTIFY) {
    return FAILURE;
  }//end if
  return SUCCESS;
}

/***********************************************************************
 * Function: MessageTestNativeStrong
 * Purpose: does a thorough test to see if a message is native
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int MessageTestNativeStrong(Message *src)
{
  SE_XUINT16 type = src->head.type & MESSAGE_CLASS;
  SE_XUINT16 msg = src->head.type & 0x00FF;

  if (type == MESSAGE_CONTROL)
  {
    if (msg <= 0x05) {
      return SUCCESS;
    } else {
      return FAILURE;
    }
  } 
  else if (type == MESSAGE_REQUEST)
  {
    if (msg <= MESSAGE_REQUEST_MAX) {
      return SUCCESS;
    } else {
      return FAILURE;
    }
  } 
  else if (type == MESSAGE_RESPOND)
  {
    if (msg <= MESSAGE_RESPOND_MAX) {
      return SUCCESS;
    } else {
      return FAILURE;
    }
  } 
  else if (type == MESSAGE_NOTIFY)
  {
    if (msg <= MESSAGE_NOTIFY_MAX) {
      return SUCCESS;
    } else {
      return FAILURE;
    }
  } 
  else 
  {
    return FAILURE;
  }
}

/***********************************************************************
 * Function: MessageToNeutral
 * Purpose: converts a message to a neutral message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int MessageToNeutral(Message *src)
{
  if (MessageTestNativeStrong(src) == FAILURE) {
    DEBUGF(("Non-neutral message passed to MessageToNeutral %04X\n",src->head.type));
  }

  SE_XDTShortToNeutral(&src->head.len);
  SE_XDTShortToNeutral(&src->head.type);
  SE_XDTIntToNeutral(&src->head.ident);
    
  SE_XDTIntToNeutral(&src->pad1);
  SE_XDTIntToNeutral(&src->pad2);
    
  if (src->head.type == MESSAGE_REQUEST_AGENT_SPAWN) {
    RequestAgentSpawn* rc = (RequestAgentSpawn*) src;
    SE_XDTShortToNeutral(&rc->flags);
    SE_XDTShortToNeutral(&rc->count);
  } else {
    SE_XDTIntToNeutral(&src->pad3);
  }//end if
  
  SE_XDTIntToNeutral(&src->pad4);

    
  return SUCCESS;
}

/***********************************************************************
 * Function: MessageToNative
 * Purpose: converts a message to a neutral message
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int MessageToNative(Message *src)
{
  SE_XDTShortToNative(&src->head.len);
  SE_XDTShortToNative(&src->head.type);
  SE_XDTIntToNative(&src->head.ident);
    
  SE_XDTIntToNative(&src->pad1);
  SE_XDTIntToNative(&src->pad2);
  
  if (src->head.type == MESSAGE_REQUEST_AGENT_SPAWN) {
    RequestAgentSpawn* rc = (RequestAgentSpawn*) src;
    SE_XDTShortToNative(&rc->flags);
    SE_XDTShortToNative(&rc->count);
  } else {
    SE_XDTIntToNative(&src->pad3);
  }//end if
  
  SE_XDTIntToNative(&src->pad4);
    
  if (MessageTestNativeStrong(src) == FAILURE) {
    DEBUGF(("Non-native message passed to MessageToNative %04X\n",src->head.type));
  }

  return SUCCESS;
}


/***********************************************************************
 * Function: MessageTailToNeutral
 * Purpose: converts a message tail to a neutral, the rest of the message
 * is assumed to be native
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int MessageTailToNeutral(Message *src)
{
  SE_XSHORT type;
  SE_XLONG alignfix;
  
  if (MessageTestNativeStrong(src) == FAILURE) {
    DEBUGF(("Non-native message passed to MessageTailToNeutral %04X\n",src->head.type));
  }

  type = SE_XDTShortToAligned((SE_SHORT*)&alignfix,&src->head.type);

  //
  // Not all messages have tails or have tails that must be converted
  //
  switch (type)
  {
    case MESSAGE_CONTROL_VARIABLE_UPDATE:
    {
      ControlVariableUpdate* con = (ControlVariableUpdate*)src;
      switch (con->type)
      {
        case SE_SHORT_T:
          SE_XDTShortToNeutral(src->tail);
          break;
        case SE_INT_T:
          SE_XDTIntToNeutral(src->tail);
          break;
        case SE_FLOAT_T:
          SE_XDTFloatToNeutral(src->tail);
          break;
        case SE_DOUBLE_T:
          SE_XDTDoubleToNeutral(src->tail);
          break;
        case SE_LONG_T:
          SE_XDTLongToNeutral(src->tail);
          break;
        case SE_STRING_T:
          //hmm
          break;
      }
      break;
    }
    case MESSAGE_RESPOND_SEMAPHORE_FETCH:
    {
      //follow through
    }
    case MESSAGE_RESPOND_VARIABLE_FETCH:
    {
      //follow through
    }
    case MESSAGE_NOTIFY_VARIABLE_UPDATE:
    {
      //follow through
    }
    case MESSAGE_REQUEST_SEMAPHORE_STORE:
    {
      //follow through
    }
    case MESSAGE_RESPOND_VARIABLE_FETCHADD:
    {
      //follow through
    }
    case MESSAGE_REQUEST_VARIABLE_FETCHADD:
    {
      //follow through
    }
    case MESSAGE_REQUEST_VARIABLE_STORE:
    {
      RequestVariableStore* req = (RequestVariableStore*)src;
      switch (req->type)
      {
        case SE_SHORT_T:
          SE_XDTShortToNeutral(src->tail);
          break;
        case SE_INT_T:
          SE_XDTIntToNeutral(src->tail);
          break;
        case SE_FLOAT_T:
          SE_XDTFloatToNeutral(src->tail);
          break;
        case SE_DOUBLE_T:
          SE_XDTDoubleToNeutral(src->tail);
          break;
        case SE_LONG_T:
          SE_XDTLongToNeutral(src->tail);
          break;
        case SE_STRING_T:
          //hmm
          break;
      }
      break;
    }
    default:
	{
      //do nothing
	}
  }
  
  return SUCCESS;
}

/***********************************************************************
 * Function: MessageTailToNative
 * Purpose: converts a message tail to native, the rest of the message
 * is assumed to be native
 * Parameters: <list of types, names, and short semantics>
 * Returns: <type and semantics of return value>
 ***********************************************************************/

int MessageTailToNative(Message *src)
{
  SE_XSHORT type;
  SE_XLONG alignfix;
  
  if (MessageTestNativeStrong(src) == FAILURE) {
    DEBUGF(("Non-native message passed to MessageTailToNative %04X\n",src->head.type));
  }
  type = SE_XDTShortToAligned((SE_SHORT*)&alignfix,&src->head.type);

  //
  // Not all messages have tails or have tails that must be converted
  //
  switch (type)
  {
    case MESSAGE_CONTROL_VARIABLE_UPDATE:
    {
      ControlVariableUpdate* con = (ControlVariableUpdate*)src;
      switch (con->type)
      {
        case SE_SHORT_T:
          SE_XDTShortToNative(src->tail);
          break;
        case SE_INT_T:
          SE_XDTIntToNative(src->tail);
          break;
        case SE_FLOAT_T:
          SE_XDTFloatToNative(src->tail);
          break;
        case SE_DOUBLE_T:
          SE_XDTDoubleToNative(src->tail);
          break;
        case SE_LONG_T:
          SE_XDTLongToNative(src->tail);
          break;
        case SE_STRING_T:
          //hmm
          break;
      }
      break;
    }
    case MESSAGE_RESPOND_SEMAPHORE_FETCH:
    {
      //follow through
    }
    case MESSAGE_RESPOND_VARIABLE_FETCH:
    {
      //follow through
    }
    case MESSAGE_NOTIFY_VARIABLE_UPDATE:
	{
      //follow through
	}
    case MESSAGE_REQUEST_SEMAPHORE_STORE:
    {
      //follow through
    }
    case MESSAGE_RESPOND_VARIABLE_FETCHADD:
    {
      //follow through
    }
    case MESSAGE_REQUEST_VARIABLE_FETCHADD:
    {
      //follow through
    }
    case MESSAGE_REQUEST_VARIABLE_STORE:
    {
      RequestVariableStore* req = (RequestVariableStore*)src;
      switch (req->type)
      {
        case SE_SHORT_T:
          SE_XDTShortToNative(src->tail);
          break;
        case SE_INT_T:
          SE_XDTIntToNative(src->tail);
          break;
        case SE_FLOAT_T:
          SE_XDTFloatToNative(src->tail);
          break;
        case SE_DOUBLE_T:
          SE_XDTDoubleToNative(src->tail);
          break;
        case SE_LONG_T:
          SE_XDTLongToNative(src->tail);
          break;
        case SE_STRING_T:
          //hmm
          break;
      }
      break;
    }
    default:
	{
      //do nothing
	}
  }
  
  return SUCCESS;
}



