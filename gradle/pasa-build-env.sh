# Общее окружение сборки для gradlew и локальных команд.
# Кэш Gradle держим в домашнем каталоге: временный GRADLE_USER_HOME
# в песочнице агента каждый раз пустой и снова качает wrapper и библиотеки.

pasa_prefer_jdk17() {
    for candidate in \
        /usr/lib/jvm/java-17-temurin-jdk \
        /usr/lib/jvm/temurin-17-jdk \
        /usr/lib/jvm/java-17-openjdk
    do
        if [ -x "$candidate/bin/java" ]; then
            JAVA_HOME=$candidate
            export JAVA_HOME
            PATH="$JAVA_HOME/bin:$PATH"
            export PATH
            return 0
        fi
    done
    return 1
}

pasa_java_is_17() {
    _java_bin=$1
    [ -x "$_java_bin" ] || return 1
    _ver=$("$_java_bin" -version 2>&1)
    case "$_ver" in
        *'version "17.'*|*'version "17"'*) return 0 ;;
        *) return 1 ;;
    esac
}

if [ -n "${JAVA_HOME-}" ] && pasa_java_is_17 "$JAVA_HOME/bin/java"; then
    :
elif command -v java >/dev/null 2>&1 && pasa_java_is_17 "$(command -v java)"; then
    :
else
    pasa_prefer_jdk17 || true
fi

if [ -n "${HOME-}" ]; then
    case "${GRADLE_USER_HOME-}" in
        ""|/tmp/cursor-sandbox-cache|/tmp/cursor-sandbox-cache/*)
            GRADLE_USER_HOME=$HOME/.gradle
            export GRADLE_USER_HOME
            ;;
    esac

    mkdir -p "$HOME/.cache/pasa-tmp" 2>/dev/null || true
    case "${TMPDIR-}" in
        ""|/tmp|/tmp/*)
            TMPDIR=$HOME/.cache/pasa-tmp
            export TMPDIR
            ;;
    esac
fi

if [ -n "${TMPDIR-}" ]; then
    case " ${GRADLE_OPTS-} " in
        *" -Djava.io.tmpdir="*) ;;
        *)
            GRADLE_OPTS="${GRADLE_OPTS:+$GRADLE_OPTS }-Djava.io.tmpdir=$TMPDIR -Dorg.sqlite.tmpdir=$TMPDIR"
            export GRADLE_OPTS
            ;;
    esac
    case " ${JAVA_TOOL_OPTIONS-} " in
        *" -Djava.io.tmpdir="*) ;;
        *)
            JAVA_TOOL_OPTIONS="${JAVA_TOOL_OPTIONS:+$JAVA_TOOL_OPTIONS }-Djava.io.tmpdir=$TMPDIR -Dorg.sqlite.tmpdir=$TMPDIR"
            export JAVA_TOOL_OPTIONS
            ;;
    esac
fi
