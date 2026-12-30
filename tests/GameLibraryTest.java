package com.crdroid.gamespace;

import java.util.List;

public final class GameLibraryTest {
    public static void main(String[] args) {
        GameLibrary empty = new GameLibrary(null);
        assert empty.isEmpty();
        assert empty.selected("game", true, 0, 0) == null;
        GameLibrary list = new GameLibrary("manual=2;legacy;game=3");
        assert list.discover(List.of("game", "new", "skipped", "new"), "other;skipped");
        assert list.encode().equals("manual=2;legacy;game=3;new=1");
        assert !list.discover(List.of("game", "skipped"), "skipped");
        assert "manual".equals(list.selected("manual", true, 10, 10));
        assert list.selected("game", false, 10, 10) == null;
        assert list.selected("game", true, 10, 0) == null;
        assert list.selected("skipped", true, 10, 10) == null;
        assert list.remove("game");
        assert !list.remove("missing");
        assert !list.discover(List.of("game"), "game");
        assert new GameLibrary(list.encode()).selected("game", true, 0, 0) == null;
        System.out.println("GameSpace discovery, saved modes, manual removal and user isolation passed");
    }
}
