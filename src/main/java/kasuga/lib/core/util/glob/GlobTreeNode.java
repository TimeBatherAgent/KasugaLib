package kasuga.lib.core.util.glob;

import java.util.List;

/**
 * Deprecated compatibility stub for previous tree-based glob API.
 * It exists only to keep method signatures source/binary compatible.
 */
@Deprecated
public class GlobTreeNode {
    public GlobTreeNode getOrCreateChildren(String key) {
        return this;
    }

    public List<GlobTreeNode> test(String original){
        return List.of();
    }

    public void setTerminator(){ }

    public boolean isTerminator(){
        return false;
    }
}