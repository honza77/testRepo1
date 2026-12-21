# Hello World: Java 8 + Scala 2.10.4 + Maven

A small mixed Java/Scala Maven project matching the versions visible in the supplied environment screenshot.

| Tool | Version |
|---|---:|
| Java | 1.8.0_513 (Java 8) |
| Scala | 2.10.4 |
| Maven | 3.9.16 |

Both programs use **Apache Commons Lang 3.12.0** (StringUtils.capitalize) to demonstrate an external dependency.

## 1. Check your environment

Run these commands in a terminal:

~~~powershell
java -version
mvn -version
scala -version
scalac -version
~~~

Make sure Java uses the JDK 8 installation, Scala reports 2.10.4, and Maven reports 3.9.16. In Windows PowerShell, inspect JAVA_HOME and PATH with:

~~~powershell
$env:JAVA_HOME
$env:Path
~~~

## 2. Build both applications

From this directory (the one containing pom.xml):

~~~powershell
mvn clean package
~~~

Maven downloads dependencies and build plugins on the first run, so network access may be required. The resulting application JAR is:

~~~text
target\hello-world-legacy-1.0-SNAPSHOT.jar
~~~

This is a regular JAR, not a fat/uber JAR. It contains the compiled application classes, but not the Scala runtime or Commons Lang dependency JARs.

## 3. Run Java and Scala through Maven

These are the easiest commands while developing:

Java:

~~~powershell
mvn exec:java "-Dexec.mainClass=com.example.JavaHelloWorld"
~~~

Expected output:

~~~text
Hello from java!
~~~

Scala:

~~~powershell
mvn exec:java "-Dexec.mainClass=com.example.ScalaHelloWorld"
~~~

Expected output:

~~~text
Hello from scala!
~~~

Maven supplies the runtime classpath, including Commons Lang and the Scala library.

## 4. Run the packaged JAR directly with Java (no Maven at runtime)

You do **not** need Maven to launch the application. However, because this project creates a regular JAR, Java must be given the paths to the dependency JARs as well.

After a successful Maven build, the dependencies are normally in your local Maven repository under:

- `%USERPROFILE%\.m2\repository\org\scala-lang\scala-library\2.10.4\scala-library-2.10.4.jar`
- `%USERPROFILE%\.m2\repository\org\apache\commons\commons-lang3\3.12.0\commons-lang3-3.12.0.jar`

Open **Windows PowerShell** in the project directory and run the Java example:

~~~powershell
$jar = "target\hello-world-legacy-1.0-SNAPSHOT.jar"
$scala = "$env:USERPROFILE\.m2\repository\org\scala-lang\scala-library\2.10.4\scala-library-2.10.4.jar"
$commons = "$env:USERPROFILE\.m2\repository\org\apache\commons\commons-lang3\3.12.0\commons-lang3-3.12.0.jar"

java -cp "$jar;$scala;$commons" com.example.JavaHelloWorld
~~~

Run the Scala example:

~~~powershell
java -cp "$jar;$scala;$commons" com.example.ScalaHelloWorld
~~~

Expected outputs are `Hello from java!` and `Hello from scala!`.

**Important classpath details:**

- Windows uses a semicolon (`;`) between classpath entries. On Linux/macOS, use a colon (`:`) and adjust the Maven repository path as needed.
- The dependency paths above assume Maven's default local repository location. If your Maven `settings.xml` changes `localRepository`, update the paths accordingly.
- The dependency JARs must actually exist at those paths. Having Scala installed somewhere on the computer is not by itself enough; the runtime needs the Scala library JAR on its classpath. Use the version specified by this project.
- You need a compatible Java runtime (Java 8 for this example) to launch the program. Maven and the Scala command-line tools are not needed at runtime.
- A plain `java -jar ...` command is not configured for this regular JAR: it has no single main class in its manifest, and its dependencies are not bundled. Use the `java -cp ...` commands above instead.

If the dependency JARs are missing, run `mvn clean package` once with network access; Maven will normally download them into its local repository.

## 5. Project layout

~~~text
hello-world-legacy/
├── pom.xml
├── README.md
├── .gitignore
└── src/
    └── main/
        ├── java/com/example/JavaHelloWorld.java
        └── scala/com/example/ScalaHelloWorld.scala
~~~

- **pom.xml**: project coordinates, Java/Scala versions, dependencies, and build plugins.
- **src/main/java**: Java source code.
- **src/main/scala**: Scala source code.
- **scala-library**: Scala standard library.
- **commons-lang3**: third-party library used by both examples.
- **target/**: generated build output, ignored by Git.

## 6. Adding another library

Add a dependency inside the dependencies element in pom.xml. For example, Guava 32.1.3-jre supports Java 8:

~~~xml
<dependency>
    <groupId>com.google.guava</groupId>
    <artifactId>guava</artifactId>
    <version>32.1.3-jre</version>
</dependency>
~~~

Then run:

~~~powershell
mvn clean package
~~~

Maven resolves the dependency and makes it available to both Java and Scala code. If you launch directly with `java -cp`, you must also add the new dependency JAR to the classpath.

## Compatibility notes

- Scala is intentionally pinned to **2.10.4**; do not casually upgrade it if you need to reproduce this legacy environment.
- Scala 2.10.4 is old. Use a **JDK 8** toolchain; newer JDKs may expose compiler/module compatibility problems.
- Build plugins are explicitly versioned. If Maven cannot download a plugin or dependency, check proxy/network settings and your Maven `settings.xml`.
- This is a learning sample, not a recommendation to use end-of-life language versions for new production systems.

## Quick command summary

Build:

~~~powershell
mvn clean package
~~~

Run with Maven:

~~~powershell
mvn exec:java "-Dexec.mainClass=com.example.JavaHelloWorld"
mvn exec:java "-Dexec.mainClass=com.example.ScalaHelloWorld"
~~~

Run directly with Java (after setting the three variables shown in section 4):

~~~powershell
java -cp "$jar;$scala;$commons" com.example.JavaHelloWorld
java -cp "$jar;$scala;$commons" com.example.ScalaHelloWorld
~~~
