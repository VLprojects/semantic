package pro.vlprojects.semantic.stereotype.ksp.integration

import com.tschuchort.compiletesting.KotlinCompilation
import com.tschuchort.compiletesting.KotlinCompilation.ExitCode
import com.tschuchort.compiletesting.SourceFile
import com.tschuchort.compiletesting.configureKsp
import com.tschuchort.compiletesting.kspSourcesDir
import com.tschuchort.compiletesting.useKsp2
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.stereotype.ksp.StereotypeProcessorProvider
import tools.jackson.databind.json.JsonMapper

@OptIn(ExperimentalCompilerApi::class)
class StereotypeProcessorTests {

    private val mapper = JsonMapper.shared()

    @Test
    fun `an annotation is a stereotype of the classes it marks`() {
        val compilation = this.prepare(
            SourceFile.kotlin(
                "BusinessLayer.kt",
                """
                package pro.vlprojects.example

                import pro.vlprojects.semantic.stereotype.Stereotype

                @Stereotype(name = "Business layer", groups = ["example.layered"], priority = 100)
                annotation class BusinessLayer
                """,
            ),
        )

        assertEquals(ExitCode.OK, compilation.compile().exitCode)
        assertEquals(
            this.mapper.readTree(
                """
                {
                  "stereotypes": {
                    "example.BusinessLayer": {
                      "displayName": "Business layer",
                      "assignments": ["@pro.vlprojects.example.BusinessLayer"],
                      "groups": ["example.layered"],
                      "priority": 100,
                      "inherited": true
                    }
                  }
                }
                """,
            ),
            this.loadStereotypes(compilation),
        )
    }

    @Test
    fun `a class is a stereotype of its subtypes under its own identifier`() {
        val compilation = this.prepare(
            SourceFile.kotlin(
                "LayerException.kt",
                """
                package com.example

                import pro.vlprojects.semantic.stereotype.Stereotype

                @Stereotype(id = "example.exception", groups = ["example.layered"], inherited = false)
                abstract class LayerException : RuntimeException()
                """,
            ),
        )

        assertEquals(ExitCode.OK, compilation.compile().exitCode)
        assertEquals(
            this.mapper.readTree(
                """
                {
                  "stereotypes": {
                    "example.exception": {
                      "assignments": ["com.example.LayerException"],
                      "groups": ["example.layered"],
                      "priority": 0,
                      "inherited": false
                    }
                  }
                }
                """,
            ),
            this.loadStereotypes(compilation),
        )
    }

    @Test
    fun `the stereotypes of all files are written to one catalog`() {
        val compilation = this.prepare(
            SourceFile.kotlin(
                "DataLayer.kt",
                """
                package com.example

                import pro.vlprojects.semantic.stereotype.Stereotype

                @Stereotype(id = "example.data", groups = ["example.layered"])
                annotation class DataLayer
                """,
            ),
            SourceFile.kotlin(
                "Repository.kt",
                """
                package com.example

                import pro.vlprojects.semantic.stereotype.Stereotype

                @Stereotype(id = "example.repository", groups = ["example.ddd"])
                interface Repository
                """,
            ),
        )

        assertEquals(ExitCode.OK, compilation.compile().exitCode)
        assertEquals(
            listOf("example.data", "example.repository"),
            this.loadStereotypes(compilation)
                .get("stereotypes")
                .propertyNames()
                .toList(),
        )
    }

    @Test
    fun `a nested type is assigned by its binary name`() {
        val compilation = this.prepare(
            SourceFile.kotlin(
                "Layers.kt",
                """
                package com.example

                import pro.vlprojects.semantic.stereotype.Stereotype

                class Layers {

                    @Stereotype(groups = ["example.layered"])
                    annotation class BusinessLayer
                }
                """,
            ),
        )

        assertEquals(ExitCode.OK, compilation.compile().exitCode)
        assertEquals(
            this.mapper.readTree(
                """
                {
                  "stereotypes": {
                    "com.example.Layers.BusinessLayer": {
                      "assignments": ["@com.example.Layers${'$'}BusinessLayer"],
                      "groups": ["example.layered"],
                      "priority": 0,
                      "inherited": true
                    }
                  }
                }
                """,
            ),
            this.loadStereotypes(compilation),
        )
    }

