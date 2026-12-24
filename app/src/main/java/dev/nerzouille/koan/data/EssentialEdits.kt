package dev.nerzouille.koan.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Essentials, which belong to a set (Zen's buckets), not a space. [separate]: "Separate Essentials
 * per container" in effect, which decides the set an essential added from a space joins.
 */
class EssentialEdits(private val dao: KoanDao, private val scope: CoroutineScope, private val separate: StateFlow<Boolean>) {
    /**
     * The page in [tab] joins the Essentials set of [space] (the current one). A phone tab moves
     * there itself (keeping its card while it is open); a Zen tab gets a phone-only copy, so a
     * sync never undoes it.
     */
    fun add(tab: TabEntity, url: String, title: String, space: SpaceEntity? = null) = scope.launch {
        val home = space ?: dao.space(tab.spaceUuid) ?: return@launch
        val bucket = SpaceLayout.bucketFor(home, separate.value)
        val order = dao.maxEssentialOrder(bucket) + STRIDE
        if (tab.origin == TabOrigin.LOCAL) {
            val card = if (tab.inStack) tab.stackOrder else null
            dao.setEssential(tab.koanTabId, true, bucket, order, cardOrder = card, zenTabId = TabEntity.newZenTabId())
        } else {
            val copy = TabEntity(
                UUID.randomUUID().toString(), zenTabId = TabEntity.newZenTabId(), spaceUuid = home.uuid, url = url,
                title = title.ifBlank { url },
                iconUrl = tab.iconUrl, staticIcon = tab.staticIcon, essential = true, essentialBucket = bucket, order = order,
            )
            dao.upsertTabs(listOf(copy))
        }
    }

    /** A phone-only essential goes back to being a normal tab (or goes, if it has no card). */
    fun remove(tab: TabEntity) = scope.launch {
        if (tab.origin != TabOrigin.LOCAL || !tab.essential) return@launch
        val card = tab.cardOrder
        if (card != null) {
            dao.setEssential(tab.koanTabId, essential = false, bucket = null, order = card, cardOrder = null, zenTabId = null)
        } else {
            dao.deleteLocal(listOf(tab.koanTabId))
        }
    }

    /** [ordered] = one set's essentials in their new order (every space showing that set follows). */
    suspend fun reorder(ordered: List<TabEntity>) = ordered.forEachIndexed { i, t -> dao.setTabOrder(t.koanTabId, i * STRIDE) }

    private companion object {
        const val STRIDE = dev.nerzouille.koan.sync.ZenRoomMapper.ORDER_STRIDE
    }
}
