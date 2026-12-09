# Rewrite recipe starter

This repository serves as a template for building your own recipe JARs and publishing them to a repository where they can be applied on [app.moderne.io](https://app.moderne.io) against all the public OSS code that is included there.

We've provided a sample recipe (NoGuavaListsNewArray) and a sample test class. Both of these exist as placeholders, and they should be replaced by whatever recipe you are interested in writing.

To begin, fork this repository and customize it by:

1. Changing the root project name in `settings.gradle.kts`.
2. Changing the `group` in `build.gradle.kts`.
3. Changing the package structure from `com.yourorg` to whatever you want.

## Getting started

Familiarize yourself with the [OpenRewrite documentation](https://docs.openrewrite.org/), in particular the [concepts & explanations](https://docs.openrewrite.org/concepts-explanations) op topics like the [lossless semantic trees](https://docs.openrewrite.org/concepts-and-explanations/lossless-semantic-trees), [recipes](https://docs.openrewrite.org/concepts-and-explanations/recipes), [traits](https://docs.openrewrite.org/concepts-and-explanations/traits) and [visitors](https://docs.openrewrite.org/concepts-and-explanations/visitors).

You might be interested to watch some of the [videos available on OpenRewrite and Moderne](https://www.youtube.com/@moderne-and-openrewrite).

Once you want to dive into the code there is a [comprehensive getting started guide](https://docs.openrewrite.org/authoring-recipes/recipe-development-environment)
available in the OpenRewrite docs that provides more details than the below README.

### Code Genome Project credentials

OpenRewrite and Moderne artifacts are only available from the Code Genome Project repository,
which requires credentials. Without them dependencies do not resolve, so set them up before
building.

For Gradle, set `codegenomeUsername` and `codegenomePassword` in `~/.gradle/gradle.properties`,
or use the matching `ORG_GRADLE_PROJECT_codegenomeUsername`/`ORG_GRADLE_PROJECT_codegenomePassword`
environment variables. The build fails immediately when they are absent.

The rewrite Gradle plugin comes from the Code Genome Project repository as well, so builds that
apply it must declare that repository for plugin resolution. Its Gradle plugin marker is not
published there, so map the plugin id onto the `org.openrewrite:plugin` module in `settings.gradle`:

```groovy
pluginManagement {
    repositories {
        maven {
            name = "codegenome"
            url = "https://artifacts.codegenomeproject.org/maven"
            credentials(PasswordCredentials)
        }
        gradlePluginPortal()
    }
    resolutionStrategy {
        eachPlugin {
            if (requested.id.id == "org.openrewrite.rewrite") {
                useModule("org.openrewrite:plugin:${requested.version}")
            }
        }
    }
}
```

The Gradle Plugin Portal stays in that list because the `org.openrewrite.build.*` plugins this
project builds with are still published there.

For Maven, add a `codegenome` server matching the repository id in `pom.xml` to your
`~/.m2/settings.xml`:

```xml
<server>
    <id>codegenome</id>
    <username>your-username</username>
    <password>your-token</password>
</server>
```

## Reference recipes

* [META-INF/rewrite/stringutils.yml](./src/main/resources/META-INF/rewrite/stringutils.yml) - A declarative YAML recipe that replaces usages of `org.springframework.util.StringUtils` with `org.apache.commons.lang3.StringUtils`.
  * [UseApacheStringUtilsTest](./src/test/java/com/yourorg/UseApacheStringUtilsTest.java) - A test class for the `com.yourorg.UseApacheStringUtils` recipe.
* [NoGuavaListsNewArrayList.java](./src/main/java/com/yourorg/NoGuavaListsNewArrayList.java) - An imperative Java recipe that replaces usages of `com.google.common.collect.Lists` with `new ArrayList<>()`.
  * [NoGuavaListsNewArrayListTest.java](./src/test/java/com/yourorg/NoGuavaListsNewArrayListTest.java) - A test class for the `NoGuavaListsNewArrayList` recipe.
* [SimplifyTernary](./src/main/java/com/yourorg/SimplifyTernary.java) - An Refaster style recipe that simplifies ternary expressions.
  * [SimplifyTernaryTest](./src/test/java/com/yourorg/SimplifyTernaryTest.java) - A test class for the `SimplifyTernary` recipe.
* [EqualsAvoidsNull](./src/main/java/com/yourorg/EqualsAvoidsNull.java) - A Refaster recipe that ensures `equals()` method calls avoid null pointer exceptions by calling equals on literals, by using `@Matches` on parameters.
  * [EqualsAvoidsNullTest](./src/test/java/com/yourorg/EqualsAvoidsNullTest.java) - A test class for the `EqualsAvoidsNull` recipe.
* [AssertEqualsToAssertThat](./src/main/java/com/yourorg/AssertEqualsToAssertThat.java) - An imperative Java recipe that replaces JUnit's `assertEquals` with AssertJ's `assertThat`, to show how to handle classpath dependencies.
  * [AssertEqualsToAssertThatTest](./src/test/java/com/yourorg/AssertEqualsToAssertThatTest.java) - A test class for the `AssertEqualsToAssertThat` recipe.
* [MockitoAnyObjectToAny](./src/main/java/com/yourorg/MockitoAnyObjectToAny.java) - An imperative Java recipe whose `JavaTemplate` compiles against Mockito 5, while the code it changes compiles against Mockito 1; see [multiple versions of a dependency](#multiple-versions-of-a-dependency).
  * [MockitoAnyObjectToAnyTest](./src/test/java/com/yourorg/MockitoAnyObjectToAnyTest.java) - A test class for the `MockitoAnyObjectToAny` recipe, parsing against either major version of Mockito.
* [AppendToReleaseNotes](./src/main/java/com/yourorg/AppendToReleaseNotes.java) - A ScanningRecipe that appends a message to the release notes of a project.
  * [AppendToReleaseNotesTest](./src/test/java/com/yourorg/AppendToReleaseNotesTest.java) - A test class for the `AppendToReleaseNotes` recipe.
* [FindSpringBeans](./src/main/java/com/yourorg/FindSpringBeans.java) - A recipe that demonstrates how to use Traits to produce a data table on Spring `@Bean`s in a project.
  * [FindSpringBeansTest](./src/test/java/com/yourorg/FindSpringBeansTest.java) - A test class for the `FindSpringBeans` recipe.
* [ClassHierarchy](./src/main/java/com/yourorg/ClassHierarchy.java) - A recipe that demonstrates how to produce a data table on the class hierarchy of a project.
  * [ClassHierarchyTest](./src/test/java/com/yourorg/ClassHierarchyTest.java) - A test class for the `ClassHierarchy` recipe.
* [UpdateConcoursePipeline](./src/main/java/com/yourorg/UpdateConcoursePipeline.java) - A recipe that demonstrates how to update a Concourse pipeline, as an example of operating on Yaml files.
  * [UpdateConcoursePipelineTest](./src/test/java/com/yourorg/UpdateConcoursePipelineTest.java) - A test class for the `UpdateConcoursePipeline` recipe.
* [META-INF/rewrite/devcenter.yml](./src/main/resources/META-INF/rewrite/devcenter.yml) - A custom [DevCenter](https://docs.moderne.io/user-documentation/moderne-platform/getting-started/dev-center/) composed from [rewrite-devcenter](https://github.com/moderneinc/rewrite-devcenter) cards, with instructions for running it with the Moderne CLI.
  * [DevCenterTest](./src/test/java/com/yourorg/DevCenterTest.java) - Validates the DevCenter as the Moderne Platform and CLI would.
* [GuavaListsMigration](./src/main/java/com/yourorg/GuavaListsMigration.java) - A custom DevCenter card, tracking progress on a migration that `NoGuavaListsNewArrayList` performs.
  * [GuavaListsMigrationTest](./src/test/java/com/yourorg/GuavaListsMigrationTest.java) - A test class for the `GuavaListsMigration` card.
* [UseModernCharacterChecks.kt](./src/main/kotlin/com/yourorg/UseModernCharacterChecks.kt) - Recipes written in the [Kotlin recipe DSL](https://docs.moderne.io/user-documentation/recipes/authoring-recipes/writing-recipes/writing-kotlin-recipes/), where each `rewrite { } to { }` clause is a type-checked before/after pair the rewrite-kotlin K2 compiler plugin turns into a recipe, plus a `recipes(...)` composite.
  * [UseModernCharacterChecksTest.kt](./src/test/kotlin/com/yourorg/UseModernCharacterChecksTest.kt) - Shows that a recipe targeting a Java API rewrites both Kotlin and Java sources.
* [FindPrintlnOutsideMain.kt](./src/main/kotlin/com/yourorg/FindPrintlnOutsideMain.kt) - The imperative side of the same DSL: a `kotlin { visitMethodInvocation { } }` scope with cursor access, guarded by a `check(usesMethod(...), ...)` precondition.
  * [FindPrintlnOutsideMainTest.kt](./src/test/kotlin/com/yourorg/FindPrintlnOutsideMainTest.kt) - A test class for the `FindPrintlnOutsideMain` recipe.

### Multiple versions of a dependency

Migration recipes often need several major versions of the same library: the old one to parse the
code being migrated, and the new one for the `JavaTemplate` that writes the replacement. A build
resolves only one version of each library, so neither belongs on the classpath. Instead, both builds
can write their public API to a TypeTable at `src/main/resources/META-INF/rewrite/classpath.tsv.gz`,
which ships inside the recipe jar. Then pick a version by its `artifactId-version` prefix:

```java
JavaParser.fromJavaVersion().classpathFromResources(ctx, "mockito-core-1")
```

List the libraries in `recipeDependencies` in `build.gradle.kts` and in the `typetable` profile in
`pom.xml`, then regenerate the TypeTable with either of:

```bash
./gradlew createTypeTable
./mvnw generate-resources -Ptypetable
```

`classpathFromResources` only loads the artifacts you name, so also name any transitive dependency
a test or template needs. The Maven goal writes transitive dependencies to the TypeTable as well,
whereas with Gradle you add them to `recipeDependencies` yourself. See [using multiple versions of a library in a project](https://docs.openrewrite.org/authoring-recipes/multiple-versions)
for more.

### Kotlin recipes

The Kotlin recipes live in `src/main/kotlin` and are compiled by both builds. Two things are load
bearing in either build file: `rewrite-kotlin` has to be on the Kotlin *compiler plugin* classpath
(`kotlinCompilerPluginClasspath` in Gradle, the `kotlin-maven-plugin` `<dependencies>` in Maven), and
the Kotlin version has to match the minor of the one rewrite-kotlin was built against, currently
2.4.20. Without the compiler plugin, `rewrite { } to { }` still compiles but fails at runtime; under
a different Kotlin minor the plugin refuses to load.

Both build files pin that version by hand, because neither Gradle nor Maven resolves a compiler
plugin's version from the project's dependency graph. To find the right number, look at the version
rewrite-kotlin's POM pins `org.jetbrains.kotlin:kotlin-compiler-embeddable` to; on a mismatch the
compile fails with a message naming it.

The plugin names each generated recipe after the property it came from, suffixed with `$KtRecipe`,
e.g. `com.yourorg.UseSpaceCheck$KtRecipe`. Quote that id when passing it to the Moderne CLI or the
build plugins, since `$` is meaningful to most shells.

## Local Publishing for Testing

Before you publish your recipe module to an artifact repository, you may want to try it out locally.
To do this on the command line, using `gradle`, run:

```bash
./gradlew publishToMavenLocal
# or ./gradlew pTML
# or mvn install
```

To publish using maven, run:

```bash
./mvnw install
```

This will publish to your local maven repository, typically under `~/.m2/repository`.

Replace the groupId, artifactId, recipe name, and version in the below snippets with the ones that correspond to your recipe.

In the pom.xml of a different project you wish to test your recipe out in, make your recipe module a plugin dependency of rewrite-maven-plugin:

```xml
<project>
    <build>
        <plugins>
            <plugin>
                <groupId>org.openrewrite.maven</groupId>
                <artifactId>rewrite-maven-plugin</artifactId>
                <version>RELEASE</version>
                <configuration>
                    <activeRecipes>
                        <recipe>com.yourorg.NoGuavaListsNewArrayList</recipe>
                    </activeRecipes>
                </configuration>
                <dependencies>
                    <dependency>
                        <groupId>com.yourorg</groupId>
                        <artifactId>rewrite-recipe-starter</artifactId>
                        <version>0.1.0-SNAPSHOT</version>
                    </dependency>
                </dependencies>
            </plugin>
        </plugins>
    </build>
</project>
```

Unlike Maven, Gradle must be explicitly configured to resolve dependencies from Maven local.
The root project of your Gradle build, make your recipe module a dependency of the `rewrite` configuration,
alongside the `pluginManagement` block shown [above](#code-genome-project-credentials) in `settings.gradle`:

```groovy
plugins {
    id("java")
    id("org.openrewrite.rewrite") version("latest.release")
}

repositories {
    mavenLocal()
    maven {
        name = "codegenome"
        url = "https://artifacts.codegenomeproject.org/maven"
        credentials(PasswordCredentials)
    }
    mavenCentral()
}

dependencies {
    rewrite("com.yourorg:rewrite-recipe-starter:latest.integration")
}

rewrite {
    activeRecipe("com.yourorg.NoGuavaListsNewArrayList")
}
```

Now you can run `mvn rewrite:run` or `gradlew rewriteRun` to run your recipe.

## Publishing to Artifact Repositories

This project is configured to publish to Moderne's open artifact repository (via the `publishing` task at the bottom of
the `build.gradle.kts` file). If you want to publish elsewhere, you'll want to update that task.
[app.moderne.io](https://app.moderne.io) can draw recipes from the provided repository, as well as from [Maven Central](https://search.maven.org).

Note:
Running the publish task _will not_ update [app.moderne.io](https://app.moderne.io), as only Moderne employees can
add new recipes. If you want to add your recipe to [app.moderne.io](https://app.moderne.io), please ask the
team in [Slack](https://join.slack.com/t/rewriteoss/shared_invite/zt-nj42n3ea-b~62rIHzb3Vo0E1APKCXEA) or in [Discord](https://discord.gg/xk3ZKrhWAb).

These other docs might also be useful for you depending on where you want to publish the recipe:

* Sonatype's instructions for [publishing to Maven Central](https://maven.apache.org/repository/guide-central-repository-upload.html)
* Gradle's instructions on the [Gradle Publishing Plugin](https://docs.gradle.org/current/userguide/publishing\_maven.html).

### From Github Actions

The `.github` directory contains a Github action that will push a snapshot on every successful build.

Run the release action to publish a release version of a recipe.

### From the command line

To build a snapshot, run `./gradlew snapshot publish` to build a snapshot and publish it to Moderne's open artifact repository for inclusion at [app.moderne.io](https://app.moderne.io).

To build a release, run `./gradlew final publish` to tag a release and publish it to Moderne's open artifact repository for inclusion at [app.moderne.io](https://app.moderne.io).

## Applying OpenRewrite recipe development best practices

We maintain a collection of [best practices for writing OpenRewrite recipes](https://docs.openrewrite.org/recipes/java/recipes).
You can apply these recommendations to your recipes by running the following command:

```bash
./gradlew --init-script init.gradle rewriteRun -Drewrite.activeRecipe=org.openrewrite.recipes.rewrite.OpenRewriteRecipeBestPractices
```
or
```bash
./mvnw -U org.openrewrite.maven:rewrite-maven-plugin:run -Drewrite.recipeArtifactCoordinates=org.openrewrite.recipe:rewrite-rewrite:RELEASE -Drewrite.activeRecipes=org.openrewrite.recipes.rewrite.OpenRewriteRecipeBestPractices
```
