package org.prismos.studio;

import android.app.PendingIntent;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public final class EdgeTile extends TileService {
    @Override public void onStartListening() {
        super.onStartListening();
        Tile tile = getQsTile();
        if (tile == null) return;
        tile.setState(Tile.STATE_INACTIVE);
        tile.updateTile();
    }

    @Override public void onClick() {
        super.onClick();
        Runnable open = () -> startActivityAndCollapse(PendingIntent.getActivity(
                this, 0, EdgeActivity.intent(this), PendingIntent.FLAG_IMMUTABLE));
        if (isLocked()) unlockAndRun(open);
        else open.run();
    }
}
