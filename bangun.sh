
#!/bin/bash

echo "====================================="
echo "       BUILD DAN TEST SIBISA"
echo "====================================="

ant clean
if [ $? -ne 0 ]; then
    echo "BUILD GAGAL!"
    exit 1
fi

ant test
if [ $? -ne 0 ]; then
    echo "TEST GAGAL!"
    exit 1
fi

echo ""
echo "BUILD DAN TEST BERHASIL!"
