#!/usr/bin/env bash
set -e
mkdir -p out
javac -d out src/main/java/com/group12/artisticfilters/*.java
java -cp out com.group12.artisticfilters.ArtisticFiltersApp
