#!/bin/sh

ROOTDIR=$1
NAME=$2
BUILD=$3
ARCH=$4

BDIR=scapa_v$BUILD

if [ -z $ROOTDIR ]; then
	echo "Invalid root dir"
	echo "Usage: bash dist.sh <Scapa ROOT dir> <Distribution Name> <Build Number> <architecture extension>"
	exit
fi

if [ -z $NAME ]; then
	echo "Invalid distribution name"
	echo "Usage: bash dist.sh <Scapa ROOT dir> <Distribution Name> <Build Number> <architecture extenstion>"
	exit
fi

if [ -z $BUILD ]; then
	echo "Invalid build number"
	echo "Usage: bash dist.sh <Scapa ROOT dir> <Distribution Name> <Build Number> <architecture extension>"
	exit
fi

if [ -z $ARCH ]; then
	echo "Invalid architecture"
	echo "Usage: bash dist.sh <Scapa ROOT dir> <Distribution Name> <Build Number> <architecture extension>"
	exit
fi


cd $ROOTDIR

echo Creating Scapa Engine distribution $NAME.tar.gz

echo Adding files...

mkdir $BDIR
mkdir $BDIR/bin
mkdir $BDIR/lib

cp bin/engine $BDIR/bin
cp bin/standard.so $BDIR/bin
cp lib/libstandard.so $BDIR/lib
cp lib/libsystem.so $BDIR/lib
cp lib/libcomponent.so $BDIR/lib
cp lib/libengineutils.so $BDIR/lib
cp engine/runengine.sh$ARCH $BDIR/runengine.sh

cp -r applications $BDIR/

#################################
# EXTRA FILES TO ADD TO RELEASE #
#                               #

cp -f bin/java.properties $BDIR/bin/java.properties

#                               #
#################################

tar -cf $NAME.tar $BDIR

echo Compressing...
gzip -f $NAME.tar

rm -rf $BDIR

echo Engine distribution $ROOTDIR/$NAME.tar.gz created ok
