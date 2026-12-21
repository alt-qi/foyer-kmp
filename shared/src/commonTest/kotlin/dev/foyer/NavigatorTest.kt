package dev.foyer

import kotlin.test.*

class NavigatorTest {
    @Test fun returnsToOriginAndKeepsOnlyLastSelection() {
        val nav = Navigator()
        nav.open(Route.Details(3))
        nav.open(Route.Details(7))
        assertEquals(Route.Details(7), nav.stack.last())
        nav.back()
        assertEquals(Route.Catalog, nav.stack.last())
        nav.open(Route.Favorites)
        nav.open(Route.Details(9))
        nav.back()
        assertEquals(Route.Favorites, nav.stack.last())
        nav.back()
        nav.back()
        assertEquals(Route.Catalog, nav.stack.single())
    }
}
