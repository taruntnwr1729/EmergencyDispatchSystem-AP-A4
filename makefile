JC = javac
JVM = java
JFLAGS = -g
MAIN = Main
SOURCES := $(shell find . -name "*.java")

.PHONY: all run clean

all:
	$(JC) $(JFLAGS) $(SOURCES)

run: all
	$(JVM) $(MAIN)

clean:
	find . -type f -name "*.class" -delete