#!/bin/bash
export XENAPP_TOOL_DIR=../com.scapatech.utils/bin
export APACHE_HTTP_CLIENT_DIR=./runtime
export CLASSPATH="$XENAPP_TOOL_DIR:$APACHE_HTTP_CLIENT_DIR/commons-codec-1.15.jar:$APACHE_HTTP_CLIENT_DIR/commons-logging-1.2.jar:$APACHE_HTTP_CLIENT_DIR/httpclient-4.5.13.jar:$APACHE_HTTP_CLIENT_DIR/httpclient-cache-4.5.13.jar:$APACHE_HTTP_CLIENT_DIR/httpcore-4.4.15.jar:$APACHE_HTTP_CLIENT_DIR/httpmime-4.5.13.jar:"
java -classpath "$XENAPP_TOOL_DIR:$APACHE_HTTP_CLIENT_DIR/commons-codec-1.15.jar:$APACHE_HTTP_CLIENT_DIR/commons-logging-1.2.jar:$APACHE_HTTP_CLIENT_DIR/httpclient-4.5.13.jar:$APACHE_HTTP_CLIENT_DIR/httpclient-cache-4.5.13.jar:$APACHE_HTTP_CLIENT_DIR/httpcore-4.4.15.jar:$APACHE_HTTP_CLIENT_DIR/httpmime-4.5.13.jar:" com.scapatech.utils.xentool.ScapaXenTool $*
