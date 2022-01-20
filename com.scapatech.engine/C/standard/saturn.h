#ifndef __SATURN_H__
#define __SATURN_H__

/*----------------------------------------------------------------------
 * saturn
 *----------------------------------------------------------------------*/

#include <stdlib.h>
#include <stdio.h>
#include <string.h>

#include "component.h"

#define SATURN_NIL (0)
#define SATURN_VP  (1)

#define SATURN_SUCCESS       (0)

#define SATURN_ERROR_METHOD  (0XF00000)
#define SATURN_ERROR_UNKNOWN (0XF00001)

#define SATURN_ERROR_NIL     (0X100000)
#define SATURN_ERROR_VP      (0X200000)

#ifndef TRUE
#define TRUE (1)
#endif
#ifndef FALSE
#define FALSE (0)
#endif
#ifndef NONE
#define NONE (-1)
#endif

SE_INT SE_ComponentInitaliseProcedure(SE_HANDLE *handle, SE_INT method, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments);

SE_INT SE_ComponentExecuteProcedure(SE_HANDLE *handle, SE_INT method, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments);

SE_INT SE_ComponentFinaliseProcedure(SE_HANDLE *handle, SE_INT method, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments);

SE_INT SE_ConvertNativeBlock(SE_XBYTE* special);

/*----------------------------------------------------------------------
 * NIL
 *----------------------------------------------------------------------*/

/* nothing */

/*----------------------------------------------------------------------
 * VP
 *----------------------------------------------------------------------*/

/*----------------------------------------
 * operation, operand, directive codes
 *----------------------------------------*/

#define VP_VOPERAND   (0X0000)
#define VP_VOPERATION (0X1000)
#define VP_VDIRECTIVE (0X2000)

/*----------------------------------------
 * simple ops, polymorphs
 *----------------------------------------*/

#define VP_VOPERATION_NOOP   ((VP_VOPERATION) | (0X00))
#define VP_VOPERATION_NULL   ((VP_VOPERATION) | (0X01))
#define VP_VOPERATION_COPY   ((VP_VOPERATION) | (0X02))
#define VP_VOPERATION_CAST   ((VP_VOPERATION) | (0X03))

/*----------------------------------------
 * number ops
 *----------------------------------------*/

#define VP_VOPERATION_ADD       ((VP_VOPERATION) | (0X10))
#define VP_VOPERATION_SUB       ((VP_VOPERATION) | (0X11))
#define VP_VOPERATION_MUL       ((VP_VOPERATION) | (0X12))
#define VP_VOPERATION_DIV       ((VP_VOPERATION) | (0X13))
#define VP_VOPERATION_REM       ((VP_VOPERATION) | (0X14))
#define VP_VOPERATION_NEG       ((VP_VOPERATION) | (0X15))

/*----------------------------------------
 * bit ops
 *----------------------------------------*/

#define VP_VOPERATION_SHIFT     ((VP_VOPERATION) | (0X20))
#define VP_VOPERATION_AND       ((VP_VOPERATION) | (0X21))
#define VP_VOPERATION_OR        ((VP_VOPERATION) | (0X22))
#define VP_VOPERATION_XOR       ((VP_VOPERATION) | (0X23))
#define VP_VOPERATION_NOT       ((VP_VOPERATION) | (0X24))

/*----------------------------------------
 * string ops
 *----------------------------------------*/

#define VP_VOPERATION_CAT       ((VP_VOPERATION) | (0X30))

/*----------------------------------------
 * compare ops, polymorphs
 *----------------------------------------*/

#define VP_VOPERATION_EQ  ((VP_VOPERATION) | (0X40))
#define VP_VOPERATION_GT  ((VP_VOPERATION) | (0X41))
#define VP_VOPERATION_LT  ((VP_VOPERATION) | (0X42))
#define VP_VOPERATION_GE  ((VP_VOPERATION) | (0X43))
#define VP_VOPERATION_LE  ((VP_VOPERATION) | (0X44))
#define VP_VOPERATION_NEQ ((VP_VOPERATION) | (0X45))

