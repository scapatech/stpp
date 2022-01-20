#!/usr/local/bin/bash
command=echo
declare -i count=0

for source in "$@"; do

if [ $count -eq 0 ]; then
	command=$source
else
	$command $source $source
fi
count=count+1

done
