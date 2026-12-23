package edu.university.studentmanagement.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GuiNavigationTest {

    @Test
    void sectionTitlesMatchTheThreeSidebarViews() {
        assertEquals("Dashboard", GuiNavigation.sectionTitle(GuiNavigation.DASHBOARD));
        assertEquals("Students", GuiNavigation.sectionTitle(GuiNavigation.STUDENTS));
        assertEquals("Student management", GuiNavigation.sectionTitle(GuiNavigation.MANAGEMENT));
    }

    @Test
    void onlyTheThreeSidebarViewsAreAccepted() {
        assertTrue(GuiNavigation.isKnownView(GuiNavigation.DASHBOARD));
        assertTrue(GuiNavigation.isKnownView(GuiNavigation.STUDENTS));
        assertTrue(GuiNavigation.isKnownView(GuiNavigation.MANAGEMENT));
        assertFalse(GuiNavigation.isKnownView("settings"));
        assertThrows(IllegalArgumentException.class, () -> GuiNavigation.sectionTitle("settings"));
    }
}
