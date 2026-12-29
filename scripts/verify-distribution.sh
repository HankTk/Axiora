#!/usr/bin/env bash
# Axiora | verify-distribution.sh
# Build a standalone counter and exercise both packaged applications offline.
set -euo pipefail
cd "$(dirname "$0")/.."
extract_distribution() (
    local archive="$PWD/$1"
    mkdir -p "$2"
    cd "$2"
    jar --extract --file "$archive"
)

version=1.0.0
./gradle/gradlew --offline -q releaseZip :samples:demo:installDist
suffix=""
if command -v cygpath >/dev/null
then
    suffix=".bat"
fi
"./build/samples/demo/install/demo/bin/demo$suffix" --smoke-test
work=$(mktemp -d "$PWD/build/offline check.XXXXXXXX")
trap 'rm -rf "$work"' EXIT
repository="$work/repository"
if [[ -n "$suffix" ]]
then
    repository=$(cygpath -m "$repository")
fi
extract_distribution "build/distributions/axiora-$version-repository.zip" "$work/repository"
extract_distribution "build/distributions/axiora-$version-counter.zip" "$work/counter"
extract_distribution "build/samples/demo/distributions/demo-$version.zip" "$work/apps"
(
    cd "$work/counter"
    test -s LICENSE
    # jar does not restore Unix execute permissions.
    chmod +x gradle/gradlew
    ./gradle/gradlew --offline -q -PaxioraRepository="$repository" distZip
    extract_distribution build/distributions/axiora-counter.zip "$work/apps"
)
(
    cd "$work/apps"
    for app in "demo-$version" axiora-counter
    do
        test -s "$app/LICENSE"
        for module in base controls graphics media web
        do
            test -s "$app/licenses/javafx-21.0.8/javafx.$module/LICENSE"
        done
    done
    test -s "demo-$version/licenses/bootstrap/LICENSE"
    test -s "demo-$version/licenses/bootstrap/POPPER-LICENSE.md"
    test -s "demo-$version/licenses/bootstrap-icons/LICENSE"
    if [[ -z "$suffix" ]]
    then
        chmod +x "demo-$version/bin/demo" axiora-counter/bin/axiora-counter
    fi
    "./demo-$version/bin/demo$suffix" --smoke-test
    "./axiora-counter/bin/axiora-counter$suffix" --smoke-test
)
