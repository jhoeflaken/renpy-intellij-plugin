package io.mayasoft.renpy.flow

import com.intellij.ui.JBColor
import java.awt.*
import java.awt.geom.RoundRectangle2D
import javax.swing.JPanel
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.PI
import kotlin.math.max

/**
 * Interactive Swing canvas providing offline rendering of the [StoryFlowGraph]
 * with auto-layout, node categorization, and antialiased connector arrows.
 */
class RenPyStoryFlowCanvas(private val graph: StoryFlowGraph) : JPanel() {

    init {
        background = JBColor(Color(0xF8, 0xF9, 0xFA), Color(0x2B, 0x2D, 0x30))
        isOpaque = true
    }

    override fun getPreferredSize(): Dimension {
        val nodeCount = max(1, graph.nodes.size)
        return Dimension(780, max(500, nodeCount * 70 + 80))
    }

    override fun paintComponent(g: Graphics) {
        super.paintComponent(g)
        val g2 = g as? Graphics2D ?: return
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)

        if (graph.nodes.isEmpty()) {
            g2.color = JBColor.GRAY
            g2.font = font.deriveFont(Font.ITALIC, 14f)
            val msg = "No story flow nodes found in project."
            val fm = g2.fontMetrics
            g2.drawString(msg, (width - fm.stringWidth(msg)) / 2, height / 2)
            return
        }

        // Layout nodes vertically with horizontal center alignment
        val nodeWidth = 220
        val nodeHeight = 44
        val startY = 40
        val spacingY = 70
        val centerX = width / 2

        val nodePositions = mutableMapOf<String, Point>()
        graph.nodes.forEachIndexed { index, node ->
            val x = centerX - (nodeWidth / 2)
            val y = startY + (index * spacingY)
            nodePositions[node.id] = Point(x, y)
        }

        // Draw transition edges
        g2.stroke = BasicStroke(2f)
        for (edge in graph.edges) {
            val from = nodePositions[edge.fromNodeId] ?: continue
            val to = nodePositions[edge.toNodeId] ?: continue

            val x1 = from.x + (nodeWidth / 2)
            val y1 = from.y + nodeHeight
            val x2 = to.x + (nodeWidth / 2)
            val y2 = to.y

            g2.color = when (edge.edgeType) {
                FlowEdgeType.CALL -> JBColor(Color(0x7B, 0x1F, 0xA2), Color(0xBA, 0x68, 0xC8))
                FlowEdgeType.CHOICE_BRANCH -> JBColor(Color(0x00, 0x79, 0x6B), Color(0x4D, 0xBC, 0xB5))
                else -> JBColor(Color(0x45, 0x5A, 0x64), Color(0x90, 0xA4, 0xAE))
            }

            if (y2 > y1) {
                g2.drawLine(x1, y1, x2, y2)
                drawArrowHead(g2, x1, y1, x2, y2)
            } else {
                // Curved back-edge
                val curveOffset = 60
                g2.drawArc(x1 - curveOffset, y2, curveOffset * 2, (y1 - y2).coerceAtLeast(20), 90, 180)
            }

            if (!edge.description.isNullOrBlank()) {
                g2.font = font.deriveFont(Font.PLAIN, 10f)
                val desc = edge.description
                val labelX = (x1 + x2) / 2 + 8
                val labelY = (y1 + y2) / 2
                g2.drawString(desc, labelX, labelY)
            }
        }

        // Draw nodes
        for (node in graph.nodes) {
            val pt = nodePositions[node.id] ?: continue
            val rect = RoundRectangle2D.Float(pt.x.toFloat(), pt.y.toFloat(), nodeWidth.toFloat(), nodeHeight.toFloat(), 12f, 12f)

            val fillColor = when (node.type) {
                FlowNodeType.ENTRY_POINT -> JBColor(Color(0xC8, 0xE6, 0xC9), Color(0x1B, 0x5E, 0x20))
                FlowNodeType.MENU -> JBColor(Color(0xFF, 0xE0, 0xB2), Color(0xE6, 0x51, 0x00))
                FlowNodeType.CHOICE -> JBColor(Color(0xE1, 0xBE, 0xE7), Color(0x4A, 0x14, 0x8C))
                else -> JBColor(Color(0xBB, 0xDE, 0xFB), Color(0x0D, 0x47, 0xA1))
            }

            val borderColor = when (node.type) {
                FlowNodeType.ENTRY_POINT -> JBColor(Color(0x2E, 0x7D, 0x32), Color(0x81, 0xC7, 0x84))
                FlowNodeType.MENU -> JBColor(Color(0xEF, 0x6C, 0x00), Color(0xFF, 0xB7, 0x4D))
                FlowNodeType.CHOICE -> JBColor(Color(0x6A, 0x1B, 0x9A), Color(0xBA, 0x68, 0xC8))
                else -> JBColor(Color(0x19, 0x76, 0xD2), Color(0x64, 0xB5, 0xF6))
            }

            g2.color = fillColor
            g2.fill(rect)
            g2.color = borderColor
            g2.stroke = BasicStroke(2f)
            g2.draw(rect)

            // Label text
            g2.color = JBColor(0x1A1A1A, 0xF0F0F0)
            g2.font = font.deriveFont(Font.BOLD, 12f)
            val fm = g2.fontMetrics
            val text = context(nodeWidth - 20) {
                truncateText(node.label, fm)
            }
            val textX = pt.x + (nodeWidth - fm.stringWidth(text)) / 2
            val textY = pt.y + ((nodeHeight - fm.height) / 2) + fm.ascent
            g2.drawString(text, textX, textY)
        }
    }

    private fun drawArrowHead(g2: Graphics2D, x1: Int, y1: Int, x2: Int, y2: Int) {
        val arrowSize = 6
        val angle = atan2((y2 - y1).toDouble(), (x2 - x1).toDouble())
        val xPoints = intArrayOf(
            x2,
            (x2 - arrowSize * cos(angle - PI / 6)).toInt(),
            (x2 - arrowSize * cos(angle + PI / 6)).toInt()
        )
        val yPoints = intArrayOf(
            y2,
            (y2 - arrowSize * sin(angle - PI / 6)).toInt(),
            (y2 - arrowSize * sin(angle + PI / 6)).toInt()
        )
        g2.fillPolygon(xPoints, yPoints, 3)
    }

    context(maxWidth: Int)
    private fun truncateText(text: String, fm: FontMetrics): String {
        if (fm.stringWidth(text) <= maxWidth) return text
        var truncated = text
        while (truncated.isNotEmpty() && fm.stringWidth("$truncated...") > maxWidth) {
            truncated = truncated.dropLast(1)
        }
        return "$truncated..."
    }
}
