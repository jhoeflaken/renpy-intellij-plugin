package io.mayasoft.renpy.language

import com.intellij.codeInsight.completion.*
import com.intellij.codeInsight.lookup.LookupElementBuilder
import com.intellij.icons.AllIcons
import com.intellij.patterns.PlatformPatterns
import com.intellij.util.ProcessingContext
import io.mayasoft.renpy.RenPyIcons
import io.mayasoft.renpy.catalog.RenPyBuiltInCatalog

/**
 * Provides autocompletion for Ren'Py built-in functions, classes, keyword arguments (e.g. Character parameters),
 * standard transitions, config/gui variables, and dialogue text tags.
 */
class RenPyBuiltInCompletionContributor : CompletionContributor() {

    init {
        extend(
            CompletionType.BASIC,
            PlatformPatterns.psiElement(),
            object : CompletionProvider<CompletionParameters>() {
                override fun addCompletions(
                    parameters: CompletionParameters,
                    context: ProcessingContext,
                    result: CompletionResultSet
                ) {
                    val position = parameters.position
                    val file = position.containingFile ?: return
                    val fileText = file.text
                    val offset = parameters.offset.coerceIn(0, fileText.length)
                    val prefixText = fileText.substring(0, offset)
                    val lineText = prefixText.substringAfterLast('\n')

                    // 1. Text Tags completion inside strings: {b}, {color=...}, etc.
                    val openTagIndex = lineText.lastIndexOf('{')
                    if (openTagIndex >= 0 && openTagIndex > lineText.lastIndexOf('}')) {
                        val stringQuotes = lineText.count { it == '"' || it == '\'' }
                        if (stringQuotes % 2 == 1 || lineText.trimStart().startsWith('"') || lineText.contains(" \"")) {
                            val tagTyped = lineText.substring(openTagIndex + 1)
                            val tagMatcher = result.withPrefixMatcher(tagTyped)
                            for (entry in RenPyBuiltInCatalog.ENTRIES.values) {
                                if (entry.category == "Text Tag") {
                                    val tagWithoutBraces = entry.name.trim('{', '}')
                                    val lookup = LookupElementBuilder.create(entry.name)
                                        .withLookupString(tagWithoutBraces)
                                        .withLookupString(entry.name)
                                        .withIcon(AllIcons.Nodes.Tag)
                                        .withTypeText(entry.category)
                                        .withTailText(" - ${entry.description}", true)
                                    tagMatcher.addElement(lookup)
                                }
                            }
                        }
                    }

                    // 2. Character / DynamicCharacter keyword argument completion
                    val isInsideCharacterCall = lineText.matches(Regex(""".*\b(Character|DynamicCharacter)\s*\([^)]*$"""))
                    if (isInsideCharacterCall) {
                        val argPrefix = result.prefixMatcher.prefix.trimStart(',', ' ', '\t')
                        val argMatcher = result.withPrefixMatcher(argPrefix)
                        for (param in RenPyBuiltInCatalog.CHARACTER_PARAMS) {
                            val withEq = "${param.name}="
                            val lookup = LookupElementBuilder.create(withEq)
                                .withLookupString(param.name)
                                .withLookupString(withEq)
                                .withIcon(AllIcons.Nodes.Parameter)
                                .withTypeText(param.type ?: "param", true)
                                .withTailText(if (param.description != null) " (${param.description})" else "", true)
                            argMatcher.addElement(lookup)
                        }
                    }

                    // 3. renpy.* API functions completion
                    if (lineText.contains("renpy.") || lineText.trim().endsWith("renpy")) {
                        val funcPrefix = result.prefixMatcher.prefix.substringAfterLast('.')
                        val funcMatcher = result.withPrefixMatcher(funcPrefix)

                        for (func in RenPyBuiltInCatalog.getRenPyFunctions()) {
                            val shortName = func.name.removePrefix("renpy.")
                            val lookup = LookupElementBuilder.create(shortName)
                                .withLookupString(func.name)
                                .withLookupString(shortName)
                                .withIcon(AllIcons.Nodes.Method)
                                .withTypeText(func.returnType ?: "void", true)
                                .withTailText(" ${func.signature.substringAfter('(').let { "($it" }}", true)
                                .withPresentableText(func.name)
                            funcMatcher.addElement(lookup)
                        }
                    }

                    // 4. Built-in Classes, Transitions and Displayables (e.g. Character, DynamicCharacter, Fade, Dissolve, Transform)
                    for (entry in RenPyBuiltInCatalog.getBuiltInClasses()) {
                        val icon = if (entry.category == "Transition") AllIcons.Actions.Play_forward else RenPyIcons.FILE
                        val lookup = LookupElementBuilder.create(entry.name)
                            .withIcon(icon)
                            .withTypeText(entry.category, true)
                            .withTailText(" ${entry.signature.substringAfter(entry.name, "")}", true)
                        result.addElement(lookup)
                    }

                    // 5. Config, GUI, Persistent and Preference variables
                    for (entry in RenPyBuiltInCatalog.ENTRIES.values) {
                        if (entry.category in listOf("Config Variable", "GUI Variable", "Persistent Variable", "Preference Variable")) {
                            val lookup = LookupElementBuilder.create(entry.name)
                                .withIcon(AllIcons.Nodes.Variable)
                                .withTypeText(entry.category, true)
                                .withTailText(" - ${entry.description}", true)
                            result.addElement(lookup)
                        }
                    }

                    // 6. Screen Language UI Elements and Screen Actions
                    for (entry in RenPyBuiltInCatalog.ENTRIES.values) {
                        if (entry.category == "Screen Element") {
                            val lookup = LookupElementBuilder.create(entry.name)
                                .withIcon(AllIcons.Nodes.Tag)
                                .withTypeText(entry.category, true)
                                .withTailText(" - ${entry.description}", true)
                            result.addElement(lookup)
                        } else if (entry.category == "Screen Action") {
                            val lookup = LookupElementBuilder.create(entry.name)
                                .withIcon(AllIcons.Nodes.Function)
                                .withTypeText(entry.category, true)
                                .withTailText(" ${entry.signature.substringAfter(entry.name, "()")}", true)
                            result.addElement(lookup)
                        }
                    }
                }
            }
        )
    }
}
