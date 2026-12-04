package io.mayasoft.renpy.flow

import com.intellij.openapi.project.Project
import com.intellij.psi.PsiManager
import com.intellij.psi.search.FileTypeIndex
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.psi.util.PsiTreeUtil
import io.mayasoft.renpy.language.RenPyFile
import io.mayasoft.renpy.language.RenpyFileType
import io.mayasoft.renpy.psi.*

/**
 * Node in the story flow graph representing a narrative point of interest (label, menu, choice, or entry point).
 */
data class FlowNode(
    val id: String,
    val label: String,
    val type: FlowNodeType,
    val file: String? = null,
    val line: Int? = null
)

/**
 * Semantic classification of story flow nodes.
 */
enum class FlowNodeType {
    ENTRY_POINT,
    LABEL,
    MENU,
    CHOICE,
    CALL_TARGET
}

/**
 * Directed edge representing a control-flow transition (jump, call, or menu choice branch) between two nodes.
 */
data class FlowEdge(
    val fromNodeId: String,
    val toNodeId: String,
    val edgeType: FlowEdgeType,
    val description: String? = null
)

/**
 * Types of narrative flow transitions.
 */
enum class FlowEdgeType {
    JUMP,
    CALL,
    CHOICE_BRANCH,
    FALLTHROUGH
}

/**
 * Immutable story flow graph model containing nodes and transition edges with exporters to
 * Mermaid flowchart syntax, Graphviz DOT syntax, and hierarchical text outlines.
 */
data class StoryFlowGraph(
    val nodes: List<FlowNode>,
    val edges: List<FlowEdge>
) {
    /**
     * Serializes the story flow graph into a GitHub/Markdown-compatible Mermaid flowchart (`graph TD`).
     */
    fun toMermaid(): String {
        val sb = StringBuilder()
        sb.appendLine("```mermaid")
        sb.appendLine("graph TD")

        for (node in nodes) {
            val safeId = sanitizeId(node.id)
            val escapedLabel = node.label.replace("\"", "'")
            when (node.type) {
                FlowNodeType.ENTRY_POINT -> sb.appendLine("    $safeId([\"$escapedLabel\"])")
                FlowNodeType.MENU -> sb.appendLine("    $safeId{\"$escapedLabel\"}")
                FlowNodeType.CHOICE -> sb.appendLine("    $safeId[\"$escapedLabel\"]")
                else -> sb.appendLine("    $safeId[\"$escapedLabel\"]")
            }
        }

        for (edge in edges) {
            val from = sanitizeId(edge.fromNodeId)
            val to = sanitizeId(edge.toNodeId)
            val desc = edge.description
            if (!desc.isNullOrBlank()) {
                val escapedDesc = desc.replace("\"", "'")
                when (edge.edgeType) {
                    FlowEdgeType.CALL -> sb.appendLine("    $from -. \"call: $escapedDesc\" .-> $to")
                    FlowEdgeType.CHOICE_BRANCH -> sb.appendLine("    $from -->|\"$escapedDesc\"| $to")
                    else -> sb.appendLine("    $from -->|\"$escapedDesc\"| $to")
                }
            } else {
                when (edge.edgeType) {
                    FlowEdgeType.CALL -> sb.appendLine("    $from -. \"call\" .-> $to")
                    else -> sb.appendLine("    $from --> $to")
                }
            }
        }

        sb.appendLine("```")
        return sb.toString()
    }

    /**
     * Serializes the story flow graph into Graphviz DOT format.
     */
    fun toDot(): String {
        val sb = StringBuilder()
        sb.appendLine("digraph StoryFlow {")
        sb.appendLine("    rankdir=TB;")
        sb.appendLine("    node [shape=box, style=\"rounded,filled\", fillcolor=\"#F8F9FA\", fontname=\"Helvetica\"];")
        sb.appendLine("    edge [fontname=\"Helvetica\", fontsize=10];")

        for (node in nodes) {
            val safeId = sanitizeId(node.id)
            val escapedLabel = node.label.replace("\"", "\\\"")
            val shape = when (node.type) {
                FlowNodeType.ENTRY_POINT -> "ellipse, fillcolor=\"#D1E7DD\""
                FlowNodeType.MENU -> "diamond, fillcolor=\"#FFF3CD\""
                FlowNodeType.CHOICE -> "box, fillcolor=\"#CFE2FF\""
                else -> "box, fillcolor=\"#E2E3E5\""
            }
            sb.appendLine("    \"$safeId\" [label=\"$escapedLabel\", shape=$shape];")
        }

        for (edge in edges) {
            val from = sanitizeId(edge.fromNodeId)
            val to = sanitizeId(edge.toNodeId)
            val desc = edge.description
            val style = if (edge.edgeType == FlowEdgeType.CALL) ", style=dashed" else ""
            if (!desc.isNullOrBlank()) {
                val escapedDesc = desc.replace("\"", "\\\"")
                sb.appendLine("    \"$from\" -> \"$to\" [label=\"$escapedDesc\"$style];")
            } else {
                sb.appendLine("    \"$from\" -> \"$to\" [$style];")
            }
        }

        sb.appendLine("}")
        return sb.toString()
    }

    fun toOutline(): String {
        val sb = StringBuilder()
        sb.appendLine("Ren'Py Story Flow Outline")
        sb.appendLine("=========================")
        sb.appendLine("Total Nodes: ${nodes.size} | Total Transitions: ${edges.size}\n")

        val nodeMap = nodes.associateBy { it.id }
        val outgoingEdges = edges.groupBy { it.fromNodeId }

        for (node in nodes.filter { it.type == FlowNodeType.ENTRY_POINT || it.type == FlowNodeType.LABEL }) {
            sb.appendLine("● [${node.type}] ${node.label} (${node.file ?: "unknown"})")
            val out = outgoingEdges[node.id] ?: emptyList()
            for (edge in out) {
                val target = nodeMap[edge.toNodeId]
                val targetName = target?.label ?: edge.toNodeId
                val desc = if (!edge.description.isNullOrBlank()) " [${edge.description}]" else ""
                sb.appendLine("  └── ${edge.edgeType}$desc ➔ $targetName")
            }
            sb.appendLine()
        }

        return sb.toString()
    }

    private fun sanitizeId(id: String): String {
        return id.replace(Regex("[^a-zA-Z0-9_]"), "_")
    }
}

