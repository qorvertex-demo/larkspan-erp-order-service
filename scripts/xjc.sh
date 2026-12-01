#!/bin/sh
# Regenerates the JAXB classes from order-v1.xsd. The output is committed:
# the classes ARE the contract this service compiles against, and a schema
# change should show up as a diff here in review.
set -eu
here=$(cd "$(dirname "$0")/.." && pwd)
xjc -d "$here/src/main/java" -p com.larkspan.erp.orders.ws.types \
    "$here/../larkspan-contracts/xsd/order-v1.xsd"
