# Node Editor

Pure operations for moving anchors, moving handles, changing node smoothness, splitting cubic segments and deleting anchors.

Deleting an anchor is a topology edit and can change the curve. The result reports this so the host can preview the edit and create an undoable command.