    @Test
    fun `an enum class and an object are assigned by their names`() {
        val compilation = this.prepare(
            SourceFile.kotlin(
                "Roles.kt",
                """
                package com.example

                import pro.vlprojects.semantic.stereotype.Stereotype

                @Stereotype(id = "example.status", groups = ["example.ddd"])
                enum class Status

                @Stereotype(id = "example.registry", groups = ["example.ddd"])
                object Registry
                """,
            ),
        )

        assertEquals(ExitCode.OK, compilation.compile().exitCode)

        val stereotypes = this.loadStereotypes(compilation).get("stereotypes")

        assertEquals("com.example.Status", stereotypes.at("/example.status/assignments/0").asString())
        assertEquals("com.example.Registry", stereotypes.at("/example.registry/assignments/0").asString())
    }

    @Test
    fun `a Java annotation is a stereotype`() {
        val compilation = this.prepare(
            SourceFile.java(
                "DomainLayer.java",
                """
                package com.example;

                import pro.vlprojects.semantic.stereotype.Stereotype;

                @Stereotype(name = "Domain layer", groups = {"example.layered"}, priority = 100)
                public @interface DomainLayer {
                }
                """,
            ),
        )

        assertEquals(ExitCode.OK, compilation.compile().exitCode)
        assertEquals(
            this.mapper.readTree(
                """
                {
                  "stereotypes": {
                    "com.example.DomainLayer": {
                      "displayName": "Domain layer",
                      "assignments": ["@com.example.DomainLayer"],
                      "groups": ["example.layered"],
                      "priority": 100,
                      "inherited": true
                    }
                  }
                }
                """,
            ),
            this.loadStereotypes(compilation),
        )
    }

    @Test
    fun `a local class with a stereotype fails the compilation`() {
        val compilation = this.prepare(
            SourceFile.kotlin(
                "Factory.kt",
                """
                package com.example

                import pro.vlprojects.semantic.stereotype.Stereotype

                fun create(): Any {
                    @Stereotype(groups = ["example.ddd"])
                    class Local

                    return Local()
                }
                """,
            ),
        )

        assertEquals(ExitCode.COMPILATION_ERROR, compilation.compile().exitCode)
    }

    @Test
    fun `no catalog is written without stereotypes`() {
        val compilation = this.prepare(
            SourceFile.kotlin(
                "Plain.kt",
                """
                package com.example

                class Plain
                """,
            ),
        )

        assertEquals(ExitCode.OK, compilation.compile().exitCode)
        assertFalse(compilation.kspSourcesDir.resolve(STEREOTYPE_LOCATION).exists())
    }

    @Test
    fun `two stereotypes with one identifier fail the compilation`() {
        val compilation = this.prepare(
            SourceFile.kotlin(
                "Layers.kt",
                """
                package com.example

                import pro.vlprojects.semantic.stereotype.Stereotype

                @Stereotype(id = "example.layer", groups = ["example.layered"])
                annotation class BusinessLayer

                @Stereotype(id = "example.layer", groups = ["example.layered"])
                annotation class DataLayer
                """,
            ),
        )

        assertEquals(ExitCode.COMPILATION_ERROR, compilation.compile().exitCode)
    }

    private fun prepare(vararg sources: SourceFile) = KotlinCompilation()
        .apply {
            this.sources = sources.toList()
            this.inheritClassPath = true
            this.useKsp2()
            this.configureKsp { symbolProcessorProviders += StereotypeProcessorProvider() }
        }

    private fun loadStereotypes(compilation: KotlinCompilation) = compilation.kspSourcesDir
        .resolve(STEREOTYPE_LOCATION)
        .readText()
        .let(this.mapper::readTree)

    private companion object {

        private const val STEREOTYPE_LOCATION = "resources/META-INF/jmolecules-stereotypes.json"
    }
}
