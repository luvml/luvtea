# The class path of the graded build. Set before sourcing:
#   TEAVM_CLI    the TeaVM 0.17 command line jar (a fat jar with the class library)
#   LUVTEA_DIR   the luvtea checkout, compiled (target/classes); default: the parent of this folder
#   M2           the local Maven repository; default: ~/.m2/repository
: "${TEAVM_CLI:?set TEAVM_CLI to the TeaVM command line jar}"
LUVTEA_DIR="${LUVTEA_DIR:-$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd -W 2>/dev/null || pwd)}"
M2="${M2:-$HOME/.m2/repository}"; M2="$(cd "$M2" && pwd -W 2>/dev/null || pwd)"
export GCP="$LUVTEA_DIR/target/classes;$M2/io/github/luvml/luvml/2.7/luvml-2.7.jar;$M2/io/github/luvml/luvx-base/2.7/luvx-base-2.7.jar;$M2/io/github/luvml/luvx-char_sequence/2.5/luvx-char_sequence-2.5.jar;$M2/org/teavm/teavm-jso/0.17.0/teavm-jso-0.17.0.jar;$M2/org/teavm/teavm-jso-apis/0.17.0/teavm-jso-apis-0.17.0.jar;$M2/org/teavm/teavm-classlib/0.17.0/teavm-classlib-0.17.0.jar;$M2/org/teavm/teavm-interop/0.17.0/teavm-interop-0.17.0.jar"
export TEAVM="$TEAVM_CLI"
