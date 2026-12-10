# City Building Game

By Zachary Cone, Philip Adefila, and Braydon Newnham

## Launch with Maven

Requirements:

- JDK 17 or newer
- Maven 3.9 or newer

From the project directory, run:

```shell
mvn clean javafx:run
```

The JavaFX Maven plugin downloads the platform-specific JavaFX dependencies
automatically and starts `domainpackage.MainGame`. To launch without cleaning
previous build output, use:

```shell
mvn javafx:run
```

To compile and package the project without launching it:

```shell
mvn clean package
```

## Build desktop applications

Desktop applications include a Java runtime and the JavaFX libraries for the
build computer's operating system. Build each application on its target OS with
a JDK 21 (which includes `jpackage`) and Maven 3.9 or newer.

On Windows, run these commands in PowerShell:

```powershell
mvn --batch-mode clean package org.apache.maven.plugins:maven-dependency-plugin:3.8.1:copy-dependencies '-DincludeScope=runtime' '-DoutputDirectory=target/package-input'
Copy-Item 'target/EquiCity.jar' 'target/package-input/EquiCity.jar'
jpackage --type app-image --name EquiCity --input target/package-input --main-jar EquiCity.jar --main-class domainpackage.MainGame --dest target/package-dist
```

On macOS, run the same Maven command and then:

```shell
cp target/EquiCity.jar target/package-input/EquiCity.jar
jpackage --type app-image --name EquiCity --input target/package-input --main-jar EquiCity.jar --main-class domainpackage.MainGame --dest target/package-dist
```

The Windows output is `target/package-dist/EquiCity/EquiCity.exe`; the macOS
output is `target/package-dist/EquiCity.app`. The `package-desktop` GitHub
Actions workflow builds both app images on their native operating systems.
Pushing a version tag such as `v1.0.0` publishes `EquiCity-Windows.zip` and
`EquiCity-macOS.tar.gz` as downloadable GitHub Release assets. The Windows ZIP
contains `EquiCity.exe` and its `app` and `runtime` folders. Extract the entire
ZIP before launching `EquiCity.exe`; do not move the executable by itself or
run it from inside the ZIP preview. The macOS archive preserves the app's
executable permissions; extract it and open `EquiCity.app`. Both platform
builds use the JavaFX modules bundled with the app, and smoke-test the packaged
launcher before upload. Manually running the workflow uploads the same
packages as Actions artifacts. To rebuild and attach packages to an existing
release, manually run the workflow from `main` and provide that version as the
`release_tag` input. macOS builds are unsigned; distribution outside your own
machine may require Apple Developer signing and notarization.

## Launch with BlueJ

Open the project directory (the directory containing `package.bluej`) in
BlueJ, compile the classes, and run `domainpackage.MainGame` using its `main`
method. BlueJ must use a JDK with JavaFX available on the module path. The
application accepts both Maven's resource layout and BlueJ's project-directory
classpath layout.
