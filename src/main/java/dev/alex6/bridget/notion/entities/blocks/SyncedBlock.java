package dev.alex6.bridget.notion.entities.blocks;

import dev.alex6.bridget.notion.entities.Block;
import dev.alex6.bridget.notion.entities.TypedObject;

import java.util.List;

public class SyncedBlock {
    private DuplicateSyncedBlock syncedFrom;
    private List<Block> children;

    public DuplicateSyncedBlock getSyncedFrom() {
        return syncedFrom;
    }

    public void setSyncedFrom(DuplicateSyncedBlock syncedFrom) {
        this.syncedFrom = syncedFrom;
    }

    public List<Block> getChildren() {
        return children;
    }

    public void setChildren(List<Block> children) {
        this.children = children;
    }

    public static class DuplicateSyncedBlock extends TypedObject {
        private String blockId;

        public String getBlockId() {
            return blockId;
        }

        public void setBlockId(String blockId) {
            this.blockId = blockId;
        }
    }
}
