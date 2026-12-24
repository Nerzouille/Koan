package dev.nerzouille.koan.data

import dev.nerzouille.koan.sync.ZenRows
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Local spaces, step 1 (docs/plans/LOCAL_SPACES_PLAN.md): the pure rules. Fake data only. */
class LocalSpacesTest {
    private fun space(uuid: String, order: Int, zen: Boolean = true, zenOrder: Int = if (zen) order else -1, container: String? = null) =
        SpaceEntity(uuid, uuid, "", emptyList(), containerGuid = container, order = order, zenOrigin = zen, zenOrder = zenOrder)

    private fun essential(id: String, bucket: String, order: Int, url: String = "https://$id.example/") = TabEntity(
        koanTabId = id, spaceUuid = "a", url = url, title = id, essential = true, pinned = true, essentialBucket = bucket, order = order,
    )

    private fun pull(spaces: List<SpaceEntity>, tabs: List<TabEntity> = emptyList()) =
        ZenRows(spaces, tabs, emptyList(), emptyList(), emptyMap())

    // ---- which essentials a space shows ----

    private val work = space("work", 0, container = "c-work")
    private val plain = space("plain", 1)
    private val all = listOf(
        essential("d1", "default", 0), essential("d2", "default", 8),
        essential("w1", "c-work", 0), essential("w2", "c-work", 8, url = "https://d1.example/"),
        essential("o1", "c-orphan", 0),
    )

    @Test
    fun separateOffShowsOneSetEverywhereWithoutRepeatingAPage() {
        val ids = SpaceLayout.essentials(work, all, listOf(work, plain), separate = false).map { it.koanTabId }
        // Default first, then the other sets by key; w2 is d1's page again.
        assertEquals(listOf("d1", "d2", "o1", "w1"), ids)
        assertEquals(ids, SpaceLayout.essentials(plain, all, listOf(work, plain), separate = false).map { it.koanTabId })
    }

    @Test
    fun separateOnShowsTheContainersSetAndOrphanSetsWithTheDefault() {
        assertEquals(listOf("w1", "w2"), SpaceLayout.essentials(work, all, listOf(work, plain), separate = true).map { it.koanTabId })
        val plainIds = SpaceLayout.essentials(plain, all, listOf(work, plain), separate = true).map { it.koanTabId }
        assertEquals(listOf("d1", "d2", "o1"), plainIds)
    }

    @Test
    fun aClosedEssentialIsNotShown() {
        val closed = all.map { if (it.koanTabId == "d2") it.copy(closed = true) else it }
        assertEquals(listOf("d1", "o1", "w1"), SpaceLayout.essentials(plain, closed, listOf(plain), separate = false).map { it.koanTabId })
    }

    @Test
    fun anEssentialJoinsTheSpacesContainerSetOnlyWhenSeparate() {
        assertEquals("default", SpaceLayout.bucketFor(work, separate = false))
        assertEquals("c-work", SpaceLayout.bucketFor(work, separate = true))
        assertEquals("default", SpaceLayout.bucketFor(plain, separate = true))
    }

    // ---- space order across pulls ----

    @Test
    fun thePhonesSpaceOrderSurvivesUntilZenReorders() {
        // On the phone: b moved before a, and a phone space sits after b.
        val room = listOf(space("b", 0, zenOrder = 1), space("phone", 1, zen = false), space("a", 2, zenOrder = 0))
        val pulled = listOf(space("a", 0), space("b", 1))
        assertEquals(mapOf("b" to 0, "phone" to 1, "a" to 2), ZenDiff.spaceOrders(room, pulled))

        // Zen itself swaps them: Zen wins, the phone space stays after the one it followed.
        val swapped = listOf(space("b", 0), space("a", 1))
        assertEquals(mapOf("b" to 0, "phone" to 1, "a" to 2), ZenDiff.spaceOrders(room, swapped))
        val rotated = listOf(space("b", 0), space("c", 1), space("a", 2))
        assertEquals(mapOf("b" to 0, "c" to 1, "phone" to 2, "a" to 3), ZenDiff.spaceOrders(room, rotated))
    }

    @Test
    fun aNewZenSpaceGoesAfterItsZenPredecessor() {
        val room = listOf(space("a", 0), space("phone", 1, zen = false), space("b", 2, zenOrder = 1))
        val pulled = listOf(space("new", 0), space("a", 1), space("b", 2))
        assertEquals(mapOf("new" to 0, "a" to 1, "phone" to 2, "b" to 3), ZenDiff.spaceOrders(room, pulled))
    }

    @Test
    fun aZenSpaceGoneFromZenGoesAndPhoneSpacesStay() {
        val room = listOf(space("a", 0), space("gone", 1), space("phone", 2, zen = false))
        val pulled = listOf(space("a", 0))
        val diff = ZenDiff.between(pull(pulled), room, emptyList(), emptyList(), emptyList())
        assertEquals(listOf("gone"), diff.spacesToDelete.map { it.uuid })
        assertEquals(mapOf("phone" to 1), diff.spacesToUpsert.associate { it.uuid to it.order })
    }

    @Test
    fun anEssentialsCardStaysInTheSpaceItWasOpenedIn() {
        val room = listOf(space("a", 0), space("b", 1))
        val pulledRow = TabEntity(
            koanTabId = "zen:ess:default:e", zenTabId = "e", spaceUuid = "a", url = "https://e.example/", title = "e",
            pinned = true, essential = true, essentialBucket = "default", order = 0, zenOrder = 0, origin = TabOrigin.ZEN,
            zenUrl = "https://e.example/",
        )
        val openInB = pulledRow.copy(spaceUuid = "b", cardOrder = 40)
        val diff = ZenDiff.between(pull(room, listOf(pulledRow)), room, listOf(openInB), emptyList(), emptyList())
        assertTrue("nothing changed", diff.isEmpty)
    }

    // ---- the v8 → v9 merge ----

    @Test
    fun theMigrationKeepsOneZenRowPerTabAndOnePhoneRowPerPage() {
        val rows = listOf(
            EssentialsMigration.Row("zen:s1:e", "e", "s1", "https://e/", zen = true, order = 0, cardOrder = null),
            EssentialsMigration.Row("zen:s2:e", "e", "s2", "https://e/", zen = true, order = 0, cardOrder = null),
            EssentialsMigration.Row("p2", null, "s2", "https://p/", zen = false, order = 0, cardOrder = 9),
            EssentialsMigration.Row("p1", null, "s1", "https://p/", zen = false, order = 4, cardOrder = null),
            EssentialsMigration.Row("p3", null, "s2", "https://p/", zen = false, order = 1, cardOrder = null),
        )
        val plan = EssentialsMigration.plan(rows, mapOf("s1" to 0, "s2" to 1))
        assertEquals(
            setOf(
                EssentialsMigration.Change.Keep("zen:s1:e", "zen:ess:default:e", null),
                EssentialsMigration.Change.Delete("zen:s2:e"),
                EssentialsMigration.Change.Keep("p1", "p1", 0),
                EssentialsMigration.Change.ToCard("p2"),
                EssentialsMigration.Change.Delete("p3"),
            ),
            plan.toSet(),
        )
    }
}
