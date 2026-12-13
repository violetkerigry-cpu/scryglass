package miyucomics.scryglass.misc

import miyucomics.scryglass.visions.AbstractVision
import net.minecraft.client.gui.GuiGraphics

object ClientManager {
	var frame: MutableMap<Int, AbstractVision> = mutableMapOf()

	fun render(guiGraphics: GuiGraphics, tickDelta: Float) {
		frame.forEach { (_, vision) -> vision.render(guiGraphics, tickDelta) }
	}
}
