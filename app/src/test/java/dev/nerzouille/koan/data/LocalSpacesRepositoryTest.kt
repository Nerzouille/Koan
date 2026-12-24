package dev.nerzouille.koan.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Local spaces, step 1: the repository's operations on a real (in-memory) SQLite. Fake data only. */
@RunWith(AndroidJUnit4::class)
class LocalSpacesRepositoryTest {
    private val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), KoanDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    private val dao = db.dao()

    @After
    fun close() = db.close()

    private fun TestScope.repo(separate: Boolean = false) = SpacesRepository(dao, backgroundScope, flowOf(separate))

    private val zen = SpaceEntity("zen-a", "Zen A", "", emptyList(), order = 0, zenOrigin = true, zenOrder = 0)
    private val phone = LocalSpace.entity().copy(order = 1)

    private fun tab(id: String, space: String, order: Int, zen: Boolean = false) = TabEntity(
        koanTabId = id, zenTabId = if (zen) id else null, spaceUuid = space, url = "https://$id.example/", title = id, order = order,
        origin = if (zen) TabOrigin.ZEN else TabOrigin.LOCAL,
    )

    @Test
    fun aNewSpaceHasZensIdFormatAndGoesLast() = runTest {
        dao.upsertSpaces(listOf(zen, phone))
        val uuid = repo().edits.create("Reading", "📚", listOf(0xFF336699))
        assertTrue(uuid.startsWith("{") && uuid.endsWith("}"))
        val space = dao.space(uuid)!!
        assertEquals(2, space.order)
        assertFalse(space.zenOrigin)
    }

    @Test
    fun onlyPhoneSpacesCanBeEditedOrDeleted() = runTest {
        dao.upsertSpaces(listOf(zen, phone))
        val repo = repo()
        assertFalse(repo.edits.update(zen.copy(name = "Renamed")))
        assertEquals("Zen A", dao.space(zen.uuid)!!.name)
        assertTrue(repo.edits.update(phone.copy(name = "Mobile", order = 9)))
        assertEquals("Mobile" to 1, dao.space(phone.uuid)!!.let { it.name to it.order })
        assertNull(repo.edits.delete(zen.uuid))
    }

    @Test
    fun undoingAPinPutsEitherKindOfTabBack() = runTest {
        dao.upsertSpaces(listOf(zen, phone))
        val mine = tab("mine", phone.uuid, 0)
        val zens = tab("zens", zen.uuid, 0, zen = true)
        dao.upsertTabs(listOf(mine, zens))
        val pins = repo().pins

        val same = pins.pin(mine)
        assertEquals("mine", same)
        pins.undo(mine, same)
        assertEquals(mine, dao.tab("mine"))

        // Zen's tab: a phone copy is pinned and Zen's hidden; undone, only Zen's is left.
        val copy = pins.pin(zens)
        assertNotEquals("zens", copy)
        assertTrue(dao.tab("zens")!!.closed)
        pins.undo(zens, copy)
        assertEquals(zens, dao.tab("zens"))
        assertNull(dao.tab(copy))
    }

    @Test
    fun theLastSpaceCantBeDeleted() = runTest {
        dao.upsertSpaces(listOf(phone))
        assertNull(repo().edits.delete(phone.uuid))
    }

    @Test
    fun aDeletedSpaceComesBackWholeAndItsEssentialsStay() = runTest {
        dao.upsertSpaces(listOf(zen, phone))
        val essential = tab("ess", phone.uuid, 0).copy(essential = true, essentialBucket = "default", cardOrder = 5)
        val folder = FolderEntity("f", phone.uuid, name = "Folder", order = 8)
        dao.upsertFolders(listOf(folder))
        dao.upsertTabs(listOf(tab("t", phone.uuid, 0), tab("p", phone.uuid, 0).copy(pinned = true, folderId = "f"), essential))
        val repo = repo()

        val deleted = repo.edits.delete(phone.uuid)!!
        assertNull(dao.space(phone.uuid))
        assertEquals(listOf("ess"), dao.tabs().map { it.koanTabId })
        // The essential isn't the space's: it stays, without its card, in another space.
        assertEquals(zen.uuid to null, dao.tab("ess")!!.let { it.spaceUuid to it.cardOrder })
        assertTrue(dao.folders().isEmpty())

        repo.edits.restore(deleted)
        assertEquals(phone, dao.space(phone.uuid))
        assertEquals(setOf("t", "p", "ess"), dao.tabs().map { it.koanTabId }.toSet())
        assertEquals(phone.uuid to 5, dao.tab("ess")!!.let { it.spaceUuid to it.cardOrder })
        assertEquals(listOf(folder), dao.folders())
    }

    @Test
    fun spacesReorderAcrossZenAndPhone() = runTest {
        dao.upsertSpaces(listOf(zen, phone))
        repo().edits.reorder(listOf(phone.uuid, zen.uuid))
        assertEquals(listOf(phone.uuid, zen.uuid), dao.spaces().sortedBy { it.order }.map { it.uuid })
    }

    @Test
    fun pinningAPhoneTabKeepsItsCardAndGivesItAZenId() = runTest {
        dao.upsertSpaces(listOf(phone))
        dao.upsertTabs(listOf(tab("t", phone.uuid, 16)))
        val id = repo().pins.pin(dao.tab("t")!!)
        val pinned = dao.tab(id)!!
        assertEquals("t", id)
        assertTrue(pinned.pinned)
        assertEquals(16, pinned.cardOrder)
        assertTrue(pinned.zenTabId!!.matches(Regex("\\d+-[0-9a-f-]{36}")))

        val back = repo().pins.unpin(pinned)
        assertEquals(false to 16, dao.tab(back)!!.let { it.pinned to it.order })
        assertNull(dao.tab(back)!!.cardOrder)
    }

    @Test
    fun pinningAZenTabMakesAPhoneCopyAndHidesZens() = runTest {
        dao.upsertSpaces(listOf(zen))
        dao.upsertTabs(listOf(tab("zen:t", zen.uuid, 8, zen = true)))
        val id = repo().pins.pin(dao.tab("zen:t")!!)
        assertNotEquals("zen:t", id)
        val copy = dao.tab(id)!!
        assertEquals(TabOrigin.LOCAL, copy.origin)
        assertTrue(copy.pinned)
        assertNotEquals("zen:t", copy.zenTabId)
        assertTrue("Zen's stays, hidden, so a sync doesn't bring it back", dao.tab("zen:t")!!.closed)
    }

    @Test
    fun aMovedTabLandsAtTheFrontOfTheOtherStack() = runTest {
        dao.upsertSpaces(listOf(zen, phone))
        dao.upsertTabs(listOf(tab("here", phone.uuid, 0), tab("there", zen.uuid, 40), tab("zen:z", zen.uuid, 48, zen = true)))
        val repo = repo()
        assertEquals("here", repo.pins.move(dao.tab("here")!!, zen.uuid))
        assertEquals(zen.uuid to 49, dao.tab("here")!!.let { it.spaceUuid to it.order })

        val copy = repo.pins.move(dao.tab("zen:z")!!, phone.uuid)
        assertEquals(phone.uuid, dao.tab(copy)!!.spaceUuid)
        assertTrue(dao.tab("zen:z")!!.closed)
    }

    @Test
    fun anEssentialJoinsTheSetTheSettingSays() = runTest {
        val work = phone.copy(containerGuid = "c-work")
        dao.upsertSpaces(listOf(work))
        dao.upsertTabs(listOf(tab("a", work.uuid, 0), tab("b", work.uuid, 8)))
        repo(separate = false).essentials.add(dao.tab("a")!!, "https://a.example/", "a").join()
        assertEquals("default", dao.tab("a")!!.essentialBucket)
        assertNotNull(dao.tab("a")!!.zenTabId)

        val separate = repo(separate = true)
        testScheduler.runCurrent()
        separate.essentials.add(dao.tab("b")!!, "https://b.example/", "b").join()
        assertEquals("c-work", dao.tab("b")!!.essentialBucket)
    }

    @Test
    fun signOutKeepsPhoneSpacesAndBringsTheirTabsHome() = runTest {
        dao.upsertSpaces(listOf(zen, phone))
        dao.upsertTabs(listOf(tab("zen:z", zen.uuid, 0, zen = true), tab("opened-in-zen", zen.uuid, 8), tab("mine", phone.uuid, 0)))
        dao.dropZenData(LocalSpace.entity())
        assertEquals(listOf(phone.uuid), dao.spaces().map { it.uuid })
        assertEquals(mapOf("opened-in-zen" to phone.uuid, "mine" to phone.uuid), dao.tabs().associate { it.koanTabId to it.spaceUuid })
    }

    @Test
    fun signOutWithoutAPhoneSpaceMakesOne() = runTest {
        dao.upsertSpaces(listOf(zen))
        dao.upsertTabs(listOf(tab("opened-in-zen", zen.uuid, 8)))
        dao.dropZenData(LocalSpace.entity())
        assertEquals(listOf(LocalSpace.UUID), dao.spaces().map { it.uuid })
        assertEquals(LocalSpace.UUID, dao.tab("opened-in-zen")!!.spaceUuid)
    }
}
