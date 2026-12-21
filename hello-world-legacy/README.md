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

~~~bash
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

~~~bash
mvn clean package
~~~

Maven downloads dependencies and build plugins on the first run, so network access may be required.

## 3. Run Java

~~~bash
mvn exec:java -Dexec.mainClass=com.example.JavaHelloWorld
~~~

Expected output:

~~~text
Hello from java!
~~~

## 4. Run Scala

~~~bash
mvn exec:java -Dexec.mainClass=com.example.ScalaHelloWorld
~~~

Expected output:

~~~text
Hello from scala!
~~~

Maven supplies the runtime classpath, including Commons Lang and the Scala library. No manual classpath setup is needed.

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

~~~bash
mvn clean package
~~~

Maven resolves the dependency and makes it available to both Java and Scala code.

## Compatibility notes

- Scala is intentionally pinned to **2.10.4**; do not casually upgrade it if you need to reproduce this legacy environment.
- Scala 2.10.4 is old. Use a **JDK 8** toolchain; newer JDKs may expose compiler/module compatibility problems.
- Build plugins are explicitly versioned. If Maven cannot download a plugin or dependency, check proxy/network settings and your Maven settings.xml.
- This is a learning sample, not a recommendation to use end-of-life language versions for new production systems.

## Quick command summary

~~~bash
mvn clean package
mvn exec:java -Dexec.mainClass=com.example.JavaHelloWorld
mvn exec:java -Dexec.mainClass=com.example.ScalaHelloWorld
~~~
