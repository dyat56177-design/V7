package forge3d.core

import kotlin.test.*
import org.junit.Test

class StabilityTest {
    @Test fun compressedUndoRestoresAndStaysSmall() {
        val ed = Editor(); val o = ed.addPrimitive("cube", emptyMap<String, Any?>(), null, null)
        o.mesh = MeshOps.subdivide(Primitives.cube(2.0, 2.0, 2.0), 4)
        val faces = o.mesh.f.size; val raw = SceneJson.write(ed.scene, ed.selected).length
        repeat(10) { ed.checkpoint("step") }
        assertTrue(ed.historySize() < raw * 10L / 2, "history ${ed.historySize()} raw $raw")
        o.mesh = Mesh(); assertTrue(ed.undo()); assertEquals(faces, ed.obj(o.id).mesh.f.size)
    }
    @Test fun booleanWorksFromASmallStack() {
        var made = 0; var error: Throwable? = null
        val t = Thread(null, { try { made = Csg.boolean(Primitives.create("uv_sphere", mapOf("segments" to 48, "rings" to 24)), Primitives.cube(1.0, 1.0, 1.0), "difference").f.size } catch (e: Throwable) { error = e } }, "small", 256L shl 10)
        t.start(); t.join(); assertTrue(made > 0 || (error is IllegalArgumentException && "too complex" !in error!!.message!!), "$error")
    }
}
