package forge3d.core

import org.junit.Test

class BooleanRetryTest {
    @Test fun touchingSurfacesDoNotFail() {
        for (a in listOf("uv_sphere", "cone", "cylinder")) for (b in listOf("cube", "cylinder")) for (off in listOf(Vec3(0.0, 0.0, 0.0), Vec3(0.5, 0.0, 0.0), Vec3(0.5, 0.5, 0.5), Vec3(0.3, 0.7, 0.2))) for (op in listOf("difference", "union")) {
            if (a == b && off.length() == 0.0) continue
            val y = Primitives.create(b, emptyMap<String, Any?>()); for (i in y.p.indices) y.p[i] = y.p[i] + off
            Csg.boolean(Primitives.create(a, emptyMap<String, Any?>()), y, op)
        }
    }
}
