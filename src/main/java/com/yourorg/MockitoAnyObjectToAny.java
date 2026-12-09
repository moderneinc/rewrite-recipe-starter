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

import lombok.EqualsAndHashCode;
import lombok.Value;
import org.openrewrite.ExecutionContext;
import org.openrewrite.Preconditions;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaParser;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.MethodMatcher;
import org.openrewrite.java.search.UsesMethod;
import org.openrewrite.java.tree.J;

@Value
@EqualsAndHashCode(callSuper = false)
public class MockitoAnyObjectToAny extends Recipe {
    String displayName = "Mockito `anyObject()` to `any()`";

    String description = "Replaces `Matchers.anyObject()`, which Mockito 4 removed, with `ArgumentMatchers.any()`, " +
            "which Mockito 2 introduced.";

    private static final MethodMatcher ANY_OBJECT = new MethodMatcher("org.mockito.Matchers anyObject()");

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return Preconditions.check(new UsesMethod<>(ANY_OBJECT), new JavaIsoVisitor<ExecutionContext>() {
            @Override
            public J.MethodInvocation visitMethodInvocation(J.MethodInvocation method, ExecutionContext ctx) {
                J.MethodInvocation mi = super.visitMethodInvocation(method, ctx);
                if (!ANY_OBJECT.matches(mi)) {
                    return mi;
                }
                maybeRemoveImport("org.mockito.Matchers.anyObject");
                maybeRemoveImport("org.mockito.Matchers");
                maybeAddImport("org.mockito.ArgumentMatchers", "any");
                // The code being changed compiles against Mockito 1, but `ArgumentMatchers` only exists from
                // Mockito 2 onwards, so the template compiles against Mockito 5 from the TypeTable instead.
                return JavaTemplate.builder("any()")
                        .staticImports("org.mockito.ArgumentMatchers.any")
                        .javaParser(JavaParser.fromJavaVersion().classpathFromResources(ctx, "mockito-core-5"))
                        .build()
                        .apply(getCursor(), mi.getCoordinates().replace());
            }
        });
    }
}