/*----------------------------------------
 * flow ops
 *----------------------------------------*/

#define VP_VOPERATION_JUMP ((VP_VOPERATION) | (0X50))
#define VP_VOPERATION_SKIP ((VP_VOPERATION) | (0X51))

/*----------------------------------------
 * procedure, argument ops
 *----------------------------------------*/

#define VP_VOPERATION_CALL      ((VP_VOPERATION) | (0X60))
#define VP_VOPERATION_RET       ((VP_VOPERATION) | (0X61))

/*----------------------------------------
 * misc ops
 *----------------------------------------*/

#define VP_VOPERATION_UNIFORM   ((VP_VOPERATION) | (0X70))
#define VP_VOPERATION_NORMAL    ((VP_VOPERATION) | (0X71))
#define VP_VOPERATION_DEBUG     ((VP_VOPERATION) | (0X72))

/*----------------------------------------
 * engine ops
 *----------------------------------------*/

#define VP_VOPERATION_INDEX     ((VP_VOPERATION) | (0X80))
#define VP_VOPERATION_TRACE     ((VP_VOPERATION) | (0X81))
#define VP_VOPERATION_READTIMER ((VP_VOPERATION) | (0X82))
#define VP_VOPERATION_WAITTIMER ((VP_VOPERATION) | (0X83))
#define VP_VOPERATION_FETCH     ((VP_VOPERATION) | (0X84))
#define VP_VOPERATION_STORE     ((VP_VOPERATION) | (0X85))
#define VP_VOPERATION_SIGNAL    ((VP_VOPERATION) | (0X86))
#define VP_VOPERATION_WAIT      ((VP_VOPERATION) | (0X87))
#define VP_VOPERATION_ATTACH    ((VP_VOPERATION) | (0X88))
#define VP_VOPERATION_DETACH    ((VP_VOPERATION) | (0X89))
#define VP_VOPERATION_CREATE    ((VP_VOPERATION) | (0X8A))
#define VP_VOPERATION_DELETE    ((VP_VOPERATION) | (0X8B))
#define VP_VOPERATION_PRINT     ((VP_VOPERATION) | (0X8D))
#define VP_VOPERATION_TRACEH     ((VP_VOPERATION) | (0X8E))

/*----------------------------------------
 * operands
 *----------------------------------------*/

#define VP_VOPERAND_BYTE                ((VP_VOPERAND) | (0X01))
#define VP_VOPERAND_SHORT               ((VP_VOPERAND) | (0X02))
#define VP_VOPERAND_INT                 ((VP_VOPERAND) | (0X03))
#define VP_VOPERAND_FLOAT               ((VP_VOPERAND) | (0X04))

#define VP_VOPERAND_CONSTANT            ((VP_VOPERAND) | (0X05))
#define VP_VOPERAND_MANIFEST            ((VP_VOPERAND) | (0X06))
#define VP_VOPERAND_VREGISTER           ((VP_VOPERAND) | (0X07))

#define VP_VOPERAND_CONSTANT_VREGISTER  ((VP_VOPERAND) | (0X57))
#define VP_VOPERAND_MANIFEST_VREGISTER  ((VP_VOPERAND) | (0X67))
#define VP_VOPERAND_VREGISTER_VREGISTER ((VP_VOPERAND) | (0X77))

/*----------------------------------------
 * directives
 *----------------------------------------*/

#define VP_VDIRECTIVE_VREGISTER        ((VP_VDIRECTIVE) | (0X00))
#define VP_VDIRECTIVE_VLABEL           ((VP_VDIRECTIVE) | (0X01))
#define VP_VDIRECTIVE_VEND             ((VP_VDIRECTIVE) | (0X02))

