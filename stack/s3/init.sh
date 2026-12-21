#!/bin/sh
# Creates the bucket isi-local if it does not exist yet. Runs in the container s3-init (see ../docker-compose.yml).
if echo 's3.bucket.list' | weed shell -master=s3:9333 | grep -qw 'isi-local'; then
    echo "Bucket isi-local vorhanden"
else
    echo 's3.bucket.create -name isi-local' | weed shell -master=s3:9333
fi
