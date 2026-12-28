/*
 * Copyright 2026 the original author or authors.
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * https://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.yourorg;

import org.junit.jupiter.api.Test;
import org.openrewrite.DocumentExample;
import org.openrewrite.InMemoryExecutionContext;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;

import static org.openrewrite.java.Assertions.java;

// Mockito is not on the test classpath, and a build resolves only one version of it anyway. Instead, Mockito 1
// and Mockito 5 are both in the TypeTable at src/main/resources/META-INF/rewrite/classpath.tsv.gz, generated from
// `recipeDependencies` in build.gradle.kts or the `typetable` profile in pom.xml. The tests parse against
// Mockito 1, while the recipe's JavaTemplate compiles against Mockito 5.
class MockitoAnyObjectToAnyTest implements RewriteTest {
    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipe(new MockitoAnyObjectToAny())
                .parser(JavaParser.fromJavaVersion()
                        .classpathFromResources(new InMemoryExecutionContext(), "mockito-core-1"));
    }

    @DocumentExample
    @Test
    void staticImport() {
        rewriteRun(
                //language=java
                java(
                        """
                                import java.util.List;

                                import static org.mockito.Matchers.anyObject;
                                import static org.mockito.Mockito.verify;

                                class ListTest {
                                    void verifyAdd(List<Object> list) {
                                        verify(list).add(anyObject());
                                    }
                                }
                                """,
                        """
                                import java.util.List;

                                import static org.mockito.ArgumentMatchers.any;
                                import static org.mockito.Mockito.verify;

                                class ListTest {
                                    void verifyAdd(List<Object> list) {
                                        verify(list).add(any());
                                    }
                                }
                                """
                )
        );
    }

    @Test
    void qualifiedInvocation() {
        rewriteRun(
                //language=java
                java(
                        """
                                import org.mockito.Matchers;
                                import org.mockito.Mockito;

                                import java.util.List;

                                class ListTest {
                                    void verifyAdd(List<Object> list) {
                                        Mockito.verify(list).add(Matchers.anyObject());
                                    }
                                }
                                """,
                        """
                                import org.mockito.Mockito;

                                import java.util.List;

                                import static org.mockito.ArgumentMatchers.any;

                                class ListTest {
                                    void verifyAdd(List<Object> list) {
                                        Mockito.verify(list).add(any());
                                    }
                                }
                                """
                )
        );
    }

    @Test
    void leavesMockito5Untouched() {
        rewriteRun(
                spec -> spec.parser(JavaParser.fromJavaVersion()
                        .classpathFromResources(new InMemoryExecutionContext(), "mockito-core-5")),
                //language=java
                java(
                        """
                                import java.util.List;

                                import static org.mockito.ArgumentMatchers.any;
                                import static org.mockito.Mockito.verify;

                                class ListTest {
                                    void verifyAdd(List<Object> list) {
                                        verify(list).add(any());
                                    }
                                }
                                """
                )
        );
    }
}