/*----------------------------------------
 * register indicator flags
 *----------------------------------------*/

#define VP_VREGISTER_VARGUMENT         (0X8000)

/*----------------------------------------
 * register vx magic values (negative)
 *----------------------------------------*/

#define VP_VREGISTER_VX_UNKNOWN        (SE_XINT_MIN)

/*----------------------------------------
 * limits
 *----------------------------------------*/

#define VP_VREGISTER_LIMIT             (0X7FFF)
//#define VP_VOPERAND_LIMIT              (0X1F)
// Limit extended for clustering
#define VP_VOPERAND_LIMIT              (0XFF)

/*----------------------------------------
 * errors
 *----------------------------------------*/

#define VP_SUCCESS            (SATURN_SUCCESS)
#define VP_ERROR_PROCEDURE    ((SATURN_ERROR_VP) + (0X0000))
#define VP_ERROR_VREGISTER    ((SATURN_ERROR_VP) + (0X0001))
#define VP_ERROR_VOPERATION   ((SATURN_ERROR_VP) + (0X0002))
#define VP_ERROR_VOPERAND     ((SATURN_ERROR_VP) + (0X0003))
#define VP_ERROR_VARGUMENT    ((SATURN_ERROR_VP) + (0X0004))
#define VP_ERROR_OVERFLOW     ((SATURN_ERROR_VP) + (0X0005))
#define VP_ERROR_UNKNOWN      ((SATURN_ERROR_VP) + (0X0006))
#define VP_ERROR_VOPERAND_LIMIT_EXCEEDED   ((SATURN_ERROR_VP) + (0X0007))
#define VP_ERROR_VOPERAND_UNRECOGNISED_TYPE ((SATURN_ERROR_VP) + (0X0008))
#define VP_ERROR_VOPERAND_UNRECOGNISED_OPERAND_TYPE ((SATURN_ERROR_VP) + (0X0009))
#define VP_ERROR_VOPERAND_VPNOOP ((SATURN_ERROR_VP) + (0X000A))
#define VP_ERROR_VOPERAND_VPNULL ((SATURN_ERROR_VP) + (0X000B))
#define VP_ERROR_VOPERAND_VPCOPY ((SATURN_ERROR_VP) + (0X000C))
#define VP_ERROR_VOPERAND_VPCAST ((SATURN_ERROR_VP) + (0X000D))
#define VP_ERROR_VOPERAND_VPADD ((SATURN_ERROR_VP) + (0X000E))
#define VP_ERROR_VOPERAND_VPSUB ((SATURN_ERROR_VP) + (0X000F))
#define VP_ERROR_VOPERAND_VPMUL ((SATURN_ERROR_VP) + (0X0010))
#define VP_ERROR_VOPERAND_VPDIV ((SATURN_ERROR_VP) + (0X0011))
#define VP_ERROR_VOPERAND_VPREM ((SATURN_ERROR_VP) + (0X0012))
#define VP_ERROR_VOPERAND_VPNEG ((SATURN_ERROR_VP) + (0X0013))
#define VP_ERROR_VOPERAND_VPEQ ((SATURN_ERROR_VP) + (0X0014))
#define VP_ERROR_VOPERAND_VPNEQ ((SATURN_ERROR_VP) + (0X0015))
#define VP_ERROR_VOPERAND_VPGT ((SATURN_ERROR_VP) + (0X0016))
#define VP_ERROR_VOPERAND_VPLT ((SATURN_ERROR_VP) + (0X0017))
#define VP_ERROR_VOPERAND_VPGE ((SATURN_ERROR_VP) + (0X0018))
#define VP_ERROR_VOPERAND_VPLE ((SATURN_ERROR_VP) + (0X0019))
#define VP_ERROR_VOPERAND_VPSHIFT ((SATURN_ERROR_VP) + (0X001A))
#define VP_ERROR_VOPERAND_VPAND ((SATURN_ERROR_VP) + (0X001B))
#define VP_ERROR_VOPERAND_VPOR ((SATURN_ERROR_VP) + (0X001C))
#define VP_ERROR_VOPERAND_VPXOR ((SATURN_ERROR_VP) + (0X001D))
#define VP_ERROR_VOPERAND_VPNOT ((SATURN_ERROR_VP) + (0X001E))
#define VP_ERROR_VOPERAND_VPJUMP ((SATURN_ERROR_VP) + (0X001F))
#define VP_ERROR_VOPERAND_VPSKIP ((SATURN_ERROR_VP) + (0X0020))
#define VP_ERROR_VOPERAND_VPRT ((SATURN_ERROR_VP) + (0X0021))
#define VP_ERROR_VOPERAND_VPWT ((SATURN_ERROR_VP) + (0X0022))
#define VP_ERROR_VOPERAND_VPINDEX ((SATURN_ERROR_VP) + (0X0023))
#define VP_ERROR_VOPERAND_VPUNIFORM ((SATURN_ERROR_VP) + (0X0024))
#define VP_ERROR_VOPERAND_VPNORMAL ((SATURN_ERROR_VP) + (0X0025))
#define VP_ERROR_VOPERAND_VPCALL ((SATURN_ERROR_VP) + (0X0026))
#define VP_ERROR_VOPERAND_VPRET ((SATURN_ERROR_VP) + (0X0027))
#define VP_ERROR_VOPERAND_VPCAT ((SATURN_ERROR_VP) + (0X0028))
#define VP_ERROR_VOPERAND_VPFETCH ((SATURN_ERROR_VP) + (0X0029))
#define VP_ERROR_VOPERAND_VPSTORE ((SATURN_ERROR_VP) + (0X002A))
#define VP_ERROR_VOPERAND_VPSIGNAL ((SATURN_ERROR_VP) + (0X002B))
#define VP_ERROR_VOPERAND_VPWAIT ((SATURN_ERROR_VP) + (0X002C))
#define VP_ERROR_VOPERAND_VPATTACH ((SATURN_ERROR_VP) + (0X002D))
#define VP_ERROR_VOPERAND_VPDETACH ((SATURN_ERROR_VP) + (0X002E))
#define VP_ERROR_VOPERAND_VPCREATE ((SATURN_ERROR_VP) + (0X002F))
#define VP_ERROR_VOPERAND_VPDELETE ((SATURN_ERROR_VP) + (0X0030))


