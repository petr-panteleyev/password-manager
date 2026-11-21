# Build

Prerequisites:

- JDK 27+
- JavaFX 27
- Maven 3.9+

```shell
export JAVA_HOME=/path/to/jdk-27
mvn
```

Application JAR and all dependencies will be placed in ```target/jmods```.

# Run

```shell
mvn exec:exec@run
```

To open specific file add ```-Dpassword.file=<file>``` to the command line.

# Binary Distribution

Download and unpack [JavaFX JMODs distribution](https://jdk.java.net/javafx26/).

```shell
export JAVAFX_JMODS=/path/to/javafx-jmods-27
mvn -DskipTests=true clean verify jpackage:jpackage
```

## OS X and MS Windows

On these platfors ```target/dist``` directory will contain an installation package.

## Linux

```shell
mvn -DskipTests=true clean verify jpackage:jpackage assembly:single
```

```target``` directory will contain tarboll named as `password-manager-${project.version}-linux-x86_64.tar.gz` with the
folowing structure:

```text
password-manager-${project.version}/
├── password-manager.sh
├── bin/
└── lib/
```
