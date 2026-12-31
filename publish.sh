#!/usr/bin/env bash
# 白い熊: publish the next <upstream tag>-sk<N> of this library to mavenLocal.
# Raises BUILD_NUMBER in gradle.properties by one — an empty "BUILD_NUMBER=", set on a new upstream
# tag, makes the next one 0 — and refuses to publish over a version that exists
# in ~/.m2. Commit gradle.properties afterwards, with nothing else edited in between, so that the AAR
# and the commit are one source.
set -euo pipefail
cd "$(dirname "$0")"

tag=$(git describe --tags --abbrev=0 --match '[0-9]*' --exclude '*-sk*' HEAD)
grep -q '^BUILD_NUMBER=[0-9]*$' gradle.properties || { echo "No BUILD_NUMBER in gradle.properties." >&2; exit 1; }
present=$(sed -n 's/^BUILD_NUMBER=//p' gradle.properties)
next=$((${present:--1} + 1))
version="$tag-sk$next"
target="$HOME/.m2/repository/org/fossify/commons/$version"

if [ -e "$target" ]; then
    echo "$target exists already — a published version is never overwritten." >&2
    exit 1
fi

sed -i "s/^BUILD_NUMBER=.*/BUILD_NUMBER=$next/" gradle.properties
if ! JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}" ./gradlew :commons:publishToMavenLocal < /dev/null; then
    # Nothing was published, so the number is not spent.
    [ -e "$target" ] || sed -i "s/^BUILD_NUMBER=.*/BUILD_NUMBER=$present/" gradle.properties
    echo "The publish of $version failed." >&2
    exit 1
fi

echo "Published org.fossify:commons:$version"
ls "$target"
