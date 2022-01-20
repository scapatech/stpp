#######################################################
# Copyright Scapa Technologies Limited
# Overview: Scapa Engine master makefile
# Author: Antony Miguel, 29.3.2002
#
#######################################################

# Build Number

BUILD=20

# Architecture switches

OS=solaris_i386
#OS=solaris_sparc
#OS=linux_i386
#OS=linux_s390
#OS=aix_rs6000
#OS=uss_s390
#OS=hpux

# Debugging switches

#DEBUG=on
DEBUG=off

#Optimisation switches

#OPT=off
#OPT=on
OPT=full


ARCHITECTURE=unknown

#
# Engine Flavour (solaris, linux etc)
#
ifeq (${OS},solaris_sparc)
	OS_SUFFIX=.solaris
	OSFLAGS= -DSOLARIS 
	JAVA=/usr/j2se
	HELP_OS=SPARC-SOLARIS
	ARCHITECTURE=sparc_solaris
endif
ifeq (${OS},solaris_i386)
	OS_SUFFIX=.solaris_i386
	OSFLAGS= -DSOLARIS_I386 
	JAVA=/usr/java1.2
	HELP_OS=I386-SOLARIS
	ARCHITECTURE=i386_solaris
endif
ifeq (${OS},linux_i386)
	OS_SUFFIX=.linux
	OSFLAGS= -DLINUX 
	JAVA=/usr
	HELP_OS=I386-LINUX
	ARCHITECTURE=i386_linux
endif
ifeq (${OS},linux_s390)
	OS_SUFFIX=.linux_s390
	OSFLAGS= -DLINUX_S390 
	JAVA=/opt/IBMJava2-s390-131
	HELP_OS=S390-LINUX
	ARCHITECTURE=s390_linux
endif
ifeq (${OS},aix_rs6000)
	OS_SUFFIX=.aix
	OSFLAGS= -DAIX -D_THREAD_SAFE
	JAVA=/home/antony/javafake
	HELP_OS=RS6000-AIX
	ARCHITECTURE=rs6000_aix
endif
ifeq (${OS},uss_s390)
	OS_SUFFIX=.uss
	OSFLAGS= -DUSS 
	HELP_OS=S390-USS
	ARCHITECTURE=s390_zos
endif
ifeq (${OS},hpux)
	OS_SUFFIX=.hpux
	OSFLAGS= -DHPUX 
	HELP_OS=HPUX
	ARCHITECTURE=parisc_hpux
endif


#
# Debugging
#
ifeq (${DEBUG},on)

	ifeq (${OS},aix)
		DEBUGFLAGS=-DDEBUG -D_DEBUG -g
	else
		DEBUGFLAGS=-DDEBUG -D_DEBUG -g -gstabs
	endif
else
	DEBUGFLAGS=
endif


#
# Optimisation
#
ifeq (${OPT},off)
	OPTFLAGS=
endif
ifeq (${OPT},on)
	OPTFLAGS=-O2
endif
ifeq (${OPT},full)
	OPTFLAGS=-O3
endif


EXTRAFLAGS= $(DEBUGFLAGS) -Wall $(OPTFLAGS) $(OSFLAGS)

##############################
# main rules;
# 	help = show help
# 	all = make everything based on dependencies
#	scratch = make everything from scratch (do a clean first)
#	objects = make all objects
#	clean = clean all objects etc
#   backup = make a backup of the engine
#   dos2unix = convert all files from dos \n\r to unix \n
#   unix2dos = convert all files from unix \n to dos \n\r
##############################

default: help

help:
	@echo "MAKEFILE CONFIGURATION"
	@echo ""
	@echo "Current build number is:     " $(BUILD)
	@echo "Current build OS is set to:  " $(HELP_OS)
	@echo "The JAVA directory is set to:" $(JAVA)
	@echo "Debugging is:                " $(DEBUG)
	@echo "Optimisation is set to:      " $(OPT)
	@echo ""
	@echo ""
	@echo "GENERIC COMMANDS"
	@echo ""
	@echo "[make release]         make an engine distribution"
	@echo "[make help]            show this help"
	@echo "[make clean]           to clean objects files etc."
	@echo "[make backup]          to create a backup in parent dir"
	@echo "[make dos2unix]        to convert files from dos to unix"
	@echo "[make unix2dos]        to convert files from unix to dos"
	@echo ""
	@echo "[make all]             build everything"
	@echo "[make scratch]         clean & build everything"
	@echo "[make objects]         build only objects"
	@echo "[make libraries]       build engine libraries"
	@echo "[make program]         build engine executable"
	@echo ""
	@echo "[make system]          build system"
	@echo "[make standard]        build standard"
	@echo "[make component]       build component"
	@echo "[make engine]          build engine"

all: libraries program

scratch: clean all

objects: objects_desc system_obj component_obj standard_obj engine_obj engineutils_obj
objects_desc:
	@echo "\nMAKING OBJECTS"

clean: clean_desc system_clean component_clean standard_clean engine_clean engineutils_clean
clean_desc:
	@echo "\nCLEANING"

release: dist_desc dist_create
dist_desc:
	@echo "\nCREATING ENGINE DISTRIBUTION"

dist_create:
	@date +"sh dist.sh .. engine_$(ARCHITECTURE)_%Y%m%d_v$(BUILD) $(BUILD) $(OS_SUFFIX)" | sh 

