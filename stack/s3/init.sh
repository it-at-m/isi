#!/bin/sh
# Legt den Bucket isi-local an, falls es ihn noch nicht gibt. Läuft im Container s3-init (siehe ../docker-compose.yml).
if echo 's3.bucket.list' | weed shell -master=s3:9333 | grep -qw 'isi-local'; then
    echo "Bucket isi-local vorhanden"
else
    echo 's3.bucket.create -name isi-local' | weed shell -master=s3:9333
fi