/*----------------------------------------
 * structure
 *----------------------------------------*/

typedef struct
{
  /* engine handle */
  SE_HANDLE *engine;

  /* byte vector */
  SE_BYTE   *vector;

  /* argument vector */
  int       n_vargument;
  SE_REFER  *varguments;

  /* register vector */
  int       n_vregister;
  SE_REFER  *vregisters;
  SE_INT    *vregisters_vx;

  /* operand vector */
  int       count;
  int       n_voperand;
  SE_REFER  *voperands;
  SE_INT    *voperands_ix;

  /* instruction pointer */
  SE_INT  vip;

  /* return code */
  SE_INT    vrc;
} VP;

/*----------------------------------------
 * bytevec offsets
 *----------------------------------------*/

#define VP_VECTOR_NELEMENT_OFFSET  (0)
#define VP_VECTOR_ELEMENTS_OFFSET  (4)

#define VP_ELEMENT_INDICATOR_OFFSET   (0)

#define VP_VREGISTER_INDICATOR_OFFSET (4)
#define VP_VREGISTER_QUALIFIER_OFFSET (8)

#define VP_VOPERATION_VOPCODE_OFFSET   (0)
#define VP_VOPERATION_VOPERANDS_OFFSET (4)

#define VP_VOPERAND_INDICATOR_OFFSET (0)
#define VP_VOPERAND_QUALIFIER_OFFSET (4)

/*----------------------------------------
 * prototypes
 *----------------------------------------*/

