#!/usr/bin/env bash
set -euo pipefail

base="$1"
control="$2"
owner="$3"
evidence="$4"
archive="$5"
root="$(git rev-parse --show-toplevel)"
suite='atf.speech.governance.layout.SpeechProtectedTestChangesTest'
report="atf-tests/target/surefire-reports/TEST-$suite.xml"
classpath="$evidence/classpath.txt"

[[ "$owner" =~ ^docs/feedback/[A-Za-z0-9_-]+\.md$ && -f "$root/$owner" ]]
git -C "$root" ls-files --error-unmatch -- "$owner" >/dev/null
mkdir -p "$evidence"

cd "$root"
mvn -B -ntp -pl atf-tests -am validate \
  org.apache.maven.plugins:maven-dependency-plugin:3.8.1:build-classpath \
  "-Dmdep.outputFile=$classpath" -Dmdep.includeScope=test

gate=(java -Dfile.encoding=UTF-8 -cp "$(cat "$classpath")" tools/governance/CheckProtectedTestChanges.java)
stamp="$("${gate[@]}" prepare "$root" "$base" - "$control" "$evidence/scope.properties")"
[[ "$stamp" =~ ^[a-f0-9]{64}$ ]]
selection=(mvn -B -ntp -pl atf-tests -am "-Dtest=$suite" -Dsurefire.failIfNoSpecifiedTests=false
  "-Datf.governance.testChanges.baseRef=$base" "-Datf.governance.testChanges.runStamp=$stamp")
"${selection[@]}" test
cp -- "$report" "$evidence/passing.xml"

negative="$evidence/without-owner-control"
git worktree add --quiet --detach "$negative" HEAD
trap 'git -C "$root" worktree remove --force "$negative"' EXIT
(
  cd "$negative"
  mv -- "$owner" "$evidence/owner-control.md"
  if "${selection[@]}" test; then
    echo 'The selected admission test must reject the protected change without the owner control.' >&2
    exit 1
  fi
  cp -- "$report" "$evidence/rejected.xml"
)
"${gate[@]}" record "$root" "$base" "$archive" "$control" "$evidence/scope.properties" \
  "$evidence/passing.xml" "$evidence/rejected.xml" | tee "$evidence/receipt-sha256.txt"