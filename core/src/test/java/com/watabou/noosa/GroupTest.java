package com.watabou.noosa;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

public class GroupTest {
    @Test
    public void backgroundCanBeAddedBeforeOrAfterMarkers() {
        for (boolean markerFirst : new boolean[]{false, true}) {
            Group group = new Group();
            Gizmo outline = new Gizmo();
            Gizmo marker = new Gizmo();
            if (markerFirst) group.add(marker);
            group.addToBack(outline);
            if (!markerFirst) group.add(marker);

            assertSame(group, outline.parent);
            assertEquals(2, group.length);
            assertEquals(0, group.indexOf(outline));
            assertEquals(1, group.indexOf(marker));
        }
    }
}
