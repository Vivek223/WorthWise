
#!/bin/bash

# Java configuration
JAVA_HOME="/c/tools/jdk-27"
JAVA="$JAVA_HOME/bin/java"

# Main class
MAIN_CLASS="com.tasks.Main"

# Application classpath
CLASSPATH="target/classes"

# Optional JVM arguments
JVM_ARGS="-Xms256m -Xmx512m"

# Validate Java installation
if [ ! -x "$JAVA" ]; then
    echo "Error: Java not found at $JAVA"
    exit 1
fi

# Validate main class configuration
if [ -z "$MAIN_CLASS" ]; then
    echo "Error: Main class is not configured"
    exit 1
fi

# Run Java application and forward all program arguments
exec "$JAVA" $JVM_ARGS -cp "$CLASSPATH" "$MAIN_CLASS" "$@"
