package eu.kanade.tachiyomi.ui.reader.viewer.webgpu

import ca.mpreg.webgpuviewer.renderer.ImageFilterWgsl
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode

@Execution(ExecutionMode.CONCURRENT)
class WebGpuShaderPresetsTest {

    @Test
    fun `every built-in WGSL preset parses cleanly with ImageFilterWgsl`() {
        for (preset in WebGpuShaderPreset.entries) {
            val filter = ImageFilterWgsl(preset.source, preset.name)
            filter.params.shouldNotBeEmpty()
            filter.applies(2.0f).shouldBeTrue()
            filter.halo(2.0f) shouldBeGreaterThan 0
        }
    }

    @Test
    fun `CAS sharpen and line enhance run at 1x scale while Anime4K skips 1x and upscales 2x`() {
        val cas = ImageFilterWgsl(WebGpuShaderPreset.CAS_SHARPEN.source, "CAS")
        cas.applies(1.0f).shouldBeTrue()
        cas.scale(1.0f) shouldBe 1.0f
        cas.params.map { it.name } shouldContainExactly listOf("sharpness")

        val line = ImageFilterWgsl(WebGpuShaderPreset.MANGA_LINE_ENHANCE.source, "Line")
        line.applies(1.0f).shouldBeTrue()
        line.scale(1.0f) shouldBe 1.0f
        line.params.map { it.name } shouldContainExactly listOf("strength", "line_darkening", "denoise")

        val anime4k = ImageFilterWgsl(WebGpuShaderPreset.ANIME4K_FAST.source, "Anime4K")
        anime4k.applies(1.0f).shouldBeFalse()
        anime4k.applies(1.5f).shouldBeTrue()
        anime4k.scale(1.5f) shouldBe 2.0f
        anime4k.params.map { it.name } shouldContainExactly listOf("push_strength", "sharpen")
    }

    @Test
    fun `built-in shader entries round-trip through WebGpuShaders serializer`() {
        val shaders = listOf(
            WebGpuShader(
                file = WebGpuShaderPreset.CAS_SHARPEN.file,
                name = "CAS sharpen",
                values = mapOf("sharpness" to 0.8f),
            ),
            WebGpuShader(
                file = "12345678-1234-1234-1234-123456789abc.wgsl",
                name = "Custom user shader",
                values = emptyMap(),
            ),
        )

        val serialized = WebGpuShaders.serialize(shaders)
        val deserialized = WebGpuShaders.deserialize(serialized)

        deserialized shouldBe shaders
        WebGpuShaderPreset.activeIn(deserialized) shouldBe WebGpuShaderPreset.CAS_SHARPEN
    }
}
