package dev.roy.vtuber

import java.time.ZoneId
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class BridgeTest {
    @get:Rule val tmp = TemporaryFolder()

    @Test fun rustSessionAndWireFormat() {
        fun dispatch(json: String) = snapshotJson.decodeFromString<Ui>(NativeBridge.dispatch(tmp.root.absolutePath, json))
        val first = dispatch("""{"cmd":"open"}""")
        assertTrue(first.busy)
        assertTrue(first.rows.isEmpty())
        assertEquals("subs", first.metric)
        assertEquals(76, first.roster)
        assertFalse(dispatch("""{"cmd":"cancel"}""").busy)
        assertFalse(NativeBridge.work(first.epoch))
        val roster = dispatch("""{"cmd":"tab","value":"library"}""")
        val artist = roster.artists.first { it.alias == "Hoshimachi Suisei" }
        assertEquals("星街すいせい", artist.name)
        val detail = dispatch("""{"cmd":"artist","id":"$CHANNEL"}""").detail!!
        assertEquals(artist, detail.artist)
        assertTrue(detail.trend.points.isEmpty())
        assertEquals("original", dispatch("""{"cmd":"panel","value":"songs"}""").detail!!.kind)
        assertEquals("listeners", dispatch("""{"cmd":"tab","value":"music"}""").metric)
        assertTrue(dispatch("""{"cmd":"oops"}""").fatal)
        assertFalse(dispatch("""{"cmd":"view"}""").fatal)
    }

    @Test fun localTimeKeepsTheCorrectDay() {
        assertEquals("01/01 09:00", clock(0, ZoneId.of("Asia/Tokyo")))
        assertEquals("12/31 16:00", clock(0, ZoneId.of("America/Los_Angeles")))
        assertEquals("11/03 01:30", clock(1730611800, ZoneId.of("America/New_York")))
        assertEquals("11/03 01:30", clock(1730615400, ZoneId.of("America/New_York")))
    }

    @Test fun numbersAndLinks() {
        assertEquals("1.23 亿", compact(123456789))
        assertEquals("−3.4 万", signed(-34000))
        assertEquals("0", signed(0))
        assertEquals("+12,345", signed(12345, false))
        assertEquals("1:02:03", timestamp(3723))
        assertEquals("https://www.youtube.com/watch?v=abcd1234_ef&t=85", youtube("abcd1234_ef", 85))
        assertEquals("https://music.youtube.com/watch?v=abcd1234_ef", youtube("abcd1234_ef", 0, true))
    }
    companion object { const val CHANNEL = "UC5CwaMl1eIgY8h02uZw7u8A" }
}