object RenPyStoryFlowBuilder {

    fun buildFromProject(project: Project): StoryFlowGraph {
        val files = FileTypeIndex.getFiles(RenpyFileType, GlobalSearchScope.projectScope(project))
        val psiManager = PsiManager.getInstance(project)
        val renpyFiles = files.mapNotNull { psiManager.findFile(it) as? RenPyFile }
        return buildFromFiles(renpyFiles)
    }

    fun buildFromFile(file: RenPyFile): StoryFlowGraph {
        return buildFromFiles(listOf(file))
    }

    fun buildFromFiles(files: Collection<RenPyFile>): StoryFlowGraph {
        val nodes = mutableListOf<FlowNode>()
        val edges = mutableListOf<FlowEdge>()
        val knownNodeIds = mutableSetOf<String>()

        fun registerNode(node: FlowNode) {
            if (knownNodeIds.add(node.id)) {
                nodes.add(node)
            }
        }

        for (file in files) {
            val fileName = file.name
            val labelStatements = PsiTreeUtil.findChildrenOfType(file, RenPyLabelStatement::class.java)

            for (labelStmt in labelStatements) {
                // Ignore UI label displayables nested inside screens, transforms, or styles
                if (PsiTreeUtil.getParentOfType(labelStmt, RenPyScreenStatement::class.java) != null) continue
                if (PsiTreeUtil.getParentOfType(labelStmt, RenPyTransformStatement::class.java) != null) continue
                if (PsiTreeUtil.getParentOfType(labelStmt, RenPyStyleStatement::class.java) != null) continue

                val labelName = labelStmt.labelDeclaration.text.trim()
                if (labelName == "_" || labelName.isBlank() || labelName.startsWith("\"") || labelName.startsWith("'")) continue

                val isEntry = labelName in setOf("start", "splashscreen", "main_menu", "after_load")
                val nodeId = "label_$labelName"

                registerNode(
                    FlowNode(
                        id = nodeId,
                        label = "label $labelName",
                        type = if (isEntry) FlowNodeType.ENTRY_POINT else FlowNodeType.LABEL,
                        file = fileName
                    )
                )

                // Inspect jumps, calls, and menus inside this label
                val jumps = PsiTreeUtil.findChildrenOfType(labelStmt, RenPyJumpStatement::class.java)
                for (jump in jumps) {
                    val target = jump.labelReference?.text?.trim() ?: continue
                    val targetId = "label_$target"
                    registerNode(
                        FlowNode(
                            id = targetId,
                            label = "label $target",
                            type = FlowNodeType.LABEL
                        )
                    )
                    edges.add(
                        FlowEdge(
                            fromNodeId = nodeId,
                            toNodeId = targetId,
                            edgeType = FlowEdgeType.JUMP,
                            description = "jump"
                        )
                    )
                }

                val calls = PsiTreeUtil.findChildrenOfType(labelStmt, RenPyCallStatement::class.java)
                for (call in calls) {
                    val target = call.labelReference?.text?.trim() ?: continue
                    val targetId = "label_$target"
                    registerNode(
                        FlowNode(
                            id = targetId,
                            label = "label $target",
                            type = FlowNodeType.CALL_TARGET
                        )
                    )
                    edges.add(
                        FlowEdge(
                            fromNodeId = nodeId,
                            toNodeId = targetId,
                            edgeType = FlowEdgeType.CALL,
                            description = "call"
                        )
                    )
                }

                val menus = PsiTreeUtil.findChildrenOfType(labelStmt, RenPyMenuStatement::class.java)
                var menuIndex = 0
                for (menu in menus) {
                    menuIndex++
                    val menuId = "${nodeId}_menu_$menuIndex"
                    registerNode(
                        FlowNode(
                            id = menuId,
                            label = "menu in $labelName",
                            type = FlowNodeType.MENU,
                            file = fileName
                        )
                    )
                    edges.add(
                        FlowEdge(
                            fromNodeId = nodeId,
                            toNodeId = menuId,
                            edgeType = FlowEdgeType.FALLTHROUGH
                        )
                    )

                    val choices = PsiTreeUtil.findChildrenOfType(menu, RenPyMenuChoice::class.java)
                    var choiceIndex = 0
                    for (choice in choices) {
                        choiceIndex++
                        val choiceText = choice.text.lines().firstOrNull()?.trim() ?: "choice $choiceIndex"
                        val choiceId = "${menuId}_choice_$choiceIndex"

                        registerNode(
                            FlowNode(
                                id = choiceId,
                                label = choiceText,
                                type = FlowNodeType.CHOICE,
                                file = fileName
                            )
                        )
                        edges.add(
                            FlowEdge(
                                fromNodeId = menuId,
                                toNodeId = choiceId,
                                edgeType = FlowEdgeType.CHOICE_BRANCH,
                                description = choiceText
                            )
                        )

                        // Check if choice branches directly jump or call
                        val choiceJumps = PsiTreeUtil.findChildrenOfType(choice, RenPyJumpStatement::class.java)
                        for (cj in choiceJumps) {
                            val ctarget = cj.labelReference?.text?.trim() ?: continue
                            val ctargetId = "label_$ctarget"
                            registerNode(
                                FlowNode(
                                    id = ctargetId,
                                    label = "label $ctarget",
                                    type = FlowNodeType.LABEL
                                )
                            )
                            edges.add(
                                FlowEdge(
                                    fromNodeId = choiceId,
                                    toNodeId = ctargetId,
                                    edgeType = FlowEdgeType.JUMP,
                                    description = "jump"
                                )
                            )
                        }
                    }
                }
            }
        }

        return StoryFlowGraph(nodes, edges)
    }
}