SE_INT VPInitialiseProcedure(SE_HANDLE *handle, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments);
SE_INT VPExecuteProcedure(SE_HANDLE *handle, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments);
SE_INT VPFinaliseProcedure(SE_HANDLE *handle, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments);

extern SE_INT VPVectorCount(SE_BYTE *vector, SE_INT *element);
extern SE_INT VPVectorElement(SE_BYTE *vector, SE_INT index, SE_BYTE **element);

extern SE_INT VPElementIndicator(SE_BYTE *element, SE_INT *indicator);

extern SE_INT VPVregisterIndicator(SE_BYTE *vregister, SE_INT *indicator);
extern SE_INT VPVregisterQualifier(SE_BYTE *vregister, SE_INT *qualifier);

extern SE_INT VPVoperationVopcode(SE_BYTE *voperation, SE_INT *vopcode);
extern SE_INT VPVoperationVoperands(SE_BYTE *voperation, SE_BYTE **voperands);
extern SE_INT VPVoperandsCount(SE_BYTE *voperands, SE_INT *n_voperand);
extern SE_INT VPVoperandsVoperand(SE_BYTE *voperands, SE_INT index, SE_BYTE **voperand);
extern SE_INT VPVoperandIndicator(SE_BYTE *voperand, SE_INT *indicator);
extern SE_INT VPVoperandQualifier(SE_BYTE *voperand, SE_INT *qualifier);

extern SE_INT VPInitialise(VP *vp);
extern SE_INT VPFinalise(VP *vp);
extern SE_INT VPExecute(VP *vp);

extern SE_INT VPVoperation(VP *vp, SE_BYTE *voperation);
extern SE_INT VPVoperands(VP *vp, SE_BYTE *voperands);

extern SE_INT VPnoop(VP *vp);
extern SE_INT VPnull(VP *vp);
extern SE_INT VPcopy(VP *vp);
extern SE_INT VPcast(VP *vp);

extern SE_INT VPadd(VP *vp);
extern SE_INT VPsub(VP *vp);
extern SE_INT VPmul(VP *vp);
extern SE_INT VPdiv(VP *vp);
extern SE_INT VPrem(VP *vp);
extern SE_INT VPneg(VP *vp);

extern SE_INT VPshift(VP *vp);
extern SE_INT VPand(VP *vp);
extern SE_INT VPor(VP *vp);
extern SE_INT VPxor(VP *vp);
extern SE_INT VPnot(VP *vp);

extern SE_INT VPeq(VP *vp);
extern SE_INT VPgt(VP *vp);
extern SE_INT VPlt(VP *vp);
extern SE_INT VPge(VP *vp);
extern SE_INT VPle(VP *vp);
extern SE_INT VPneq(VP *vp);

extern SE_INT VPjump(VP *vp);
extern SE_INT VPskip(VP *vp);

extern SE_INT VPuniform(VP *vp);
extern SE_INT VPnormal(VP *vp);
extern SE_INT VPdebug(VP *vp);
extern SE_INT VPprint(VP *vp);

extern SE_INT VPcall(VP *vp);
extern SE_INT VPret(VP *vp);

extern SE_INT VPcat(VP *vp);

extern SE_INT VPindex(VP *vp);
extern SE_INT VPtrace(VP *vp);
extern SE_INT VPtraceh(VP *vp);
extern SE_INT VPreadtimer(VP *vp);
extern SE_INT VPwaittimer(VP *vp);
extern SE_INT VPfetch(VP *vp);
extern SE_INT VPstore(VP *vp);
extern SE_INT VPsignal(VP *vp);
extern SE_INT VPwait(VP *vp);
extern SE_INT VPattach(VP *vp);
extern SE_INT VPdetach(VP *vp);
extern SE_INT VPcreate(VP *vp);
extern SE_INT VPdelete(VP *vp);

#endif



