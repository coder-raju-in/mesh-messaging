
package com.mesh.messaging

import android.content.Context
import java.util.UUID

object IdentityManager {

    private const val PREFS_NAME = "mesh_identity"
    private const val KEY_MESH_ID = "mesh_id"

    fun getMeshId(context: Context): String {
        val prefs = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        var meshId = prefs.getString(KEY_MESH_ID, null)

        if (meshId == null) {
            meshId = "MESH-" + UUID.randomUUID()
                .toString()
                .uppercase()

            prefs.edit()
                .putString(KEY_MESH_ID, meshId)
                .apply()
        }

        return meshId
    }
}