backup: backup_desc backup_clean backup_tar backup_gzip
backup_desc: 
	@echo "\nCREATING BACKUP"

backup_clean:
	@rm -rf engine/Debug engine/Release standard/Debug standard/Release
	@rm -rf system/Debug system/Release component/Debug component/Release
	@rm -rf engineutils/Debug engineutils/Release

backup_tar:
	@echo "\nCREATING TAR ARCHIVE"
	@cd ..; tar -cf enginebackup.tar engine

backup_gzip:
	@echo "\nCOMPRESSING ARCHIVE AND ADDING TIMESTAMP"
	@cd ..; gzip -f enginebackup.tar
	@cd ..; date '+mv enginebackup.tar.gz enginebackup%Y%m%d_%H%M%S.tar.gz' | bash

dos2unix: system_dos2unix standard_dos2unix component_dos2unix engine_dos2unix

unix2dos: system_unix2dos standard_unix2dos component_unix2dos engine_unix2dos

##############################
# rules to make libraries and programs
##############################

libraries: libraries_desc system component standard engineutils
libraries_desc:
	@echo "\nMAKING LIBRARIES"

program: program_desc engine
program_desc:
	@echo "\nMAKING PROGRAMS"


###############################################
# info for the system library
###############################################

system: system_desc system_obj system_lib
system_desc:
	@echo "\nMAKING SYSTEM LIBRARY"

system_obj:
	cd system; make -f makefile$(OS_SUFFIX) objects "EXTRAFLAGS=$(EXTRAFLAGS)" "JAVA=$(JAVA)"

system_lib:
	cd system; make -f makefile$(OS_SUFFIX) library "EXTRAFLAGS=$(EXTRAFLAGS)" "JAVA=$(JAVA)"

system_clean:
	cd system; make -f makefile$(OS_SUFFIX) clean	

system_dos2unix:
	cd system; make -f makefile$(OS_SUFFIX) dos2unix

system_unix2dos:
	cd system; make -f makefile$(OS_SUFFIX) unix2dos

###############################################
# info for the component library
###############################################

component: component_desc component_obj component_lib
component_desc:
	@echo "\nMAKING COMPONENT LIBRARY"

component_obj:
	cd component; make -f makefile$(OS_SUFFIX) objects "EXTRAFLAGS=$(EXTRAFLAGS)" "JAVA=$(JAVA)"

component_lib:
	cd component; make -f makefile$(OS_SUFFIX) library "EXTRAFLAGS=$(EXTRAFLAGS)" "JAVA=$(JAVA)"

component_clean:
	cd component; make -f makefile$(OS_SUFFIX) clean

component_dos2unix:
	cd component; make -f makefile$(OS_SUFFIX) dos2unix

component_unix2dos:
	cd component; make -f makefile$(OS_SUFFIX) unix2dos

###############################################
# info for the standard library
###############################################

standard: standard_desc standard_obj standard_lib
standard_desc:
	@echo "\nMAKING STANDARD LIBRARY"

standard_obj:
	cd standard; make -f makefile$(OS_SUFFIX) objects "EXTRAFLAGS=$(EXTRAFLAGS)" "JAVA=$(JAVA)"

standard_lib:
	cd standard; make -f makefile$(OS_SUFFIX) library "EXTRAFLAGS=$(EXTRAFLAGS)" "JAVA=$(JAVA)"

standard_clean:
	cd standard; make -f makefile$(OS_SUFFIX) clean

standard_dos2unix:
	cd standard; make -f makefile$(OS_SUFFIX) dos2unix

standard_unix2dos:
	cd standard; make -f makefile$(OS_SUFFIX) unix2dos

###############################################
# info for the engine program
###############################################

engine: engine_desc engine_obj engine_prog
engine_desc:
	@echo "\nMAKING ENGINE PROGRAM"

engine_obj:
	cd engine; make -f makefile$(OS_SUFFIX) objects "EXTRAFLAGS=$(EXTRAFLAGS)" "JAVA=$(JAVA)"

engine_prog:
	cd engine; make -f makefile$(OS_SUFFIX) program "EXTRAFLAGS=$(EXTRAFLAGS)" "JAVA=$(JAVA)"

engine_clean:
	cd engine; make -f makefile$(OS_SUFFIX) clean

engine_dos2unix:
	cd engine; make -f makefile$(OS_SUFFIX) dos2unix

engine_unix2dos:
	cd engine; make -f makefile$(OS_SUFFIX) unix2dos

###############################################
# info for the engineutils library
###############################################

engineutils: engineutils_desc engineutils_obj engineutils_lib
engineutils_desc:
	@echo "\nMAKING ENGINEUTILS LIBRARY"

engineutils_obj:
	cd engineutils; make -f makefile$(OS_SUFFIX) objects "EXTRAFLAGS=$(EXTRAFLAGS)" "JAVA=$(JAVA)"

engineutils_lib:
	cd engineutils; make -f makefile$(OS_SUFFIX) library "EXTRAFLAGS=$(EXTRAFLAGS)" "JAVA=$(JAVA)"

engineutils_clean:
	cd engineutils; make -f makefile$(OS_SUFFIX) clean

engineutils_dos2unix:
	cd engineutils; make -f makefile$(OS_SUFFIX) dos2unix

engineutils_unix2dos:
	cd engineutils; make -f makefile$(OS_SUFFIX) unix2dos
