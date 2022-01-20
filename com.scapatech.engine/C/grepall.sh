echo "Grepping Engine"
grep -n  "$1" engine/*.c engine/*.h 
echo "Grepping System"
grep -n  "$1" system/*.c system/*.h 
echo "Grepping Component"
grep -n  "$1" component/*.c component/*.h 
echo "Grepping Standard"
grep -n  "$1" standard/*.c standard/*.h 
