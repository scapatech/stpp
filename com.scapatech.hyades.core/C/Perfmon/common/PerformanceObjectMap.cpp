

#include <Windows.h>
#include "CmnHdr.h"
#include "PrfData.h"
#include "PerformanceDataMap.h"

//
// This makes some kind of array
//
#pragma pack(8)

PRFDATA_MAP_BEGIN()
   PRFDATA_MAP_OBJ(
		SCAPA_TASK, 
		L"Scapa Task", 
		L"The Scapa Task performance object contains counters which pertain to instances of tasks within TestBench",
		PERF_DETAIL_NOVICE, 
		USERCOUNT, 
		10000, 
		1024)

	   PRFDATA_MAP_CTR(
			USERCOUNT,  
			L"Usercount",  
			L"Usercount Help Text",  
			PERF_DETAIL_NOVICE,
			0, 
			PERF_COUNTER_RAWCOUNT)

	   PRFDATA_MAP_CTR(
			THROUGHPUT,  
			L"Throughput",  
			L"Throughput Help Text",  
			PERF_DETAIL_NOVICE,
			0, 
			PERF_COUNTER_RAWCOUNT)

		PRFDATA_MAP_CTR(
			FAIL_RATE,  
			L"Fail Rate",  
			L"Fail Rate Help Text",  
			PERF_DETAIL_NOVICE,
			0, 
			PERF_COUNTER_RAWCOUNT)
		  
		PRFDATA_MAP_CTR(
			WAIT_TIME,  
			L"Wait Time",  
			L"Wait Time Help Text",  
			PERF_DETAIL_NOVICE,
			0, 
			PERF_COUNTER_RAWCOUNT)

		PRFDATA_MAP_CTR(
			TASK_TIME,  
			L"Task Time",  
			L"Task Time Help Text",  
			PERF_DETAIL_NOVICE,
			0, 
			PERF_COUNTER_RAWCOUNT)

   PRFDATA_MAP_OBJ(
		SCAPA_TIMER, 
		L"Scapa SS-Timer", 
		L"The Scapa SS-Timer performance object contains counters which pertain to instances of subsequence timers within TestBench",
		PERF_DETAIL_NOVICE, 
		SSTASK_TIME, 
		10000, 
		1024)

		PRFDATA_MAP_CTR(
			SSTASK_TIME,  
			L"Subsequence Timer Task Time",  
			L"Subsequence Timer Task Time Help Text",  
			PERF_DETAIL_NOVICE,
			0, 
			PERF_COUNTER_RAWCOUNT)

		PRFDATA_MAP_CTR(
			SSWAIT_TIME,  
			L"Subsequence Timer Wait Time",  
			L"Subsequence Timer Wait Time Help Text",  
			PERF_DETAIL_NOVICE,
			0, 
			PERF_COUNTER_RAWCOUNT)

		PRFDATA_MAP_CTR(
			SSFAIL_RATE,  
			L"Subsequence Timer Fail Rate",  
			L"Subsequence Timer Fail Rate Help Text",  
			PERF_DETAIL_NOVICE,
			0, 
			PERF_COUNTER_RAWCOUNT)
PRFDATA_MAP_END("Scapa Performance Object")

#pragma pack()